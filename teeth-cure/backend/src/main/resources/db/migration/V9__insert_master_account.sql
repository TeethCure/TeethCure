-- 1. 개발자용 계정 생성
-- 비밀번호는 기존 더미 데이터의 해시값을 재사용했습니다. (원본 비밀번호로 로그인 가능)
INSERT INTO `accounts` (`users_id`, `password`)
VALUES ('developer_master', 'd27c5b2db7dc392a0cfeb18b9782f34709d1dea7bdb8dd7209f6d4c7387c7910');

-- 방금 생성된 accounts_id를 변수에 저장하여 다음 쿼리에서 재사용합니다.
SET @dev_account_id = LAST_INSERT_ID();

-- 2. 개발자용 프로필 생성
-- is_tutorial_done = 1 (튜토리얼 완료 처리)
-- current_play_regions_id = 5 (모든 지역 해금을 의미하도록 마지막 5번 지역으로 설정)
INSERT INTO `profiles` (`accounts_id`, `name`, `birth_date`, `is_tutorial_done`, `current_play_regions_id`)
VALUES (@dev_account_id, '서연', '1998-01-01', 1, 5);

-- 방금 생성된 profiles_id를 변수에 저장합니다.
SET @dev_profile_id = LAST_INSERT_ID();

-- 3. 모든 캐릭터 해금 (profile_characters 테이블 매핑)
-- characters 테이블을 조회하여 1번부터 25번까지의 모든 캐릭터를 방금 만든 프로필에 연결합니다.
-- 기본 장착(is_selected)은 1번 캐릭터(아쿠아티스)만 활성화(1)하고, 나머지는 비활성화(0)로 세팅합니다.
INSERT INTO `profile_characters` (`profiles_id`, `characters_id`, `is_selected`)
SELECT @dev_profile_id, `characters_id`, IF(`characters_id` = 1, 1, 0)
FROM `characters`;