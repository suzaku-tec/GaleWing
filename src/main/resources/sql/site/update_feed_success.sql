UPDATE site SET
feedupdatedate=SYSDATE
, last_error_code=NULL
, last_error_at=NULL
, consecutive_failures=0
WHERE "uuid"=/*uuid*/'688d3686-b31a-487f-a483-f4bf49d6463c';