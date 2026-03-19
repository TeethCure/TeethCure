-- 기존 characters 테이블에 새로운 컬럼을 추가하는 쿼리입니다.
ALTER TABLE `characters`
    ADD COLUMN `characters_description` TEXT NOT NULL;

-- 기존 데이터 삭제
-- 1. 자식 테이블(characters) 데이터 먼저 삭제
DELETE
FROM `characters`
WHERE `characters_name` = '치카요정';

-- 2. 부모 테이블(regions) 데이터 삭제
DELETE
FROM `regions`
WHERE `regions_name` = '시작의 양치마을';

-- 1부터 시작
ALTER TABLE `characters` AUTO_INCREMENT = 1;
ALTER TABLE `regions` AUTO_INCREMENT = 1;

-- Seed data for `regions`

SET @regions_story_base_url = 'https://j14b208.p.ssafy.io/teeth-cure/regions';

INSERT INTO `regions` (
    `regions_id`,
    `regions_name`,
    `total_characters`,
    `main_story_url`,
    `order_number`,
    `created_at`,
    `updated_at`,
    `deleted_at`
) VALUES
      (1, '거품 폭포의 숲', 6, CONCAT(@regions_story_base_url, '/foam-waterfall-forest.mp4'), 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
      (2, '달콤상큼 과일 정원', 5, CONCAT(@regions_story_base_url, '/sweet-refreshing-fruit-garden.mp4'), 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
      (3, '반짝반짝 수정 동굴', 4, CONCAT(@regions_story_base_url, '/sparkling-crystal-cave.mp4'), 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
      (4, '고요한 밤의 구름', 5, CONCAT(@regions_story_base_url, '/clouds-of-slight-night.mp4'), 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
      (5, '하이테크 덴탈 시티', 5, CONCAT(@regions_story_base_url, '/high-tech-dental-city.mp4'), 5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL);


-- Seed data for `characters`
SET @characters_image_base_url = 'https://j14b208.p.ssafy.io/teeth-cure/characters/images';
SET @characters_story_video_base_url = 'https://j14b208.p.ssafy.io/teeth-cure/characters/videos';

INSERT INTO `characters` (
    `characters_id`,
    `regions_id`,
    `characters_name`,
    `characters_description`,
    `is_default`,
    `characters_story_video_url`,
    `characters_main_image_url`,
    `created_at`,
    `updated_at`,
    `deleted_at`
) VALUES
      (1, 1, '아쿠아티스', '시원한 물살로 입안을 헹궈주는 가글 요정', FALSE, CONCAT(@characters_story_video_base_url, '/AquaTeeth.mp4'), CONCAT(@characters_image_base_url, '/AquaTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
      (2, 1, '버블티스', '톡톡 터지는 거품으로 이물질 제거', FALSE, CONCAT(@characters_story_video_base_url, '/BubbleTeeth.mp4'), CONCAT(@characters_image_base_url, '/BubbleTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
      (3, 1, '민티스', '상쾌한 허브 잎으로 입안을 향긋하게 함', FALSE, CONCAT(@characters_story_video_base_url, '/MinTeeth.mp4'), CONCAT(@characters_image_base_url, '/MinTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
      (4, 1, '소다티스', '하얀 가루 눈을 내려 치아를 하얗게 만드는 요정', FALSE, CONCAT(@characters_story_video_base_url, '/SodaTeeth.mp4'), CONCAT(@characters_image_base_url, '/SodaTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
      (5, 1, '스파키스', '몽글몽글한 비눗방울 거품 마법', FALSE, CONCAT(@characters_story_video_base_url, '/Sparkyis.mp4'), CONCAT(@characters_image_base_url, '/Sparkyis.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
      (6, 1, '써니티스', '아침 햇살처럼 상쾌한 아침 양치 담당', FALSE, CONCAT(@characters_story_video_base_url, '/SunnyTeeth.mp4'), CONCAT(@characters_image_base_url, '/SunnyTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),

      (7, 2, '베리티스', '비타민 가득한 포도 향 마법', FALSE, CONCAT(@characters_story_video_base_url, '/BerryTeeth.mp4'), CONCAT(@characters_image_base_url, '/BerryTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
      (8, 2, '체리티스', '귀여운 체리 방울을 달고 다니는 상큼함 담당', FALSE, CONCAT(@characters_story_video_base_url, '/CherryTeeth.mp4'), CONCAT(@characters_image_base_url, '/CherryTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
      (9, 2, '피치티스', '달콤한 복숭아 향기로 양치를 즐겁게 함', FALSE, CONCAT(@characters_story_video_base_url, '/PeachTeeth.mp4'), CONCAT(@characters_image_base_url, '/PeachTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
      (10, 2, '슈가티스', '단 것을 먹은 후 즉시 출동하는 관리 요정', FALSE, CONCAT(@characters_story_video_base_url, '/SugarTeeth.mp4'), CONCAT(@characters_image_base_url, '/SugarTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
      (11, 2, '태피티스', '끈적이는 젤리를 말끔히 떼어내는 요정', FALSE, CONCAT(@characters_story_video_base_url, '/TaffyTeeth.mp4'), CONCAT(@characters_image_base_url, '/TaffyTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),

      (12, 3, '크리스탈티스', '보석처럼 단단하고 투명한 치아 코팅', FALSE, CONCAT(@characters_story_video_base_url, '/CrystalTeeth.mp4'), CONCAT(@characters_image_base_url, '/CrystalTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
      (13, 3, '글리머티스', '별빛 가루를 뿌려 이를 하얗게 빛냄', FALSE, CONCAT(@characters_story_video_base_url, '/GlimmerTeeth.mp4'), CONCAT(@characters_image_base_url, '/GlimmerTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
      (14, 3, '솔티스', '소금 주머니를 차고 소독을 도와주는 듬직한 요정', FALSE, CONCAT(@characters_story_video_base_url, '/SalTeeth.mp4'), CONCAT(@characters_image_base_url, '/SalTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
      (15, 3, '샤이닝티스', '거울을 들고 다니며 치아의 광택을 체크하는 요정', FALSE, CONCAT(@characters_story_video_base_url, '/ShiningTeeth.mp4'), CONCAT(@characters_image_base_url, '/ShiningTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),

      (16, 4, '듀이티스', '입안이 건조하지 않게 촉촉함을 유지', FALSE, CONCAT(@characters_story_video_base_url, '/DewyTeeth.mp4'), CONCAT(@characters_image_base_url, '/DewyTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
      (17, 4, '가드티스', '운동할 때나 잘 때 이를 보호하는 요정', FALSE, CONCAT(@characters_story_video_base_url, '/GuardTeeth.mp4'), CONCAT(@characters_image_base_url, '/GuardTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
      (18, 4, '룰리티스', '잠자기 전 양치를 도와주는 밤의 요정', FALSE, CONCAT(@characters_story_video_base_url, '/LullyTeeth.mp4'), CONCAT(@characters_image_base_url, '/LullyTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
      (19, 4, '멜로디스', '3분 양치 시간을 알려주는 노래 요정', FALSE, CONCAT(@characters_story_video_base_url, '/Melodyis.mp4'), CONCAT(@characters_image_base_url, '/Melodyis.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
      (20, 4, '밀키티스', '우유병을 들고 다니며 칼슘을 보충해주는 요정', FALSE, CONCAT(@characters_story_video_base_url, '/MilkyTeeth.mp4'), CONCAT(@characters_image_base_url, '/MilkyTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),

      (21, 5, '브러시티스', '왕관을 쓴 칫솔 지팡이를 든 요정들의 리더', FALSE, CONCAT(@characters_story_video_base_url, '/BrushTeeth.mp4'), CONCAT(@characters_image_base_url, '/BrushTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
      (22, 5, '코코티스', '단단한 껍질처럼 치아를 튼튼하게 보호', FALSE, CONCAT(@characters_story_video_base_url, '/CocoTeeth.mp4'), CONCAT(@characters_image_base_url, '/CocoTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
      (23, 5, '글로우티스', '보이지 않는 플라크를 찾아내는 빛의 요정', FALSE, CONCAT(@characters_story_video_base_url, '/GlowTeeth.mp4'), CONCAT(@characters_image_base_url, '/GlowTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
      (24, 5, '플로시스', '꼼꼼하게 사이사이를 청소하는 치실 요정', FALSE, CONCAT(@characters_story_video_base_url, '/Plossyis.mp4'), CONCAT(@characters_image_base_url, '/Plossyis.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
      (25, 5, '비비티스', '건강하고 붉은 잇몸을 관리하는 요정', FALSE, CONCAT(@characters_story_video_base_url, '/ViviTeeth.mp4'), CONCAT(@characters_image_base_url, '/ViviTeeth.png'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL);
