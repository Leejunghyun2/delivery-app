import http from 'k6/http';

const BASE_URL = 'http://localhost:8081';

export const options = {
	vus: 1,
	iterations: 20,
};

function uuid() {
	return 'xxxxxxxx-xxxx-4xxx-8xxx-xxxxxxxxxxxx'.replace(/x/g,
		() => Math.floor(Math.random() * 16).toString(16));
}

function login(email) {
	const res = http.post(`${BASE_URL}/api/auth/login`,
		JSON.stringify({ email: email, password: 'password123' }),
		{ headers: { 'Content-Type': 'application/json' } });
	return res.json('accessToken');
}

function headers(token) {
	return {
		'Content-Type': 'application/json',
		'Authorization': `Bearer ${token}`,
	};
}

export function setup() {
	return {
		customer: login('test@example.com'),
		owner: login('owner@example.com'),
	};
}

export default function (tokens) {
	const created = http.post(`${BASE_URL}/api/orders`,
		JSON.stringify({ storeId: 1, items: [{ menuId: 2, quantity: 1 }] }),
		{ headers: Object.assign(headers(tokens.customer), { 'Idempotency-Key': uuid() }) });
	const url = `${BASE_URL}/api/orders/${created.json('id')}`;

	const [cancel, accept] = http.batch([
		{ method: 'POST', url: `${url}/cancel`, params: { headers: headers(tokens.customer) } },
		{ method: 'PATCH', url: `${url}/status`, body: JSON.stringify({ status: 'ACCEPTED' }),
			params: { headers: headers(tokens.owner) } },
	]);

	const saved = http.get(url, { headers: headers(tokens.customer) }).json('status');
	const mark = cancel.status === 200 && accept.status === 200 ? '  <-- 둘 다 성공' : '';
	console.log(`cancel=${cancel.status} accept=${accept.status} DB=${saved}${mark}`);
}