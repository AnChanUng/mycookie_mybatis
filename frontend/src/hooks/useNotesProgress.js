import { computed, onMounted, onUnmounted, ref, shallowRef, toValue } from 'vue';
import api from '../api';
import { migrateNotesCompletion } from '../data/csNotes';

const endpoint = '/exam/progress/cs-notes-v1';
const keyFor = user => `cs-notes:v1:${user.nickname}`;
function read(user) {
  try { return migrateNotesCompletion(JSON.parse(localStorage.getItem(keyFor(user))) || {}); } catch { return {}; }
}
function cache(user, data) {
  try { localStorage.setItem(keyFor(user), JSON.stringify(data)); } catch { /* Server remains the durable store. */ }
}
export function mergeNotes(a = {}, b = {}) {
  const result = { ...a };
  for (const [id, value] of Object.entries(b)) {
    if (typeof value?.done !== 'boolean' || !Number.isFinite(value.at)) continue;
    if (!result[id] || value.at > result[id].at) result[id] = value;
  }
  return result;
}

// 계정이 바뀌면 부모가 이 컴포저블을 쓰는 컴포넌트를 다시 만든다(:key). 요청마다 그 계정의 토큰을 잡아 두므로
// 진행 중인 저장이 다음 사용자에게 넘어가지 않는다. user는 만들 때 한 번만 읽는다
// 돌려주는 값: { data(ref), status(ref), toggle(id), retry(), disabled(computed) }
export default function useNotesProgress(userSource) {
  const user = toValue(userSource);
  const data = shallowRef(user ? read(user) : {});
  const status = ref(user ? 'loading' : 'guest');
  let busy = false;
  let alive = true;
  async function sync(id) {
    if (!user || busy) return;
    busy = true;
    status.value = 'saving';
    if (id) {
      const local = read(user);
      const next = { ...local, [id]: { done: !local[id]?.done, at: Math.max(Date.now(), (local[id]?.at || 0) + 1) } };
      cache(user, next);
      if (alive) data.value = next;
    }
    const config = { headers: { Authorization: `Bearer ${user.token}` }, timeout: 90000 };
    try {
      const response = await api.get(endpoint, config);
      const remote = response.data.data ? JSON.parse(response.data.data).completed || {} : {};
      const merged = migrateNotesCompletion(mergeNotes(read(user), remote));
      cache(user, merged);
      if (alive) data.value = merged;
      if (JSON.stringify(merged) !== JSON.stringify(remote)) {
        await api.put(endpoint, { data: JSON.stringify({ completed: merged }) }, config);
      }
      if (alive) status.value = 'saved';
    } catch (error) {
      if (alive) status.value = error?.response?.status === 401 ? 'expired' : 'error';
    } finally { busy = false; }
  }
  // Initial load and reconnects reconcile pending local changes with the server.
  const refresh = () => { void sync(); };
  onMounted(() => {
    alive = true;
    if (user) refresh();
    window.addEventListener('online', refresh);
    window.addEventListener('focus', refresh);
  });
  onUnmounted(() => {
    alive = false;
    window.removeEventListener('online', refresh);
    window.removeEventListener('focus', refresh);
  });
  const disabled = computed(() => !user || status.value === 'loading' || status.value === 'saving' || status.value === 'expired');
  // toggle은 반드시 노트 id를 넘겨 부른다(@click="toggle(id)"). 이벤트 객체가 넘어오면 무시한다
  return { data, status, toggle: id => sync(typeof id === 'string' || typeof id === 'number' ? id : undefined), retry: () => sync(), disabled };
}
