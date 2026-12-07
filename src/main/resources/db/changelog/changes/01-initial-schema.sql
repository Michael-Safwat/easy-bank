--liquibase formatted sql

--changeset mike:1
CREATE SEQUENCE IF NOT EXISTS customer_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE customer
(
    id   BIGINT PRIMARY KEY DEFAULT nextval('customer_seq'),
    name VARCHAR(255),
    nid  VARCHAR(255) NOT NULL UNIQUE
);
--rollback DROP TABLE customer; DROP SEQUENCE IF EXISTS customer_seq;

--changeset mike:2
CREATE SEQUENCE IF NOT EXISTS bank_card_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE bank_card
(
    id          BIGINT PRIMARY KEY DEFAULT nextval('bank_card_seq'),
    card_number VARCHAR(255) NOT NULL UNIQUE,
    card_name   VARCHAR(255),
    expiry_date DATE,
    cvv         VARCHAR(255),
    status      VARCHAR(255) NOT NULL,
    pin         VARCHAR(255),
    customer_id BIGINT,
    CONSTRAINT fk_bank_card_customer FOREIGN KEY (customer_id) REFERENCES customer (id)
);
--rollback DROP TABLE bank_card; DROP SEQUENCE IF EXISTS bank_card_seq;

--changeset mike:3
CREATE SEQUENCE IF NOT EXISTS bank_account_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE bank_account
(
    id             BIGINT PRIMARY KEY DEFAULT nextval('bank_account_seq'),
    account_number VARCHAR(255) NOT NULL UNIQUE,
    status         VARCHAR(255) NOT NULL,
    balance        NUMERIC(38, 2),
    customer_id    BIGINT,
    bank_card_id   BIGINT UNIQUE,
    CONSTRAINT fk_bank_account_customer FOREIGN KEY (customer_id) REFERENCES customer (id),
    CONSTRAINT fk_bank_account_card FOREIGN KEY (bank_card_id) REFERENCES bank_card (id)
);
--rollback DROP TABLE bank_account; DROP SEQUENCE IF EXISTS bank_account_seq;
