--liquibase formatted sql

--changeset pranav:1 labels:init
CREATE TABLE wallets (
    id                  BIGSERIAL PRIMARY KEY,
    external_id         UUID NOT NULL DEFAULT gen_random_uuid(),
    wallet_index        INT UNIQUE,
    status              VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    network             VARCHAR(16) NOT NULL DEFAULT 'REGTEST',
    descriptor          TEXT,
    next_receive_index  INT NOT NULL DEFAULT 1,
    next_change_index   INT NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

--changeset pranav:2
CREATE TABLE cosigners (
    id              BIGSERIAL PRIMARY KEY,
    wallet_id       BIGINT NOT NULL REFERENCES wallets(id),
    role            VARCHAR(16) NOT NULL,
    xpub            VARCHAR(200) NOT NULL,
    derivation_path VARCHAR(100),
    UNIQUE (wallet_id, role)
);

--changeset pranav:3
CREATE TABLE derived_addresses (
    id              BIGSERIAL PRIMARY KEY,
    wallet_id       BIGINT NOT NULL REFERENCES wallets(id),
    address         VARCHAR(100) NOT NULL UNIQUE,
    redeem_script   TEXT NOT NULL,
    witness_script  TEXT NOT NULL,
    change          BOOLEAN NOT NULL DEFAULT FALSE,
    address_index   INT NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (wallet_id, change, address_index)
);
