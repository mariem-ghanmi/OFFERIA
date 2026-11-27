-- V2 : données de référence (gouvernorats, villes, catégories, niveaux, paramètres, récompenses) — compatible PostgreSQL
INSERT INTO roles (name) VALUES ('USER'), ('ADMIN');

INSERT INTO governorates (name) VALUES ('Tunis'), ('Ariana'), ('Ben Arous'), ('Manouba'), ('Nabeul'), ('Zaghouan'), ('Bizerte'), ('Béja'), ('Jendouba'), ('Le Kef'), ('Siliana'), ('Sousse'), ('Monastir'), ('Mahdia'), ('Sfax'), ('Kairouan'), ('Kasserine'), ('Sidi Bouzid'), ('Gabès'), ('Médenine'), ('Tataouine'), ('Gafsa'), ('Tozeur'), ('Kébili');
INSERT INTO cities (governorate_id, name) SELECT id, c FROM governorates JOIN (SELECT 'Tunis Médina' AS c UNION ALL SELECT 'Bab Souika' AS c UNION ALL SELECT 'Carthage' AS c UNION ALL SELECT 'La Marsa' AS c UNION ALL SELECT 'Le Bardo' AS c UNION ALL SELECT 'Sidi Bou Said' AS c UNION ALL SELECT 'El Menzah' AS c UNION ALL SELECT 'Le Kram' AS c UNION ALL SELECT 'La Goulette' AS c UNION ALL SELECT 'Séjoumi' AS c) x ON 1=1 WHERE governorates.name='Tunis';
INSERT INTO cities (governorate_id, name) SELECT id, c FROM governorates JOIN (SELECT 'Ariana Ville' AS c UNION ALL SELECT 'Ettadhamen' AS c UNION ALL SELECT 'Raoued' AS c UNION ALL SELECT 'La Soukra' AS c UNION ALL SELECT 'Mnihla' AS c UNION ALL SELECT 'Kalâat el-Andalous' AS c UNION ALL SELECT 'Sidi Thabet' AS c) x ON 1=1 WHERE governorates.name='Ariana';
INSERT INTO cities (governorate_id, name) SELECT id, c FROM governorates JOIN (SELECT 'Ben Arous' AS c UNION ALL SELECT 'Radès' AS c UNION ALL SELECT 'Mégrine' AS c UNION ALL SELECT 'Hammam Lif' AS c UNION ALL SELECT 'Hammam Chott' AS c UNION ALL SELECT 'Ezzahra' AS c UNION ALL SELECT 'Fouchana' AS c UNION ALL SELECT 'Mornag' AS c UNION ALL SELECT 'Mohamedia' AS c UNION ALL SELECT 'Bou Mhel el-Bassatine' AS c) x ON 1=1 WHERE governorates.name='Ben Arous';
INSERT INTO cities (governorate_id, name) SELECT id, c FROM governorates JOIN (SELECT 'Manouba' AS c UNION ALL SELECT 'Den Den' AS c UNION ALL SELECT 'Oued Ellil' AS c UNION ALL SELECT 'Mornaguia' AS c UNION ALL SELECT 'Douar Hicher' AS c UNION ALL SELECT 'Tebourba' AS c UNION ALL SELECT 'Borj El Amri' AS c) x ON 1=1 WHERE governorates.name='Manouba';
INSERT INTO cities (governorate_id, name) SELECT id, c FROM governorates JOIN (SELECT 'Nabeul' AS c UNION ALL SELECT 'Hammamet' AS c UNION ALL SELECT 'Kélibia' AS c UNION ALL SELECT 'Dar Chaâbane' AS c UNION ALL SELECT 'Korba' AS c UNION ALL SELECT 'Menzel Temime' AS c UNION ALL SELECT 'Soliman' AS c UNION ALL SELECT 'Grombalia' AS c UNION ALL SELECT 'Béni Khiar' AS c UNION ALL SELECT 'Takelsa' AS c) x ON 1=1 WHERE governorates.name='Nabeul';
INSERT INTO cities (governorate_id, name) SELECT id, c FROM governorates JOIN (SELECT 'Zaghouan' AS c UNION ALL SELECT 'Zriba' AS c UNION ALL SELECT 'Bir Mcherga' AS c UNION ALL SELECT 'El Fahs' AS c UNION ALL SELECT 'Nadhour' AS c) x ON 1=1 WHERE governorates.name='Zaghouan';
INSERT INTO cities (governorate_id, name) SELECT id, c FROM governorates JOIN (SELECT 'Bizerte' AS c UNION ALL SELECT 'Menzel Bourguiba' AS c UNION ALL SELECT 'Mateur' AS c UNION ALL SELECT 'Ras Jebel' AS c UNION ALL SELECT 'Sejnane' AS c UNION ALL SELECT 'Menzel Jemil' AS c UNION ALL SELECT 'Ghar El Melh' AS c) x ON 1=1 WHERE governorates.name='Bizerte';
INSERT INTO cities (governorate_id, name) SELECT id, c FROM governorates JOIN (SELECT 'Béja' AS c UNION ALL SELECT 'Testour' AS c UNION ALL SELECT 'Medjez el-Bab' AS c UNION ALL SELECT 'Téboursouk' AS c UNION ALL SELECT 'Nefza' AS c UNION ALL SELECT 'Amdoun' AS c) x ON 1=1 WHERE governorates.name='Béja';
INSERT INTO cities (governorate_id, name) SELECT id, c FROM governorates JOIN (SELECT 'Jendouba' AS c UNION ALL SELECT 'Tabarka' AS c UNION ALL SELECT 'Aïn Draham' AS c UNION ALL SELECT 'Bou Salem' AS c UNION ALL SELECT 'Fernana' AS c UNION ALL SELECT 'Ghardimaou' AS c) x ON 1=1 WHERE governorates.name='Jendouba';
INSERT INTO cities (governorate_id, name) SELECT id, c FROM governorates JOIN (SELECT 'Le Kef' AS c UNION ALL SELECT 'Dahmani' AS c UNION ALL SELECT 'Tajerouine' AS c UNION ALL SELECT 'Sakiet Sidi Youssef' AS c UNION ALL SELECT 'Nebeur' AS c) x ON 1=1 WHERE governorates.name='Le Kef';
INSERT INTO cities (governorate_id, name) SELECT id, c FROM governorates JOIN (SELECT 'Siliana' AS c UNION ALL SELECT 'Makthar' AS c UNION ALL SELECT 'Gaâfour' AS c UNION ALL SELECT 'Bou Arada' AS c UNION ALL SELECT 'Rouhia' AS c) x ON 1=1 WHERE governorates.name='Siliana';
INSERT INTO cities (governorate_id, name) SELECT id, c FROM governorates JOIN (SELECT 'Sousse' AS c UNION ALL SELECT 'Msaken' AS c UNION ALL SELECT 'Hammam Sousse' AS c UNION ALL SELECT 'Akouda' AS c UNION ALL SELECT 'Kalâa Kebira' AS c UNION ALL SELECT 'Enfidha' AS c UNION ALL SELECT 'Kantaoui' AS c) x ON 1=1 WHERE governorates.name='Sousse';
INSERT INTO cities (governorate_id, name) SELECT id, c FROM governorates JOIN (SELECT 'Monastir' AS c UNION ALL SELECT 'Moknine' AS c UNION ALL SELECT 'Jemmal' AS c UNION ALL SELECT 'Ksar Hellal' AS c UNION ALL SELECT 'Ksibet el-Médiouni' AS c UNION ALL SELECT 'Sahline' AS c UNION ALL SELECT 'Téboulba' AS c) x ON 1=1 WHERE governorates.name='Monastir';
INSERT INTO cities (governorate_id, name) SELECT id, c FROM governorates JOIN (SELECT 'Mahdia' AS c UNION ALL SELECT 'Ksour Essaf' AS c UNION ALL SELECT 'El Jem' AS c UNION ALL SELECT 'Chebba' AS c UNION ALL SELECT 'Souassi' AS c) x ON 1=1 WHERE governorates.name='Mahdia';
INSERT INTO cities (governorate_id, name) SELECT id, c FROM governorates JOIN (SELECT 'Sfax Ville' AS c UNION ALL SELECT 'Sakiet Ezzit' AS c UNION ALL SELECT 'Sakiet Eddaïer' AS c UNION ALL SELECT 'Thyna' AS c UNION ALL SELECT 'El Hencha' AS c UNION ALL SELECT 'Mahrès' AS c UNION ALL SELECT 'Agareb' AS c) x ON 1=1 WHERE governorates.name='Sfax';
INSERT INTO cities (governorate_id, name) SELECT id, c FROM governorates JOIN (SELECT 'Kairouan' AS c UNION ALL SELECT 'Haffouz' AS c UNION ALL SELECT 'Oueslatia' AS c UNION ALL SELECT 'Sbikha' AS c UNION ALL SELECT 'Bou Hajla' AS c) x ON 1=1 WHERE governorates.name='Kairouan';
INSERT INTO cities (governorate_id, name) SELECT id, c FROM governorates JOIN (SELECT 'Kasserine' AS c UNION ALL SELECT 'Sbeitla' AS c UNION ALL SELECT 'Fériana' AS c UNION ALL SELECT 'Thala' AS c UNION ALL SELECT 'Sbiba' AS c) x ON 1=1 WHERE governorates.name='Kasserine';
INSERT INTO cities (governorate_id, name) SELECT id, c FROM governorates JOIN (SELECT 'Sidi Bouzid' AS c UNION ALL SELECT 'Menzel Bouzaiane' AS c UNION ALL SELECT 'Regueb' AS c UNION ALL SELECT 'Jilma' AS c UNION ALL SELECT 'Meknassy' AS c) x ON 1=1 WHERE governorates.name='Sidi Bouzid';
INSERT INTO cities (governorate_id, name) SELECT id, c FROM governorates JOIN (SELECT 'Gabès' AS c UNION ALL SELECT 'Mareth' AS c UNION ALL SELECT 'El Hamma' AS c UNION ALL SELECT 'Matmata' AS c UNION ALL SELECT 'Métouia' AS c) x ON 1=1 WHERE governorates.name='Gabès';
INSERT INTO cities (governorate_id, name) SELECT id, c FROM governorates JOIN (SELECT 'Médenine' AS c UNION ALL SELECT 'Djerba Houmt Souk' AS c UNION ALL SELECT 'Djerba Midoun' AS c UNION ALL SELECT 'Zarzis' AS c UNION ALL SELECT 'Ben Gardane' AS c UNION ALL SELECT 'Djerba Ajim' AS c) x ON 1=1 WHERE governorates.name='Médenine';
INSERT INTO cities (governorate_id, name) SELECT id, c FROM governorates JOIN (SELECT 'Tataouine' AS c UNION ALL SELECT 'Ghomrassen' AS c UNION ALL SELECT 'Remada' AS c UNION ALL SELECT 'Bir Lahmar' AS c) x ON 1=1 WHERE governorates.name='Tataouine';
INSERT INTO cities (governorate_id, name) SELECT id, c FROM governorates JOIN (SELECT 'Gafsa' AS c UNION ALL SELECT 'Métlaoui' AS c UNION ALL SELECT 'Redeyef' AS c UNION ALL SELECT 'Mdhilla' AS c UNION ALL SELECT 'El Guettar' AS c) x ON 1=1 WHERE governorates.name='Gafsa';
INSERT INTO cities (governorate_id, name) SELECT id, c FROM governorates JOIN (SELECT 'Tozeur' AS c UNION ALL SELECT 'Nefta' AS c UNION ALL SELECT 'Degache' AS c UNION ALL SELECT 'Tamerza' AS c) x ON 1=1 WHERE governorates.name='Tozeur';
INSERT INTO cities (governorate_id, name) SELECT id, c FROM governorates JOIN (SELECT 'Kébili' AS c UNION ALL SELECT 'Douz' AS c UNION ALL SELECT 'Souk Lahad' AS c UNION ALL SELECT 'Faouar' AS c) x ON 1=1 WHERE governorates.name='Kébili';
INSERT INTO categories (name, slug, icon, kind) VALUES ('Véhicules','vehicules','car','PRODUCT');
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Voitures', 'vehicules-voitures' FROM categories WHERE slug='vehicules';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Motos', 'vehicules-motos' FROM categories WHERE slug='vehicules';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Pièces auto', 'vehicules-pieces-auto' FROM categories WHERE slug='vehicules';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Vélos', 'vehicules-velos' FROM categories WHERE slug='vehicules';
INSERT INTO categories (name, slug, icon, kind) VALUES ('Immobilier','immobilier','home','PRODUCT');
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Location', 'immobilier-location' FROM categories WHERE slug='immobilier';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Vente', 'immobilier-vente' FROM categories WHERE slug='immobilier';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Colocation', 'immobilier-colocation' FROM categories WHERE slug='immobilier';
INSERT INTO categories (name, slug, icon, kind) VALUES ('Électronique','electronique','phone','PRODUCT');
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Téléphones', 'electronique-telephones' FROM categories WHERE slug='electronique';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Ordinateurs', 'electronique-ordinateurs' FROM categories WHERE slug='electronique';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'TV et audio', 'electronique-tv-et-audio' FROM categories WHERE slug='electronique';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Électroménager', 'electronique-electromenager' FROM categories WHERE slug='electronique';
INSERT INTO categories (name, slug, icon, kind) VALUES ('Maison et jardin','maison-jardin','sofa','PRODUCT');
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Meubles', 'maison-jardin-meubles' FROM categories WHERE slug='maison-jardin';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Décoration', 'maison-jardin-decoration' FROM categories WHERE slug='maison-jardin';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Jardin', 'maison-jardin-jardin' FROM categories WHERE slug='maison-jardin';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Outils', 'maison-jardin-outils' FROM categories WHERE slug='maison-jardin';
INSERT INTO categories (name, slug, icon, kind) VALUES ('Mode et accessoires','mode','shirt','PRODUCT');
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Vêtements', 'mode-vetements' FROM categories WHERE slug='mode';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Chaussures', 'mode-chaussures' FROM categories WHERE slug='mode';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Accessoires', 'mode-accessoires' FROM categories WHERE slug='mode';
INSERT INTO categories (name, slug, icon, kind) VALUES ('Loisirs et enfants','loisirs-enfants','game','PRODUCT');
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Jeux', 'loisirs-enfants-jeux' FROM categories WHERE slug='loisirs-enfants';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Livres', 'loisirs-enfants-livres' FROM categories WHERE slug='loisirs-enfants';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Sport', 'loisirs-enfants-sport' FROM categories WHERE slug='loisirs-enfants';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Puériculture', 'loisirs-enfants-puericulture' FROM categories WHERE slug='loisirs-enfants';
INSERT INTO categories (name, slug, icon, kind) VALUES ('Bâtiment et rénovation','batiment','hammer','SERVICE');
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Plomberie', 'batiment-plomberie' FROM categories WHERE slug='batiment';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Électricité', 'batiment-electricite' FROM categories WHERE slug='batiment';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Peinture', 'batiment-peinture' FROM categories WHERE slug='batiment';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Maçonnerie', 'batiment-maconnerie' FROM categories WHERE slug='batiment';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Menuiserie', 'batiment-menuiserie' FROM categories WHERE slug='batiment';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Climatisation', 'batiment-climatisation' FROM categories WHERE slug='batiment';
INSERT INTO categories (name, slug, icon, kind) VALUES ('Services à domicile','services-domicile','broom','SERVICE');
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Ménage', 'services-domicile-menage' FROM categories WHERE slug='services-domicile';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Jardinage', 'services-domicile-jardinage' FROM categories WHERE slug='services-domicile';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Déménagement', 'services-domicile-demenagement' FROM categories WHERE slug='services-domicile';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Réparation', 'services-domicile-reparation' FROM categories WHERE slug='services-domicile';
INSERT INTO categories (name, slug, icon, kind) VALUES ('Beauté et bien-être','beaute','scissors','SERVICE');
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Coiffure', 'beaute-coiffure' FROM categories WHERE slug='beaute';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Esthétique', 'beaute-esthetique' FROM categories WHERE slug='beaute';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Massage', 'beaute-massage' FROM categories WHERE slug='beaute';
INSERT INTO categories (name, slug, icon, kind) VALUES ('Éducation et cours','education','book','SERVICE');
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Cours particuliers', 'education-cours-particuliers' FROM categories WHERE slug='education';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Langues', 'education-langues' FROM categories WHERE slug='education';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Informatique', 'education-informatique' FROM categories WHERE slug='education';
INSERT INTO categories (name, slug, icon, kind) VALUES ('Événements et photo','evenements','camera','SERVICE');
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Photographie', 'evenements-photographie' FROM categories WHERE slug='evenements';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Traiteur', 'evenements-traiteur' FROM categories WHERE slug='evenements';
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Animation', 'evenements-animation' FROM categories WHERE slug='evenements';
INSERT INTO categories (name, slug, icon, kind) VALUES ('Autres','autres','dots','BOTH');
INSERT INTO sub_categories (category_id, name, slug) SELECT id, 'Divers', 'autres-divers' FROM categories WHERE slug='autres';

INSERT INTO loyalty_levels (name, min_lifetime_points, sort_order) VALUES ('BRONZE',0,1),('SILVER',500,2),('GOLD',2000,3);
INSERT INTO platform_settings (setting_key, setting_value, description) VALUES
('loyalty.points.signup','50','Points offerts à l''inscription vérifiée'),
('loyalty.points.review-posted','10','Points pour un avis vérifié publié'),
('loyalty.points.reservation-completed','20','Points pour un rendez-vous terminé'),
('loyalty.max-earn-per-day','100','Plafond de points gagnés par jour'),
('reservation.max-pending-per-client','5','Réservations en attente maximum par client'),
('review.edit-window-days','7','Délai de modification d''un avis'),
('security.max-failed-logins','5','Échecs de connexion avant verrouillage'),
('security.lock-minutes','15','Durée du verrouillage du compte'),
('security.ip-failure-threshold','20','Échecs par IP avant alerte'),
('security.max-active-sessions','10','Sessions actives maximum par compte'),
('security.listing-burst','10','Annonces créées en 1 h avant alerte'),
('security.reports-threshold','3','Signalements distincts en 7 jours avant alerte');
INSERT INTO rewards (title, description, cost_points, stock, conditions, min_level) VALUES
('Badge « Membre fidèle »','Mise en avant symbolique sur votre profil',100,1000,'Démonstration : aucune valeur monétaire','BRONZE'),
('Annonce mise en avant 7 jours','Visibilité accrue (fonction de démonstration)',300,200,'Démonstration : aucune valeur monétaire','SILVER'),
('Bon cadeau partenaire','Récompense partenaire fictive pour la démonstration',800,50,'Démonstration : aucune valeur monétaire','GOLD');
