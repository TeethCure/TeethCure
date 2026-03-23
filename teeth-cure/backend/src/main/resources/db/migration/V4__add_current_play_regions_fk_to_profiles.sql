ALTER TABLE `profiles`
    ADD COLUMN `current_play_regions_id` BIGINT NOT NULL DEFAULT 1,
    ADD CONSTRAINT `fk_profiles_current_region`
        FOREIGN KEY (`current_play_regions_id`) REFERENCES `regions` (`regions_id`);