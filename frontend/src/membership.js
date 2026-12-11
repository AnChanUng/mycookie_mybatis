import { computed, ref, shallowRef, toValue, watch } from 'vue';
import api from './api';
import { account } from './sync';
import { visitorId } from './track';
import { useAccountToken } from './hooks/useAccountToken';

export const TIER_NAMES = { BRONZE: '동 쿠키', SILVER: '은 쿠키', GOLD: '금 쿠키', DIAMOND: '다이아 쿠키', RUBY: '루비 쿠키' };
export function membershipHeaders() {
  const token = account()?.token;
  return { 'X-Visitor-Id': visitorId(), ...(token ? { Authorization: `Bearer ${token}` } : {}) };
}
// refreshMembership()을 부르면 화면에 떠 있는 모든 useMembership이 다시 불러온다
const membershipVersion = ref(0);
export function refreshMembership() { membershipVersion.value++; }
const LOADING = { loading: true, membership: null, error: false };
// revision: 값이 바뀌면 다시 불러온다. 바뀌는 값이면 ref나 () => 값 으로 넘긴다
// 돌려주는 값: { loading, membership, error } 모두 computed
export function useMembership(revision = 0) {
  const token = useAccountToken();
  const state = shallowRef(LOADING);
  watch([token, () => toValue(revision), membershipVersion], (_now, _old, onCleanup) => {
    state.value = LOADING;
    const controller = new AbortController();
    const delays = [2000, 5000, 10000, 20000, 30000];
    let timer, retries = 0;
    const load = () => api.get('/membership', { headers: membershipHeaders(), signal: controller.signal, timeout: 90000 })
      .then(({ data }) => {
        if (!data || !Object.hasOwn(TIER_NAMES, data.tier)) throw new Error('Invalid membership response');
        if (!controller.signal.aborted) state.value = { loading: false, membership: data, error: false };
      })
      .catch(() => {
        if (controller.signal.aborted) return;
        state.value = { loading: false, membership: null, error: true };
        if (retries < delays.length) timer = setTimeout(load, delays[retries++]);
      });
    load();
    onCleanup(() => { controller.abort(); clearTimeout(timer); });
  }, { immediate: true });
  return {
    loading: computed(() => state.value.loading),
    membership: computed(() => state.value.membership),
    error: computed(() => state.value.error),
  };
}

// "금 쿠키 Ⅲ" 같은 이름으로 등급 키(GOLD)를 찾는다(승급 알림처럼 이름만 받을 때)
export const tierFromName = name => Object.keys(TIER_NAMES).find(key => String(name || '').startsWith(TIER_NAMES[key]));
