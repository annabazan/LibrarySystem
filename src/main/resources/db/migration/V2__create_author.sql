CREATE SEQUENCE author_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE author (
    id          BIGINT          PRIMARY KEY,
    version     BIGINT          NOT NULL,
    first_name  VARCHAR(255)    NOT NULL,
    last_name   VARCHAR(255)    NOT NULL
);

CREATE TABLE book_author (
    book_id     BIGINT  NOT NULL REFERENCES book (id),
    author_id   BIGINT  NOT NULL REFERENCES author (id),
    PRIMARY KEY (book_id, author_id)
);