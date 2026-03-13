-- SQL Script Ver.1 입니다.
-- 1. accounts 테이블 생성
CREATE TABLE `accounts`
(
    `accounts_id` BIGINT       NOT NULL AUTO_INCREMENT,
    `users_id`    VARCHAR(100) NOT NULL,
    `password`    VARCHAR(255) NOT NULL,
    `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted_at`  DATETIME     NULL,
    PRIMARY KEY (`accounts_id`)
);

-- 2. profiles 테이블 생성
CREATE TABLE `profiles`
(
    `profiles_id`      BIGINT       NOT NULL AUTO_INCREMENT,
    `accounts_id`      BIGINT       NOT NULL,
    `name`             VARCHAR(200) NOT NULL,
    `birth_date`       DATE         NOT NULL,
    `last_brushing_at` DATETIME     NULL,
    `is_tutorial_done` BOOLEAN      NOT NULL DEFAULT FALSE,
    `created_at`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted_at`       DATETIME     NULL,
    PRIMARY KEY (`profiles_id`)
);

-- 3. regions 테이블 생성
CREATE TABLE `regions`
(
    `regions_id`       BIGINT       NOT NULL AUTO_INCREMENT,
    `regions_name`     VARCHAR(200) NOT NULL,
    `total_characters` INT          NOT NULL,
    `main_story_url`   VARCHAR(255) NOT NULL,
    `order_number`     INT          NOT NULL,
    `created_at`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted_at`       DATETIME     NULL,
    PRIMARY KEY (`regions_id`)
);

-- 4. characters 테이블 생성
CREATE TABLE `characters`
(
    `characters_id`              BIGINT       NOT NULL AUTO_INCREMENT,
    `regions_id`                 BIGINT       NOT NULL,
    `characters_name`            VARCHAR(200) NOT NULL,
    `is_default`                 BOOLEAN      NOT NULL,
    `characters_story_video_url` VARCHAR(255) NOT NULL,
    `characters_main_image_url`  VARCHAR(255) NOT NULL,
    `created_at`                 DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`                 DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted_at`                 DATETIME     NULL,
    PRIMARY KEY (`characters_id`)
);

-- 5. profile_characters 테이블 생성 (메인 캐릭터 선택 여부 is_selected 포함)
CREATE TABLE `profile_characters`
(
    `profile_characters_id` BIGINT   NOT NULL AUTO_INCREMENT,
    `profiles_id`           BIGINT   NOT NULL,
    `characters_id`         BIGINT   NOT NULL,
    `is_selected`           BOOLEAN  NOT NULL DEFAULT FALSE,
    `created_at`            DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`            DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `deleted_at`            DATETIME NULL,
    PRIMARY KEY (`profile_characters_id`)
);

-- 6. brushing_logs 테이블 생성
CREATE TABLE `brushing_logs`
(
    `brushing_logs_id`     BIGINT   NOT NULL AUTO_INCREMENT,
    `profiles_id`          BIGINT   NOT NULL,
    `characters_id`        BIGINT   NOT NULL,
    `is_succeed`           BOOLEAN  NOT NULL,
    `duration_sec`         INT      NOT NULL,
    `purification_percent` INT      NOT NULL,
    `created_at`           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`brushing_logs_id`)
);

-- 7. photos 테이블 생성
CREATE TABLE `photos`
(
    `photos_id`        BIGINT       NOT NULL AUTO_INCREMENT,
    `photo_url`        VARCHAR(255) NOT NULL,
    `brushing_logs_id` BIGINT       NOT NULL,
    `profiles_id`      BIGINT       NOT NULL,
    `created_at`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `updated_at`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`photos_id`)
);

