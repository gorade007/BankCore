-- ==========================================
-- BANKCORE INITIAL SCHEMA
-- ==========================================

-- ==========================================
-- CUSTOMERS
-- ==========================================

CREATE TABLE customers (

                           id BIGSERIAL PRIMARY KEY,

                           customer_id VARCHAR(50) NOT NULL UNIQUE,

                           first_name VARCHAR(100) NOT NULL,

                           last_name VARCHAR(100) NOT NULL,

                           email VARCHAR(255) NOT NULL UNIQUE,

                           phone_number VARCHAR(50),

                           status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

                           created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                           updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                           CONSTRAINT chk_customer_status
                               CHECK (status IN ('ACTIVE', 'INACTIVE', 'BLOCKED'))

);

-- ==========================================
-- ACCOUNTS
-- ==========================================

CREATE TABLE accounts (

                          id BIGSERIAL PRIMARY KEY,

                          account_number VARCHAR(50) NOT NULL UNIQUE,

                          customer_id BIGINT NOT NULL,

                          account_type VARCHAR(20) NOT NULL,

                          currency VARCHAR(3) NOT NULL DEFAULT 'INR',

                          balance NUMERIC(19,4) NOT NULL DEFAULT 0,

                          status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

                          created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                          updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                          CONSTRAINT fk_account_customer
                              FOREIGN KEY (customer_id)
                                  REFERENCES customers(id),

                          CONSTRAINT chk_account_balance_nonnegative
                              CHECK (balance >= 0),

                          CONSTRAINT chk_account_type
                              CHECK (account_type IN ('SAVINGS', 'CHECKING')),

                          CONSTRAINT chk_account_status
                              CHECK (status IN ('ACTIVE', 'FROZEN', 'CLOSED'))

);

-- ==========================================
-- TRANSACTIONS
-- ==========================================

CREATE TABLE transactions (

                              id BIGSERIAL PRIMARY KEY,

                              transaction_reference VARCHAR(100) NOT NULL UNIQUE,

                              source_account_id BIGINT,

                              destination_account_id BIGINT,

                              amount NUMERIC(19,4) NOT NULL,

                              currency VARCHAR(3) NOT NULL DEFAULT 'INR',

                              transaction_type VARCHAR(20) NOT NULL,

                              status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

                              description VARCHAR(255),

                              created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                              updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                              CONSTRAINT fk_transaction_source
                                  FOREIGN KEY (source_account_id)
                                      REFERENCES accounts(id),

                              CONSTRAINT fk_transaction_destination
                                  FOREIGN KEY (destination_account_id)
                                      REFERENCES accounts(id),

                              CONSTRAINT chk_transaction_amount_positive
                                  CHECK (amount > 0),

                              CONSTRAINT chk_transaction_type
                                  CHECK (
                                      transaction_type IN (
                                                           'DEPOSIT',
                                                           'WITHDRAWAL',
                                                           'TRANSFER'
                                          )
                                      ),

                              CONSTRAINT chk_transaction_status
                                  CHECK (
                                      status IN (
                                                 'PENDING',
                                                 'COMPLETED',
                                                 'FAILED',
                                                 'REVERSED'
                                          )
                                      ),

                              CONSTRAINT chk_transaction_accounts
                                  CHECK (
                                      (
                                          transaction_type = 'TRANSFER'
                                              AND source_account_id IS NOT NULL
                                              AND destination_account_id IS NOT NULL
                                              AND source_account_id <> destination_account_id
                                          )
                                          OR
                                      (
                                          transaction_type = 'DEPOSIT'
                                              AND source_account_id IS NULL
                                              AND destination_account_id IS NOT NULL
                                          )
                                          OR
                                      (
                                          transaction_type = 'WITHDRAWAL'
                                              AND source_account_id IS NOT NULL
                                              AND destination_account_id IS NULL
                                          )
                                      )

);

-- ==========================================
-- INDEXES
-- ==========================================

CREATE INDEX idx_accounts_customer_id
    ON accounts(customer_id);

CREATE INDEX idx_transactions_source_account
    ON transactions(source_account_id);

CREATE INDEX idx_transactions_destination_account
    ON transactions(destination_account_id);

CREATE INDEX idx_transactions_created_at
    ON transactions(created_at);