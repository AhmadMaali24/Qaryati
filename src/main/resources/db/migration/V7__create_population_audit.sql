CREATE TABLE population_audit (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    record_id BIGINT NOT NULL,
    changed_at TIMESTAMP(6) NOT NULL,
    actor_username VARCHAR(50),
    previous_population INT,
    new_population INT NOT NULL,
    INDEX idx_population_audit_record (record_id, id),
    CONSTRAINT fk_population_audit_record FOREIGN KEY (record_id) REFERENCES population_records(id),
    CONSTRAINT chk_population_audit_values CHECK (
        new_population >= 0 AND (previous_population IS NULL OR previous_population >= 0)
    )
) DEFAULT CHARACTER SET utf8mb4;
