import { TOPICS } from '../data/topicBank';

// DuelPage 의 Solo, Lobby, Room, QuestionCard 가 함께 쓰는 값과 도우미(원본 DuelPage.jsx 의 모듈 수준 코드)
export const CIRC = ['①', '②', '③', '④', '⑤'];
export const SIZE = 10;
// 무료 서버가 잠들어 있으면 깨어나는 데 1분쯤 걸려서 넉넉히 기다린다
export const SLOW = { timeout: 90000 };
export const BY_ID = Object.fromEntries(TOPICS.questions.map(q => [q.id, q]));
export const clock = (ms) => { const d = new Date(ms); return `${d.getHours()}:${String(d.getMinutes()).padStart(2, '0')}`; };
export const fmt = (s) => `${Math.floor(s / 60)}:${String(s % 60).padStart(2, '0')}`;

export const shuffle = (arr) => {
  const a = arr.slice();
  for (let i = a.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [a[i], a[j]] = [a[j], a[i]];
  }
  return a;
};
// 방 만들기 요청을 구분하는 키. 같은 시도를 다시 보낼 때는 같은 키를 쓴다
export const requestKey = () => (globalThis.crypto?.randomUUID?.() || `${Date.now().toString(36)}-${Math.random().toString(36).slice(2, 12)}`);

// 상대와의 전적. 방마다 상대 닉네임별 결과(w, l, d)를 이 브라우저에 적어 두고 닉네임 기준으로 합친다
export const RECORD_KEY = 'duel:record';
export function loadRecord() {
  try { return JSON.parse(localStorage.getItem(RECORD_KEY)) || {}; } catch { return {}; }
}
export function tallyOf(record, nickname) {
  const t = { w: 0, l: 0, d: 0 };
  for (const room of Object.values(record)) if (room[nickname]) t[room[nickname]]++;
  return t;
}
export const tallyText = (t) => [t.w && `${t.w}승`, t.l && `${t.l}패`, t.d && `${t.d}무`].filter(Boolean).join(' ');

// 대결에서 고른 답은 주제별 통합 문제집('topics') 풀이 기록에 바로 넣어 푼 문제 수, 등급, 포인트에 들어가게 한다.
// 방마다 몇 번째 문제까지 넣었는지 적어 두어, 새로고침하거나 창을 두 개 열어도 같은 풀이를 두 번 넣지 않는다
const COUNTED_KEY = 'duel:counted';
export function claimAnswer(code, index) {
  let counted = {};
  try { counted = JSON.parse(localStorage.getItem(COUNTED_KEY)) || {}; } catch { /* 깨진 값은 새로 쓴다 */ }
  if ((counted[code] ?? -1) >= index) return false;
  // 오래된 방 기록은 최근 100개만 남긴다
  const next = Object.fromEntries([...Object.entries(counted).filter(([k]) => k !== code).slice(-99), [code, index]]);
  try { localStorage.setItem(COUNTED_KEY, JSON.stringify(next)); } catch { /* storage unavailable */ }
  return true;
}

// 혼자 풀기 최고 기록. 과목별로 많이 맞힌 기록, 같으면 빨리 끝낸 기록을 남긴다
export const BEST_KEY = 'duel:solo-best';
export function loadBest() {
  try { return JSON.parse(localStorage.getItem(BEST_KEY)) || {}; } catch { return {}; }
}
export const better = (a, b) => !b || a.score > b.score || (a.score === b.score && a.seconds < b.seconds);
export const subjectName = (subject) => (subject === 'all' || !TOPICS.sections[subject] ? '전체 과목' : TOPICS.sections[subject].name);
export const pickQuestions = (subject, except = []) => {
  const pool = TOPICS.questions.filter(q => (subject === 'all' || q.sec === subject) && !except.includes(q.id));
  return shuffle(pool).slice(0, SIZE);
};
