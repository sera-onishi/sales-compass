
-- ① テスト用の営業チームを登録
INSERT INTO app_teams (id, name)
VALUES (1, '営業1課')
ON DUPLICATE KEY UPDATE
    name = '営業1課';


-- ② 一般社員：佐藤さん
INSERT INTO app_users (id, name, email, password, role, team_id)
VALUES (
    1,
    '佐藤',
    'sato@example.com',
    '$2a$10$F4FA6w28i1rLSz4U951hPu1TceYyXvBjv1y.2k/8IyK4hyDfFNoym',
    'USER',
    1
)
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    email = VALUES(email),
    password = VALUES(password),
    role = VALUES(role),
    team_id = VALUES(team_id);


-- ③ 上司：田中さん
INSERT INTO app_users (id, name, email, password, role, team_id)
VALUES (
    2,
    '田中',
    'tanaka@example.com',
    '$2a$10$F4FA6w28i1rLSz4U951hPu1TceYyXvBjv1y.2k/8IyK4hyDfFNoym',
    'MANAGER',
    1
)
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    email = VALUES(email),
    password = VALUES(password),
    role = VALUES(role),
    team_id = VALUES(team_id);
