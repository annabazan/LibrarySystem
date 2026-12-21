CREATE SEQUENCE loan_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE loan (
    id              BIGINT      PRIMARY KEY,
    version         BIGINT      NOT NULL,
    copy_id         BIGINT      NOT NULL REFERENCES copy (id),
    reader_id       BIGINT      NOT NULL REFERENCES reader (id),
    start_date      DATE        NOT NULL,
    end_date        DATE        NOT NULL,
    returned_on     DATE,
    renewal_count   INTEGER     NOT NULL,
    CHECK (end_date >= start_date)
);

CREATE INDEX idx_loan_reader_id ON loan (reader_id);

-- A copy can have many past loans, but only one active loan.
CREATE UNIQUE INDEX uq_loan_active_copy ON loan (copy_id) WHERE returned_on IS NULL;