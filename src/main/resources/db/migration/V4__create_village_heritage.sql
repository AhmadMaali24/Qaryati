CREATE TABLE village_history_overviews (
    village_id BIGINT PRIMARY KEY,
    overview_text TEXT NOT NULL,
    source_reference TEXT,
    CONSTRAINT fk_overview_village FOREIGN KEY (village_id) REFERENCES villages(id),
    CONSTRAINT chk_overview_text CHECK (CHAR_LENGTH(TRIM(overview_text)) > 0)
) DEFAULT CHARACTER SET utf8mb4;

CREATE TABLE village_heritage_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    village_id BIGINT NOT NULL,
    item_kind VARCHAR(32) NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    event_year INT,
    source_reference TEXT,
    INDEX idx_heritage_village_id (village_id, id),
    CONSTRAINT fk_heritage_village FOREIGN KEY (village_id) REFERENCES villages(id),
    CONSTRAINT chk_heritage_title CHECK (CHAR_LENGTH(TRIM(title)) > 0),
    CONSTRAINT chk_heritage_description CHECK (CHAR_LENGTH(TRIM(description)) > 0),
    CONSTRAINT chk_heritage_kind CHECK (item_kind IN (
        'HISTORICAL_EVENT', 'HERITAGE_SITE', 'ARCHAEOLOGICAL_SITE', 'TRADITIONAL_BUILDING',
        'SPRING', 'RELIGIOUS_SITE', 'VIEWPOINT', 'OTHER_LANDMARK',
        'CRAFT', 'FOOD', 'AGRICULTURAL_TRADITION', 'OTHER_TRADITION'
    )),
    CONSTRAINT chk_heritage_event_year CHECK (
        event_year IS NULL OR (item_kind = 'HISTORICAL_EVENT' AND event_year <> 0)
    )
) DEFAULT CHARACTER SET utf8mb4;
