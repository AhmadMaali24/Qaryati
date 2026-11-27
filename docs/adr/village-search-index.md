\# Index village search by governorate and display order



Status: Accepted



\## Context



The village listing endpoint filters by governorate and orders results by

current name, then ID. It also returns the total number of matching villages.



In our local test, 100 of 1,001 villages matched the selected governorate.

MySQL scanned all 1,001 rows and sorted the matches to return the first 20.

The count query also scanned all 1,001 rows.



\## Decision



Add a composite index on villages (governorate, current\_name, id) in migration

V8. The leading column supports the governorate filter. The remaining columns

match the API's display order, with ID breaking ties between equal names.



We considered indexing governorate alone. That would help locate matching

villages, but the database would still need to order them by current name and ID.



\## Consequences and evidence



EXPLAIN ANALYZE showed that MySQL read 20 index entries to return the first

page without a separate sort. The count query used the same index and examined

the 100 matching entries.



In one 30-second local k6 run per configuration, with three virtual users,

p95 response time fell from 15.47 ms to 5.81 ms. Throughput rose from

337.86 to 634.00 requests per second. Both runs had zero failed requests.



The index consumes storage and adds maintenance work when villages are inserted

or indexed fields change. This benchmark covers governorate-filtered listing.

Free-text and alias searches would need separate measurements.



\[Benchmark report](../../performance/benchmark-results.md)

