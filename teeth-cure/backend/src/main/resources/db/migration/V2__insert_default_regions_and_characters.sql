-- V2__insert_default_regions_and_characters.sql

-- 1. 기본 지역(Region) 데이터 세팅
INSERT INTO `regions` (`regions_name`, `total_characters`, `main_story_url`, `order_number`)
VALUES ('시작의 양치마을', 1, 'https://dummy-url.com/regions/story_main.mp4', 1);

-- 2. 기본 제공 캐릭터 데이터 세팅 (is_default = TRUE)
INSERT INTO `characters` (`regions_id`, `characters_name`, `is_default`,
                          `characters_story_video_url`, `characters_main_image_url`)
VALUES (1, '치카요정', TRUE, 'https://dummy-url.com/characters/chika_video.mp4',
        'https://dummy-url.com/characters/chika_main.png');