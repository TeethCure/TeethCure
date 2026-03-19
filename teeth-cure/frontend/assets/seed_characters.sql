-- Seed data for `characters`
-- Assumptions:
-- 1. `regions` rows already exist with the following IDs:
--    1 = Foam Waterfall Forest
--    2 = Sweet Refreshing Fruit Garden
--    3 = Sparkling Crystal Cave
--    4 = Clouds Of Slight Night
--    5 = High Tech Dental City
-- 2. `characters_id` is inserted explicitly as 1..25.
-- 3. `is_default` is set to FALSE for all characters for now.
-- 4. Update the base URLs below if the asset host changes.

SET @characters_image_base_url = 'https://j14b208.p.ssafy.io/teeth-cure/characters/images';
SET @characters_story_video_base_url = 'https://j14b208.p.ssafy.io/teeth-cure/characters/videos';

INSERT INTO `characters` (
    `characters_id`,
    `regions_id`,
    `characters_name`,
    `is_default`,
    `characters_story_video_url`,
    `characters_main_image_url`,
    `created_at`,
    `updated_at`,
    `deleted_at`
) VALUES
    (1, 1, 'AquaTeeth', FALSE, CONCAT(@characters_story_video_base_url, '/AquaTeeth.mp4'), CONCAT(@characters_image_base_url, '/AquaTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (2, 1, 'BubbleTeeth', FALSE, CONCAT(@characters_story_video_base_url, '/BubbleTeeth.mp4'), CONCAT(@characters_image_base_url, '/BubbleTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (3, 1, 'MinTeeth', FALSE, CONCAT(@characters_story_video_base_url, '/MinTeeth.mp4'), CONCAT(@characters_image_base_url, '/MinTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (4, 1, 'SodaTeeth', FALSE, CONCAT(@characters_story_video_base_url, '/SodaTeeth.mp4'), CONCAT(@characters_image_base_url, '/SodaTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (5, 1, 'Sparkyis', FALSE, CONCAT(@characters_story_video_base_url, '/Sparkyis.mp4'), CONCAT(@characters_image_base_url, '/Sparkyis.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (6, 1, 'SunnyTeeth', FALSE, CONCAT(@characters_story_video_base_url, '/SunnyTeeth.mp4'), CONCAT(@characters_image_base_url, '/SunnyTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),

    (7, 2, 'BerryTeeth', FALSE, CONCAT(@characters_story_video_base_url, '/BerryTeeth.mp4'), CONCAT(@characters_image_base_url, '/BerryTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (8, 2, 'CherryTeeth', FALSE, CONCAT(@characters_story_video_base_url, '/CherryTeeth.mp4'), CONCAT(@characters_image_base_url, '/CherryTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (9, 2, 'PeachTeeth', FALSE, CONCAT(@characters_story_video_base_url, '/PeachTeeth.mp4'), CONCAT(@characters_image_base_url, '/PeachTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (10, 2, 'SugarTeeth', FALSE, CONCAT(@characters_story_video_base_url, '/SugarTeeth.mp4'), CONCAT(@characters_image_base_url, '/SugarTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (11, 2, 'TaffyTeeth', FALSE, CONCAT(@characters_story_video_base_url, '/TaffyTeeth.mp4'), CONCAT(@characters_image_base_url, '/TaffyTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),

    (12, 3, 'CrystalTeeth', FALSE, CONCAT(@characters_story_video_base_url, '/CrystalTeeth.mp4'), CONCAT(@characters_image_base_url, '/CrystalTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (13, 3, 'GlimmerTeeth', FALSE, CONCAT(@characters_story_video_base_url, '/GlimmerTeeth.mp4'), CONCAT(@characters_image_base_url, '/GlimmerTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (14, 3, 'SalTeeth', FALSE, CONCAT(@characters_story_video_base_url, '/SalTeeth.mp4'), CONCAT(@characters_image_base_url, '/SalTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (15, 3, 'ShiningTeeth', FALSE, CONCAT(@characters_story_video_base_url, '/ShiningTeeth.mp4'), CONCAT(@characters_image_base_url, '/ShiningTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),

    (16, 4, 'DewyTeeth', FALSE, CONCAT(@characters_story_video_base_url, '/DewyTeeth.mp4'), CONCAT(@characters_image_base_url, '/DewyTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (17, 4, 'GuardTeeth', FALSE, CONCAT(@characters_story_video_base_url, '/GuardTeeth.mp4'), CONCAT(@characters_image_base_url, '/GuardTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (18, 4, 'LullyTeeth', FALSE, CONCAT(@characters_story_video_base_url, '/LullyTeeth.mp4'), CONCAT(@characters_image_base_url, '/LullyTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (19, 4, 'Melodyis', FALSE, CONCAT(@characters_story_video_base_url, '/Melodyis.mp4'), CONCAT(@characters_image_base_url, '/Melodyis.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (20, 4, 'MilkyTeeth', FALSE, CONCAT(@characters_story_video_base_url, '/MilkyTeeth.mp4'), CONCAT(@characters_image_base_url, '/MilkyTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),

    (21, 5, 'BrushTeeth', FALSE, CONCAT(@characters_story_video_base_url, '/BrushTeeth.mp4'), CONCAT(@characters_image_base_url, '/BrushTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (22, 5, 'CocoTeeth', FALSE, CONCAT(@characters_story_video_base_url, '/CocoTeeth.mp4'), CONCAT(@characters_image_base_url, '/CocoTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (23, 5, 'GlowTeeth', FALSE, CONCAT(@characters_story_video_base_url, '/GlowTeeth.mp4'), CONCAT(@characters_image_base_url, '/GlowTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (24, 5, 'Plossyis', FALSE, CONCAT(@characters_story_video_base_url, '/Plossyis.mp4'), CONCAT(@characters_image_base_url, '/Plossyis.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (25, 5, 'ViviTeeth', FALSE, CONCAT(@characters_story_video_base_url, '/ViviTeeth.mp4'), CONCAT(@characters_image_base_url, '/ViviTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL);
