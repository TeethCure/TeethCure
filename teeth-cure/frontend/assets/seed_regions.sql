-- Seed data for `regions`
-- Assumptions:
-- 1. `regions_id` is inserted explicitly as 1..5.
-- 2. Update the base URL below if the asset host changes.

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
    (1, 'Foam Waterfall Forest', 6, CONCAT(@regions_story_base_url, '/foam-waterfall-forest.mp4'), 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (2, 'Sweet Refreshing Fruit Garden', 5, CONCAT(@regions_story_base_url, '/sweet-refreshing-fruit-garden.mp4'), 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (3, 'Sparkling Crystal Cave', 4, CONCAT(@regions_story_base_url, '/sparkling-crystal-cave.mp4'), 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (4, 'Clouds Of Slight Night', 5, CONCAT(@regions_story_base_url, '/clouds-of-slight-night.mp4'), 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL),
    (5, 'High Tech Dental City', 5, CONCAT(@regions_story_base_url, '/high-tech-dental-city.mp4'), 5, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, NULL);
