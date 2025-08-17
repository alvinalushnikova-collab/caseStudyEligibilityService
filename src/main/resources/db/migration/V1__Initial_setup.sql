CREATE TABLE eligibility_case
(
    id             BIGINT PRIMARY KEY,
    client_id      TEXT      NOT NULL,
    created        TIMESTAMP NOT NULL,
    eligible       BOOLEAN NOT NULL,
    reasons        TEXT,
    correlation_id TEXT      NOT NULL
);
CREATE SEQUENCE IF NOT EXISTS eligibility_case_seq
    INCREMENT BY 1;