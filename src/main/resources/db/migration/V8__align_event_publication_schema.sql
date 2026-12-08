ALTER TABLE event_publication
    ADD COLUMN IF NOT EXISTS status VARCHAR(20);

ALTER TABLE event_publication
    ADD COLUMN IF NOT EXISTS completion_attempts INTEGER DEFAULT 0;

ALTER TABLE event_publication
    ADD COLUMN IF NOT EXISTS last_resubmission_date TIMESTAMP;