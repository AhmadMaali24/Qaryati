INSERT INTO villages (current_name, governorate)
WITH RECURSIVE numbers (n) AS (
    SELECT 1
    UNION ALL
    SELECT n + 1 FROM numbers WHERE n < 1000
),
fixtures AS (
    SELECT
        CONCAT('K6 Village ', LPAD(n, 4, '0')) AS village_name,
        CONCAT('K6-District-', MOD(n - 1, 10)) AS district
    FROM numbers
)
SELECT f.village_name, f.district
FROM fixtures AS f
LEFT JOIN villages AS v ON v.current_name = f.village_name
WHERE v.id IS NULL;

SELECT governorate, COUNT(*) AS village_count
FROM villages
WHERE governorate LIKE 'K6-District-%'
GROUP BY governorate
ORDER BY governorate;