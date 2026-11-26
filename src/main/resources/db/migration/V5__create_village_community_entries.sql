CREATE TABLE village_community_entries (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    village_id BIGINT NOT NULL,
    entry_type VARCHAR(32) NOT NULL,
    name VARCHAR(200) NOT NULL,
    description TEXT,
    source_reference TEXT,
    INDEX idx_community_village_name (village_id, name, id),
    CONSTRAINT fk_community_village FOREIGN KEY (village_id) REFERENCES villages(id),
    CONSTRAINT chk_community_name CHECK (CHAR_LENGTH(TRIM(name)) > 0),
    CONSTRAINT chk_community_type CHECK (entry_type IN (
        'CROP', 'AGRICULTURAL_PRODUCT', 'CRAFT', 'INDUSTRY', 'OTHER_ECONOMIC_ACTIVITY',
        'SCHOOL', 'CLINIC', 'LIBRARY', 'COMMUNITY_CENTER', 'PARK', 'SPORTS_FACILITY',
        'OTHER_PUBLIC_FACILITY'
    ))
) DEFAULT CHARACTER SET utf8mb4;
