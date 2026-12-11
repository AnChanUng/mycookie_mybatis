import { ref, shallowRef, toValue, watch } from 'vue';
import api from './api';
import { membershipHeaders } from './membership';
import { setMyProfile } from './profileStore';

// 내 계정 화면이 쓰는 내 프로필(대표 아이콘, 소개, 테마, 테두리 등) 불러오기와 저장
export const EMPTY_PROFILE = { avatar: null, bio: null, goal: null, interests: [], theme: null, frame: null, owned: [] };
const normalize = data => ({ ...EMPTY_PROFILE, ...data, interests: Array.isArray(data?.interests) ? data.interests : [], owned: Array.isArray(data?.owned) ? data.owned : [] });

// user: 로그인한 계정(없으면 null). 바뀔 수 있으면 ref나 () => user 로 넘긴다
// 돌려주는 값: { profile(ref), loaded(ref), save(함수, Promise) }
export function useProfileData(user) {
  const profile = shallowRef(EMPTY_PROFILE);
  const loaded = ref(false);
  watch(() => toValue(user)?.token, (_token, _old, onCleanup) => {
    if (!toValue(user)) return;
    const controller = new AbortController();
    api.get('/me/profile', { headers: membershipHeaders(), signal: controller.signal })
      .then(({ data }) => { if (!controller.signal.aborted && data) { profile.value = normalize(data); setMyProfile(data); } })
      .catch(() => { /* 프로필을 못 불러와도 기본 모양은 보여 준다 */ })
      .finally(() => { if (!controller.signal.aborted) loaded.value = true; });
    onCleanup(() => controller.abort());
  }, { immediate: true });

  const save = async ({ avatar, bio, goal, interests, theme, frame }) => {
    const { data } = await api.put('/me/profile', { avatar, bio, goal, interests, theme, frame }, { headers: membershipHeaders(), timeout: 15000 });
    profile.value = normalize(data);
    setMyProfile(data);
  };
  return { profile, loaded, save };
}
