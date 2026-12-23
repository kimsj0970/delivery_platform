-- 부하 테스트용 라이더 10,000명 (loadrider1@test.com ~ loadrider10000@test.com, 비밀번호 password1)
-- member-server가 뜬 뒤 실행한다. member-server는 ddl-auto: create라 재시작하면 지워지므로 다시 실행해야 한다.
-- 여러 번 실행해도 이미 있는 이메일은 건너뛴다.
USE member_db;

SET SESSION cte_max_recursion_depth = 10000;
SET @pw = '$2a$10$HSFNQkp5VM96IjMvrz2cvOcbinLBDWjy8UzoSDp6yhrnqmfdodH8.';
SET @sys = UUID_TO_BIN('00000000-0000-0000-0000-000000000000');

INSERT IGNORE INTO p_member (id, email, password, role, latitude, longitude, created_at, updated_at, created_by, updated_by)
WITH RECURSIVE seq (n) AS (
    SELECT 1
    UNION ALL
    SELECT n + 1 FROM seq WHERE n < 10000
)
SELECT UUID_TO_BIN(UUID()), CONCAT('loadrider', n, '@test.com'), @pw, 'RIDER', 37.5, 127.03, NOW(6), NOW(6), @sys, @sys
FROM seq;

SELECT COUNT(*) AS load_riders FROM p_member WHERE email LIKE 'loadrider%';
