-- Dummy account:
-- userId: dummy_world12
-- password: test1234!

INSERT INTO `accounts` (
    `users_id`,
    `password`,
    `created_at`,
    `updated_at`,
    `deleted_at`
) VALUES (
    'dummy_world12',
    'd27c5b2db7dc392a0cfeb18b9782f34709d1dea7bdb8dd7209f6d4c7387c7910',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    NULL
);

SET @dummy_account_id = LAST_INSERT_ID();

INSERT INTO `profiles` (
    `accounts_id`,
    `name`,
    `birth_date`,
    `last_brushing_at`,
    `is_tutorial_done`,
    `current_play_regions_id`,
    `created_at`,
    `updated_at`,
    `deleted_at`
) VALUES (
    @dummy_account_id,
    'world_dummy',
    '2018-01-01',
    NULL,
    TRUE,
    2,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    NULL
);

SET @dummy_profile_id = LAST_INSERT_ID();

-- World 1: all unlocked (character ids 1~6)
-- World 2: unlocked except one character (character ids 7~10, excluding 11)
INSERT INTO `profile_characters` (
    `profiles_id`,
    `characters_id`,
    `is_selected`,
    `created_at`,
    `updated_at`,
    `deleted_at`
) VALUES
    (@dummy_profile_id, 1, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (@dummy_profile_id, 2, FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (@dummy_profile_id, 3, FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (@dummy_profile_id, 4, FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (@dummy_profile_id, 5, FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (@dummy_profile_id, 6, FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (@dummy_profile_id, 7, FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (@dummy_profile_id, 8, FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (@dummy_profile_id, 9, FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (@dummy_profile_id, 10, FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL);