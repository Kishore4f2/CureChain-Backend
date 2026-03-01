-- =============================================================
--  CureChain Database Schema
--  Database: curechain_db
--  Generated from JPA @Entity definitions
--  Run ONCE against an existing curechain_db that already
--  has the `users` table.
-- =============================================================

USE curechain_db;

-- ── 1. medical_records ───────────────────────────────────────
CREATE TABLE IF NOT EXISTS medical_records (
    id          BIGINT          NOT NULL AUTO_INCREMENT,
    patient_id  BIGINT          NOT NULL,
    ipfs_hash   VARCHAR(255)    NOT NULL,
    file_name   VARCHAR(255)    NOT NULL,
    description VARCHAR(1000),
    upload_date DATETIME(6)     NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_mr_patient
        FOREIGN KEY (patient_id) REFERENCES users (id)
        ON DELETE CASCADE
);

-- ── 2. access_requests ───────────────────────────────────────
CREATE TABLE IF NOT EXISTS access_requests (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    doctor_id    BIGINT       NOT NULL,
    patient_id   BIGINT       NOT NULL,
    status       VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    request_date DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_ar_doctor
        FOREIGN KEY (doctor_id)  REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_ar_patient
        FOREIGN KEY (patient_id) REFERENCES users (id) ON DELETE CASCADE
);

-- ── 3. refresh_tokens ────────────────────────────────────────
CREATE TABLE IF NOT EXISTS refresh_tokens (
    id          BIGINT        NOT NULL AUTO_INCREMENT,
    user_id     BIGINT        NOT NULL,
    token       VARCHAR(512)  NOT NULL,
    expiry_date DATETIME(6)   NOT NULL,
    revoked     BIT(1)        NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_rt_token (token),
    CONSTRAINT fk_rt_user
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

-- ── 4. audit_logs ────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS audit_logs (
    id          BIGINT        NOT NULL AUTO_INCREMENT,
    user_email  VARCHAR(255),
    action      VARCHAR(255),
    status      VARCHAR(255),
    details     VARCHAR(1000),
    timestamp   DATETIME(6),
    PRIMARY KEY (id)
);

-- ── 5. blockchain_transactions ───────────────────────────────
CREATE TABLE IF NOT EXISTS blockchain_transactions (
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    tx_hash       VARCHAR(66),
    patient_id    BIGINT      NOT NULL,
    doctor_id     BIGINT,
    action_type   VARCHAR(30) NOT NULL,
    status        VARCHAR(10) NOT NULL DEFAULT 'PENDING',
    error_message VARCHAR(500),
    timestamp     DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_bctx_patient
        FOREIGN KEY (patient_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_bctx_doctor
        FOREIGN KEY (doctor_id)  REFERENCES users (id) ON DELETE SET NULL,
    INDEX idx_bctx_patient (patient_id),
    INDEX idx_bctx_doctor  (doctor_id),
    INDEX idx_bctx_status  (status),
    INDEX idx_bctx_ts      (timestamp)
);

-- ── 6. smart_contract_metadata ───────────────────────────────
CREATE TABLE IF NOT EXISTS smart_contract_metadata (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    version          VARCHAR(20)  NOT NULL,
    contract_address VARCHAR(42)  NOT NULL,
    abi_json         TEXT,
    description      VARCHAR(500),
    active           BIT(1)       NOT NULL DEFAULT 0,
    deployed_at      DATETIME(6)  NOT NULL,
    deployed_by      VARCHAR(100),
    PRIMARY KEY (id),
    UNIQUE KEY uk_scm_version (version),
    INDEX idx_scm_active  (active),
    INDEX idx_scm_version (version)
);

-- =============================================================
--  Verify all tables were created
-- =============================================================
SHOW TABLES;
