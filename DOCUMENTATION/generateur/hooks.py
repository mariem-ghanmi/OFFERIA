# Règles métier injectées dans les services CRUD générés.
# Signatures disponibles : beforeCreate(e, r, u), beforeUpdate(existing, r, u), beforeSave(e, r, u),
# afterCreate(e, u), beforeDelete(e, u).

def listing_status_rules(entity, req):
    return f'''
    private void checkStatusAllowed(ListingStatus s, CurrentUser u) {{
        if (s == null) return;
        if (!u.isAdmin() && (s == ListingStatus.SUSPENDED || s == ListingStatus.SOLD))
            throw ApiException.badRequest("Ce statut ne peut pas être défini manuellement.");
    }}
    @Override protected void beforeCreate({entity} e, {req} r, CurrentUser u) {{ checkStatusAllowed(e.getStatus(), u); }}
    @Override protected void beforeUpdate({entity} existing, {req} r, CurrentUser u) {{
        if (!u.isAdmin() && existing.getStatus() == ListingStatus.SUSPENDED)
            throw ApiException.forbidden("Cette annonce est suspendue par la modération et ne peut pas être modifiée.");
        checkStatusAllowed(r.status(), u);
    }}
'''

HOOKS = {
    'Product': {'code': listing_status_rules('Product', 'ProductRequest') + '''
    @Override protected void beforeSave(Product e, ProductRequest r, CurrentUser u) {
        if (e.getListingType() == ListingType.DONATION) e.setPrice(BigDecimal.ZERO);
        if (e.getQuantity() != null && e.getQuantity() < 0) throw ApiException.badRequest("La quantité ne peut pas être négative.");
    }'''},
    'ServiceOffer': {'code': listing_status_rules('ServiceOffer', 'ServiceOfferRequest') + '''
    @Override protected void beforeSave(ServiceOffer e, ServiceOfferRequest r, CurrentUser u) {
        if (e.getPriceType() == PriceType.FIXED && e.getPrice() == null)
            throw ApiException.badRequest("Un prix fixe nécessite un montant.");
    }'''},
    'SearchRequest': {
        'inject': [('ProfessionalProfileRepository', 'professionals'), ('NotificationService', 'notifications')],
        'code': '''
    @Override protected void beforeCreate(SearchRequest e, SearchRequestRequest r, CurrentUser u) {
        if (e.getExpiresAt() == null) e.setExpiresAt(LocalDateTime.now().plusDays(30));
        if (e.getExpiresAt().isBefore(LocalDateTime.now())) throw ApiException.badRequest("La date d'expiration est dans le passé.");
        e.setStatus(RequestStatus.OPEN);
    }
    @Override protected void beforeUpdate(SearchRequest existing, SearchRequestRequest r, CurrentUser u) {
        if (!u.isAdmin() && r.status() == RequestStatus.EXPIRED)
            throw ApiException.badRequest("Le statut « expirée » est géré automatiquement.");
    }
    @Override protected void afterCreate(SearchRequest e, CurrentUser u) {
        // Prévient les professionnels actifs de la même catégorie (50 maximum).
        professionals.findTop50ByCategoryIdAndActiveTrue(e.getCategoryId()).forEach(p -> {
            if (!p.getUserId().equals(u.id()))
                notifications.notify(p.getUserId(), NotificationType.NEW_REQUEST, "Nouvelle demande dans votre catégorie",
                    e.getTitle(), "/demandes/" + e.getId());
        });
    }'''},
    'ProductImage': {'inject': [('FileOwnership', 'files')], 'code': '''
    @Override protected void beforeSave(ProductImage e, ProductImageRequest r, CurrentUser u) { files.requireOwned(e.getFileId(), u); }'''},
    'ServiceImage': {'inject': [('FileOwnership', 'files')], 'code': '''
    @Override protected void beforeSave(ServiceImage e, ServiceImageRequest r, CurrentUser u) { files.requireOwned(e.getFileId(), u); }'''},
    'RequestImage': {'inject': [('FileOwnership', 'files')], 'code': '''
    @Override protected void beforeSave(RequestImage e, RequestImageRequest r, CurrentUser u) { files.requireOwned(e.getFileId(), u); }'''},
    'ProjectImage': {'inject': [('FileOwnership', 'files')], 'code': '''
    @Override protected void beforeSave(ProjectImage e, ProjectImageRequest r, CurrentUser u) { files.requireOwned(e.getFileId(), u); }'''},
    'BeforeAfter': {'inject': [('FileOwnership', 'files'), ('ProfessionalProjectRepository', 'projects')], 'code': '''
    @Override protected void beforeSave(BeforeAfter e, BeforeAfterRequest r, CurrentUser u) {
        files.requireOwned(e.getBeforeFileId(), u);
        files.requireOwned(e.getAfterFileId(), u);
        if (e.getProjectId() != null) {
            ProfessionalProject p = projects.findById(e.getProjectId()).orElseThrow(() -> ApiException.badRequest("Réalisation introuvable."));
            if (!u.isAdmin() && !p.getOwnerId().equals(u.id())) throw ApiException.forbidden("Cette réalisation ne vous appartient pas.");
        }
    }'''},
    'ExchangeOffer': {'inject': [('ProductRepository', 'products')], 'code': '''
    @Override protected void beforeSave(ExchangeOffer e, ExchangeOfferRequest r, CurrentUser u) {
        Product p = products.findById(e.getProductId()).orElseThrow(() -> ApiException.badRequest("Produit introuvable."));
        if (!u.isAdmin() && !p.getOwnerId().equals(u.id())) throw ApiException.forbidden("Ce produit ne vous appartient pas.");
    }
    @Override protected void beforeUpdate(ExchangeOffer existing, ExchangeOfferRequest r, CurrentUser u) {
        if (existing.getStatus() == ExchangeStatus.COMPLETED && !u.isAdmin())
            throw ApiException.conflict("Un échange terminé ne peut plus être modifié.");
        if (r.status() == ExchangeStatus.COMPLETED && !u.isAdmin())
            throw ApiException.badRequest("Le statut « terminé » est défini lors de l'acceptation d'une proposition.");
    }'''},
}

# Méthodes additionnelles des repositories (Spring Data dérivées ou JPQL).
REPO = {
    'User': '''
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    Page<User> findByEmailContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrFirstNameContainingIgnoreCase(String a, String b, String c, Pageable p);
    long countByStatus(UserStatus status);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select u from User u where u.id = :id")
    Optional<User> findForUpdate(@Param("id") Long id);''',
    'UserProfile': 'Optional<UserProfile> findByUserId(Long userId);',
    'UserVerification': '''
    Optional<UserVerification> findFirstByCodeHashAndTypeAndStatus(String codeHash, VerificationType type, VerificationStatus status);
    List<UserVerification> findByUserIdAndTypeAndStatus(Long userId, VerificationType type, VerificationStatus status);
    List<UserVerification> findByUserIdOrderByIdDesc(Long userId);
    Page<UserVerification> findByStatusInOrderByIdAsc(Collection<VerificationStatus> statuses, Pageable p);''',
    'UserSession': '''
    List<UserSession> findByUserIdAndRevokedAtIsNullOrderByLastSeenAtDesc(Long userId);
    Optional<UserSession> findByIdAndUserId(Long id, Long userId);
    long countByUserIdAndCreatedAtAfter(Long userId, LocalDateTime since);
    boolean existsByUserIdAndUserAgent(Long userId, String userAgent);''',
    'RefreshToken': '''
    Optional<RefreshToken> findByTokenHash(String hash);
    List<RefreshToken> findBySessionId(Long sessionId);
    long deleteByExpiresAtBefore(LocalDateTime t);''',
    'TwoFactorConfiguration': 'Optional<TwoFactorConfiguration> findByUserId(Long userId);',
    'RecoveryCode': '''
    List<RecoveryCode> findByUserIdAndUsedAtIsNull(Long userId);
    void deleteByUserId(Long userId);''',
    'SecurityEvent': '''
    long countByEventTypeAndIpAddressAndCreatedAtAfter(SecurityEventType t, String ip, LocalDateTime since);
    long countByEventTypeAndUserIdAndCreatedAtAfter(SecurityEventType t, Long userId, LocalDateTime since);
    Page<SecurityEvent> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable p);
    Page<SecurityEvent> findByUserIdAndEventTypeInOrderByCreatedAtDesc(Long userId, Collection<SecurityEventType> types, Pageable p);''',
    'ConsentRecord': 'List<ConsentRecord> findByUserIdOrderByCreatedAtDesc(Long userId);',
    'UserDataRequest': '''
    List<UserDataRequest> findByUserIdOrderByIdDesc(Long userId);
    Page<UserDataRequest> findByStatus(DataRequestStatus s, Pageable p);''',
    'UserBlock': '''
    boolean existsByBlockerIdAndBlockedId(Long blockerId, Long blockedId);
    Optional<UserBlock> findByBlockerIdAndBlockedId(Long blockerId, Long blockedId);
    List<UserBlock> findByBlockerId(Long blockerId);''',
    'ProfessionalProfile': '''
    Optional<ProfessionalProfile> findByUserId(Long userId);
    Optional<ProfessionalProfile> findBySlug(String slug);
    boolean existsBySlug(String slug);
    List<ProfessionalProfile> findTop50ByCategoryIdAndActiveTrue(Long categoryId);''',
    'ProfessionalQrCode': '''
    Optional<ProfessionalQrCode> findByProfessionalId(Long professionalId);
    Optional<ProfessionalQrCode> findByToken(String token);''',
    'Offer': '''
    List<Offer> findByRequestIdOrderByPriceAsc(Long requestId);
    List<Offer> findByRequestIdAndStatus(Long requestId, OfferStatus status);
    Page<Offer> findByOwnerIdOrderByIdDesc(Long ownerId, Pageable p);
    long countByRequestId(Long requestId);
    long countByOwnerId(Long ownerId);
    List<Offer> findByStatusAndValidUntilBefore(OfferStatus status, LocalDate d);''',
    'Conversation': '''
    Optional<Conversation> findByUserAIdAndUserBId(Long a, Long b);
    Page<Conversation> findByUserAIdOrUserBIdOrderByLastMessageAtDesc(Long a, Long b, Pageable p);''',
    'Message': '''
    Page<Message> findByConversationIdOrderByCreatedAtDesc(Long conversationId, Pageable p);
    List<Message> findByConversationIdAndSenderIdNotAndReadAtIsNull(Long conversationId, Long senderId);
    long countByConversationIdAndSenderIdNotAndReadAtIsNull(Long conversationId, Long senderId);
    Optional<Message> findFirstByConversationIdOrderByCreatedAtDesc(Long conversationId);''',
    'Notification': '''
    Page<Notification> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable p);
    long countByUserIdAndReadAtIsNull(Long userId);
    List<Notification> findByUserIdAndReadAtIsNull(Long userId);''',
    'NotificationPreference': '''
    List<NotificationPreference> findByUserId(Long userId);
    Optional<NotificationPreference> findByUserIdAndType(Long userId, NotificationType type);''',
    'Favorite': '''
    Optional<Favorite> findByUserIdAndTargetTypeAndTargetId(Long userId, FavoriteTargetType t, Long targetId);
    Page<Favorite> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable p);
    long countByTargetTypeAndTargetId(FavoriteTargetType t, Long targetId);''',
    'Availability': '''
    List<Availability> findByOwnerIdAndActiveTrueAndDayOfWeek(Long ownerId, Integer dayOfWeek);
    List<Availability> findByOwnerIdOrderByDayOfWeekAscStartTimeAsc(Long ownerId);''',
    'Unavailability': '''
    List<Unavailability> findByOwnerIdAndStartAtLessThanAndEndAtGreaterThan(Long ownerId, LocalDateTime end, LocalDateTime start);''',
    'Reservation': '''
    @Query("select r from Reservation r where r.providerId = :p and r.status = :st and r.startAt < :end and r.endAt > :start")
    List<Reservation> findOverlapping(@Param("p") Long providerId, @Param("st") ReservationStatus st,
                                      @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    Page<Reservation> findByClientIdOrderByStartAtDesc(Long clientId, Pageable p);
    Page<Reservation> findByProviderIdOrderByStartAtDesc(Long providerId, Pageable p);
    List<Reservation> findByProviderIdAndStartAtBetweenOrderByStartAtAsc(Long providerId, LocalDateTime from, LocalDateTime to);
    List<Reservation> findByStatusAndStartAtBetween(ReservationStatus s, LocalDateTime from, LocalDateTime to);
    long countByProviderId(Long providerId);
    long countByProviderIdAndStatus(Long providerId, ReservationStatus s);
    long countByClientId(Long clientId);''',
    'AppointmentReminder': '''
    List<AppointmentReminder> findBySentAtIsNullAndRemindAtLessThanEqual(LocalDateTime t);
    boolean existsByReservationIdAndUserId(Long reservationId, Long userId);''',
    'Review': '''
    boolean existsByOwnerIdAndOperationTypeAndOperationId(Long ownerId, OperationType t, Long opId);
    Page<Review> findByProviderUserIdAndStatusOrderByIdDesc(Long providerUserId, ReviewStatus s, Pageable p);
    List<Review> findByProviderUserIdAndStatus(Long providerUserId, ReviewStatus s);
    Page<Review> findByOwnerIdOrderByIdDesc(Long ownerId, Pageable p);
    Page<Review> findByStatusOrderByIdDesc(ReviewStatus s, Pageable p);''',
    'Sale': '''
    Optional<Sale> findByReference(String reference);
    Page<Sale> findByOwnerIdAndSoldAtBetweenOrderBySoldAtDesc(Long ownerId, LocalDateTime from, LocalDateTime to, Pageable p);
    @Query("select coalesce(sum(s.totalAmount), 0) from Sale s where s.ownerId = :o and s.status = :st and s.soldAt >= :from and s.soldAt < :to")
    BigDecimal sumTotal(@Param("o") Long ownerId, @Param("st") SaleStatus st, @Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
    long countByOwnerIdAndStatus(Long ownerId, SaleStatus st);''',
    'Expense': '''
    @Query("select coalesce(sum(x.amount), 0) from Expense x where x.ownerId = :o and x.spentAt >= :from and x.spentAt <= :to")
    BigDecimal sumAmount(@Param("o") Long ownerId, @Param("from") LocalDate from, @Param("to") LocalDate to);''',
    'StockMovement': '''
    Page<StockMovement> findByProductIdOrderByIdDesc(Long productId, Pageable p);
    boolean existsByReference(String reference);''',
    'Product': '''
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select p from Product p where p.id = :id")
    Optional<Product> findForUpdate(@Param("id") Long id);
    long countByOwnerId(Long ownerId);
    long countByOwnerIdAndStatus(Long ownerId, ListingStatus s);
    long countByOwnerIdAndCreatedAtAfter(Long ownerId, LocalDateTime since);
    List<Product> findTop5ByOwnerIdOrderByViewCountDesc(Long ownerId);
    @Query("select p from Product p where p.ownerId = :o and p.stockThreshold > 0 and p.quantity <= p.stockThreshold")
    List<Product> findLowStock(@Param("o") Long ownerId);''',
    'ServiceOffer': '''
    long countByOwnerId(Long ownerId);
    List<ServiceOffer> findTop5ByOwnerIdOrderByViewCountDesc(Long ownerId);''',
    'ProfessionalProject': '''
    long countByOwnerId(Long ownerId);
    List<ProfessionalProject> findTop5ByOwnerIdOrderByViewCountDesc(Long ownerId);''',
    'SearchRequest': '''
    long countByOwnerId(Long ownerId);
    List<SearchRequest> findByStatusAndExpiresAtBefore(RequestStatus s, LocalDateTime t);''',
    'ExchangeProposal': '''
    List<ExchangeProposal> findByExchangeIdOrderByIdDesc(Long exchangeId);
    Page<ExchangeProposal> findByOwnerIdOrderByIdDesc(Long ownerId, Pageable p);
    List<ExchangeProposal> findByExchangeIdAndStatus(Long exchangeId, ProposalStatus s);''',
    'DonationRequest': '''
    List<DonationRequest> findByProductIdOrderByIdDesc(Long productId);
    Page<DonationRequest> findByOwnerIdOrderByIdDesc(Long ownerId, Pageable p);
    List<DonationRequest> findByProductIdAndStatus(Long productId, DonationRequestStatus s);''',
    'LoyaltyAccount': '''
    Optional<LoyaltyAccount> findByUserId(Long userId);
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select a from LoyaltyAccount a where a.userId = :u")
    Optional<LoyaltyAccount> findForUpdateByUserId(@Param("u") Long userId);''',
    'LoyaltyTransaction': '''
    Page<LoyaltyTransaction> findByUserIdOrderByIdDesc(Long userId, Pageable p);
    boolean existsByUserIdAndRefTypeAndRefId(Long userId, String refType, String refId);''',
    'LoyaltyLevel': 'List<LoyaltyLevel> findAllByOrderByMinPointsAsc();',
    'Reward': '''
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select r from Reward r where r.id = :id")
    Optional<Reward> findForUpdate(@Param("id") Long id);''',
    'RewardRedemption': '''
    Page<RewardRedemption> findByUserIdOrderByIdDesc(Long userId, Pageable p);
    Page<RewardRedemption> findByStatusOrderByIdDesc(RedemptionStatus s, Pageable p);''',
    'Report': '''
    Page<Report> findByStatusInOrderByIdDesc(Collection<ReportStatus> statuses, Pageable p);
    Page<Report> findAllByOrderByIdDesc(Pageable p);
    Page<Report> findByTargetTypeOrderByIdDesc(ReportTargetType t, Pageable p);
    long countByTargetTypeAndTargetIdAndCreatedAtAfter(ReportTargetType t, Long targetId, LocalDateTime since);
    boolean existsByReporterIdAndTargetTypeAndTargetIdAndStatusIn(Long reporterId, ReportTargetType t, Long targetId, Collection<ReportStatus> st);
    List<Report> findByTargetTypeAndTargetIdOrderByIdDesc(ReportTargetType t, Long targetId);
    long countByStatus(ReportStatus s);''',
    'Payment': '''
    Page<Payment> findByOwnerIdOrderByIdDesc(Long ownerId, Pageable p);
    Optional<Payment> findByTransactionRef(String ref);''',
    'PlatformSetting': 'Optional<PlatformSetting> findBySettingKey(String key);',
    'SuspiciousActivity': '''
    Page<SuspiciousActivity> findByStatusOrderByIdDesc(SuspiciousStatus s, Pageable p);
    Page<SuspiciousActivity> findAllByOrderByIdDesc(Pageable p);
    boolean existsByUserIdAndRuleCodeAndStatusAndCreatedAtAfter(Long userId, String rule, SuspiciousStatus s, LocalDateTime since);
    long countByStatus(SuspiciousStatus s);''',
    'ProductImage': 'List<ProductImage> findByProductIdOrderByPositionAsc(Long productId);',
    'ServiceImage': 'List<ServiceImage> findByServiceIdOrderByPositionAsc(Long serviceId);',
    'ProjectImage': 'List<ProjectImage> findByProjectIdOrderByPositionAsc(Long projectId);',
    'Customer': 'long countByOwnerId(Long ownerId);',
}
