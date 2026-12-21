-- One sequence for both tables, so ids are unique across the whole hierarchy.
CREATE SEQUENCE notification_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE email_notification (
    id              BIGINT          PRIMARY KEY,
    version         BIGINT          NOT NULL,
    reader_id       BIGINT          NOT NULL REFERENCES reader (id),
    message         VARCHAR(500)    NOT NULL,
    created_on      DATE            NOT NULL,
    email_address   VARCHAR(255)    NOT NULL,
    subject         VARCHAR(255)    NOT NULL
);

CREATE TABLE sms_notification (
    id              BIGINT          PRIMARY KEY,
    version         BIGINT          NOT NULL,
    reader_id       BIGINT          NOT NULL REFERENCES reader (id),
    message         VARCHAR(500)    NOT NULL,
    created_on      DATE            NOT NULL,
    phone_number    VARCHAR(20)     NOT NULL
);