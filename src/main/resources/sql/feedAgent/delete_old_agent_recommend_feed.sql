DELETE FROM logs
WHERE created_at < CURRENT_DATE - (/*elapsedDays*/30 * INTERVAL '1 days')
