CREATE TABLE IF NOT EXISTS unemployment_rate (
    id           BIGSERIAL PRIMARY KEY,
    country_code VARCHAR(20)  NOT NULL,
    country_name VARCHAR(100) NOT NULL,
    sex          VARCHAR(20)  NOT NULL,
    year         INT          NOT NULL,
    rate         NUMERIC(6, 2) NOT NULL,
    mode         VARCHAR(20)  NOT NULL,
    imported_at  TIMESTAMP    NOT NULL
);
