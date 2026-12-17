<script setup>
import { computed, ref, watch } from 'vue';
import { recordsVersion } from '../hooks/useExamProgress';
import { RouterLink } from 'vue-router';
import TierBadge from '../components/TierBadge.vue';
import { TIER_NAMES } from '../membership';
import MyPageSection from './MyPageSection.vue';
import Row from './Row.vue';

// 내 학습: 예전 /stats 화면을 내 계정 안으로 옮겼다. 이 기기에 쌓인 풀이 기록을 읽어 요약, 약한 주제, 최근 푼 문제를 보여 준다.
// 문제 데이터가 커서 이 메뉴를 열 때 불러온다
const props = defineProps({
  user: { type: Object, default: null },
  m: { type: Object, default: null },
  tierName: { type: String, default: null },
  tierError: { type: null, default: null },
  retryCount: { type: Number, default: 0 },
  loading: { type: Boolean, default: false },
});

const ago = t => {
  const min = Math.round((Date.now() - t) / 60000);
  if (min < 1) return '방금';
  if (min < 60) return `${min}분 전`;
  const h = Math.round(min / 60);
  return h < 24 ? `${h}시간 전` : `${Math.round(h / 24)}일 전`;
};

const state = ref(null);
// 다른 기기 기록을 받아 합치면 다시 센다
watch([() => props.user, recordsVersion], ([user], _old, onCleanup) => {
  let alive = true;
  import('../learningStats').then(mod => { if (alive) state.value = { data: mod.collectLearning(user), notesTotal: mod.NOTES_TOTAL }; })
    .catch(() => { if (alive) state.value = { failed: true }; });
  onCleanup(() => { alive = false; });
}, { immediate: true });
const data = computed(() => state.value?.data);
const pct = computed(() => (props.m?.nextThreshold ? Math.min(100, Math.round(props.m.solvedCount / props.m.nextThreshold * 100)) : 100));
const notesPct = computed(() => (data.value && state.value.notesTotal ? Math.round(data.value.notesDone / state.value.notesTotal * 100) : 0));
</script>

<template>
  <section class="mypage-card mylearn-summary" aria-label="학습 요약">
    <div class="mylearn-tier">
      <div class="mylearn-tier-top">
        <span class="mylearn-label">내 등급</span>
        <b v-if="m"><TierBadge :tier="m.tier" :division="m.division" /> {{ tierName }}</b>
        <b v-else class="is-muted">{{ tierError ? '등급을 확인할 수 없어요' : '불러오는 중…' }}</b>
      </div>
      <template v-if="m">
        <span class="mylearn-bar" role="img" :aria-label="`다음 등급까지 ${pct}%`"><i :style="{ width: `${Math.max(pct, 2)}%` }" /></span>
        <small>{{ m.nextThreshold == null ? '최고 등급이에요' : `${m.nextTierName || TIER_NAMES[m.nextTier] || '다음 등급'}까지 ${m.remaining.toLocaleString()}문제` }}</small>
      </template>
    </div>
    <dl class="mylearn-stats">
      <div><dt>연속 학습</dt><dd>{{ data ? data.streak : '–' }}<em>일</em></dd></div>
      <div><dt>이번 주</dt><dd>{{ data ? data.week : '–' }}<em>문제</em></dd></div>
      <div><dt>정답률</dt><dd>{{ data?.rate ?? '–' }}<em v-if="data?.rate != null">%</em></dd></div>
    </dl>
  </section>

  <MyPageSection title="약한 주제" to="/weak">
    <template #body>
      <div class="mylearn-body">
        <p v-if="!data" class="mylearn-empty">{{ state?.failed ? '기록을 불러오지 못했어요' : '기록을 불러오는 중…' }}</p>
        <template v-else-if="data.weak.length">
          <div v-for="a in data.weak" :key="a.name" class="mylearn-meter">
            <span>{{ a.name }}</span>
            <span class="mylearn-bar" role="img" :aria-label="`정답률 ${a.rate}%`"><i :style="{ width: `${Math.max(a.rate, 3)}%` }" :data-low="a.rate < 60 || undefined" /></span>
            <b>{{ a.rate }}%</b>
          </div>
        </template>
        <p v-else class="mylearn-empty">주제마다 3문제 이상 풀면 약한 주제를 알려 드려요.</p>
      </div>
    </template>
  </MyPageSection>

  <MyPageSection title="최근 푼 문제">
    <template #body>
      <ul v-if="data?.recent.length" class="mypage-rows mylearn-recent">
        <li v-for="r in data.recent" :key="r.id" class="mypage-row">
          <div class="mypage-row-line">
            <span :class="`mylearn-dot${r.ok ? ' ok' : ''}`" role="img" :aria-label="r.ok ? '정답' : '오답'" />
            <span class="mylearn-recent-title">{{ r.title }}</span>
            <small>{{ r.bank }}, {{ ago(r.at) }}</small>
          </div>
        </li>
      </ul>
      <div v-else class="mylearn-body mylearn-empty-cta">
        <p class="mylearn-empty">{{ data ? '아직 푼 문제가 없어요.' : '기록을 불러오는 중…' }}</p>
        <RouterLink v-if="data" class="ds-btn ds-btn--primary ds-btn--sm" to="/exam">문제 풀러 가기</RouterLink>
      </div>
    </template>
  </MyPageSection>

  <MyPageSection title="이어서 하기">
    <Row v-if="retryCount > 0" icon="retry" label="오답 다시 풀기" :value="`계정에 남은 오답 ${retryCount}문제`">
      <template #action><RouterLink class="mypage-row-btn is-accent" to="/account/retry">풀기</RouterLink></template>
    </Row>
    <Row v-else icon="retry" label="오답노트" :value="loading ? '기록을 불러오는 중…' : data?.wrongOpen ? `아직 못 맞힌 문제 ${data.wrongOpen}개` : '틀린 문제 모아 보기'">
      <template #action><RouterLink class="mypage-row-btn" to="/weak">보기</RouterLink></template>
    </Row>
    <Row icon="book" label="전공노트" :value="data ? `${data.notesDone} / ${state.notesTotal}개 복습, ${notesPct}%` : '진도를 불러오는 중…'">
      <template #action><RouterLink class="mypage-row-btn" to="/notes">복습</RouterLink></template>
    </Row>
    <Row icon="medal" label="포인트 상점" value="모은 포인트로 꾸미기 아이템 사기">
      <template #action><RouterLink class="mypage-row-btn" to="/shop">보기</RouterLink></template>
    </Row>
  </MyPageSection>
</template>
