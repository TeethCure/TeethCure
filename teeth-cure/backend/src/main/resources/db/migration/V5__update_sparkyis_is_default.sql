-- '스파키스' 캐릭터의 is_default 값을 TRUE로 변경
UPDATE characters
SET is_default = TRUE,
    updated_at = CURRENT_TIMESTAMP
WHERE characters_id = 5;