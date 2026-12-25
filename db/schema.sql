-- The structure of the database.
-- The original SQL file of 2023 is lost. This one was rebuilt from the SQL
-- requests in the Java code, so the names of the tables and columns are the
-- same. Three things are new: commande_item, the foreign keys and the CHECKs.

CREATE TABLE user (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    user_name   VARCHAR(100) NOT NULL,
    email       VARCHAR(180) NOT NULL UNIQUE,
    password    CHAR(60)     NOT NULL COMMENT 'bcrypt hash, never the password',
    adresse     VARCHAR(255) NOT NULL,
    date_naiss  DATE         NOT NULL,
    roles       VARCHAR(20)  NOT NULL,
    img_user    VARCHAR(255),
    CHECK (roles IN ('ROLE_ADMIN', 'ROLE_MEDECIN', 'ROLE_PATIENT'))
);

-- Appointments ---------------------------------------------------------------

CREATE TABLE medecin (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    nom            VARCHAR(100) NOT NULL,
    prenom         VARCHAR(100) NOT NULL,
    adresse        VARCHAR(255) NOT NULL,
    num_telephone  INT          NOT NULL
);

CREATE TABLE cabinet (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    nom      VARCHAR(100) NOT NULL,
    adresse  VARCHAR(255) NOT NULL
);

CREATE TABLE rendez_vous (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    nom          VARCHAR(100) NOT NULL,
    prenom       VARCHAR(100) NOT NULL,
    cause        VARCHAR(255) NOT NULL,
    description  TEXT         NOT NULL,
    date_rv      DATE         NOT NULL,
    medecin_id   INT          NOT NULL,
    cabinet_id   INT          NOT NULL,
    FOREIGN KEY (medecin_id) REFERENCES medecin (id),
    FOREIGN KEY (cabinet_id) REFERENCES cabinet (id)
);

-- Events ---------------------------------------------------------------------

CREATE TABLE evenements (
    id                     INT AUTO_INCREMENT PRIMARY KEY,
    nom_evenement          VARCHAR(150) NOT NULL,
    lieu_evenement         VARCHAR(255) NOT NULL,
    description_evenement  TEXT         NOT NULL,
    type                   VARCHAR(50)  NOT NULL,
    image                  VARCHAR(255),
    nbr_de_places          INT          NOT NULL COMMENT 'places that are still free',
    date_evenement         DATE         NOT NULL,
    heure                  TIME         NOT NULL,
    created_at             DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at             DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK (nbr_de_places >= 0)
);

CREATE TABLE reservation (
    id                         INT AUTO_INCREMENT PRIMARY KEY,
    evenements_id              INT          NOT NULL,
    email                      VARCHAR(180) NOT NULL,
    nombre_de_place_areserver  INT          NOT NULL,
    CHECK (nombre_de_place_areserver > 0),
    FOREIGN KEY (evenements_id) REFERENCES evenements (id) ON DELETE CASCADE
);

-- Shop -----------------------------------------------------------------------

CREATE TABLE category (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    category_name  VARCHAR(100) NOT NULL UNIQUE,
    description    TEXT,
    create_at      DATE         NOT NULL,
    updated_at     DATE         NOT NULL
);

CREATE TABLE product (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(150)   NOT NULL UNIQUE,
    description  TEXT,
    price        DECIMAL(10, 2) NOT NULL,
    image        VARCHAR(255),
    quantity     INT            NOT NULL,
    created_at   DATE           NOT NULL,
    updated_at   DATE           NOT NULL,
    category_id  INT            NOT NULL,
    CHECK (price > 0),
    CHECK (quantity >= 0),
    FOREIGN KEY (category_id) REFERENCES category (id)
);

CREATE TABLE shopping_cart_item (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT NOT NULL,
    product_id  INT NOT NULL,
    quantity    INT NOT NULL,
    UNIQUE (user_id, product_id),
    CHECK (quantity > 0),
    FOREIGN KEY (user_id) REFERENCES user (id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES product (id) ON DELETE CASCADE
);

CREATE TABLE commande (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    user_id       INT,
    addresse      VARCHAR(255) NOT NULL,
    created_at    DATE         NOT NULL,
    is_confirmed  BOOLEAN      NOT NULL DEFAULT FALSE COMMENT 'true once it is paid',
    FOREIGN KEY (user_id) REFERENCES user (id) ON DELETE SET NULL
);

-- What was bought, and at which price on that day.
CREATE TABLE commande_item (
    commande_id  INT            NOT NULL,
    product_id   INT            NOT NULL,
    quantity     INT            NOT NULL,
    unit_price   DECIMAL(10, 2) NOT NULL,
    PRIMARY KEY (commande_id, product_id),
    FOREIGN KEY (commande_id) REFERENCES commande (id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES product (id)
);

-- Forum ----------------------------------------------------------------------

CREATE TABLE post (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    id_user          INT          NOT NULL,
    nom_utilisateur  VARCHAR(100) NOT NULL,
    description      TEXT         NOT NULL,
    publication      TEXT         NOT NULL,
    likes            INT          NOT NULL DEFAULT 0,
    dislike          INT          NOT NULL DEFAULT 0,
    FOREIGN KEY (id_user) REFERENCES user (id) ON DELETE CASCADE
);

CREATE TABLE commentaire (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    id_user          INT  NOT NULL,
    commentaires_id  INT  NOT NULL COMMENT 'the post that this comment answers',
    reponse          TEXT NOT NULL,
    FOREIGN KEY (id_user) REFERENCES user (id) ON DELETE CASCADE,
    FOREIGN KEY (commentaires_id) REFERENCES post (id) ON DELETE CASCADE
);

-- Mood journal ---------------------------------------------------------------

CREATE TABLE mood (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT          NOT NULL,
    mood         VARCHAR(100) NOT NULL,
    description  TEXT         NOT NULL,
    FOREIGN KEY (user_id) REFERENCES user (id) ON DELETE CASCADE
);

CREATE TABLE journal_mood (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    id_user   INT NOT NULL,
    moods_id  INT NOT NULL,
    FOREIGN KEY (id_user) REFERENCES user (id) ON DELETE CASCADE,
    FOREIGN KEY (moods_id) REFERENCES mood (id) ON DELETE CASCADE
);
