# Modèle de données OFFERIA (généré)

Toutes les tables possèdent `id`, `created_at`, `updated_at`. Les clés étrangères sont déclarées en base (Flyway V1).

Tables manuelles : `roles`, `users`, `user_roles` (voir V1__schema.sql).


## Governorate — table `governorates`

| Colonne | Type | Contraintes |
|---|---|---|
| name | VARCHAR(80) | obligatoire; unique |

## City — table `cities`

| Colonne | Type | Contraintes |
|---|---|---|
| governorate_id | BIGINT | obligatoire; FK → governorates |
| name | VARCHAR(100) | obligatoire |

## Category — table `categories`

| Colonne | Type | Contraintes |
|---|---|---|
| name | VARCHAR(100) | obligatoire |
| slug | VARCHAR(120) | obligatoire; unique |
| icon | VARCHAR(50) |  |
| kind | VARCHAR(30) | obligatoire; valeurs : PRODUCT, SERVICE, BOTH |
| active | BOOLEAN |  |

## SubCategory — table `sub_categories`

| Colonne | Type | Contraintes |
|---|---|---|
| category_id | BIGINT | obligatoire; FK → categories |
| name | VARCHAR(100) | obligatoire |
| slug | VARCHAR(120) | obligatoire; unique |
| active | BOOLEAN |  |

## UserProfile — table `user_profiles`

| Colonne | Type | Contraintes |
|---|---|---|
| user_id | BIGINT | obligatoire; unique; FK → users (cascade) |
| avatar_file_id | BIGINT |  |
| bio | TEXT |  |
| address | VARCHAR(255) |  |
| governorate_id | BIGINT |  |
| city_id | BIGINT |  |
| birth_date | DATE |  |
| show_phone | BOOLEAN |  |
| show_email | BOOLEAN |  |
| profile_visibility | VARCHAR(30) | valeurs : PUBLIC, REGISTERED, PRIVATE |
| locale | VARCHAR(10) |  |

## UserVerification — table `user_verifications`

| Colonne | Type | Contraintes |
|---|---|---|
| user_id | BIGINT | obligatoire; FK → users (cascade) |
| type | VARCHAR(30) | obligatoire; valeurs : EMAIL, PHONE, PROFESSIONAL, DOCUMENT |
| status | VARCHAR(30) | obligatoire; valeurs : PENDING, APPROVED, REJECTED, MORE_INFO |
| document_file_id | BIGINT |  |
| note | TEXT |  |
| admin_note | TEXT |  |
| reviewed_by | BIGINT |  |
| reviewed_at | TIMESTAMP |  |

## UserSession — table `user_sessions`

| Colonne | Type | Contraintes |
|---|---|---|
| user_id | BIGINT | obligatoire; FK → users (cascade) |
| session_key | VARCHAR(64) | obligatoire; unique |
| user_agent | VARCHAR(300) |  |
| ip_address | VARCHAR(64) |  |
| device_hash | VARCHAR(64) |  |
| last_active_at | TIMESTAMP |  |
| expires_at | TIMESTAMP | obligatoire |
| revoked_at | TIMESTAMP |  |
| revoked_reason | VARCHAR(100) |  |

## RefreshToken — table `refresh_tokens`

| Colonne | Type | Contraintes |
|---|---|---|
| user_id | BIGINT | obligatoire; FK → users (cascade) |
| session_id | BIGINT | obligatoire; FK → user_sessions (cascade) |
| token_hash | VARCHAR(64) | obligatoire; unique |
| expires_at | TIMESTAMP | obligatoire |
| used_at | TIMESTAMP |  |
| revoked_at | TIMESTAMP |  |
| replaced_by | BIGINT |  |

## TwoFactorConfiguration — table `two_factor_configurations`

| Colonne | Type | Contraintes |
|---|---|---|
| user_id | BIGINT | obligatoire; unique; FK → users (cascade) |
| secret_encrypted | VARCHAR(400) | obligatoire |
| enabled | BOOLEAN |  |
| confirmed_at | TIMESTAMP |  |

## RecoveryCode — table `recovery_codes`

| Colonne | Type | Contraintes |
|---|---|---|
| user_id | BIGINT | obligatoire; FK → users (cascade) |
| code_hash | VARCHAR(100) | obligatoire |
| used_at | TIMESTAMP |  |

## SecurityEvent — table `security_events`

| Colonne | Type | Contraintes |
|---|---|---|
| user_id | BIGINT |  |
| type | VARCHAR(60) | obligatoire |
| ip_address | VARCHAR(64) |  |
| user_agent | VARCHAR(300) |  |
| detail | VARCHAR(500) |  |
| severity | VARCHAR(30) | valeurs : INFO, WARNING, CRITICAL |

## ConsentRecord — table `consent_records`

| Colonne | Type | Contraintes |
|---|---|---|
| user_id | BIGINT | obligatoire; FK → users (cascade) |
| consent_type | VARCHAR(60) | obligatoire |
| granted | BOOLEAN | obligatoire |
| version | VARCHAR(20) |  |
| ip_address | VARCHAR(64) |  |

## OneTimeToken — table `one_time_tokens`

| Colonne | Type | Contraintes |
|---|---|---|
| user_id | BIGINT | obligatoire; FK → users (cascade) |
| purpose | VARCHAR(30) | obligatoire; valeurs : EMAIL_VERIFY, PASSWORD_RESET, PHONE_OTP |
| token_hash | VARCHAR(64) | obligatoire |
| expires_at | TIMESTAMP | obligatoire |
| used_at | TIMESTAMP |  |
| attempts | INT |  |

## EmailOutbox — table `email_outbox`

| Colonne | Type | Contraintes |
|---|---|---|
| to_address | VARCHAR(190) | obligatoire |
| subject | VARCHAR(200) | obligatoire |
| body | TEXT |  |
| status | VARCHAR(30) | obligatoire; valeurs : SENT, DEV_STORED, FAILED |
| error | VARCHAR(300) |  |

## FileAsset — table `file_assets`

| Colonne | Type | Contraintes |
|---|---|---|
| owner_id | BIGINT |  |
| stored_name | VARCHAR(80) | obligatoire; unique |
| original_name | VARCHAR(200) |  |
| content_type | VARCHAR(100) | obligatoire |
| size_bytes | BIGINT | obligatoire |
| visibility | VARCHAR(30) | obligatoire; valeurs : PUBLIC, PRIVATE |
| purpose | VARCHAR(40) |  |

## Product — table `products`

| Colonne | Type | Contraintes |
|---|---|---|
| owner_id | BIGINT | obligatoire; FK → users |
| category_id | BIGINT | obligatoire; FK → categories |
| sub_category_id | BIGINT | FK → sub_categories |
| title | VARCHAR(200) | obligatoire |
| description | TEXT | obligatoire |
| price | NUMERIC(12,2) | obligatoire |
| item_condition | VARCHAR(30) | obligatoire; valeurs : NEW, USED |
| usage_note | VARCHAR(300) |  |
| quantity | INT | obligatoire |
| governorate_id | BIGINT | FK → governorates |
| city_id | BIGINT | FK → cities |
| delivery_mode | VARCHAR(30) | obligatoire; valeurs : PICKUP, DELIVERY, BOTH |
| status | VARCHAR(30) | valeurs : DRAFT, PUBLISHED, UNPUBLISHED, SOLD, SUSPENDED |
| view_count | INT |  |
| rating_avg | NUMERIC(12,2) |  |
| rating_count | INT |  |

## ProductImage — table `product_images`

| Colonne | Type | Contraintes |
|---|---|---|
| product_id | BIGINT | obligatoire; FK → products (cascade) |
| file_id | BIGINT | obligatoire |
| sort_order | INT |  |

## ServiceListing — table `services`

| Colonne | Type | Contraintes |
|---|---|---|
| owner_id | BIGINT | obligatoire; FK → users |
| category_id | BIGINT | obligatoire; FK → categories |
| sub_category_id | BIGINT | FK → sub_categories |
| title | VARCHAR(200) | obligatoire |
| description | TEXT | obligatoire |
| price_type | VARCHAR(30) | obligatoire; valeurs : FIXED, INDICATIVE, QUOTE |
| price | NUMERIC(12,2) |  |
| governorate_id | BIGINT | FK → governorates |
| city_id | BIGINT | FK → cities |
| service_zone | VARCHAR(300) |  |
| estimated_duration_min | INT |  |
| status | VARCHAR(30) | valeurs : DRAFT, PUBLISHED, UNPUBLISHED, SUSPENDED |
| view_count | INT |  |
| rating_avg | NUMERIC(12,2) |  |
| rating_count | INT |  |

## ServiceImage — table `service_images`

| Colonne | Type | Contraintes |
|---|---|---|
| service_id | BIGINT | obligatoire; FK → services (cascade) |
| file_id | BIGINT | obligatoire |
| sort_order | INT |  |

## QuoteRequest — table `quote_requests`

| Colonne | Type | Contraintes |
|---|---|---|
| service_id | BIGINT | obligatoire; FK → services (cascade) |
| requester_id | BIGINT | obligatoire; FK → users |
| provider_user_id | BIGINT | obligatoire |
| message | TEXT | obligatoire |
| desired_date | DATE |  |
| status | VARCHAR(30) | obligatoire; valeurs : PENDING, QUOTED, ACCEPTED, DECLINED, CLOSED |
| quoted_price | NUMERIC(12,2) |  |
| response | TEXT |  |

## SearchRequest — table `search_requests`

| Colonne | Type | Contraintes |
|---|---|---|
| owner_id | BIGINT | obligatoire; FK → users |
| title | VARCHAR(200) | obligatoire |
| description | TEXT | obligatoire |
| category_id | BIGINT | obligatoire; FK → categories |
| sub_category_id | BIGINT | FK → sub_categories |
| budget_min | NUMERIC(12,2) |  |
| budget_max | NUMERIC(12,2) |  |
| governorate_id | BIGINT | FK → governorates |
| city_id | BIGINT | FK → cities |
| need_type | VARCHAR(30) | obligatoire; valeurs : PRODUCT, SERVICE |
| urgent | BOOLEAN |  |
| expires_at | TIMESTAMP |  |
| status | VARCHAR(30) | valeurs : OPEN, CLOSED, EXPIRED, SUSPENDED |
| view_count | INT |  |

## RequestImage — table `request_images`

| Colonne | Type | Contraintes |
|---|---|---|
| request_id | BIGINT | obligatoire; FK → search_requests (cascade) |
| file_id | BIGINT | obligatoire |
| sort_order | INT |  |

## Offer — table `offers`

| Colonne | Type | Contraintes |
|---|---|---|
| request_id | BIGINT | obligatoire; FK → search_requests (cascade) |
| sender_id | BIGINT | obligatoire; FK → users |
| price | NUMERIC(12,2) | obligatoire |
| description | TEXT | obligatoire |
| estimated_duration_days | INT |  |
| availability | VARCHAR(200) |  |
| conditions | TEXT |  |
| valid_until | DATE |  |
| attachment_file_id | BIGINT |  |
| status | VARCHAR(30) | obligatoire; valeurs : PENDING, ACCEPTED, REJECTED, WITHDRAWN, EXPIRED |

## Favorite — table `favorites`

| Colonne | Type | Contraintes |
|---|---|---|
| user_id | BIGINT | obligatoire; FK → users (cascade) |
| target_type | VARCHAR(30) | obligatoire; valeurs : PRODUCT, SERVICE, PROFILE |
| target_id | BIGINT | obligatoire |

Unicité composite : (user_id, target_type, target_id)

## Conversation — table `conversations`

| Colonne | Type | Contraintes |
|---|---|---|
| participant_a | BIGINT | obligatoire; FK → users |
| participant_b | BIGINT | obligatoire; FK → users |
| context_type | VARCHAR(40) |  |
| context_id | BIGINT |  |
| last_message_at | TIMESTAMP |  |

Unicité composite : (participant_a, participant_b)

## Message — table `messages`

| Colonne | Type | Contraintes |
|---|---|---|
| conversation_id | BIGINT | obligatoire; FK → conversations (cascade) |
| sender_id | BIGINT | obligatoire; FK → users |
| body | TEXT | obligatoire |
| read_at | TIMESTAMP |  |
| hidden | BOOLEAN |  |

## BlockedUser — table `blocked_users`

| Colonne | Type | Contraintes |
|---|---|---|
| user_id | BIGINT | obligatoire; FK → users (cascade) |
| blocked_user_id | BIGINT | obligatoire; FK → users (cascade) |

Unicité composite : (user_id, blocked_user_id)

## Notification — table `notifications`

| Colonne | Type | Contraintes |
|---|---|---|
| user_id | BIGINT | obligatoire; FK → users (cascade) |
| type | VARCHAR(50) | obligatoire |
| title | VARCHAR(200) | obligatoire |
| body | VARCHAR(500) |  |
| link_url | VARCHAR(300) |  |
| read_at | TIMESTAMP |  |

## NotificationPreference — table `notification_preferences`

| Colonne | Type | Contraintes |
|---|---|---|
| user_id | BIGINT | obligatoire; FK → users (cascade) |
| type | VARCHAR(50) | obligatoire |
| in_app | BOOLEAN |  |
| email | BOOLEAN |  |
| sms | BOOLEAN |  |

Unicité composite : (user_id, type)

## ProfessionalProfile — table `professional_profiles`

| Colonne | Type | Contraintes |
|---|---|---|
| user_id | BIGINT | obligatoire; unique; FK → users |
| slug | VARCHAR(120) | obligatoire; unique |
| display_name | VARCHAR(150) | obligatoire |
| headline | VARCHAR(200) |  |
| description | TEXT |  |
| category_id | BIGINT | FK → categories |
| experience_years | INT |  |
| governorate_id | BIGINT | FK → governorates |
| city_id | BIGINT | FK → cities |
| service_zone | VARCHAR(300) |  |
| contact_phone | VARCHAR(30) |  |
| contact_email | VARCHAR(190) |  |
| show_contact | BOOLEAN |  |
| active | BOOLEAN |  |
| verified | BOOLEAN |  |
| rating_avg | NUMERIC(12,2) |  |
| rating_count | INT |  |
| view_count | INT |  |

## ProfessionalSkill — table `professional_skills`

| Colonne | Type | Contraintes |
|---|---|---|
| profile_id | BIGINT | obligatoire; FK → professional_profiles (cascade) |
| name | VARCHAR(100) | obligatoire |

## ProfessionalProject — table `professional_projects`

| Colonne | Type | Contraintes |
|---|---|---|
| profile_id | BIGINT | obligatoire; FK → professional_profiles (cascade) |
| title | VARCHAR(200) | obligatoire |
| description | TEXT |  |
| category_id | BIGINT | FK → categories |
| completed_on | DATE |  |
| price_indicative | NUMERIC(12,2) |  |
| location | VARCHAR(200) |  |
| skills_used | VARCHAR(300) |  |
| duration_days | INT |  |
| result_description | TEXT |  |
| status | VARCHAR(30) | valeurs : PUBLISHED, HIDDEN, SUSPENDED |
| view_count | INT |  |

## ProfessionalProjectImage — table `professional_project_images`

| Colonne | Type | Contraintes |
|---|---|---|
| project_id | BIGINT | obligatoire; FK → professional_projects (cascade) |
| file_id | BIGINT | obligatoire |
| caption | VARCHAR(200) |  |
| sort_order | INT |  |

## BeforeAfterPair — table `before_after_pairs`

| Colonne | Type | Contraintes |
|---|---|---|
| profile_id | BIGINT | obligatoire; FK → professional_profiles (cascade) |
| project_id | BIGINT | FK → professional_projects |
| before_file_id | BIGINT | obligatoire |
| after_file_id | BIGINT | obligatoire |
| title | VARCHAR(200) |  |
| description | TEXT |  |
| done_on | DATE |  |
| category_id | BIGINT | FK → categories |

## ProfessionalAvailability — table `professional_availabilities`

| Colonne | Type | Contraintes |
|---|---|---|
| profile_id | BIGINT | obligatoire; FK → professional_profiles (cascade) |
| day_of_week | INT | obligatoire |
| start_time | VARCHAR(5) | obligatoire |
| end_time | VARCHAR(5) | obligatoire |
| active | BOOLEAN |  |

## UnavailablePeriod — table `unavailable_periods`

| Colonne | Type | Contraintes |
|---|---|---|
| profile_id | BIGINT | obligatoire; FK → professional_profiles (cascade) |
| start_at | TIMESTAMP | obligatoire |
| end_at | TIMESTAMP | obligatoire |
| reason | VARCHAR(200) |  |

## ProfessionalQrCode — table `professional_qr_codes`

| Colonne | Type | Contraintes |
|---|---|---|
| profile_id | BIGINT | obligatoire; unique; FK → professional_profiles (cascade) |
| token | VARCHAR(64) | obligatoire; unique |
| active | BOOLEAN |  |
| download_count | INT |  |

## ProClient — table `pro_clients`

| Colonne | Type | Contraintes |
|---|---|---|
| profile_id | BIGINT | obligatoire; FK → professional_profiles (cascade) |
| client_user_id | BIGINT |  |
| name | VARCHAR(150) | obligatoire |
| phone | VARCHAR(30) |  |
| email | VARCHAR(190) |  |
| note | TEXT |  |

## Sale — table `sales`

| Colonne | Type | Contraintes |
|---|---|---|
| profile_id | BIGINT | obligatoire; FK → professional_profiles (cascade) |
| product_id | BIGINT |  |
| service_id | BIGINT |  |
| pro_client_id | BIGINT |  |
| buyer_user_id | BIGINT |  |
| customer_name | VARCHAR(150) |  |
| quantity | INT | obligatoire |
| unit_price | NUMERIC(12,2) | obligatoire |
| total_amount | NUMERIC(12,2) | obligatoire |
| sold_at | TIMESTAMP | obligatoire |
| ref_code | VARCHAR(80) | unique |
| note | TEXT |  |

## Expense — table `expenses`

| Colonne | Type | Contraintes |
|---|---|---|
| profile_id | BIGINT | obligatoire; FK → professional_profiles (cascade) |
| label | VARCHAR(200) | obligatoire |
| expense_category | VARCHAR(80) |  |
| amount | NUMERIC(12,2) | obligatoire |
| spent_on | DATE | obligatoire |
| note | TEXT |  |

## Inventory — table `inventories`

| Colonne | Type | Contraintes |
|---|---|---|
| product_id | BIGINT | obligatoire; unique; FK → products (cascade) |
| quantity | INT | obligatoire |
| low_stock_threshold | INT |  |
| version | BIGINT |  |

## InventoryMovement — table `inventory_movements`

| Colonne | Type | Contraintes |
|---|---|---|
| product_id | BIGINT | obligatoire; FK → products (cascade) |
| type | VARCHAR(30) | obligatoire; valeurs : IN, OUT, ADJUST |
| quantity | INT | obligatoire |
| quantity_after | INT | obligatoire |
| reason | VARCHAR(200) |  |
| ref_code | VARCHAR(80) | unique |
| sale_id | BIGINT |  |
| created_by | BIGINT |  |

## ExchangeOffer — table `exchange_offers`

| Colonne | Type | Contraintes |
|---|---|---|
| owner_id | BIGINT | obligatoire; FK → users |
| offered_product_id | BIGINT | obligatoire; FK → products |
| title | VARCHAR(200) | obligatoire |
| wanted_description | TEXT | obligatoire |
| wanted_category_id | BIGINT | FK → categories |
| governorate_id | BIGINT | FK → governorates |
| city_id | BIGINT | FK → cities |
| status | VARCHAR(30) | valeurs : OPEN, PENDING, ACCEPTED, CLOSED, CANCELLED |

## ExchangeProposal — table `exchange_proposals`

| Colonne | Type | Contraintes |
|---|---|---|
| exchange_id | BIGINT | obligatoire; FK → exchange_offers (cascade) |
| proposer_id | BIGINT | obligatoire; FK → users |
| proposed_product_id | BIGINT | obligatoire; FK → products |
| message | TEXT |  |
| status | VARCHAR(30) | obligatoire; valeurs : PENDING, ACCEPTED, REJECTED, WITHDRAWN |

## Donation — table `donations`

| Colonne | Type | Contraintes |
|---|---|---|
| owner_id | BIGINT | obligatoire; FK → users |
| title | VARCHAR(200) | obligatoire |
| description | TEXT | obligatoire |
| category_id | BIGINT | FK → categories |
| governorate_id | BIGINT | FK → governorates |
| city_id | BIGINT | FK → cities |
| available_until | DATE |  |
| status | VARCHAR(30) | valeurs : AVAILABLE, RESERVED, GIVEN, CANCELLED |

## DonationImage — table `donation_images`

| Colonne | Type | Contraintes |
|---|---|---|
| donation_id | BIGINT | obligatoire; FK → donations (cascade) |
| file_id | BIGINT | obligatoire |
| sort_order | INT |  |

## DonationRequest — table `donation_requests`

| Colonne | Type | Contraintes |
|---|---|---|
| donation_id | BIGINT | obligatoire; FK → donations (cascade) |
| requester_id | BIGINT | obligatoire; FK → users |
| message | TEXT |  |
| status | VARCHAR(30) | obligatoire; valeurs : PENDING, ACCEPTED, REJECTED, WITHDRAWN |

## LoyaltyAccount — table `loyalty_accounts`

| Colonne | Type | Contraintes |
|---|---|---|
| user_id | BIGINT | obligatoire; unique; FK → users (cascade) |
| balance | INT | obligatoire |
| lifetime_points | INT | obligatoire |
| level | VARCHAR(30) |  |
| version | BIGINT |  |

## LoyaltyTransaction — table `loyalty_transactions`

| Colonne | Type | Contraintes |
|---|---|---|
| account_id | BIGINT | obligatoire; FK → loyalty_accounts (cascade) |
| type | VARCHAR(30) | obligatoire; valeurs : EARN, SPEND, ADJUST |
| points | INT | obligatoire |
| reason | VARCHAR(200) |  |
| source_type | VARCHAR(40) | obligatoire |
| source_id | VARCHAR(80) | obligatoire |

Unicité composite : (source_type, source_id, type)

## Reward — table `rewards`

| Colonne | Type | Contraintes |
|---|---|---|
| title | VARCHAR(150) | obligatoire |
| description | TEXT |  |
| cost_points | INT | obligatoire |
| stock | INT | obligatoire |
| conditions | TEXT |  |
| min_level | VARCHAR(30) |  |
| active | BOOLEAN |  |

## RewardRedemption — table `reward_redemptions`

| Colonne | Type | Contraintes |
|---|---|---|
| user_id | BIGINT | obligatoire; FK → users |
| reward_id | BIGINT | obligatoire; FK → rewards |
| points_spent | INT | obligatoire |
| status | VARCHAR(30) | obligatoire; valeurs : PENDING, FULFILLED, CANCELLED |
| code | VARCHAR(40) | obligatoire; unique |
| used_at | TIMESTAMP |  |

## LoyaltyLevel — table `loyalty_levels`

| Colonne | Type | Contraintes |
|---|---|---|
| name | VARCHAR(30) | obligatoire; unique |
| min_lifetime_points | INT | obligatoire |
| sort_order | INT | obligatoire |

## Review — table `reviews`

| Colonne | Type | Contraintes |
|---|---|---|
| reviewer_id | BIGINT | obligatoire; FK → users |
| profile_id | BIGINT | obligatoire; FK → professional_profiles (cascade) |
| service_id | BIGINT |  |
| product_id | BIGINT |  |
| operation_type | VARCHAR(30) | obligatoire; valeurs : RESERVATION, SALE, OFFER, EXCHANGE |
| operation_id | BIGINT | obligatoire |
| rating | INT | obligatoire |
| comment_text | TEXT |  |
| status | VARCHAR(30) | valeurs : PUBLISHED, HIDDEN, REMOVED |
| pro_reply | TEXT |  |
| pro_replied_at | TIMESTAMP |  |
| verified | BOOLEAN |  |

Unicité composite : (reviewer_id, operation_type, operation_id)

## Reservation — table `reservations`

| Colonne | Type | Contraintes |
|---|---|---|
| client_id | BIGINT | obligatoire; FK → users |
| profile_id | BIGINT | obligatoire; FK → professional_profiles |
| service_id | BIGINT | obligatoire; FK → services |
| start_at | TIMESTAMP | obligatoire |
| end_at | TIMESTAMP | obligatoire |
| duration_min | INT | obligatoire |
| description | TEXT |  |
| status | VARCHAR(30) | obligatoire; valeurs : PENDING, CONFIRMED, REFUSED, CANCELLED, COMPLETED |
| cancel_reason | VARCHAR(300) |  |
| cancelled_by | BIGINT |  |

## AppointmentReminder — table `appointment_reminders`

| Colonne | Type | Contraintes |
|---|---|---|
| reservation_id | BIGINT | obligatoire; FK → reservations (cascade) |
| user_id | BIGINT | obligatoire; FK → users |
| remind_at | TIMESTAMP | obligatoire |
| sent_at | TIMESTAMP |  |
| channel | VARCHAR(30) | obligatoire; valeurs : IN_APP, EMAIL |

## Report — table `reports`

| Colonne | Type | Contraintes |
|---|---|---|
| reporter_id | BIGINT | obligatoire; FK → users |
| target_type | VARCHAR(30) | obligatoire; valeurs : USER, PRODUCT, SERVICE, PROJECT, MESSAGE, REVIEW, REQUEST |
| target_id | BIGINT | obligatoire |
| reason | VARCHAR(100) | obligatoire |
| description | TEXT |  |
| status | VARCHAR(30) | obligatoire; valeurs : OPEN, IN_REVIEW, RESOLVED, REJECTED |
| resolution | VARCHAR(300) |  |
| handled_by | BIGINT |  |
| handled_at | TIMESTAMP |  |

## AdminAction — table `admin_actions`

| Colonne | Type | Contraintes |
|---|---|---|
| admin_id | BIGINT | obligatoire |
| action | VARCHAR(80) | obligatoire |
| target_type | VARCHAR(40) |  |
| target_id | BIGINT |  |
| detail | TEXT |  |

## SuspiciousActivity — table `suspicious_activities`

| Colonne | Type | Contraintes |
|---|---|---|
| user_id | BIGINT |  |
| rule_code | VARCHAR(60) | obligatoire |
| detail | VARCHAR(500) |  |
| status | VARCHAR(30) | obligatoire; valeurs : OPEN, REVIEWED, DISMISSED, CONFIRMED |
| score | INT |  |
| reviewed_by | BIGINT |  |
| reviewed_at | TIMESTAMP |  |

## PlatformSetting — table `platform_settings`

| Colonne | Type | Contraintes |
|---|---|---|
| setting_key | VARCHAR(100) | obligatoire; unique |
| setting_value | VARCHAR(500) | obligatoire |
| description | VARCHAR(300) |  |

## Payment — table `payments`

| Colonne | Type | Contraintes |
|---|---|---|
| user_id | BIGINT | obligatoire; FK → users |
| amount | NUMERIC(12,2) | obligatoire |
| currency | VARCHAR(3) | obligatoire |
| provider | VARCHAR(40) | obligatoire |
| status | VARCHAR(30) | obligatoire; valeurs : PENDING, SUCCEEDED, FAILED, CANCELLED, DEMO |
| ref_code | VARCHAR(80) | obligatoire; unique |
| purpose_type | VARCHAR(40) |  |
| purpose_id | BIGINT |  |
| demo | BOOLEAN |  |
| error_message | VARCHAR(300) |  |
