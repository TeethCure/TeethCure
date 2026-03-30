-- Migration-style patch for an existing `characters` table.
-- Goal:
-- 1. Keep using the existing `characters_story_video_url` column for now.
-- 2. Store public video URLs in `characters_story_video_url`.
-- 3. Leave image URLs as public URLs.

START TRANSACTION;

SET @characters_image_base_url = 'https://j14b208.p.ssafy.io/teeth-cure/characters/images';
SET @characters_video_base_url = 'https://j14b208.p.ssafy.io/teeth-cure/characters/videos';

-- Keep the current column name, but make sure it can store file names safely.
ALTER TABLE `characters`
    MODIFY COLUMN `characters_story_video_url` VARCHAR(255) NOT NULL;

-- Region 1
UPDATE `characters`
SET
    `characters_name` = '아쿠아티스',
    `characters_description` = '시원한 물살로 입안을 헹궈주는 가글 요정',
    `is_default` = FALSE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/AquaTeeth.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/AquaTeeth.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 1;

UPDATE `characters`
SET
    `characters_name` = '버블티스',
    `characters_description` = '톡톡 터지는 거품으로 이물질 제거',
    `is_default` = FALSE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/BubbleTeeth.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/BubbleTeeth.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 2;

UPDATE `characters`
SET
    `characters_name` = '민티스',
    `characters_description` = '상쾌한 허브 잎으로 입안을 향긋하게 함',
    `is_default` = FALSE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/MinTeeth.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/MinTeeth.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 3;

UPDATE `characters`
SET
    `characters_name` = '소다티스',
    `characters_description` = '하얀 가루 눈을 내려 치아를 하얗게 만드는 요정',
    `is_default` = FALSE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/SodaTeeth.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/SodaTeeth.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 4;

UPDATE `characters`
SET
    `characters_name` = '스파키스',
    `characters_description` = '몽글몽글한 비눗방울 거품 마법',
    `is_default` = TRUE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/Sparkyis.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/Sparkyis.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 5;

UPDATE `characters`
SET
    `characters_name` = '써니티스',
    `characters_description` = '아침 햇살처럼 상쾌한 아침 양치 담당',
    `is_default` = FALSE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/SunnyTeeth.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/SunnyTeeth.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 6;

-- Region 2
UPDATE `characters`
SET
    `characters_name` = '베리티스',
    `characters_description` = '비타민 가득한 포도 향 마법',
    `is_default` = FALSE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/BerryTeeth.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/BerryTeeth.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 7;

UPDATE `characters`
SET
    `characters_name` = '체리티스',
    `characters_description` = '귀여운 체리 방울을 달고 다니는 상큼함 담당',
    `is_default` = FALSE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/CherryTeeth.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/CherryTeeth.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 8;

UPDATE `characters`
SET
    `characters_name` = '피치티스',
    `characters_description` = '달콤한 복숭아 향기로 양치를 즐겁게 함',
    `is_default` = FALSE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/PeachTeeth.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/PeachTeeth.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 9;

UPDATE `characters`
SET
    `characters_name` = '슈가티스',
    `characters_description` = '단 것을 먹은 후 즉시 출동하는 관리 요정',
    `is_default` = FALSE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/SugarTeeth.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/SugarTeeth.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 10;

UPDATE `characters`
SET
    `characters_name` = '태피티스',
    `characters_description` = '끈적이는 젤리를 말끔히 떼어내는 요정',
    `is_default` = FALSE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/TaffyTeeth.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/TaffyTeeth.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 11;

-- Region 3
UPDATE `characters`
SET
    `characters_name` = '크리스탈티스',
    `characters_description` = '보석처럼 단단하고 투명한 치아 코팅',
    `is_default` = FALSE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/CrystalTeeth.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/CrystalTeeth.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 12;

UPDATE `characters`
SET
    `characters_name` = '글리머티스',
    `characters_description` = '별빛 가루를 뿌려 이를 하얗게 빛냄',
    `is_default` = FALSE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/GlimmerTeeth.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/GlimmerTeeth.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 13;

UPDATE `characters`
SET
    `characters_name` = '솔티스',
    `characters_description` = '소금 주머니를 차고 소독을 도와주는 듬직한 요정',
    `is_default` = FALSE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/SalTeeth.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/SalTeeth.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 14;

UPDATE `characters`
SET
    `characters_name` = '샤이닝티스',
    `characters_description` = '거울을 들고 다니며 치아의 광택을 체크하는 요정',
    `is_default` = FALSE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/ShiningTeeth.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/ShiningTeeth.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 15;

-- Region 4
UPDATE `characters`
SET
    `characters_name` = '듀이티스',
    `characters_description` = '입안이 건조하지 않게 촉촉함을 유지',
    `is_default` = FALSE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/DewyTeeth.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/DewyTeeth.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 16;

UPDATE `characters`
SET
    `characters_name` = '가드티스',
    `characters_description` = '운동할 때나 잘 때 이를 보호하는 요정',
    `is_default` = FALSE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/GuardTeeth.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/GuardTeeth.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 17;

UPDATE `characters`
SET
    `characters_name` = '룰리티스',
    `characters_description` = '잠자기 전 양치를 도와주는 밤의 요정',
    `is_default` = FALSE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/LullyTeeth.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/LullyTeeth.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 18;

UPDATE `characters`
SET
    `characters_name` = '멜로디스',
    `characters_description` = '3분 양치 시간을 알려주는 노래 요정',
    `is_default` = FALSE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/Melodyis.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/Melodyis.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 19;

UPDATE `characters`
SET
    `characters_name` = '밀키티스',
    `characters_description` = '우유병을 들고 다니며 칼슘을 보충해주는 요정',
    `is_default` = FALSE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/MilkyTeeth.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/MilkyTeeth.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 20;

-- Region 5
UPDATE `characters`
SET
    `characters_name` = '브러시티스',
    `characters_description` = '왕관을 쓴 칫솔 지팡이를 든 요정들의 리더',
    `is_default` = FALSE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/BrushTeeth.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/BrushTeeth.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 21;

UPDATE `characters`
SET
    `characters_name` = '코코티스',
    `characters_description` = '단단한 껍질처럼 치아를 튼튼하게 보호',
    `is_default` = FALSE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/CocoTeeth.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/CocoTeeth.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 22;

UPDATE `characters`
SET
    `characters_name` = '글로우티스',
    `characters_description` = '보이지 않는 플라크를 찾아내는 빛의 요정',
    `is_default` = FALSE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/GlowTeeth.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/GlowTeeth.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 23;

UPDATE `characters`
SET
    `characters_name` = '플로시스',
    `characters_description` = '꼼꼼하게 사이사이를 청소하는 치실 요정',
    `is_default` = FALSE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/Plossyis.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/Plossyis.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 24;

UPDATE `characters`
SET
    `characters_name` = '비비티스',
    `characters_description` = '건강하고 붉은 잇몸을 관리하는 요정',
    `is_default` = FALSE,
    `characters_story_video_url` = CONCAT(@characters_video_base_url, '/ViviTeeth.mp4'),
    `characters_main_image_url` = CONCAT(@characters_image_base_url, '/ViviTeeth.png'),
    `updated_at` = CURRENT_TIMESTAMP
WHERE `characters_id` = 25;

COMMIT;
