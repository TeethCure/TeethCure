import http from 'k6/http';
import {check, sleep} from 'k6';
import {CONFIG} from '../common/config.js';

// 1. 공격 옵션 설정: 100명의 사용자가 30초 동안 쉴 새 없이 요청을 보냅니다.
export const options = {
  vus: 500,         // 가상 사용자 수 (Virtual Users)
  duration: '2m',  // 테스트 진행 시간
};

// 2. 100명의 사용자가 각자 실행할 시나리오
export default function () {
  const url = `${CONFIG.BASE_URL}/api/brushing/result`;

  const payload = JSON.stringify({
    profileId: "1",
    characterId: "1",
    durationSec: "180",
    purificationPercent: "100"
  });

  // Header 설정 (JSON 타입 및 토큰 주입)
  const params = {
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${CONFIG.BEARER_TOKEN}`
    },
  };

  const res = http.post(url, payload, params);

  check(res, {
    'is status 200': (r) => r.status === 200,

    // 비즈니스 로직(양치 처리)이 정상적으로 succeed: true를 뱉었는가?
    'is brushing succeed': (r) => {
      if (r.status === 200 && r.body) {
        const body = JSON.parse(r.body);
        return body.succeed === true;
      }
      return false;
    }
  });

  // (1초 대기)
  sleep(1);
}