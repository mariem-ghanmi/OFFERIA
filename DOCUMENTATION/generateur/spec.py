# -*- coding: utf-8 -*-
"""Source unique de vérité d'OFFERIA : entités, colonnes, règles d'accès CRUD.
Le générateur (generate.py) produit : migration Flyway V1, entités JPA, repositories,
enums, DTO, mappers, services CRUD, contrôleurs REST et meta.ts pour Angular."""


def F(name, kind, **o):
    d = dict(name=name, kind=kind)
    d.update(o)
    return d


def S(name, n=255, **o): return F(name, 'S', n=n, **o)
def T(name, **o): return F(name, 'T', **o)
def I(name, **o): return F(name, 'I', **o)
def L(name, **o): return F(name, 'L', **o)
def D(name, **o): return F(name, 'D', **o)
def B(name, **o): return F(name, 'B', **o)
def DATE(name, **o): return F(name, 'DATE', **o)
def DT(name, **o): return F(name, 'DT', **o)
def E(name, values, **o): return F(name, 'E', values=values, **o)
def R(name, target, **o): return F(name, 'R', target=target, **o)


GOV = 'Governorate'
CITY = 'City'

# crud: 'full' (CRUD généré) | 'read' (GET générés) | None (entité+repo seulement, logique manuelle)
ENTITIES = [
    # ------------------------------------------------------------------ Référentiels
    dict(name='Governorate', table='governorates', path='governorates', label='Gouvernorat', plural='Gouvernorats',
         crud='full', adminWrite=True, publicRead=True, fields=[
             S('name', 80, req=True, unique=True, q=True, list=True, label='Nom')]),
    dict(name='City', table='cities', path='cities', label='Ville', plural='Villes',
         crud='full', adminWrite=True, publicRead=True, fields=[
             R('governorateId', 'Governorate', req=True, f=True, list=True, label='Gouvernorat', refPath='governorates'),
             S('name', 100, req=True, q=True, list=True, label='Nom')]),
    dict(name='Category', table='categories', path='categories', label='Catégorie', plural='Catégories',
         crud='full', adminWrite=True, publicRead=True, fields=[
             S('name', 100, req=True, q=True, list=True, label='Nom'),
             S('slug', 120, req=True, unique=True, label='Slug'),
             S('icon', 50, label='Icône'),
             E('kind', ['PRODUCT', 'SERVICE', 'BOTH'], req=True, f=True, list=True, label='Type'),
             B('active', default=True, f=True, list=True, label='Active')]),
    dict(name='SubCategory', table='sub_categories', path='subcategories', label='Sous-catégorie', plural='Sous-catégories',
         crud='full', adminWrite=True, publicRead=True, fields=[
             R('categoryId', 'Category', req=True, f=True, list=True, label='Catégorie', refPath='categories'),
             S('name', 100, req=True, q=True, list=True, label='Nom'),
             S('slug', 120, req=True, unique=True, label='Slug'),
             B('active', default=True, f=True, label='Active')]),

    # ------------------------------------------------------------------ Comptes & sécurité (logique manuelle)
    dict(name='UserProfile', table='user_profiles', crud=None, fields=[
        R('userId', 'User', req=True, unique=True, cascade=True),
        L('avatarFileId'),
        T('bio'), S('address', 255),
        L('governorateId'), L('cityId'),
        DATE('birthDate'),
        B('showPhone', default=False), B('showEmail', default=False),
        E('profileVisibility', ['PUBLIC', 'REGISTERED', 'PRIVATE'], default='PUBLIC'),
        S('locale', 10, default='fr')]),
    dict(name='UserVerification', table='user_verifications', crud=None, fields=[
        R('userId', 'User', req=True, cascade=True),
        E('type', ['EMAIL', 'PHONE', 'PROFESSIONAL', 'DOCUMENT'], req=True),
        E('status', ['PENDING', 'APPROVED', 'REJECTED', 'MORE_INFO'], req=True),
        L('documentFileId'), T('note'), T('adminNote'),
        L('reviewedBy'), DT('reviewedAt')]),
    dict(name='UserSession', table='user_sessions', crud=None, fields=[
        R('userId', 'User', req=True, cascade=True),
        S('sessionKey', 64, req=True, unique=True),
        S('userAgent', 300), S('ipAddress', 64), S('deviceHash', 64),
        DT('lastActiveAt'), DT('expiresAt', req=True), DT('revokedAt'), S('revokedReason', 100)]),
    dict(name='RefreshToken', table='refresh_tokens', crud=None, fields=[
        R('userId', 'User', req=True, cascade=True),
        R('sessionId', 'UserSession', req=True, cascade=True),
        S('tokenHash', 64, req=True, unique=True),
        DT('expiresAt', req=True), DT('usedAt'), DT('revokedAt'), L('replacedBy')]),
    dict(name='TwoFactorConfiguration', table='two_factor_configurations', crud=None, fields=[
        R('userId', 'User', req=True, unique=True, cascade=True),
        S('secretEncrypted', 400, req=True),
        B('enabled', default=False), DT('confirmedAt')]),
    dict(name='RecoveryCode', table='recovery_codes', crud=None, fields=[
        R('userId', 'User', req=True, cascade=True),
        S('codeHash', 100, req=True), DT('usedAt')]),
    dict(name='SecurityEvent', table='security_events', crud=None, fields=[
        L('userId'), S('type', 60, req=True),
        S('ipAddress', 64), S('userAgent', 300), S('detail', 500),
        E('severity', ['INFO', 'WARNING', 'CRITICAL'], default='INFO')]),
    dict(name='ConsentRecord', table='consent_records', crud=None, fields=[
        R('userId', 'User', req=True, cascade=True),
        S('consentType', 60, req=True), B('granted', req=True),
        S('version', 20), S('ipAddress', 64)]),
    dict(name='OneTimeToken', table='one_time_tokens', crud=None, fields=[
        R('userId', 'User', req=True, cascade=True),
        E('purpose', ['EMAIL_VERIFY', 'PASSWORD_RESET', 'PHONE_OTP'], req=True),
        S('tokenHash', 64, req=True), DT('expiresAt', req=True), DT('usedAt'), I('attempts', default=0)]),
    dict(name='EmailOutbox', table='email_outbox', crud=None, fields=[
        S('toAddress', 190, req=True), S('subject', 200, req=True), T('body'),
        E('status', ['SENT', 'DEV_STORED', 'FAILED'], req=True), S('error', 300)]),
    dict(name='FileAsset', table='file_assets', crud=None, fields=[
        L('ownerId'), S('storedName', 80, req=True, unique=True), S('originalName', 200),
        S('contentType', 100, req=True), L('sizeBytes', req=True),
        E('visibility', ['PUBLIC', 'PRIVATE'], req=True), S('purpose', 40)]),

    # ------------------------------------------------------------------ Produits
    dict(name='Product', table='products', path='products', label='Produit', plural='Produits',
         crud='full', owner='ownerId', publicRead=True, publicStatuses=['PUBLISHED'],
         ownerStatuses=['DRAFT', 'PUBLISHED', 'UNPUBLISHED', 'SOLD'], views=True, fields=[
             R('categoryId', 'Category', req=True, f=True, label='Catégorie', refPath='categories'),
             R('subCategoryId', 'SubCategory', f=True, label='Sous-catégorie', refPath='subcategories', dependsOn='categoryId'),
             S('title', 200, req=True, q=True, list=True, label='Titre'),
             T('description', req=True, q=True, label='Description'),
             D('price', req=True, rng=True, min=0, list=True, label='Prix (TND)'),
             E('itemCondition', ['NEW', 'USED'], req=True, f=True, list=True, label="État"),
             S('usageNote', 300, label="Note d'usage (occasion)"),
             I('quantity', req=True, min=0, createOnly=True, label='Quantité'),
             R('governorateId', 'Governorate', f=True, label='Gouvernorat', refPath='governorates'),
             R('cityId', 'City', f=True, label='Ville', refPath='cities', dependsOn='governorateId'),
             E('deliveryMode', ['PICKUP', 'DELIVERY', 'BOTH'], req=True, f=True, label='Remise / livraison'),
             E('status', ['DRAFT', 'PUBLISHED', 'UNPUBLISHED', 'SOLD', 'SUSPENDED'], default='DRAFT', ro=True, f=True, list=True, label='Statut'),
             I('viewCount', default=0, ro=True), D('ratingAvg', default=0, ro=True, rng=True), I('ratingCount', default=0, ro=True)]),
    dict(name='ProductImage', table='product_images', path='product-images', label='Photo produit', plural='Photos produit',
         crud='full', parent=('productId', 'Product'), publicRead=True, fields=[
             R('productId', 'Product', req=True, f=True, cascade=True, refPath='products'),
             L('fileId', req=True), I('sortOrder', default=0)]),

    # ------------------------------------------------------------------ Services
    dict(name='ServiceListing', table='services', path='services', label='Service', plural='Services',
         crud='full', owner='ownerId', publicRead=True, publicStatuses=['PUBLISHED'],
         ownerStatuses=['DRAFT', 'PUBLISHED', 'UNPUBLISHED'], views=True, fields=[
             R('categoryId', 'Category', req=True, f=True, label='Catégorie', refPath='categories'),
             R('subCategoryId', 'SubCategory', f=True, label='Sous-catégorie', refPath='subcategories', dependsOn='categoryId'),
             S('title', 200, req=True, q=True, list=True, label='Titre'),
             T('description', req=True, q=True, label='Description'),
             E('priceType', ['FIXED', 'INDICATIVE', 'QUOTE'], req=True, f=True, label='Type de prix'),
             D('price', rng=True, min=0, list=True, label='Prix (TND)'),
             R('governorateId', 'Governorate', f=True, label='Gouvernorat', refPath='governorates'),
             R('cityId', 'City', f=True, label='Ville', refPath='cities', dependsOn='governorateId'),
             S('serviceZone', 300, label="Zones d'intervention"),
             I('estimatedDurationMin', min=1, label='Durée estimée (min)'),
             E('status', ['DRAFT', 'PUBLISHED', 'UNPUBLISHED', 'SUSPENDED'], default='DRAFT', ro=True, f=True, list=True, label='Statut'),
             I('viewCount', default=0, ro=True), D('ratingAvg', default=0, ro=True, rng=True), I('ratingCount', default=0, ro=True)]),
    dict(name='ServiceImage', table='service_images', path='service-images', label='Photo service', plural='Photos service',
         crud='full', parent=('serviceId', 'ServiceListing'), publicRead=True, fields=[
             R('serviceId', 'ServiceListing', req=True, f=True, cascade=True, refPath='services'),
             L('fileId', req=True), I('sortOrder', default=0)]),
    dict(name='QuoteRequest', table='quote_requests', crud=None, fields=[
        R('serviceId', 'ServiceListing', req=True, cascade=True),
        R('requesterId', 'User', req=True), L('providerUserId', req=True),
        T('message', req=True), DATE('desiredDate'),
        E('status', ['PENDING', 'QUOTED', 'ACCEPTED', 'DECLINED', 'CLOSED'], req=True),
        D('quotedPrice'), T('response')]),

    # ------------------------------------------------------------------ Demandes « Je cherche… » / offres
    dict(name='SearchRequest', table='search_requests', path='requests', label='Demande', plural='Demandes',
         crud='full', owner='ownerId', publicRead=True, publicStatuses=['OPEN'], ownerStatuses=['OPEN', 'CLOSED'],
         views=True, fields=[
             S('title', 200, req=True, q=True, list=True, label='Titre'),
             T('description', req=True, q=True, label='Description'),
             R('categoryId', 'Category', req=True, f=True, label='Catégorie', refPath='categories'),
             R('subCategoryId', 'SubCategory', f=True, label='Sous-catégorie', refPath='subcategories', dependsOn='categoryId'),
             D('budgetMin', min=0, rng=True, label='Budget min (TND)'),
             D('budgetMax', min=0, list=True, label='Budget max (TND)'),
             R('governorateId', 'Governorate', f=True, label='Gouvernorat', refPath='governorates'),
             R('cityId', 'City', f=True, label='Ville', refPath='cities', dependsOn='governorateId'),
             E('needType', ['PRODUCT', 'SERVICE'], req=True, f=True, list=True, label='Type de besoin'),
             B('urgent', default=False, f=True, list=True, label='Urgent'),
             DT('expiresAt', label="Date d'expiration"),
             E('status', ['OPEN', 'CLOSED', 'EXPIRED', 'SUSPENDED'], default='OPEN', ro=True, f=True, list=True, label='Statut'),
             I('viewCount', default=0, ro=True)]),
    dict(name='RequestImage', table='request_images', path='request-images', label='Photo demande', plural='Photos demande',
         crud='full', parent=('requestId', 'SearchRequest'), publicRead=True, fields=[
             R('requestId', 'SearchRequest', req=True, f=True, cascade=True, refPath='requests'),
             L('fileId', req=True), I('sortOrder', default=0)]),
    dict(name='Offer', table='offers', crud=None, fields=[
        R('requestId', 'SearchRequest', req=True, cascade=True),
        R('senderId', 'User', req=True),
        D('price', req=True), T('description', req=True),
        I('estimatedDurationDays'), S('availability', 200), T('conditions'), DATE('validUntil'),
        L('attachmentFileId'),
        E('status', ['PENDING', 'ACCEPTED', 'REJECTED', 'WITHDRAWN', 'EXPIRED'], req=True)]),

    # ------------------------------------------------------------------ Social
    dict(name='Favorite', table='favorites', crud=None, fields=[
        R('userId', 'User', req=True, cascade=True),
        E('targetType', ['PRODUCT', 'SERVICE', 'PROFILE'], req=True), L('targetId', req=True)]),
    dict(name='Conversation', table='conversations', crud=None, fields=[
        R('participantA', 'User', req=True), R('participantB', 'User', req=True),
        S('contextType', 40), L('contextId'), DT('lastMessageAt')]),
    dict(name='Message', table='messages', crud=None, fields=[
        R('conversationId', 'Conversation', req=True, cascade=True),
        R('senderId', 'User', req=True), T('body', req=True), DT('readAt'), B('hidden', default=False)]),
    dict(name='BlockedUser', table='blocked_users', crud=None, fields=[
        R('userId', 'User', req=True, cascade=True), R('blockedUserId', 'User', req=True, cascade=True)]),
    dict(name='Notification', table='notifications', crud=None, fields=[
        R('userId', 'User', req=True, cascade=True), S('type', 50, req=True),
        S('title', 200, req=True), S('body', 500), S('linkUrl', 300), DT('readAt')]),
    dict(name='NotificationPreference', table='notification_preferences', crud=None, fields=[
        R('userId', 'User', req=True, cascade=True), S('type', 50, req=True),
        B('inApp', default=True), B('email', default=False), B('sms', default=False)]),

    # ------------------------------------------------------------------ Professionnels
    dict(name='ProfessionalProfile', table='professional_profiles', path='pro/profiles', label='Profil professionnel',
         plural='Profils professionnels', crud='full', owner='userId', publicRead=True, publicActiveField='active',
         views=True, fields=[
             S('slug', 120, req=True, unique=True, ro=True),
             S('displayName', 150, req=True, q=True, list=True, label='Nom professionnel'),
             S('headline', 200, q=True, label='Accroche'),
             T('description', q=True, label='Description'),
             R('categoryId', 'Category', f=True, label="Catégorie d'activité", refPath='categories'),
             I('experienceYears', min=0, label="Années d'expérience"),
             R('governorateId', 'Governorate', f=True, list=True, label='Gouvernorat', refPath='governorates'),
             R('cityId', 'City', f=True, list=True, label='Ville', refPath='cities', dependsOn='governorateId'),
             S('serviceZone', 300, q=True, label="Zone d'intervention"),
             S('contactPhone', 30, label='Téléphone professionnel', private=True),
             S('contactEmail', 190, label='E-mail professionnel', private=True),
             B('showContact', default=False, label='Afficher mes coordonnées'),
             B('active', default=True, f=True, label='Profil actif'),
             B('verified', default=False, ro=True, f=True, label='Vérifié'),
             D('ratingAvg', default=0, ro=True, rng=True), I('ratingCount', default=0, ro=True),
             I('viewCount', default=0, ro=True)]),
    dict(name='ProfessionalSkill', table='professional_skills', path='pro/skills', label='Compétence', plural='Compétences',
         crud='full', profileOwned=True, publicRead=True, fields=[
             R('profileId', 'ProfessionalProfile', req=True, ro=True, cascade=True, f=True, refPath='pro/profiles', auto='profile'),
             S('name', 100, req=True, list=True, label='Compétence')]),
    dict(name='ProfessionalProject', table='professional_projects', path='pro/projects', label='Réalisation', plural='Réalisations',
         crud='full', profileOwned=True, publicRead=True, publicStatuses=['PUBLISHED'], views=True,
         ownerStatuses=['PUBLISHED', 'HIDDEN'], fields=[
             R('profileId', 'ProfessionalProfile', req=True, ro=True, cascade=True, f=True, refPath='pro/profiles', auto='profile'),
             S('title', 200, req=True, q=True, list=True, label='Titre'),
             T('description', q=True, label='Description'),
             R('categoryId', 'Category', f=True, label='Catégorie', refPath='categories'),
             DATE('completedOn', list=True, label='Date de réalisation'),
             D('priceIndicative', min=0, label='Prix indicatif (TND)'),
             S('location', 200, q=True, label='Localisation'),
             S('skillsUsed', 300, label='Compétences utilisées'),
             I('durationDays', min=0, label='Durée (jours)'),
             T('resultDescription', label='Description du résultat'),
             E('status', ['PUBLISHED', 'HIDDEN', 'SUSPENDED'], default='PUBLISHED', ro=True, f=True, list=True, label='Statut'),
             I('viewCount', default=0, ro=True)]),
    dict(name='ProfessionalProjectImage', table='professional_project_images', path='pro/project-images',
         label='Photo de réalisation', plural='Photos de réalisation', crud='full',
         parent=('projectId', 'ProfessionalProject'), publicRead=True, fields=[
             R('projectId', 'ProfessionalProject', req=True, f=True, cascade=True, refPath='pro/projects'),
             L('fileId', req=True), S('caption', 200), I('sortOrder', default=0)]),
    dict(name='BeforeAfterPair', table='before_after_pairs', path='pro/before-after', label='Avant / Après',
         plural='Avant / Après', crud='full', profileOwned=True, publicRead=True, fields=[
             R('profileId', 'ProfessionalProfile', req=True, ro=True, cascade=True, f=True, refPath='pro/profiles', auto='profile'),
             R('projectId', 'ProfessionalProject', f=True, refPath='pro/projects', label='Réalisation liée'),
             L('beforeFileId', req=True), L('afterFileId', req=True),
             S('title', 200, list=True, label='Titre'), T('description', label='Description'),
             DATE('doneOn', list=True, label='Date'),
             R('categoryId', 'Category', f=True, label='Catégorie', refPath='categories')]),
    dict(name='ProfessionalAvailability', table='professional_availabilities', path='pro/availabilities',
         label='Disponibilité hebdomadaire', plural='Disponibilités', crud='full', profileOwned=True, publicRead=True, fields=[
             R('profileId', 'ProfessionalProfile', req=True, ro=True, cascade=True, f=True, refPath='pro/profiles', auto='profile'),
             I('dayOfWeek', req=True, min=1, max=7, list=True, label='Jour (1=lundi … 7=dimanche)'),
             S('startTime', 5, req=True, list=True, label='Début (HH:mm)'),
             S('endTime', 5, req=True, list=True, label='Fin (HH:mm)'),
             B('active', default=True, label='Actif')]),
    dict(name='UnavailablePeriod', table='unavailable_periods', path='pro/unavailable-periods',
         label='Période indisponible', plural='Périodes indisponibles', crud='full', profileOwned=True, publicRead=True, fields=[
             R('profileId', 'ProfessionalProfile', req=True, ro=True, cascade=True, f=True, refPath='pro/profiles', auto='profile'),
             DT('startAt', req=True, list=True, label='Début'), DT('endAt', req=True, list=True, label='Fin'),
             S('reason', 200, list=True, label='Motif')]),
    dict(name='ProfessionalQrCode', table='professional_qr_codes', crud=None, fields=[
        R('profileId', 'ProfessionalProfile', req=True, unique=True, cascade=True),
        S('token', 64, req=True, unique=True), B('active', default=True), I('downloadCount', default=0)]),
    dict(name='ProClient', table='pro_clients', path='pro/clients', label='Client', plural='Clients',
         crud='full', profileOwned=True, fields=[
             R('profileId', 'ProfessionalProfile', req=True, ro=True, cascade=True, f=True, refPath='pro/profiles', auto='profile'),
             L('clientUserId', ro=True),
             S('name', 150, req=True, q=True, list=True, label='Nom'),
             S('phone', 30, list=True, label='Téléphone'),
             S('email', 190, list=True, label='E-mail'),
             T('note', label='Note')]),

    # ------------------------------------------------------------------ Gestion pro : ventes, dépenses, stock
    dict(name='Sale', table='sales', crud=None, fields=[
        R('profileId', 'ProfessionalProfile', req=True, cascade=True),
        L('productId'), L('serviceId'), L('proClientId'), L('buyerUserId'),
        S('customerName', 150), I('quantity', req=True), D('unitPrice', req=True), D('totalAmount', req=True),
        DT('soldAt', req=True), S('refCode', 80, unique=True), T('note')]),
    dict(name='Expense', table='expenses', path='pro/expenses', label='Dépense', plural='Dépenses',
         crud='full', profileOwned=True, fields=[
             R('profileId', 'ProfessionalProfile', req=True, ro=True, cascade=True, f=True, refPath='pro/profiles', auto='profile'),
             S('label', 200, req=True, q=True, list=True, label='Libellé'),
             S('expenseCategory', 80, list=True, label='Catégorie de dépense'),
             D('amount', req=True, min=0.01, list=True, label='Montant (TND)'),
             DATE('spentOn', req=True, list=True, rng=True, label='Date'),
             T('note', label='Note')]),
    dict(name='Inventory', table='inventories', crud=None, fields=[
        R('productId', 'Product', req=True, unique=True, cascade=True),
        I('quantity', req=True), I('lowStockThreshold', default=0), L('version', default=0)]),
    dict(name='InventoryMovement', table='inventory_movements', crud=None, fields=[
        R('productId', 'Product', req=True, cascade=True),
        E('type', ['IN', 'OUT', 'ADJUST'], req=True), I('quantity', req=True),
        I('quantityAfter', req=True), S('reason', 200), S('refCode', 80, unique=True),
        L('saleId'), L('createdBy')]),

    # ------------------------------------------------------------------ Économie circulaire
    dict(name='ExchangeOffer', table='exchange_offers', path='exchanges', label='Échange', plural='Échanges',
         crud='full', owner='ownerId', publicRead=True, publicStatuses=['OPEN'], ownerStatuses=['OPEN', 'CANCELLED', 'CLOSED'],
         fields=[
             R('offeredProductId', 'Product', req=True, f=True, label='Produit proposé', refPath='products'),
             S('title', 200, req=True, q=True, list=True, label='Titre'),
             T('wantedDescription', req=True, q=True, label='Recherché en échange'),
             R('wantedCategoryId', 'Category', f=True, label='Catégorie recherchée', refPath='categories'),
             R('governorateId', 'Governorate', f=True, label='Gouvernorat', refPath='governorates'),
             R('cityId', 'City', f=True, label='Ville', refPath='cities', dependsOn='governorateId'),
             E('status', ['OPEN', 'PENDING', 'ACCEPTED', 'CLOSED', 'CANCELLED'], default='OPEN', ro=True, f=True, list=True, label='Statut')]),
    dict(name='ExchangeProposal', table='exchange_proposals', crud=None, fields=[
        R('exchangeId', 'ExchangeOffer', req=True, cascade=True), R('proposerId', 'User', req=True),
        R('proposedProductId', 'Product', req=True), T('message'),
        E('status', ['PENDING', 'ACCEPTED', 'REJECTED', 'WITHDRAWN'], req=True)]),
    dict(name='Donation', table='donations', path='donations', label='Don', plural='Dons',
         crud='full', owner='ownerId', publicRead=True, publicStatuses=['AVAILABLE'], ownerStatuses=['AVAILABLE', 'CANCELLED', 'GIVEN'],
         fields=[
             S('title', 200, req=True, q=True, list=True, label='Titre'),
             T('description', req=True, q=True, label='Description'),
             R('categoryId', 'Category', f=True, label='Catégorie', refPath='categories'),
             R('governorateId', 'Governorate', f=True, label='Gouvernorat', refPath='governorates'),
             R('cityId', 'City', f=True, label='Ville', refPath='cities', dependsOn='governorateId'),
             DATE('availableUntil', list=True, label="Disponible jusqu'au"),
             E('status', ['AVAILABLE', 'RESERVED', 'GIVEN', 'CANCELLED'], default='AVAILABLE', ro=True, f=True, list=True, label='Statut')]),
    dict(name='DonationImage', table='donation_images', path='donation-images', label='Photo don', plural='Photos don',
         crud='full', parent=('donationId', 'Donation'), publicRead=True, fields=[
             R('donationId', 'Donation', req=True, f=True, cascade=True, refPath='donations'),
             L('fileId', req=True), I('sortOrder', default=0)]),
    dict(name='DonationRequest', table='donation_requests', crud=None, fields=[
        R('donationId', 'Donation', req=True, cascade=True), R('requesterId', 'User', req=True), T('message'),
        E('status', ['PENDING', 'ACCEPTED', 'REJECTED', 'WITHDRAWN'], req=True)]),

    # ------------------------------------------------------------------ Fidélité
    dict(name='LoyaltyAccount', table='loyalty_accounts', crud=None, fields=[
        R('userId', 'User', req=True, unique=True, cascade=True),
        I('balance', req=True, default=0), I('lifetimePoints', req=True, default=0),
        S('level', 30, default='BRONZE'), L('version', default=0)]),
    dict(name='LoyaltyTransaction', table='loyalty_transactions', crud=None, fields=[
        R('accountId', 'LoyaltyAccount', req=True, cascade=True),
        E('type', ['EARN', 'SPEND', 'ADJUST'], req=True), I('points', req=True), S('reason', 200),
        S('sourceType', 40, req=True), S('sourceId', 80, req=True)]),
    dict(name='Reward', table='rewards', path='rewards', label='Récompense', plural='Récompenses',
         crud='full', adminWrite=True, publicRead=True, fields=[
             S('title', 150, req=True, q=True, list=True, label='Titre'),
             T('description', label='Description'),
             I('costPoints', req=True, min=1, list=True, label='Coût (points)'),
             I('stock', req=True, min=0, list=True, label='Stock'),
             T('conditions', label='Conditions'),
             S('minLevel', 30, default='BRONZE', label='Niveau minimum'),
             B('active', default=True, f=True, list=True, label='Active')]),
    dict(name='RewardRedemption', table='reward_redemptions', crud=None, fields=[
        R('userId', 'User', req=True), R('rewardId', 'Reward', req=True),
        I('pointsSpent', req=True), E('status', ['PENDING', 'FULFILLED', 'CANCELLED'], req=True),
        S('code', 40, req=True, unique=True), DT('usedAt')]),
    dict(name='LoyaltyLevel', table='loyalty_levels', path='loyalty-levels', label='Niveau de fidélité', plural='Niveaux de fidélité',
         crud='full', adminWrite=True, publicRead=True, fields=[
             S('name', 30, req=True, unique=True, list=True, label='Nom'),
             I('minLifetimePoints', req=True, min=0, list=True, label='Points minimum'),
             I('sortOrder', req=True, list=True, label='Ordre')]),

    # ------------------------------------------------------------------ Avis, réservations
    dict(name='Review', table='reviews', path='reviews', label='Avis', plural='Avis', crud='read', publicRead=True,
         publicStatuses=['PUBLISHED'], fields=[
             R('reviewerId', 'User', req=True),
             R('profileId', 'ProfessionalProfile', req=True, f=True, cascade=True, refPath='pro/profiles'),
             L('serviceId', f=True), L('productId', f=True),
             E('operationType', ['RESERVATION', 'SALE', 'OFFER', 'EXCHANGE'], req=True),
             L('operationId', req=True), I('rating', req=True, f=True, rng=True),
             T('commentText'), E('status', ['PUBLISHED', 'HIDDEN', 'REMOVED'], default='PUBLISHED', f=True),
             T('proReply'), DT('proRepliedAt'), B('verified', default=True)]),
    dict(name='Reservation', table='reservations', crud=None, fields=[
        R('clientId', 'User', req=True), R('profileId', 'ProfessionalProfile', req=True),
        R('serviceId', 'ServiceListing', req=True),
        DT('startAt', req=True), DT('endAt', req=True), I('durationMin', req=True),
        T('description'),
        E('status', ['PENDING', 'CONFIRMED', 'REFUSED', 'CANCELLED', 'COMPLETED'], req=True),
        S('cancelReason', 300), L('cancelledBy')]),
    dict(name='AppointmentReminder', table='appointment_reminders', crud=None, fields=[
        R('reservationId', 'Reservation', req=True, cascade=True), R('userId', 'User', req=True),
        DT('remindAt', req=True), DT('sentAt'),
        E('channel', ['IN_APP', 'EMAIL'], req=True)]),

    # ------------------------------------------------------------------ Modération, administration, paiement
    dict(name='Report', table='reports', crud=None, fields=[
        R('reporterId', 'User', req=True),
        E('targetType', ['USER', 'PRODUCT', 'SERVICE', 'PROJECT', 'MESSAGE', 'REVIEW', 'REQUEST'], req=True),
        L('targetId', req=True), S('reason', 100, req=True), T('description'),
        E('status', ['OPEN', 'IN_REVIEW', 'RESOLVED', 'REJECTED'], req=True),
        S('resolution', 300), L('handledBy'), DT('handledAt')]),
    dict(name='AdminAction', table='admin_actions', crud=None, fields=[
        L('adminId', req=True), S('action', 80, req=True), S('targetType', 40), L('targetId'), T('detail')]),
    dict(name='SuspiciousActivity', table='suspicious_activities', crud=None, fields=[
        L('userId'), S('ruleCode', 60, req=True), S('detail', 500),
        E('status', ['OPEN', 'REVIEWED', 'DISMISSED', 'CONFIRMED'], req=True), I('score', default=1),
        L('reviewedBy'), DT('reviewedAt')]),
    dict(name='PlatformSetting', table='platform_settings', crud=None, fields=[
        S('settingKey', 100, req=True, unique=True), S('settingValue', 500, req=True), S('description', 300)]),
    dict(name='Payment', table='payments', crud=None, fields=[
        R('userId', 'User', req=True), D('amount', req=True), S('currency', 3, req=True),
        S('provider', 40, req=True),
        E('status', ['PENDING', 'SUCCEEDED', 'FAILED', 'CANCELLED', 'DEMO'], req=True),
        S('refCode', 80, req=True, unique=True), S('purposeType', 40), L('purposeId'),
        B('demo', default=True), S('errorMessage', 300)]),
]

BY_NAME = {e['name']: e for e in ENTITIES}
