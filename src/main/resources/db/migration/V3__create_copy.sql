CREATE SEQUENCE copy_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE copy (
    id              BIGINT          PRIMARY KEY,
    version         BIGINT          NOT NULL,
    inventory_code  VARCHAR(50)     NOT NULL UNIQUE,
    book_id         BIGINT          NOT NULL REFERENCES book (id)
);

CREATE INDEX idx_copy_book_id ON copy (book_id);