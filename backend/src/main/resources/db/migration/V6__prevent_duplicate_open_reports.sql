CREATE UNIQUE INDEX uq_reports_open_reporter_target
    ON reports(reporter_id, target_type, target_id)
    WHERE status = 'OPEN';
