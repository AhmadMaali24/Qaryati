CREATE TABLE village_geography (
    village_id BIGINT PRIMARY KEY,
    latitude DECIMAL(9,6) NOT NULL,
    longitude DECIMAL(9,6) NOT NULL,
    location_description VARCHAR(1000) NOT NULL,
    CONSTRAINT fk_geography_village FOREIGN KEY (village_id) REFERENCES villages(id),
    CONSTRAINT chk_geography_latitude CHECK (latitude BETWEEN -90 AND 90),
    CONSTRAINT chk_geography_longitude CHECK (longitude BETWEEN -180 AND 180),
    CONSTRAINT chk_geography_description CHECK (CHAR_LENGTH(TRIM(location_description)) > 0)
) DEFAULT CHARACTER SET utf8mb4;

CREATE TABLE village_nearby_places (
    village_id BIGINT NOT NULL,
    place_index INT NOT NULL,
    place_name VARCHAR(200) NOT NULL,
    place_kind VARCHAR(20) NOT NULL,
    PRIMARY KEY (village_id, place_index),
    CONSTRAINT fk_nearby_geography FOREIGN KEY (village_id) REFERENCES village_geography(village_id),
    CONSTRAINT chk_nearby_name CHECK (CHAR_LENGTH(TRIM(place_name)) > 0),
    CONSTRAINT chk_nearby_kind CHECK (place_kind IN ('VILLAGE', 'CITY'))
) DEFAULT CHARACTER SET utf8mb4;
