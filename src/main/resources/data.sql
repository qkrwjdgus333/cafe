INSERT INTO ingredient (ingredient_id, ingredient_name, ingredient_type, unit, amount, safe_amount) VALUES
                                                                                                        (UUID_TO_BIN('01a1dc74-bb00-7000-8000-000000000001'), '원두', 'GENERAL', 'g', 1600, 800),
                                                                                                        (UUID_TO_BIN('01a1dc74-bb00-7000-8000-000000000002'), '우유', 'GENERAL', 'ml', 8000, 2000),
                                                                                                        (UUID_TO_BIN('01a1dc74-bb00-7000-8000-000000000003'), '포장 컵', 'PACKAGING', '개', 100, 30),
                                                                                                        (UUID_TO_BIN('01a1dc74-bb00-7000-8000-000000000004'), '포장 리드', 'PACKAGING', '개', 150, 30);

INSERT INTO menu (menu_id, menu_name, image_url) VALUES
                                                     (UUID_TO_BIN('01a1dc74-bb00-7000-8000-000000000011'), '아메리카노', NULL),
                                                     (UUID_TO_BIN('01a1dc74-bb00-7000-8000-000000000012'), '카페 라떼', NULL);

INSERT INTO recipe (recipe_id, menu_id, ingredient_id, consume_amount) VALUES
                                                                           (UUID_TO_BIN('01a1dc74-bb00-7000-8000-000000000021'), UUID_TO_BIN('01a1dc74-bb00-7000-8000-000000000011'), UUID_TO_BIN('01a1dc74-bb00-7000-8000-000000000001'), 12),
                                                                           (UUID_TO_BIN('01a1dc74-bb00-7000-8000-000000000022'), UUID_TO_BIN('01a1dc74-bb00-7000-8000-000000000012'), UUID_TO_BIN('01a1dc74-bb00-7000-8000-000000000001'), 12),
                                                                           (UUID_TO_BIN('01a1dc74-bb00-7000-8000-000000000023'), UUID_TO_BIN('01a1dc74-bb00-7000-8000-000000000012'), UUID_TO_BIN('01a1dc74-bb00-7000-8000-000000000002'), 180);