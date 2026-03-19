import http from 'k6/http';
import {check, sleep} from 'k6';
import {CONFIG} from '../common/config.js';

export const options = {
  vus: 1200,
  duration: '2m',   // 2분 동안 테스트
};

export default function () {
  const url = `${CONFIG.BASE_URL}/api/brushing/result`;

  // 1부터 300 사이의 랜덤한 유저 ID를 생성합니다.
  // 이렇게 하면 DB에서 각기 다른 행(Row)을 수정하게 되므로 락(Lock) 대기가 사라집니다.
  const randomProfileId = Math.floor(Math.random() * 300) + 1;

  const payload = JSON.stringify({
    profileId: randomProfileId.toString(),
    characterId: "1",
    durationSec: "180",
    purificationPercent: "100"
  });

  const params = {
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${CONFIG.BEARER_TOKEN}`
    },
  };

  const res = http.post(url, payload, params);

  check(res, {
    'is status 200': (r) => r.status === 200,
  });

  sleep(1);
}