\# Qaryati performance results



Tests ran locally with Docker Compose, MySQL, and k6.



\## Village search



Three virtual users queried the first 20 villages in one governorate for

30 seconds. The database contained 1,001 villages, including 100 matches.



| Metric | Before index | After index |

|---|---:|---:|

| Average response time | 8.57 ms | 4.48 ms |

| p95 response time | 15.47 ms | 5.81 ms |

| Requests per second | 337.86 | 634.00 |

| Failed requests | 0% | 0% |



EXPLAIN ANALYZE showed that the page query scanned 1,001 rows and sorted

the matches. With the index on (governorate, current\_name, id), MySQL

read 20 rows in order. The count query examined 100 matching index entries.

These figures come from one local run per configuration.



\## Authenticated population writes



Two virtual users completed 20 iterations. Each iteration fetched a CSRF

token and submitted one population record. All 20 records were created,

and all 40 HTTP requests succeeded.



POST latency averaged 420.42 ms, with a p95 of 713.62 ms. The complete

workflow sustained 2.53 successful creations per second.

