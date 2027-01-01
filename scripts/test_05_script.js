import http from 'k6/http';
import { check, sleep } from 'k6';

const FIRST_NAMES = ['Ali', 'Sara', 'Omar', 'Zainab', 'Bilal', 'Hina', 'Usman', 'Ayesha'];
const LAST_NAMES = ['Khan', 'Ahmed', 'Raza', 'Malik', 'Iqbal', 'Siddiqui', 'Tariq', 'Shah'];

function randomItem(arr) {
    return arr[Math.floor(Math.random() * arr.length)];
}

export const options = {
    stages: [
        {duration: "30s", target: 50},
        {duration: "1m", target: 100},
        {duration: "2m", target: 100},
        {duration: "1m", target: 500},
        {duration: "1m", target: 50},
        {duration: "30s", target: 10}
    ],
    thresholds: {
        http_req_failed: ['rate<0.01'],
        http_req_duration: ['p(95)<500'],
    },
};

export default function () {
    const firstName = randomItem(FIRST_NAMES);
    const lastName = randomItem(LAST_NAMES);
    const uniqueSuffix = `${__VU}_${__ITER}_${Date.now()}`;
    const email = `${firstName.toLowerCase()}.${lastName.toLowerCase()}.${uniqueSuffix}@example.com`;

    const payload = JSON.stringify({
        firstName,
        lastName,
        email,
        employeeRole: 'EMPLOYEE',
        departmentId: 5,
        managerId: 4,
    });

    const params = {
        headers: {
            'Content-Type': 'application/json',
        },
    };

    const res = http.post('http://localhost:8080/api/v1/employees/create', payload, params);

    check(res, {
        'status is 200 or 201': (r) => r.status === 200 || r.status === 201,
        'response time < 500ms': (r) => r.timings.duration < 500,
    });
}