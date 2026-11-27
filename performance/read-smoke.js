import http from 'k6/http';
import { check } from 'k6';

export const options = {
  vus: 1,
  iterations: 10,
  thresholds: {
    checks: ['rate==1'],
    http_req_failed: ['rate==0'],
  },
};

export default function () {
  const response = http.get('http://app:8080/api/v1/villages/1');

  check(response, {
    'village 1 is returned': (r) => r.status === 200 && r.json('id') === 1,
  });
}