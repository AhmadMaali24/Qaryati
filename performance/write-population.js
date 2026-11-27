import http from 'k6/http';
import encoding from 'k6/encoding';
import { check } from 'k6';
import { Counter, Trend } from 'k6/metrics';

const writeTime = new Trend('population_write_duration', true);
const created = new Counter('population_records_created');

export const options = {
  vus: 2,
  iterations: 20,
  thresholds: {
    checks: ['rate==1'],
    http_req_failed: ['rate==0'],
    population_records_created: ['count==20'],
  },
};

const api = 'http://app:8080/api/v1';
const villageId = 1;

export default function () {
  const headers = {
    Authorization: `Basic ${encoding.b64encode(`editor:${__ENV.EDITOR_PASSWORD}`)}`,
  };

  const auth = http.get(`${api}/auth/csrf`, { headers });
  const csrf = auth.status === 200 ? auth.json() : null;

  if (!check(csrf, {
    'received CSRF token': (value) => Boolean(value && value.headerName && value.token),
  })) return;

  const record = {
    population: 1250,
    referenceYear: 2020,
    source: `k6-${__ENV.RUN_ID}-${__VU}-${__ITER}`,
  };

  const response = http.post(
    `${api}/villages/${villageId}/population`,
    JSON.stringify(record),
    {
      headers: {
        ...headers,
        'Content-Type': 'application/json',
        [csrf.headerName]: csrf.token,
      },
    }
  );

  writeTime.add(response.timings.duration);

  const saved = check(response, {
    'created record for village 1': (r) =>
      r.status === 201 && r.json('id') > 0 && r.json('villageId') === villageId,
  });
  created.add(saved ? 1 : 0);
}