# Contrat d'API OFFERIA (Back-End ↔ Front-End)

Base : `http://localhost:8081/api`. JSON UTF-8. Dates ISO (`2026-11-22`, `2026-11-22T14:30:00`).
Erreurs : `{status, code, message, fieldErrors?{champ:message}}`. Pagination : `{content[], page, size, totalElements, totalPages}` (params `page` (0..), `size`, `sort=champ,asc|desc`).
Auth : en-tête `Authorization: Bearer <accessToken>` (jeton gardé en mémoire). Refresh Token = cookie HttpOnly `offeria_rt` (path `/api/auth`), les appels `/api/auth/*` doivent utiliser `withCredentials: true` et l'en-tête `X-Requested-With: OFFERIA`.
Fichiers : image publique = `GET /api/files/{storedName}` (utiliser `FileDto.url`, préfixer par l'hôte API).

## Auth (publics, POST)
- `/auth/register` {email,password(>=10, maj+min+chiffre+spécial),firstName,lastName,phone?,acceptTerms:true,marketingConsent} → 202 {message}
- `/auth/login` {email,password,totpCode?,recoveryCode?} → {accessToken,expiresIn,user,twoFactorRequired}. Si `twoFactorRequired=true` (sans token) : redemander le code puis renvoyer la requête avec `totpCode` ou `recoveryCode`.
- `/auth/refresh` (cookie) → {accessToken,expiresIn,user} ; 401 = déconnecté. À appeler au démarrage et sur 401 (une seule requête à la fois).
- `/auth/logout` (cookie) → 204 ; `/auth/logout-all` (auth) → 204
- `/auth/verify-email` {token} ; `/auth/resend-verification` {email} ; `/auth/forgot-password` {email} ; `/auth/reset-password` {token,newPassword} → 202/204 {message}
UserDto : {id,email,firstName,lastName,phone,roles[],status,emailVerified,phoneVerified,professionalVerified,twoFactorEnabled,professionalProfileId,professionalSlug,loyaltyLevel,loyaltyBalance,locale,avatarFileId}

## Compte (auth)
- `GET /me` → UserDto ; `GET /me/profile` → {bio,address,governorateId,cityId,birthDate,showPhone,showEmail,profileVisibility,locale,avatarFileId} ; `PUT /me` {firstName,lastName,phone,bio,address,governorateId,cityId,birthDate,showPhone,showEmail,profileVisibility,locale,avatarFileId} → UserDto
- `PUT /me/password` {currentPassword,newPassword} → 204
- `GET /me/sessions` → [{id,userAgent,ipAddress,createdAt,lastActiveAt,expiresAt,current}] ; `DELETE /me/sessions/{id}` ; `POST /me/sessions/revoke-others`
- `GET /me/security-events?page` → page de {id,type,severity,detail,ipAddress,userAgent,createdAt}
- 2FA : `GET /me/2fa` → {enabled,remainingRecoveryCodes} ; `POST /me/2fa/setup` → {secret,otpauthUri,qrPngBase64} ; `POST /me/2fa/enable` {code} → {codes[],warning} ; `POST /me/2fa/disable` {password,code} ; `POST /me/2fa/recovery-codes` {password,code} → {codes[],warning}
- Téléphone : `POST /me/phone/otp` ; `POST /me/phone/verify` {code} (renvoie 503 `SMS_NOT_CONFIGURED` tant qu'aucun SMS n'est configuré : afficher le message)
- Confidentialité : `GET /me/privacy` → {consents:[{consentType,granted}],profileVisibility,deletionRequestedAt} ; `PUT /me/privacy/consents` {consentType,granted} ; `GET /me/export` (JSON à télécharger) ; `POST /me/deletion` {password} ; `DELETE /me/deletion` (annule)
- Public : `GET /users/public?ids=1,2` → [{id,displayName,avatarFileId,verified,professionalProfileId,professionalSlug,phone,email}]
- Tableau de bord : `GET /me/dashboard` → {products,services,requests,offersSent,offersReceived,reservations,favorites,unreadNotifications,unreadMessages,loyaltyBalance,loyaltyLevel}

## Fichiers
- `POST /files` multipart (`file`, `purpose`, `visibility`=PUBLIC|PRIVATE) → {id,url,contentType,sizeBytes} (jpeg/png ≤ 5 Mo ; pdf seulement PRIVATE) ; `DELETE /files/{id}` ; `GET /files/{storedName}`

## CRUD génériques (voir `FRONTEND/src/app/core/models/entity-meta.ts`)
Pour chaque entité de `ENTITY_META` : `GET /{path}` (liste publique si `publicRead`, filtres = champs `filter`, intervalles `champMin/champMax` pour `range`, `q` pour `search`, `all=true` admin), `GET /{path}/mine`, `GET /{path}/{id}`, `POST`, `PUT /{id}`, `DELETE /{id}`, `PATCH /{path}/{id}/status` {status} (si `statuses`). Les champs `readOnly` ne sont pas envoyés ; `createOnly` n'est pris en compte qu'à la création. Champs `kind:'file'` = id de fichier (utiliser l'upload). Réponses incluent `id,createdAt,updatedAt`. Les produits et services sont créés en `DRAFT` : publier via `PATCH .../status` {status:"PUBLISHED"} (e-mail vérifié requis).
Chemins : governorates, cities, categories, subcategories, products, product-images, services, service-images, requests, request-images, pro/profiles, pro/skills, pro/projects, pro/project-images, pro/before-after, pro/availabilities, pro/unavailable-periods, pro/clients, pro/expenses, exchanges, donations, donation-images, rewards, loyalty-levels, reviews (lecture).

## Profil pro / public
- `GET /pro/me` → profil complet de l'utilisateur ou 404 ; création/édition via CRUD `pro/profiles` (le slug est généré)
- `GET /pro/search?q&governorateId&cityId&categoryId&ratingMin&availableDay(1-7)&page&size` (public) → page de ProfessionalProfileResponse
- `GET /public/pro/{slug}` (public) → {profile,owner(PublicUser),skills[],services[],products[],projects[{...,images[]}],beforeAfter[],reviews[],availabilities[],verified}
- `GET /public/qr/{token}` → {slug} (410 si profil désactivé, 404 si inconnu)
- `GET /pro/qr` → {token,url,active,downloadCount} ; `GET /pro/qr.png?size=300` (auth, image) ; `POST /pro/qr/regenerate` ; `POST /pro/qr/active` {active}
- `GET /public/pro/{profileId}/slots?serviceId&date=YYYY-MM-DD` → ["09:00","10:00",…] créneaux réservables
- `GET /pro/dashboard` → {productsPublished,servicesPublished,reservationsByStatus{},salesCount30d,revenue30d,expenses30d,profitEstimate30d,topProducts[],topServices[],topProjects[],contactsReceived,monthly[{month,revenue,expenses,reservations}]}

## Offres / devis
- `POST /offers` {requestId,price,description,estimatedDurationDays?,availability?,conditions?,validUntil?,attachmentFileId?} ; `GET /offers/request/{requestId}` (propriétaire de la demande : toutes ; sinon les siennes) ; `GET /offers/mine` ; `POST /offers/{id}/accept|reject|withdraw`
  OfferDto : {id,requestId,requestTitle,senderId,senderName,senderProfileId,senderRating,price,description,estimatedDurationDays,availability,conditions,validUntil,attachmentFileId,status,createdAt}
- Devis : `POST /quotes` {serviceId,message,desiredDate?} ; `GET /quotes/mine` ; `GET /quotes/received` ; `POST /quotes/{id}/respond` {quotedPrice,response} ; `POST /quotes/{id}/accept|decline|close`
- Échanges : `POST /exchange-proposals` {exchangeId,proposedProductId,message?} ; `GET /exchanges/{id}/proposals` (propriétaire) ; `GET /exchange-proposals/mine` ; `POST /exchange-proposals/{id}/accept|reject|withdraw`
- Dons : `POST /donation-requests` {donationId,message?} ; `GET /donations/{id}/requests` (propriétaire) ; `GET /donation-requests/mine` ; `POST /donation-requests/{id}/accept|reject|withdraw`

## Réservations
- `POST /reservations` {serviceId,startAt,description?} → ReservationDto ; `GET /reservations/mine` (client) ; `GET /reservations/received` (prestataire) (param `status`) ; `POST /reservations/{id}/confirm|complete` ; `POST /reservations/{id}/refuse` {reason} ; `POST /reservations/{id}/cancel` {reason}
  ReservationDto : {id,serviceId,serviceTitle,profileId,providerName,clientId,clientName,startAt,endAt,durationMin,description,status,cancelReason,reviewed}

## Avis
- `POST /reviews` {operationType:"RESERVATION"|"SALE"|"OFFER",operationId,rating(1-5),commentText?} ; `PUT /reviews/{id}` {rating,commentText} ; `DELETE /reviews/{id}` ; `POST /reviews/{id}/reply` {reply} ; lecture : `GET /reviews?profileId=&serviceId=&productId=&ratingMin=`

## Messagerie, notifications, favoris, blocages, signalements
- `POST /conversations` {recipientId,contextType?,contextId?,firstMessage?} → ConversationDto ; `GET /conversations` → [{id,otherUser{id,displayName,avatarFileId},lastMessage,lastMessageAt,unread,contextType,contextId}] ; `GET /conversations/{id}/messages?page&size` ; `POST /conversations/{id}/messages` {body} ; `POST /conversations/{id}/read`
- Blocages : `GET /blocks` ; `POST /blocks/{userId}` ; `DELETE /blocks/{userId}`
- Notifications : `GET /notifications?unreadOnly&page` ; `GET /notifications/unread-count` → {count} ; `POST /notifications/{id}/read` ; `POST /notifications/read-all` ; `DELETE /notifications/{id}` ; `GET/PUT /notifications/preferences` ([{type,label,inApp,email,sms}])
- Favoris : `GET /favorites?targetType` → [{id,targetType,targetId,title,subtitle,imageFileId}] ; `POST /favorites` {targetType:"PRODUCT"|"SERVICE"|"PROFILE",targetId} ; `DELETE /favorites?targetType&targetId`
- Signalements : `POST /reports` {targetType:"USER"|"PRODUCT"|"SERVICE"|"PROJECT"|"MESSAGE"|"REVIEW"|"REQUEST",targetId,reason,description?} ; `GET /reports/mine`
- Vérifications : `POST /verifications` {type:"PROFESSIONAL"|"DOCUMENT",documentFileId?,note?} ; `GET /verifications/mine`

## Gestion pro
- Stock : `GET /pro/stock` → [{productId,title,quantity,lowStockThreshold,low}] ; `POST /pro/stock/{productId}/movements` {type:"IN"|"OUT"|"ADJUST",quantity,reason?,refCode?} ; `GET /pro/stock/{productId}/movements?page` ; `PUT /pro/stock/{productId}/threshold` {threshold}
- Ventes : `POST /pro/sales` {productId?,serviceId?,proClientId?,buyerUserId?,customerName?,quantity,unitPrice,soldAt?,refCode?,note?} ; `GET /pro/sales?from&to&page`
- Comptabilité : `GET /pro/accounting?from&to` → {revenue,expenses,profitEstimate,salesCount,expensesCount,byMonth[{month,revenue,expenses}],disclaimer}
- Dépenses : CRUD `pro/expenses`

## Fidélité
- `GET /loyalty` → {balance,lifetimePoints,level,nextLevel,pointsToNextLevel,transactions[{id,type,points,reason,createdAt}]} ; `POST /loyalty/rewards/{id}/redeem` → {code,...} ; `GET /loyalty/redemptions`

## Paiement (démonstration uniquement)
- `POST /payments` {amount,purposeType?,purposeId?} → {id,status:"DEMO",demo:true,refCode,message} ; `GET /payments/mine`

## Administration (rôle ADMIN)
- `GET /admin/dashboard` → compteurs ; `GET /admin/users?q&status&page` ; `GET /admin/users/{id}` ; `PATCH /admin/users/{id}/status` {status,reason} ; `PUT /admin/users/{id}/admin` {admin:boolean}
- `GET /admin/verifications?status` ; `POST /admin/verifications/{id}/decision` {decision:"APPROVE"|"REJECT"|"MORE_INFO",adminNote}
- `GET /admin/reports?status&targetType&page` ; `POST /admin/reports/{id}/resolve` {action:"DISMISS"|"RESOLVE"|"WARN_USER"|"SUSPEND_CONTENT"|"SUSPEND_ACCOUNT",resolution}
- `GET /admin/suspicious?status` ; `POST /admin/suspicious/{id}/review` {status:"REVIEWED"|"DISMISSED"|"CONFIRMED"}
- `GET /admin/security-events?type&severity&userId&page` ; `GET /admin/actions?page` ; `GET /admin/outbox?page` (boîte e-mail de développement)
- `GET /admin/settings` → [{settingKey,settingValue,description}] ; `PUT /admin/settings/{key}` {value}
- `GET /admin/redemptions?status` ; `POST /admin/redemptions/{id}/fulfill|cancel`
- `GET /admin/payments?page` ; `GET /admin/reservations?status&page` ; `GET /admin/offers?page` ; `PATCH /admin/reviews/{id}/status` {status:"PUBLISHED"|"HIDDEN"|"REMOVED"}
- Contenus (produits, services, demandes, réalisations, catégories…) : CRUD génériques avec `?all=true` et `PATCH …/status`.
