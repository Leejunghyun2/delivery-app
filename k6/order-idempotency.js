import http from 'k6/http';

const BASE_URL = 'http://localhost:8081';

export const options = {
	vus: 1,
	iterations: 1,
	batch: 10,
	batchPerHost: 10,
};

function uuid() {
	return 'xxxxxxxx-xxxx-4xxx-8xxx-xxxxxxxxxxxx'.replace(/x/g,
		() => Math.floor(Math.random() * 16).toString(16));
}

export default function () {
	const login = http.post(`${BASE_URL}/api/auth/login`,
		JSON.stringify({ email: 'test@example.com', password: 'password123' }),
		{ headers: { 'Content-Type': 'application/json' } });

	const request = {
		method: 'POST',
		url: `${BASE_URL}/api/orders`,
		body: JSON.stringify({ storeId: 1, items: [{ menuId: 2, quantity: 1 }] }),
		params: {
			headers: {
				'Content-Type': 'application/json',
				'Authorization': `Bearer ${login.json('accessToken')}`,
				'Idempotency-Key': uuid(),
			},
		},
	};

	const responses = http.batch(Array(10).fill(request));
	responses.forEach((r) => console.log(`status=${r.status} id=${r.json('id')}`));
}