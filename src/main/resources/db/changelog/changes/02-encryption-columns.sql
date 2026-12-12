--liquibase formatted sql

--changeset mike:4
ALTER TABLE bank_card
    DROP CONSTRAINT IF EXISTS bank_card_card_number_key,
    ALTER COLUMN cvv SET NOT NULL,
    ADD COLUMN card_number_hash VARCHAR(64) NOT NULL UNIQUE DEFAULT gen_random_uuid()::text,
    ADD COLUMN last_four_digits VARCHAR(4) NOT NULL DEFAULT '0000';
--rollback ALTER TABLE bank_card DROP COLUMN IF EXISTS last_four_digits, DROP COLUMN IF EXISTS card_number_hash, ALTER COLUMN cvv DROP NOT NULL, ADD CONSTRAINT bank_card_card_number_key UNIQUE (card_number);

--changeset mike:5
ALTER TABLE bank_card
    ALTER COLUMN card_number_hash DROP DEFAULT,
    ALTER COLUMN last_four_digits DROP DEFAULT;
--rollback ALTER TABLE bank_card ALTER COLUMN card_number_hash SET DEFAULT gen_random_uuid()::text, ALTER COLUMN last_four_digits SET DEFAULT '0000';
