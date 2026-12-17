<script setup>
import { computed, onUnmounted, ref, shallowRef, useTemplateRef, watch } from 'vue';
import { recordsVersion } from '../hooks/useExamProgress';
import { RouterLink, useRoute } from 'vue-router';
import { account, onAccountChange, signOut } from '../sync';
import { onNicknameChange, savedNickname } from '../nickname';
import { useMembership } from '../membership';
import TierBadge from './TierBadge.vue';
import ProfileAvatar from './ProfileAvatar.vue';
import Stat from './Stat.vue';
import { useMyProfile } from '../profileStore';

const LINKS = [
  { to: '/account#records', label: '내 학습' },
  { to: '/weak', label: '오답노트' },
  { to: '/account#settings', label: '계정 설정' },
];

// 헤더 오른쪽 내 계정. 누르면 내 등급, 학습 현황, 바로가기, 로그아웃이 담긴 메뉴가 열린다
// 계정이나 닉네임이 바뀌면 다시 읽는다
const read = () => ({ token: account()?.token || '', nickname: account()?.nickname || '', saved: savedNickname() });
const me = shallowRef(read());
const refresh = () => { me.value = read(); };
const offAccount = onAccountChange(refresh), offNickname = onNicknameChange(refresh);
onUnmounted(() => { offAccount(); offNickname(); });
const identity = computed(() => `${me.value.token}:${me.value.nickname}:${me.value.saved}`);

const route = useRoute();
const { membership, loading, error } = useMembership(() => `${identity.value}:${route.path}`);
const mine = useMyProfile();
const signedIn = computed(() => !!me.value.token);
const nickname = computed(() => membership.value?.nickname || me.value.nickname || me.value.saved || '방문자');
const open = ref(false);
const learning = ref(null);
const notice = ref('');
const boxRef = useTemplateRef('boxRef');
const buttonRef = useTemplateRef('buttonRef');

// 다른 페이지로 가면 닫는다
watch(() => route.path, () => { open.value = false; });

// 바깥을 누르거나 Esc를 누르면 닫는다
watch(open, (now, _old, onCleanup) => {
  if (!now) return;
  const onDown = e => { if (!boxRef.value?.contains(e.target)) open.value = false; };
  const onKey = e => { if (e.key === 'Escape') { open.value = false; buttonRef.value?.focus(); } };
  document.addEventListener('pointerdown', onDown);
  document.addEventListener('keydown', onKey);
  onCleanup(() => { document.removeEventListener('pointerdown', onDown); document.removeEventListener('keydown', onKey); });
});

// 학습 현황은 메뉴를 열 때마다 이 기기 기록에서 다시 센다(문제 데이터가 커서 처음 열 때 불러온다)
// 다른 기기 기록을 받아 합치면 학습 현황을 다시 센다
watch([open, identity, recordsVersion], ([now], _old, onCleanup) => {
  if (!now) return;
  let alive = true;
  import('../learningStats')
    .then(m => { if (alive) learning.value = m.collectLearning(account()); })
    .catch(() => {});
  onCleanup(() => { alive = false; });
});

const logout = async () => {
  await signOut();
  open.value = false;
  notice.value = '로그아웃했어요. 이 기기의 학습 기록은 그대로 남아 있어요.';
  setTimeout(() => { notice.value = ''; }, 4000);
};

const status = computed(() => (membership.value ? null : loading.value ? '등급 확인 중' : error.value ? '등급 확인 필요' : '내 계정'));
</script>

<template>
  <!-- 로그인하지 않았으면 익명 닉네임과 등급을 보여 주지 않는다(헤더의 로그인 버튼으로 로그인을 이끈다). 방금 로그아웃한 안내만 남긴다 -->
  <div v-if="!signedIn && notice" class="member-menu-actions"><p class="member-notice" role="status">{{ notice }}</p></div>
  <div v-else-if="signedIn" ref="boxRef" class="member-menu-actions">
    <button ref="buttonRef" type="button"
      :class="['account-nav-link', 'member-menu', { active: open || route.path.startsWith('/account') }]"
      aria-haspopup="menu" :aria-expanded="open" aria-controls="member-panel"
      :aria-label="`${membership?.tierName || ''} ${nickname} 내 계정 메뉴`.trim()" @click="open = !open">
      <ProfileAvatar v-if="mine?.avatar" :look="mine" :size="26" />
      <TierBadge v-else-if="membership" :tier="membership.tier" :division="membership.division" />
      <span v-else class="member-tier-status">{{ status }}</span>
      <span class="member-menu-name">{{ nickname }}</span><span aria-hidden="true" :class="['member-caret', { on: open }]">⌄</span>
    </button>

    <div v-if="open" id="member-panel" class="member-panel" role="menu" aria-label="내 계정">
      <div class="member-panel-head">
        <TierBadge v-if="membership" :tier="membership.tier" :division="membership.division" />
        <div>
          <b>{{ nickname }}</b>
          <small>{{ membership?.tierName || (signedIn ? '로그인됨' : '방문자 (이 기기에만 기록)') }}</small>
        </div>
      </div>
      <p v-if="membership?.remaining > 0 && membership?.nextTierName" class="member-panel-next">{{ membership.nextTierName }}까지 <b>{{ membership.remaining }}문제</b></p>

      <div class="member-panel-stats">
        <template v-if="learning?.solved > 0">
          <Stat label="이번 주" :value="learning.week" />
          <Stat label="정답률" :value="learning.rate != null ? `${learning.rate}%` : '–'" />
          <Stat label="누적" :value="learning.solved.toLocaleString()" />
          <Stat label="오답" :value="learning.wrongOpen || 0" />
        </template>
        <p v-else class="member-panel-empty">{{ learning ? '첫 문제를 풀면 여기에 기록이 쌓여요' : '학습 기록을 불러오는 중…' }}</p>
      </div>

      <nav class="member-panel-links">
        <RouterLink v-for="l in LINKS" :key="l.to" :to="l.to" role="menuitem" @click="open = false">{{ l.label }}<span aria-hidden="true">›</span></RouterLink>
      </nav>

      <div class="member-panel-foot">
        <button v-if="signedIn" type="button" role="menuitem" class="member-panel-logout" @click="logout">로그아웃</button>
        <RouterLink v-else to="/account#settings" role="menuitem" class="member-panel-login" @click="open = false">로그인하고 기록 지키기</RouterLink>
      </div>
    </div>

    <p v-if="notice" class="member-notice" role="status">{{ notice }}</p>
  </div>
</template>
