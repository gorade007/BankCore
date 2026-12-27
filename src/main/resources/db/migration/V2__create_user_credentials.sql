CREATE TABLE user_credentials (

                                  id BIGSERIAL PRIMARY KEY,

                                  customer_id BIGINT NOT NULL UNIQUE,

                                  password_hash VARCHAR(255) NOT NULL,

                                  role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',

                                  enabled BOOLEAN NOT NULL DEFAULT TRUE,

                                  created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                  CONSTRAINT fk_credentials_customer
                                      FOREIGN KEY (customer_id)
                                          REFERENCES customers(id),

                                  CONSTRAINT chk_credentials_role
                                      CHECK (role IN ('CUSTOMER', 'ADMIN'))
);