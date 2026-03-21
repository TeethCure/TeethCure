import http from 'k6/http';
import {check, sleep} from 'k6';
import {CONFIG} from '../common/config.js';

export const options = {
  vus: 1200,
  duration: '2m',
};

// 1. 테스트 시작 전 100명 로그인 세팅
export function setup() {
  const users = [];

  for (let i = 1; i <= 100; i++) {
    // 🚨 로그인 API 주소가 맞는지 꼭 확인해 주세요! (주소가 틀려도 404가 뜹니다)
    const loginUrl = `${CONFIG.BASE_URL}/api/accounts/login`;

    // 서연 님이 알려주신 정확한 JSON 형식 반영
    const loginPayload = JSON.stringify({
      userId: `test_user_${i}`,
      password: "password1!@"
    });

    const loginRes = http.post(loginUrl, loginPayload, {
      headers: {'Content-Type': 'application/json'},
    });

    let token = '';
    // 로그인 성공(200 OK)일 때만 토큰 추출
    if (loginRes.status === 200 || loginRes.status === 201) {
      // 🚨 실제 응답 JSON에서 토큰이 있는 경로로 맞춰주세요.
      // (만약 응답이 { "data": { "accessToken": "..." } } 라면 'data.accessToken' 으로 변경!)
      token = loginRes.json('accessToken');
    } else {
      // 실패 시 원인 분석을 위해 백엔드가 보낸 에러 메시지(Body)까지 출력합니다.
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

// 2. 1,200명의 트래픽 타격 영역
export default function (users) {
  if (!users || users.length === 0) {
    return; // 로그인된 유저가 없으면 테스트를 조기 종료합니다.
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
      'Authorization': `Bearer ${randomUser.token}` // 해당 유저의 진짜 토큰!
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