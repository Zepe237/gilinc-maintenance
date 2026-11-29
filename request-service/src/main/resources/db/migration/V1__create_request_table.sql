CREATE SEQUENCE request_reference_seq START WITH 1 INCREMENT BY 1;

CREATE TABLE request (
                         id           BIGSERIAL PRIMARY KEY,
                         reference    VARCHAR(20)  NOT NULL UNIQUE,
                         tenant_id    UUID         NOT NULL,
                         location_id  UUID         NOT NULL,
                         appliance_id UUID,
                         description  TEXT         NOT NULL,
                         photo_url    VARCHAR(500),
                         status       VARCHAR(30)  NOT NULL,
                         created_at   TIMESTAMPTZ  NOT NULL
);