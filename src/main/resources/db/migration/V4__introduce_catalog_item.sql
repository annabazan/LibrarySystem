-- Book ids now come from the sequence shared by the whole hierarchy.
ALTER SEQUENCE book_seq RENAME TO catalog_item_seq;

CREATE TABLE catalog_item (
    id                  BIGINT          PRIMARY KEY,
    version             BIGINT          NOT NULL,
    title               VARCHAR(255)    NOT NULL,
    publication_year    INTEGER
);

-- Move the common columns of existing books to the parent table.
INSERT INTO catalog_item (id, version, title, publication_year)
SELECT id, version, title, publication_year FROM book;

ALTER TABLE book
    DROP COLUMN version,
    DROP COLUMN title,
    DROP COLUMN publication_year,
    ADD CONSTRAINT fk_book_catalog_item FOREIGN KEY (id) REFERENCES catalog_item (id);

CREATE TABLE magazine (
    id              BIGINT      PRIMARY KEY REFERENCES catalog_item (id),
    issn            VARCHAR(9)  NOT NULL,
    issue_number    INTEGER     NOT NULL,
    UNIQUE (issn, issue_number)
);