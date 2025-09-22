CREATE TABLE users (
                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                       username VARCHAR(50) NOT NULL UNIQUE,
                       password VARCHAR(255) NOT NULL,
                       email VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE roles (
                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                       name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE user_roles (
                            user_id BIGINT NOT NULL,
                            role_id BIGINT NOT NULL,
                            PRIMARY KEY (user_id, role_id),
                            FOREIGN KEY (user_id) REFERENCES users(id),
                            FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE TABLE cards (
                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                       card_number VARCHAR(255) NOT NULL UNIQUE,
                       last_four_digits VARCHAR(4) NOT NULL,
                       owner_id BIGINT NOT NULL,
                       expiry_date DATE NOT NULL,
                       status VARCHAR(20) NOT NULL,
                       balance DOUBLE NOT NULL,
                       FOREIGN KEY (owner_id) REFERENCES users(id)
);

CREATE INDEX idx_cards_owner_id ON cards(owner_id);
CREATE INDEX idx_cards_last_four_digits ON cards(last_four_digits);
CREATE INDEX idx_user_roles_user_id ON user_roles(user_id);

INSERT INTO roles (name) VALUES ('ADMIN'), ('USER');