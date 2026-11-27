import http from 'k6/http';
import { check } from 'k6';

export const options = {
  vus: 3,
  duration: '30s',
  thresholds: {
    checks: ['rate==1'],
    http_req_failed: ['rate==0'],
  },
};

const url =
  'http://app:8080/api/v1/villages?governorate=K6-District-0&page=0&size=20';

export default function () {
  const response = http.get(url);

  check(response, {
    'returns 20 villages out of 100 matches': (r) => {
      if (r.status !== 200) return false;
      const page = r.json();
      return page.totalItems === 100 && page.items.length === 20;
    },
  });
}