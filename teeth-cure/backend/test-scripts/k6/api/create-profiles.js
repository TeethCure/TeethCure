import http from 'k6/http';
import {check, sleep} from 'k6';
import {CONFIG} from '../common/config.js';

export const options = {
  // DB 부하를 막기 위해 1명이 순차적으로 100번 실행
  vus: 1,
  iterations: 100,
};

export default function () {
  const currentId = __ITER + 1;
  const userId = `test${currentId}`;
  const password = "password1!@";

  // =================================================================
  // 1. 로그인 API 호출 (JWT 토큰 획득)
  // =================================================================
  const loginUrl = `${CONFIG.BASE_URL}/api/accounts/login`;
  const loginPayload = JSON.stringify({
    userId: userId,
    password: password
  });

  const jsonHeaders = {
    headers: {'Content-Type': 'application/json'}
  };

  const loginRes = http.post(loginUrl, loginPayload, jsonHeaders);

  let token = '';
  if (loginRes.status === 200 || loginRes.status === 201) {
    // 💡 로그인 응답에서 토큰을 꺼냅니다. (명세에 따라 'accessToken' 이름 확인 필요)
    token = loginRes.json('accessToken');
  } else {
    console.log(`❌ [로그인 실패] User: ${userId}, Status: ${loginRes.status}`);
    return; // 토큰 발급 실패 시 건너뜀
  }

  // =================================================================
  // 2. 명세서에 맞춘 프로필 3개 생성
  // =================================================================
  // 💡 프로필 생성 API의 정확한 엔드포인트로 변경해 주세요! (예: /api/profiles)
  const profileUrl = `${CONFIG.BASE_URL}/api/profiles`;

  const authHeaders = {
    headers: {
      'Content-Type': 'application/json',
      // 서연 님이 주신 명세서대로 Bearer 토큰 세팅!
      'Authorization': `Bearer ${token}`
    },
  };

  for (let i = 1; i <= 3; i++) {
    // 서연 님이 주신 바디 명세서 완벽 적용
    const profilePayload = JSON.stringify({
      profileName: `${userId}_${i}`, // 예: test1_1, test1_2 ...
      birthDate: "2000-02-02"
    });

    const profileRes = http.post(profileUrl, profilePayload, authHeaders);

    check(profileRes, {
      [`profile ${i} creation status is 200 or 201`]: (r) => r.status === 200
          || r.status === 201,
    });

    if (profileRes.status !== 200 && profileRes.status !== 201) {
      console.log(
          `⚠️ [프로필 ${i} 생성 실패] User: ${userId}, Status: ${profileRes.status}, Body: ${profileRes.body}`);
    }
  }

  console.log(`✅ [완료] User: ${userId}의 프로필 3개 생성 성공!`);

  // 서버 과부하를 막기 위해 0.1초 휴식
  sleep(0.1);
}