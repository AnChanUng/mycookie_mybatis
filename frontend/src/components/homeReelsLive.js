import api from '../api';

// 서버가 읽어 둔 새 릴스(GET /reels). 동시에 그려진 곳끼리는 진행 중인 요청 하나만 나눠 쓰고,
// 끝나면 비워 홈에 다시 들어올 때마다 새로 묻는다(실패나 시간 초과가 굳어 버리지 않게). 실패는 null
// <script setup> 안의 변수는 컴포넌트마다 따로 생기므로, 화면 전체가 함께 쓰는 값(inFlight)은 이 파일에 둔다
let inFlight = null;
export const fetchLive = () => (inFlight ||= api.get('/reels', { timeout: 8000 })
  .then(({ data }) => data?.items || [])
  .catch(() => null)
  .finally(() => { inFlight = null; }));
