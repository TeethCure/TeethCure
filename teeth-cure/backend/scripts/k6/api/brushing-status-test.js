import http from 'k6/http';
import {check, sleep} from 'k6';
import {CONFIG} from '../common/config.js';

// 💡 포트폴리오용 '배포 단절' 캡처를 위한 옵션
// 부하는 100명으로 가볍게 유지하고, 서버가 죽었다가 살아나는 과정을 다 담기 위해 4분으로 넉넉히 설정합니다.
export const options = {
  vus: 100,
  duration: '4m',
};

// 1. 테스트 시작 전 100명 로그인 세팅 (기존 로직 동일)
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
          `[로그인 실패] User: test${i}, Status: ${loginRes.status}, Body: ${loginRes.body}`
      );
    }

    // i번째 유저가 소유한 프로필 ID 3개 계산
    const myProfileIds = [(i - 1) * 3 + 1, (i - 1) * 3 + 2, (i - 1) * 3 + 3];

    if (token) {
      users.push({token: token, profileIds: myProfileIds});
    }
  }

  console.log(`총 ${users.length}명의 유저 로그인 성공! 상태 조회 API 테스트를 시작합니다.`);
  return users;
}

// 2. 100명의 안정적인 트래픽 유지 (상태 조회 GET API)
export default function (users) {
  if (!users || users.length === 0) {
    return;
  }

  // 로그인에 성공한 무작위 유저 1명과, 그 유저의 프로필 1개를 꺼냅니다.
  const randomUser = users[Math.floor(Math.random() * users.length)];
  const randomProfileId = randomUser.profileIds[Math.floor(
      Math.random() * randomUser.profileIds.length)];

  // 💡 GET 요청 URL 구성 (Path Variable 적용)
  const url = `${CONFIG.BASE_URL}/api/brushing/status/${randomProfileId}`;

  const params = {
    headers: {
      'Authorization': `Bearer ${randomUser.token}`
    },
  };

  // 💡 GET 메서드로 호출 (payload 없음)
  const res = http.get(url, params);

  // 에러 발생 시 디버깅용 출력 (서버 재시작 시 여기서 에러가 쏟아질 예정입니다!)
  if (res.status !== 200 && __ITER < 1) {
    console.log(`[조회 API 에러] 상태코드: ${res.status}, Body: ${res.body}`);
  }

  check(res, {
    'is status 200': (r) => r.status === 200,
  });

  // 안정적인 초당 요청 수를 유지하기 위해 1초 대기
  sleep(1);
}