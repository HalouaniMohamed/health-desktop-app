-- Invented data to try the application. The three accounts have the same
-- password, "demo-password". Never load this file in a real database.

SET NAMES utf8mb4;

INSERT INTO user (user_name, email, password, adresse, date_naiss, roles) VALUES
    ('Admin',   'admin@example.com',   '$2a$12$L9OFl5UlHQpO60oEdPOPMuZrTPQUPp77EZ6/dYL5AaKa0RSrZ3pP.', 'Tunis', '1990-01-01', 'ROLE_ADMIN'),
    ('Dr Amal', 'medecin@example.com', '$2a$12$L9OFl5UlHQpO60oEdPOPMuZrTPQUPp77EZ6/dYL5AaKa0RSrZ3pP.', 'Tunis', '1985-05-12', 'ROLE_MEDECIN'),
    ('Sami',    'patient@example.com', '$2a$12$L9OFl5UlHQpO60oEdPOPMuZrTPQUPp77EZ6/dYL5AaKa0RSrZ3pP.', 'Ariana', '2000-09-30', 'ROLE_PATIENT');

INSERT INTO medecin (nom, prenom, adresse, num_telephone) VALUES
    ('Ben Salem', 'Amal',  'Tunis',  70000001),
    ('Trabelsi',  'Karim', 'Ariana', 70000002);

INSERT INTO cabinet (nom, adresse) VALUES
    ('Cabinet du Lac', 'Tunis'),
    ('Cabinet Ennasr', 'Ariana');

INSERT INTO rendez_vous (nom, prenom, cause, description, date_rv, medecin_id, cabinet_id) VALUES
    ('Gharbi', 'Sami', 'Anxiété', 'Premier rendez-vous', CURRENT_DATE + INTERVAL 7 DAY, 1, 1),
    ('Ayari', 'Leila', 'Sommeil', 'Suivi', CURRENT_DATE + INTERVAL 9 DAY, 2, 2);

INSERT INTO evenements (nom_evenement, lieu_evenement, description_evenement, type, nbr_de_places, date_evenement, heure) VALUES
    ('Atelier respiration', 'Tunis', 'Apprendre à gérer le stress avec la respiration.', 'Atelier', 20, CURRENT_DATE + INTERVAL 14 DAY, '10:00'),
    ('Groupe de parole', 'Ariana', 'Un échange libre et bienveillant.', 'Rencontre', 7, CURRENT_DATE + INTERVAL 21 DAY, '18:30');

INSERT INTO reservation (evenements_id, email, nombre_de_place_areserver) VALUES
    (2, 'patient@example.com', 3);

INSERT INTO category (category_name, description, create_at, updated_at) VALUES
    ('Livres', 'Livres sur le bien-être', CURRENT_DATE, CURRENT_DATE),
    ('Relaxation', 'Objets pour se détendre', CURRENT_DATE, CURRENT_DATE);

INSERT INTO product (name, description, price, quantity, created_at, updated_at, category_id) VALUES
    ('Carnet de gratitude', 'Un carnet pour écrire chaque jour', 24.90, 15, CURRENT_DATE, CURRENT_DATE, 1),
    ('Guide de méditation', 'Pour commencer la méditation', 39.50, 8, CURRENT_DATE, CURRENT_DATE, 1),
    ('Balle anti-stress', 'Une balle souple', 9.90, 40, CURRENT_DATE, CURRENT_DATE, 2),
    ('Bougie lavande', 'Une bougie parfumée', 19.00, 0, CURRENT_DATE, CURRENT_DATE, 2);

INSERT INTO shopping_cart_item (user_id, product_id, quantity) VALUES (3, 1, 2), (3, 3, 1);

INSERT INTO commande (user_id, addresse, created_at, is_confirmed) VALUES (3, 'Ariana', CURRENT_DATE, TRUE);
INSERT INTO commande_item (commande_id, product_id, quantity, unit_price) VALUES (1, 2, 1, 39.50);

INSERT INTO post (id_user, nom_utilisateur, description, publication, likes) VALUES
    (3, 'Sami', 'Mal dormir avant un examen', 'Avez-vous des conseils pour mieux dormir ?', 2);
INSERT INTO commentaire (id_user, commentaires_id, reponse) VALUES
    (2, 1, 'Évitez les écrans une heure avant de dormir.');

INSERT INTO mood (user_id, mood, description) VALUES
    (3, 'Calme', 'Une bonne journée'),
    (3, 'Stressé', 'Examen demain');
INSERT INTO journal_mood (id_user, moods_id) VALUES (3, 1);
