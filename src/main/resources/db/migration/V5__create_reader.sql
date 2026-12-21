CREATE SEQUENCE reader_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE reader (
    id              BIGINT          PRIMARY KEY,
    version         BIGINT          NOT NULL,
    reader_type     VARCHAR(20)     NOT NULL,
    card_number     VARCHAR(50)     NOT NULL UNIQUE,
    first_name      VARCHAR(255)    NOT NULL,
    last_name       VARCHAR(255)    NOT NULL,
    email           VARCHAR(255)    NOT NULL,
    student_number  VARCHAR(20),
    CONSTRAINT chk_student_number
        CHECK (reader_type <> 'STUDENT' OR student_number IS NOT NULL)
);