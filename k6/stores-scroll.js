import http from 'k6/http';
import { check } from 'k6';

export const options = {
	vus: 50,
	duration: '30s',
};

const LAST_ID = __ENV.LAST_ID;

export default function () {
	const query = LAST_ID ? `lastId=${LAST_ID}&size=20` : 'size=20';
	const res = http.get(`http://localhost:8081/api/stores/scroll?${query}`);
	check(res, { 'status 200': (r) => r.status === 200 });
}