import { computed, ref, shallowRef, toValue, watch } from 'vue';
import api from './api';
import { account } from './sync';
import { membershipHeaders } from './membership';
import { useAccountToken } from './hooks/useAccountToken';

// 프로필 꾸미기 결과를 여러 화면(헤더 · 채팅 · 순위)이 함께 쓰는 곳.
// - 내 프로필: 로그인하면 한 번 불러오고, 프로필 카드에서 저장하면 바로 바뀐다
// - 다른 사람: 닉네임으로 대표 아이콘 · 테두리만 묻고(/profiles/public) 잠시 기억해 둔다. 고르지 않은 사람은 null

// ---------- 내 프로필 ----------
const mine = shallowRef({ token: '', profile: null });

export function setMyProfile(profile) {
  mine.value = { token: account()?.token || '', profile };
}

function loadMine(token) {
  api.get('/me/profile', { headers: membershipHeaders(), timeout: 20000 })
    .then(({ data }) => { if ((account()?.token || '') === token) setMyProfile(data || null); })
    .catch(() => {});
}

// 내 프로필(대표 아이콘 · 테두리 등). 로그인하지 않았거나 아직 못 불러왔으면 null
// 돌려주는 값: computed 하나(객체로 감싸지 않는다)
export function useMyProfile() {
  const token = useAccountToken();
  watch(token, value => { if (value && mine.value.token !== value) loadMine(value); }, { immediate: true });
  return computed(() => (token.value && mine.value.token === token.value ? mine.value.profile : null));
}

// ---------- 다른 사람 ----------
const KEEP_MS = 5 * 60 * 1000;
const looks = new Map(); // 닉네임 → { look, at }
const looksVersion = ref(0); // 새 응답이 오면 올려서 usePublicLooks의 computed를 다시 계산하게 한다
let queued = new Set();
let timer = null;

function flush() {
  timer = null;
  const names = [...queued].slice(0, 100);
  queued = new Set([...queued].slice(100));
  if (queued.size) timer = setTimeout(flush, 0);
  if (!names.length) return;
  const params = new URLSearchParams();
  names.forEach(n => params.append('nicknames', n));
  api.get(`/profiles/public?${params}`, { timeout: 20000 })
    .then(({ data }) => {
      const now = Date.now();
      names.forEach(n => looks.set(n, { look: data?.[n] || null, at: now }));
      looksVersion.value++;
    })
    .catch(() => { const now = Date.now(); names.forEach(n => { if (!looks.has(n)) looks.set(n, { look: null, at: now - KEEP_MS + 30000 }); }); });
}

function request(names) {
  const now = Date.now();
  let added = false;
  for (const n of names) {
    const hit = looks.get(n);
    if (!n || queued.has(n) || (hit && now - hit.at < KEEP_MS)) continue;
    queued.add(n); added = true;
  }
  if (added && !timer) timer = setTimeout(flush, 50);
}

// 닉네임 목록의 대표 아이콘 · 테두리. { 닉네임: { avatar, frame } } 모양이고 고르지 않은 사람은 빠진다
// nicknames: 배열. 바뀌는 목록이면 ref나 () => 배열 로 넘긴다. 돌려주는 값: computed 하나(객체로 감싸지 않는다)
export function usePublicLooks(nicknames) {
  const key = computed(() => [...new Set((toValue(nicknames) || []).filter(Boolean))].sort().join('\n'));
  watch(key, value => { if (value) request(value.split('\n')); }, { immediate: true });
  return computed(() => {
    void looksVersion.value; // 의존성으로만 읽는다
    const out = {};
    if (key.value) for (const n of key.value.split('\n')) { const look = looks.get(n)?.look; if (look) out[n] = look; }
    return out;
  });
}
