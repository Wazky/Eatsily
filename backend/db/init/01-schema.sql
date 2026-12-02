-- EATSILY: estructura de la base de datos, usuario de desarrollo y eventos.
-- Los ficheros de esta carpeta se cargan en orden (01, 02...).

SET NAMES utf8mb4;

DROP DATABASE IF EXISTS `eatsily`;
CREATE DATABASE `eatsily`;

-- ========== Tables structure for database `eatsily` ==========

CREATE TABLE `eatsily`.`people` (
    `id_person` BIGINT NOT NULL AUTO_INCREMENT,
    `name`      VARCHAR(50)  NOT NULL,
    `surname`   VARCHAR(100) NOT NULL,
    PRIMARY KEY (`id_person`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `eatsily`.`users` (
    `id_user`               BIGINT       NOT NULL AUTO_INCREMENT,
    `username`              VARCHAR(50)  UNIQUE NOT NULL,
    `password_hash`         VARCHAR(255) NOT NULL,
    `email`                 VARCHAR(100) NOT NULL,
    `role`                  VARCHAR(20)  NOT NULL,
    `active`                BOOLEAN      NOT NULL DEFAULT TRUE,
    `blocked`               BOOLEAN      NOT NULL DEFAULT FALSE,
    `failed_login_attempts` INT          NOT NULL DEFAULT 0,
    `creation_date`         TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `last_login`            TIMESTAMP    NULL,
    `preferred_locale`      VARCHAR(5)   NULL,
    `person_id`             BIGINT       NOT NULL,
    PRIMARY KEY (`id_user`),
    FOREIGN KEY (`person_id`) REFERENCES `people`(`id_person`) ON DELETE CASCADE,
    INDEX `idx_username` (`username`),
    INDEX `idx_email`    (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `eatsily`.`tokens` (
    `id_token`   BIGINT       NOT NULL AUTO_INCREMENT,
    `token`      VARCHAR(255) NOT NULL,
    `token_type` VARCHAR(20)  NOT NULL,
    `expired`    BOOLEAN      NOT NULL DEFAULT FALSE,
    `revoked`    BOOLEAN      NOT NULL DEFAULT FALSE,
    `user_id`    BIGINT       NOT NULL,
    PRIMARY KEY (`id_token`),
    FOREIGN KEY (`user_id`) REFERENCES `users`(`id_user`) ON DELETE CASCADE,
    INDEX `idx_token` (`token`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ========== Root Recipes ==========

CREATE TABLE `eatsily`.`root_recipes` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ========== Recipes ==========

CREATE TABLE `eatsily`.`recipes` (
    `id_recipe`       BIGINT    NOT NULL AUTO_INCREMENT,
    `difficulty`      ENUM('EASY', 'MEDIUM', 'HARD'),
    `servings`        INT       NOT NULL DEFAULT 1,
    `is_public`       BOOLEAN   NOT NULL DEFAULT FALSE,
    `is_lunchbox`     BOOLEAN   NOT NULL DEFAULT FALSE,
    `image_path`      VARCHAR(255),
    `user_id`         BIGINT    NOT NULL,
    `root_recipe_id`  BIGINT,
    `created_at`      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id_recipe`),
    FOREIGN KEY (`user_id`)        REFERENCES `users`(`id_user`)       ON DELETE CASCADE,
    FOREIGN KEY (`root_recipe_id`) REFERENCES `root_recipes`(`id`)     ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `eatsily`.`recipe_translations` (
    `recipe_id`   BIGINT       NOT NULL,
    `locale`      VARCHAR(5)   NOT NULL,
    `title`       VARCHAR(100) NOT NULL,
    `description` TEXT,
    PRIMARY KEY (`recipe_id`, `locale`),
    FOREIGN KEY (`recipe_id`) REFERENCES `recipes`(`id_recipe`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ========== Recipe Steps ==========

CREATE TABLE `eatsily`.`recipe_steps` (
    `id_recipe_step`   BIGINT NOT NULL AUTO_INCREMENT,
    `step_number`      INT    NOT NULL,
    `image_path`       VARCHAR(255),
    `recipe_id`        BIGINT NOT NULL,
    `duration_minutes` INT    NOT NULL DEFAULT 0,
    `step_type`        ENUM('PREPARATION', 'COOKING', 'WAIT') NOT NULL DEFAULT 'PREPARATION',
    PRIMARY KEY (`id_recipe_step`),
    FOREIGN KEY (`recipe_id`) REFERENCES `recipes`(`id_recipe`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `eatsily`.`recipe_step_translations` (
    `step_id`     BIGINT     NOT NULL,
    `locale`      VARCHAR(5) NOT NULL,
    `title`       VARCHAR(100),
    `description` TEXT       NOT NULL,
    PRIMARY KEY (`step_id`, `locale`),
    FOREIGN KEY (`step_id`) REFERENCES `recipe_steps`(`id_recipe_step`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ========== Catalog ==========

CREATE TABLE `eatsily`.`ingredient_categories` (
    `id_ingredient_category` BIGINT NOT NULL AUTO_INCREMENT,
    PRIMARY KEY (`id_ingredient_category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `eatsily`.`ingredient_category_translations` (
    `category_id` BIGINT       NOT NULL,
    `locale`      VARCHAR(5)   NOT NULL,
    `name`        VARCHAR(100) NOT NULL,
    `description` VARCHAR(255),
    PRIMARY KEY (`category_id`, `locale`),
    FOREIGN KEY (`category_id`) REFERENCES `ingredient_categories`(`id_ingredient_category`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `eatsily`.`ingredients` (
    `id_ingredient` BIGINT NOT NULL AUTO_INCREMENT,
    `category_id`   BIGINT,
    PRIMARY KEY (`id_ingredient`),
    FOREIGN KEY (`category_id`) REFERENCES `ingredient_categories`(`id_ingredient_category`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `eatsily`.`ingredient_translations` (
    `ingredient_id` BIGINT       NOT NULL,
    `locale`        VARCHAR(5)   NOT NULL,
    `name`          VARCHAR(100) NOT NULL,
    PRIMARY KEY (`ingredient_id`, `locale`),
    FOREIGN KEY (`ingredient_id`) REFERENCES `ingredients`(`id_ingredient`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `eatsily`.`allergens` (
    `id_allergen` BIGINT      NOT NULL AUTO_INCREMENT,
    `code`        VARCHAR(20) NOT NULL UNIQUE,
    PRIMARY KEY (`id_allergen`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `eatsily`.`allergen_translations` (
    `allergen_id` BIGINT       NOT NULL,
    `locale`      VARCHAR(5)   NOT NULL,
    `name`        VARCHAR(100) NOT NULL,
    PRIMARY KEY (`allergen_id`, `locale`),
    FOREIGN KEY (`allergen_id`) REFERENCES `allergens`(`id_allergen`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `eatsily`.`ingredient_allergens` (
    `ingredient_id` BIGINT NOT NULL,
    `allergen_id`   BIGINT NOT NULL,
    PRIMARY KEY (`ingredient_id`, `allergen_id`),
    FOREIGN KEY (`ingredient_id`) REFERENCES `ingredients`(`id_ingredient`) ON DELETE CASCADE,
    FOREIGN KEY (`allergen_id`)   REFERENCES `allergens`(`id_allergen`)     ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `eatsily`.`measurement_units` (
    `id_measurement_unit` BIGINT      NOT NULL AUTO_INCREMENT,
    `abbreviation`        VARCHAR(20) NOT NULL,
    `type`                ENUM('VOLUME', 'WEIGHT', 'UNIT', 'OTHER') NOT NULL,
    PRIMARY KEY (`id_measurement_unit`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `eatsily`.`measurement_unit_translations` (
    `id_measurement_unit` BIGINT       NOT NULL,
    `locale`              VARCHAR(5)   NOT NULL,
    `name`                VARCHAR(100) NOT NULL,
    PRIMARY KEY (`id_measurement_unit`, `locale`),
    FOREIGN KEY (`id_measurement_unit`) REFERENCES `measurement_units`(`id_measurement_unit`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `eatsily`.`recipe_ingredients` (
    `id_recipe_ingredient` BIGINT         NOT NULL AUTO_INCREMENT,
    `quantity`             DECIMAL(10, 2) NOT NULL,
    `notes`                VARCHAR(255),
    `recipe_id`            BIGINT         NOT NULL,
    `ingredient_id`        BIGINT         NOT NULL,
    `measurement_unit_id`  BIGINT         NOT NULL,
    PRIMARY KEY (`id_recipe_ingredient`),
    FOREIGN KEY (`recipe_id`)           REFERENCES `recipes`(`id_recipe`)                     ON DELETE CASCADE,
    FOREIGN KEY (`ingredient_id`)       REFERENCES `ingredients`(`id_ingredient`)             ON DELETE CASCADE,
    FOREIGN KEY (`measurement_unit_id`) REFERENCES `measurement_units`(`id_measurement_unit`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ========== Libraries ==========

CREATE TABLE `eatsily`.`libraries` (
    `id_library`  BIGINT       NOT NULL AUTO_INCREMENT,
    `user_id`     BIGINT       NOT NULL,
    `name`        VARCHAR(60)  NOT NULL,
    `description` VARCHAR(500),
    `icon`        VARCHAR(30)  NOT NULL,
    `color`       VARCHAR(20)  NOT NULL,
    `is_public`   BOOLEAN      NOT NULL DEFAULT FALSE,
    `created_at`  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id_library`),
    FOREIGN KEY (`user_id`) REFERENCES `users`(`id_user`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `eatsily`.`library_recipes` (
    `library_id` BIGINT    NOT NULL,
    `recipe_id`  BIGINT    NOT NULL,
    `added_at`   TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (`library_id`, `recipe_id`),
    FOREIGN KEY (`library_id`) REFERENCES `libraries`(`id_library`) ON DELETE CASCADE,
    FOREIGN KEY (`recipe_id`)  REFERENCES `recipes`(`id_recipe`)    ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ========== Users and permissions ==========

CREATE USER IF NOT EXISTS 'eatsily_user'@'localhost' IDENTIFIED WITH mysql_native_password BY 'eatsily_password';
GRANT ALL ON `eatsily`.* TO 'eatsily_user'@'localhost';

-- ========== Events ==========

USE `eatsily`;

SET GLOBAL event_scheduler = ON;

DELIMITER $$

CREATE EVENT IF NOT EXISTS `clean_expired_tokens_daily`
ON SCHEDULE EVERY 1 DAY
STARTS TIMESTAMP(CURRENT_DATE, '00:00:00')
DO
BEGIN
    DELETE FROM `eatsily`.`tokens` WHERE `expired` = TRUE OR `revoked` = TRUE;
END $$

CREATE EVENT IF NOT EXISTS `reset_failed_logins_hourly`
ON SCHEDULE EVERY 1 HOUR
STARTS CURRENT_TIMESTAMP
DO
BEGIN
    UPDATE `eatsily`.`users` SET `failed_login_attempts` = 0 WHERE `failed_login_attempts` > 0;
END $$

DELIMITER ;
