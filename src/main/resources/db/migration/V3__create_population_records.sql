CREATE TABLE population_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    village_id BIGINT NOT NULL,
    population INT NOT NULL,
    reference_year INT NOT NULL,
    source VARCHAR(512) COLLATE utf8mb4_bin NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_population_village FOREIGN KEY (village_id) REFERENCES villages(id),
    CONSTRAINT uq_population_evidence UNIQUE (village_id, reference_year, source),
    CONSTRAINT chk_population_value CHECK (population >= 0),
    CONSTRAINT chk_population_year CHECK (reference_year > 0),
    CONSTRAINT chk_population_source CHECK (CHAR_LENGTH(TRIM(source)) > 0)
) DEFAULT CHARACTER SET utf8mb4;
