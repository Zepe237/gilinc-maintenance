ALTER TABLE request ADD COLUMN notify_at TIMESTAMPTZ;

CREATE INDEX idx_request_status_notify_at ON request (status, notify_at);