# Retrieve terrain elevation on demand

## Context

Qaryati stores a village's coordinates. Terrain elevation is a derived estimate at that point.
Village information must remain readable during external service outages.

## Decision

Expose a public GET at `/api/v1/villages/{id}/elevation`. Query only the coordinates, then
call Open-Meteo through the ElevationProvider interface. The successful response includes
the village ID, meters of elevation and attribution to Open-Meteo and Copernicus DEM GLO-90.
Zero and negative elevations are valid. A village with no stored coordinates, or an unknown ID,
returns 404 without an upstream call.

Cache successful readings by latitude and longitude for 24 hours with at most 1024 entries.
Coordinates that change use a different key. Allow one new outbound lookup every ten seconds
per application instance. Serve cache hits during this interval. A cold request during a
cooldown receives 503 and a Retry-After header. The single-instance policy is suitable for
the course deployment. Multiple replicas sharing an IP would need a shared budget and cache.

Bound connection establishment to two seconds and the complete call to three seconds.
There is no application-level automatic retry: extra requests consume quota and make a caller
wait longer. Upstream 429 and 503 activate a provider-wide cooldown, respecting Retry-After
when available and otherwise using a one-minute fallback. Failures do not enter the success
cache. Timeouts return 504. Connection failures return 503; unexpected provider responses
return 502. Other Qaryati endpoints do not depend on the elevation service.

## Alternatives and consequences

Adding the call to the main geography response would also delay reads that only need stored
coordinates. Persisting the estimate would require tracking which coordinates and model produced
the saved value. An independent endpoint and a short-lived cache keep the geographic record
usable offline. Cold requests can be throttled while popular coordinates remain inexpensive.

The educational deployment uses the free non-commercial API. The model has 90-meter spatial
resolution. The result is an estimate at a coordinate, not a surveyed height for an entire village.

- Open-Meteo elevation documentation: https://open-meteo.com/en/docs/elevation-api
- Copernicus DEM source: https://doi.org/10.5270/ESA-c5d3d65
- Free API terms and limits: https://open-meteo.com/en/terms
