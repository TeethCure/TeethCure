import http from 'k6/http';
import {check, sleep} from 'k6';
import {CONFIG} from '../common/config.js';

export const options = {
  // 💡 DB 락(Lock)이나 병목을 방지하기 위해 1명의 가상 유저(VU)가 순차적으로 실행합니다.
  vus: 1,
  // 정확히 100번만 실행하고 스크립트를 종료합니다.
  iterations: 100,
};

export default function () {
  // __ITER는 0부터 시작하므로 +1을 해줍니다. (1 ~ 100)
  const currentId = __ITER + 1;
  const url = `${CONFIG.BASE_URL}/api/accounts/signup`;

  // 서연 님이 알려주신 바디 형식에 맞게 데이터 세팅
  const payload = JSON.stringify({
    userId: `test${currentId}`,
    password: "password1!@"
  });

  const params = {
    headers: {
      'Content-Type': 'application/json',
    },
  };

  const res = http.post(url, payload, params);

  // 200(OK) 또는 201(Created) 응답이 왔는지 검증
  check(res, {
    'signup status is 200 or 201': (r) => r.status === 200 || r.status === 201,
  });

  if (res.status !== 200 && res.status !== 201) {
    console.log(
        `❌ [회원가입 실패] User: test_user_${currentId}, Status: ${res.status}, Body: ${res.body}`);
  } else {
    console.log(`✅ [회원가입 성공] User: test_user_${currentId} 생성 완료!`);
  }

  // EC2 서버가 너무 많은 회원가입 요청에 뻗지 않도록 0.1초씩 쉬어줍니다.
  sleep(0.1);
}