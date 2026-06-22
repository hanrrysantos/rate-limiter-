import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
    stages: [
        { duration: '5s', target: 20 },
        { duration: '20s', target: 50 },
        { duration: '5s', target: 0 },
    ],
    thresholds: {
        http_req_failed: ['rate>=0'],
    },
};

export default function () {
    const url = 'http://localhost:8080/api/v1/public/data';
    const params = {
        headers: {
            'X-API-KEY': 'COLOQUE AQUI A API_KEY GERADA NA CRIACAO DO CLIENT',
        },
    };

    const res = http.get(url, params);

    check(res, {
        'status é 200 ou 429': (r) => r.status === 200 || r.status === 429,
    });

    sleep(0.01);
}