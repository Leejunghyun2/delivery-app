import http from 'k6/http';
import { check } from 'k6';
import exec from 'k6/execution';
import { Counter } from 'k6/metrics';

const BASE_URL = 'http://localhost:8081';
const COUPON_ID = __ENV.COUPON_ID;
const MODE = __ENV.MODE || 'lock';
const START_USER_ID = Number(__ENV.START_USER_ID || 21);

const issued = new Counter('coupon_issued');
const soldOut = new Counter('coupon_sold_out');

http.setResponseCallback(http.expectedStatuses(201, 409));

export const options = {
  scenarios: {
    issue: {
      executor: 'shared-iterations',
      vus: 100,
      iterations: 10000,
      maxDuration: '2m',
    },
  },
};

export default function () {
  const userId = START_USER_ID + exec.scenario.iterationInTest;
  const path = MODE === 'redis' ? '/issue/redis' : '/issue';

  const res = http.post(
    `${BASE_URL}/api/coupons/${COUPON_ID}${path}`,
    JSON.stringify({ userId: userId }),
    { headers: { 'Content-Type': 'application/json' } }
  );

  if (res.status === 201) issued.add(1);
  if (res.status === 409) soldOut.add(1);

  check(res, {
    'issued or sold out': (r) => r.status === 201 || r.status === 409,
  });
}