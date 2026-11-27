-- The official image creates this user and grants broad access before running init files.
REVOKE ALL PRIVILEGES, GRANT OPTION FROM 'qaryati_app'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON qaryati.villages TO 'qaryati_app'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON qaryati.village_aliases TO 'qaryati_app'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON qaryati.village_geography TO 'qaryati_app'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON qaryati.village_nearby_places TO 'qaryati_app'@'%';
GRANT SELECT, INSERT, UPDATE ON qaryati.population_records TO 'qaryati_app'@'%';
GRANT SELECT, INSERT ON qaryati.village_history_overviews TO 'qaryati_app'@'%';
GRANT SELECT, INSERT ON qaryati.village_heritage_items TO 'qaryati_app'@'%';
GRANT SELECT, INSERT ON qaryati.village_community_entries TO 'qaryati_app'@'%';
GRANT SELECT ON qaryati.users TO 'qaryati_app'@'%';
GRANT SELECT ON qaryati.authorities TO 'qaryati_app'@'%';
GRANT SELECT, INSERT ON qaryati.population_audit TO 'qaryati_app'@'%';
