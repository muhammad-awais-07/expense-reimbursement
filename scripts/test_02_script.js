import http from 'k6/http';
import { check, fail } from 'k6';

export const options = {
    vus: 10,
    duration: '1m'
};

const BASE = 'http://localhost:8080';
const TARGET_URL = `${BASE}/api/v1/employees/all/5`;

export default function (data) {
    const res = http.get(TARGET_URL, {
        cookies: { SESSION: "" },
        redirects: 0,
    });
    check(res, {
        'status is 200': (r) => r.status === 200,
        'not redirected': (r) => r.status < 300 || r.status >= 400,
        'response time < 500ms': (r) => r.timings.duration < 500,
    });
}