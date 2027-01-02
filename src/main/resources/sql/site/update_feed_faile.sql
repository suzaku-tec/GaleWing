UPDATE site SET
last_error_code=/*errorCode*/'500'
, last_error_at=CURRENT_TIMESTAMP
, consecutive_failures=consecutive_failures+1
WHERE "uuid"=/*uuid*/'688d3686-b31a-487f-a483-f4bf49d6463c';