import http from 'k6/http';
import { check } from 'k6';

export const options = {
	vus: 50,
	duration: '30s',
};

const PAGE = __ENV.PAGE || 0;

export default function () {
	const res = http.get(`http://localhost:8081/api/stores?page=${PAGE}&size=20`);
	check(res, { 'status 200': (r) => r.status === 200 });
}