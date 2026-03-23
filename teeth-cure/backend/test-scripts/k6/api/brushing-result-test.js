import http from 'k6/http';
import {check, sleep} from 'k6';
import {CONFIG} from '../common/config.js';

export const options = {
  vus: 1200,
  duration: '2m',
};

export function setup() {
  const users = [];

  for (let i = 1; i <= 100; i++) {
    const loginUrl = `${CONFIG.BASE_URL}/api/accounts/login`;

    const loginPayload = JSON.stringify({
      userId: `test_user_${i}`,
      password: "password1!@"
    });

    const loginRes = http.post(loginUrl, loginPayload, {
      headers: {'Content-Type': 'application/json'},
    });

    let token = '';
    if (loginRes.status === 200 || loginRes.status === 201) {
      token = loginRes.json('accessToken');
    } else {
      console.log(
          `[로그인 실패] User: test${i}, Status: ${loginRes.status}, Body: ${loginRes.body}`);
    }

    // i번째 유저가 소유한 프로필 ID 3개 계산
    const myProfileIds = [(i - 1) * 3 + 1, (i - 1) * 3 + 2, (i - 1) * 3 + 3];

    if (token) {
      users.push({token: token, profileIds: myProfileIds});
    }
  }

  console.log(`총 ${users.length}명의 유저 로그인 성공! 부하 테스트를 시작합니다.`);
  return users;
}

// 2. 1,200명의 트래픽
export default function (users) {
  if (!users || users.length === 0) {
    return;
  }

  // 로그인에 성공한 무작위 유저 1명과, 그 유저의 프로필 1개를 꺼냅니다.
  const randomUser = users[Math.floor(Math.random() * users.length)];
  const randomProfileId = randomUser.profileIds[Math.floor(
      Math.random() * randomUser.profileIds.length)];

  const url = `${CONFIG.BASE_URL}/api/brushing/result`;
  const payload = JSON.stringify({
    profileId: randomProfileId.toString(),
    characterId: "6",
    durationSec: "180",
    purificationPercent: "100"
  });

  const params = {
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${randomUser.token}`
    },
  };

  const res = http.post(url, payload, params);

  // 에러 발생 시 첫 번째 에러만 상세 출력하여 디버깅
  if (res.status !== 200 && __ITER < 1) {
    console.log(`[양치 API 에러] 상태코드: ${res.status}, Body: ${res.body}`);
  }

  check(res, {
    'is status 200': (r) => r.status === 200,
  });

  sleep(1);
}