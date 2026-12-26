-- Fee of each overdue loan, saved by the nightly job. One row per loan.
CREATE TABLE loan_fee (
    loan_id         BIGINT          PRIMARY KEY REFERENCES loan (id) ON DELETE CASCADE,
    days_overdue    INTEGER         NOT NULL CHECK (days_overdue > 0),
    amount          NUMERIC(10, 2)  NOT NULL,
    currency        VARCHAR(3)      NOT NULL,
    calculated_on   DATE            NOT NULL
);