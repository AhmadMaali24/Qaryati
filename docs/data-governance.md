\# Data access, provenance, and audit



\## API permissions



| Operation | Access |

| --- | --- |

| Read village information | Public |

| Fetch a CSRF token | Authenticated user |

| Create a population record or correct its count | `ROLE\_EDITOR` with valid authentication and CSRF |

| Verify or delete village information | No HTTP operation is exposed |



\## Population evidence



A population record requires a nonnegative count, a positive reference year,

and a source. The database enforces uniqueness across village, reference year,

and source. Different sources can supply different counts for the same year,

and the API can return both records.



A correction updates the count and preserves the original year and source.

Optimistic locking detects conflicting updates to the same record. The API

returns HTTP 409 when it detects a concurrent update.



\## Audit coverage



Creating a population record or changing its count adds an audit entry in

the same transaction. The entry records the population record ID, timestamp,

actor, previous count, and new count. Repeating the same count adds no

correction entry.



The audit covers population changes made through the application. Direct SQL

changes and changes to other village data are outside its coverage.

