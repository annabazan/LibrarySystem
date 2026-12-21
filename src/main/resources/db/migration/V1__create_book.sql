CREATE SEQUENCE book_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE book (
    id          BIGINT          PRIMARY KEY,
    version     BIGINT          NOT NULL,
    title       VARCHAR(255)    NOT NULL,
    isbn        VARCHAR(255)    NOT NULL UNIQUE,
    publication_year    INTEGER
);

