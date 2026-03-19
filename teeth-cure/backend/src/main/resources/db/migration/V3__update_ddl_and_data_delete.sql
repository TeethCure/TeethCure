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
