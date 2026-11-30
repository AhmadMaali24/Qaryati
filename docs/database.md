# Qaryati database schema

The diagram reflects migrations V1–V8. PK marks primary keys and FK marks foreign keys.
Types are shown without size and precision modifiers.

```mermaid
erDiagram
    villages {
        bigint id PK
        varchar current_name
        varchar english_name
        text name_origin_explanation
        text name_origin_source
        varchar governorate
        varchar authority_type
        varchar authority_name
    }
    village_aliases {
        bigint id PK
        bigint village_id FK
        varchar name
        varchar name_type
        text source
    }
    village_geography {
        bigint village_id PK, FK
        decimal latitude
        decimal longitude
        varchar location_description
    }
    village_nearby_places {
        bigint village_id PK, FK
        int place_index PK
        varchar place_name
        varchar place_kind
    }
    population_records {
        bigint id PK
        bigint village_id FK
        int population
        int reference_year
        varchar source
        bigint version
    }
    village_history_overviews {
        bigint village_id PK, FK
        text overview_text
        text source_reference
    }
    village_heritage_items {
        bigint id PK
        bigint village_id FK
        varchar item_kind
        varchar title
        text description
        int event_year
        text source_reference
    }
    village_community_entries {
        bigint id PK
        bigint village_id FK
        varchar entry_type
        varchar name
        text description
        text source_reference
    }
    users {
        varchar username PK
        varchar password
        boolean enabled
    }
    authorities {
        varchar username PK, FK
        varchar authority PK
    }
    population_audit {
        bigint id PK
        bigint record_id FK
        timestamp changed_at
        varchar actor_username
        int previous_population
        int new_population
    }
    villages ||--o{ village_aliases : "village_id"
    villages ||--o| village_geography : "village_id"
    village_geography ||--o{ village_nearby_places : "village_id"
    villages ||--o{ population_records : "village_id"
    villages ||--o| village_history_overviews : "village_id"
    villages ||--o{ village_heritage_items : "village_id"
    villages ||--o{ village_community_entries : "village_id"
    users ||--o{ authorities : "username"
    population_records ||--o{ population_audit : "record_id"
```

- Geography and history overviews use the village ID as both primary and foreign key. Each village can have at most one row in each table.
- Nearby places are keyed by village ID and position in the geography record. Heritage and community entries use typed rows.
- Population records enforce uniqueness across village, reference year, and source. The audit table references the record and stores the actor username as a snapshot.
- Application authorities use a composite key on username and authority.
- The index on `(governorate, current_name, id)` supports governorate-filtered village listing. See the [index decision](adr/village-search-index.md).
