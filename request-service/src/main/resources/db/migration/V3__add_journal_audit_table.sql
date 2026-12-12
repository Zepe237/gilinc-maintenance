CREATE SEQUENCE request_audit_seq INCREMENT BY 50;

CREATE TABLE request_audit (
                               id           BIGINT    PRIMARY KEY,
                               request_id   BIGINT       NOT NULL REFERENCES request (id),
                               old_status   VARCHAR(30)  NOT NULL,
                               new_status   VARCHAR(30)  NOT NULL,
                               actor        VARCHAR(100) NOT NULL,
                               reason       VARCHAR(255),
                               occurred_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_request_audit_request_id ON request_audit (request_id);