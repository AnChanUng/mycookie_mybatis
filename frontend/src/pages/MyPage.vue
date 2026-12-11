<script setup>
import { computed, onMounted, onUnmounted, ref, useTemplateRef, watch } from 'vue';
import { RouterLink, useRoute } from 'vue-router';
import { emailStatus, passwordStatus, signOut } from '../sync';
import { loadAccountRecords } from '../accountRecords';
import { buildAccountRetry } from '../accountRetry';
import ProfileCard from '../components/ProfileCard.vue';
import ProfileCardAvatar from '../components/ProfileCardAvatar.vue';
import { TIER_COLORS, themeOf } from '../profileLook';
import ProfileEditor from '../components/ProfileEditor.vue';
import FriendUpdateDialog from '../components/FriendUpdateDialog.vue';
import LineIcon from '../components/LineIcon.vue';
import { membershipHeaders, TIER_NAMES, useMembership } from '../membership';
import { useProfileData } from '../myProfileData';
import api from '../api';
import Overview from './Overview.vue';
import AccountSettings from './AccountSettings.vue';
import MyLearning from './MyLearning.vue';

// 로그인한 뒤의 내 계정: 왼쪽에 프로필과 메뉴, 오른쪽에 고른 메뉴의 내용
const props = defineProps({
  user: { type: Object, required: true },
});

const friendUpdateEnabled = import.meta.env.VITE_FRIEND_UPDATE_ENABLED === 'true';

// 내 계정 화면의 왼쪽 메뉴. 주소 뒤 #으로 고른 메뉴를 기억해 다른 화면의 "계정 설정" 링크(#settings)도 그대로 쓴다
const VIEWS = [
  { key: 'overview', hash: '', label: '한눈에 보기', icon: 'home' },
  { key: 'customize', hash: '#customize', label: '프로필 꾸미기', icon: 'palette' },
  { key: 'settings', hash: '#settings', label: '계정과 보안', icon: 'lock' },
  { key: 'records', hash: '#records', label: '내 학습', icon: 'chart' },
];
const viewOf = hash => VIEWS.find(v => v.hash && v.hash === hash) || VIEWS[0];
const toDraft = profile => ({ avatar: profile.avatar, bio: profile.bio || '', goal: profile.goal || '', interests: [...profile.interests], theme: profile.theme, frame: profile.frame });
const sameDraft = (a, b) => JSON.stringify(a) === JSON.stringify(b);

const route = useRoute();
const view = computed(() => viewOf(route.hash));
const { loading: tierLoading, membership: m, error: tierError } = useMembership(0);
// ProfileCard 에는 computed 를 푼 값 객체로 넘긴다
const tierStatus = computed(() => ({ loading: tierLoading.value, membership: m.value, error: tierError.value }));
const { profile, save } = useProfileData(() => props.user);
const badges = ref({ loading: true, values: [], error: false });
const result = ref({ records: {}, failed: [] });
const loading = ref(true);
const hasPassword = ref(true);
const emailInfo = ref({ email: '', mailEnabled: true });
const shareOpen = ref(false);
const draft = ref(null);
const profileBusy = ref(false);
const profileMessage = ref('');

// 위에 붙은 사이트 머리글 높이(휴대폰은 메뉴 줄까지 두 줄)를 재서, 따라 내려오는 미리보기와 왼쪽 영역이 그 아래에 붙게 한다
const rootRef = useTemplateRef('root');
let observer = null;
onMounted(() => {
  const header = document.querySelector?.('header');
  const root = rootRef.value;
  if (!header || !root || typeof ResizeObserver === 'undefined') return;
  observer = new ResizeObserver(() => root.style.setProperty('--mypage-top', `${Math.round(header.getBoundingClientRect().height)}px`));
  observer.observe(header);
});
onUnmounted(() => observer?.disconnect());

watch(() => props.user, (user, _old, onCleanup) => {
  const controller = new AbortController();
  api.get('/profile/badges', { headers: membershipHeaders(), signal: controller.signal })
    .then(({ data }) => { if (!controller.signal.aborted) badges.value = { loading: false, values: Array.isArray(data) ? data : [], error: false }; })
    .catch(() => { if (!controller.signal.aborted) badges.value = { loading: false, values: [], error: true }; });
  loadAccountRecords(user, controller.signal).then(next => {
    if (!controller.signal.aborted) { result.value = next; loading.value = false; }
  });
  onCleanup(() => controller.abort());
}, { immediate: true });
watch(() => props.user?.token, (_token, _old, onCleanup) => {
  let alive = true;
  passwordStatus().then(value => { if (alive) hasPassword.value = value; }).catch(() => {});
  emailStatus().then(value => { if (alive) emailInfo.value = value; }).catch(() => {});
  onCleanup(() => { alive = false; });
}, { immediate: true });

// 주소가 바뀔 때마다 다시 읽는 값: 방문 기록의 자리(React 의 location.key 자리)와 링크가 실어 보낸 줄 이름(location.state.row).
// vue-router 는 기록을 먼저 바꾸고 route 를 갱신하므로 route.fullPath 가 바뀐 시점의 history.state 가 새 화면의 것이다
const nav = computed(() => {
  const state = typeof window === 'undefined' ? null : window.history.state;
  return { key: `${route.fullPath}:${state?.position ?? ''}`, row: state?.row || null };
});
// 메뉴를 바꾸면 내용 맨 위로 올린다(다른 화면에서 #settings로 들어와도 같다)
function focusMain() {
  const main = document.getElementById?.('mypage-main');
  if (!main) return;
  if (route.hash) main.scrollIntoView?.({ block: 'start' });
  main.focus?.({ preventScroll: true });
}
onMounted(focusMain);
watch(() => nav.value.key, focusMain, { flush: 'post' });

const retryCount = computed(() => (result.value.failed.length ? 0 : buildAccountRetry(result.value.records).company.questions.length));
const editing = computed(() => draft.value || toDraft(profile.value));
const dirty = computed(() => !!draft.value && !sameDraft(draft.value, toDraft(profile.value)));
const updateDraft = fn => { draft.value = fn(draft.value || toDraft(profile.value)); };
async function saveProfile() {
  profileBusy.value = true; profileMessage.value = '';
  try { await save(editing.value); draft.value = null; profileMessage.value = '프로필을 저장했어요.'; }
  catch (error) { profileMessage.value = error?.response?.data?.error || '저장하지 못했어요. 잠시 후 다시 시도해 주세요.'; }
  finally { profileBusy.value = false; }
}
const resetProfile = () => { draft.value = null; profileMessage.value = ''; };
const tierName = computed(() => (m.value ? (m.value.tierName || TIER_NAMES[m.value.tier]) : null));
const theme = computed(() => themeOf(profile.value));
const editingColor = computed(() => themeOf(editing.value).color);
</script>

<template>
  <div ref="root" class="account-page mypage fade-in">
    <h1 class="sr-only">내 계정</h1>
    <aside class="mypage-side" aria-label="내 프로필 요약" :style="{ '--profile-accent': theme.color, '--tier-color': TIER_COLORS[m?.tier] || TIER_COLORS.BRONZE }">
      <div class="mypage-who">
        <div class="mypage-avatar">
          <ProfileCardAvatar :user="user" :profile="profile" />
          <RouterLink :to="{ hash: '#customize' }" class="mypage-avatar-edit" aria-label="프로필 꾸미기" :aria-current="undefined"><LineIcon name="pencil" :size="14" /></RouterLink>
        </div>
        <div class="mypage-who-text">
          <strong class="mypage-name">{{ user.nickname }}</strong>
          <span v-if="tierName" class="profile-tier-name">{{ tierName }}</span>
          <p :class="`mypage-bio${profile.bio ? '' : ' is-empty'}`">{{ profile.bio || '한 줄 소개가 아직 없어요' }}</p>
        </div>
      </div>
      <button v-if="friendUpdateEnabled" type="button" class="ds-btn ds-btn--secondary ds-btn--sm mypage-share" aria-haspopup="dialog" @click="shareOpen = true">
        <LineIcon name="send" :size="16" /> 근황 공유
      </button>
      <nav class="mypage-nav" aria-label="내 계정 메뉴">
        <!-- 메뉴가 모두 같은 경로(/account)라 RouterLink 가 전부 현재 화면으로 표시한다. 고른 메뉴에만 aria-current 를 붙인다 -->
        <RouterLink v-for="v in VIEWS" :key="v.key" :to="{ hash: v.hash }" :aria-current="view.key === v.key ? 'page' : undefined">
          <LineIcon :name="v.icon" :size="18" />{{ v.label }}
        </RouterLink>
      </nav>
      <button type="button" class="mypage-logout" @click="signOut()"><LineIcon name="logout" :size="16" /> 로그아웃</button>
    </aside>
    <FriendUpdateDialog v-if="friendUpdateEnabled && shareOpen" @close="shareOpen = false" />

    <div id="mypage-main" class="mypage-main" tabindex="-1">
      <h2 class="mypage-title">{{ view.label }}</h2>
      <Overview v-if="view.key === 'overview'" :user="user" :profile="profile" :m="m" :tier-name="tierName" :badges="badges"
        :has-password="hasPassword" :email-info="emailInfo" :retry-count="retryCount" :loading="loading" />
      <div v-if="view.key === 'customize'" class="mypage-customize" :style="{ '--profile-accent': editingColor, '--profile-soft': `color-mix(in srgb, ${editingColor} 13%, transparent)` }">
        <div class="mypage-preview">
          <p class="mypage-preview-label">미리보기 <span>다른 사람에게 이렇게 보여요</span></p>
          <ProfileCard :user="user" :profile="{ ...profile, ...editing }" :tier="tierStatus" compact label="프로필 미리보기" />
        </div>
        <ProfileEditor :user="user" :tier="m?.tier" :owned="profile.owned || []" :draft="editing" :set-draft="updateDraft"
          :busy="profileBusy" :dirty="dirty" :message="profileMessage" @save="saveProfile" @reset="resetProfile" />
      </div>
      <AccountSettings v-if="view.key === 'settings'" :key="nav.key" :user="user" :initial-row="nav.row"
        :has-password="hasPassword" :email-info="emailInfo" />
      <MyLearning v-if="view.key === 'records'" :user="user" :m="m" :tier-name="tierName" :tier-error="tierError" :retry-count="retryCount" :loading="loading" />
    </div>
  </div>
</template>
