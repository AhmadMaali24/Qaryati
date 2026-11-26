CREATE TABLE villages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    current_name VARCHAR(200) NOT NULL,
    english_name VARCHAR(200),
    name_origin_explanation TEXT,
    name_origin_source TEXT,
    governorate VARCHAR(100),
    authority_type VARCHAR(30),
    authority_name VARCHAR(200),

    CONSTRAINT chk_village_current_name
        CHECK (CHAR_LENGTH(TRIM(current_name)) > 0),

    CONSTRAINT chk_village_name_origin
        CHECK (
            (name_origin_explanation IS NULL AND name_origin_source IS NULL)
            OR
            (name_origin_explanation IS NOT NULL AND name_origin_source IS NOT NULL
             AND CHAR_LENGTH(TRIM(name_origin_explanation)) > 0
             AND CHAR_LENGTH(TRIM(name_origin_source)) > 0)
        ),

    CONSTRAINT chk_village_governorate
        CHECK (governorate IS NULL OR CHAR_LENGTH(TRIM(governorate)) > 0),

    CONSTRAINT chk_village_authority
        CHECK (
            (authority_type IS NULL AND authority_name IS NULL)
            OR
            (governorate IS NOT NULL
             AND authority_type IS NOT NULL
             AND authority_type IN ('VILLAGE_COUNCIL', 'MUNICIPALITY')
             AND authority_name IS NOT NULL
             AND CHAR_LENGTH(TRIM(authority_name)) > 0)
        )
) DEFAULT CHARACTER SET utf8mb4;

CREATE TABLE village_aliases (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    village_id BIGINT NOT NULL,
    name VARCHAR(200) NOT NULL,
    name_type VARCHAR(30) NOT NULL,
    source TEXT,

    CONSTRAINT fk_alias_village
        FOREIGN KEY (village_id) REFERENCES villages(id),

    CONSTRAINT chk_alias_name
        CHECK (CHAR_LENGTH(TRIM(name)) > 0),

    CONSTRAINT chk_alias_type
        CHECK (name_type IN (
            'ALTERNATIVE_SPELLING',
            'TRANSLITERATION',
            'FORMER_NAME',
            'HISTORICAL_NAME'
        ))
) DEFAULT CHARACTER SET utf8mb4;