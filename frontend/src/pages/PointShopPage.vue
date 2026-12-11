<script setup>
import { computed, ref, watch } from 'vue';
import { RouterLink } from 'vue-router';
import api from '../api';
import { useAccountToken } from '../hooks/useAccountToken';
import { membershipHeaders } from '../membership';
import { PROFILE_FRAMES, PROFILE_THEMES, SHOP_AVATAR_NAMES, SHOP_AVATAR_RARITY, rarityClass } from '../data/profileOptions';
import Shelf from './Shelf.vue';
import '../styles/profile-frames.css';
import './PointShopPage.css';

// 포인트 상점. 출석 · 문제 풀이 · 승급으로 모은 포인트로 프로필 꾸미기 아이템을 산다.
// 지급 기준은 서버 PointService와 같은 값이다. 새 풀이는 하루 100문제까지 인정하고, 넘는 몫(예전 기록 포함)은 다음 날 이어서 들어온다
const REASONS = { ATTEND: '출석', SOLVED: '문제 풀이', TIER_UP: '승급', QUEST: '퀘스트', PURCHASE: '구매' };
const KINDS = [
  { kind: 'avatar', title: '대표 아이콘', note: '프로필, 채팅, 순위에 보이는 아이콘' },
  { kind: 'theme', title: '카드 테마', note: '프로필 카드의 강조 색' },
  { kind: 'frame', title: '아이콘 테두리', note: '아이콘을 감싸는 움직이는 고리' },
];

function describe(key) {
  const [kind, value] = key.split(':');
  if (kind === 'avatar') return { kind, value, label: SHOP_AVATAR_NAMES[value] ? `${SHOP_AVATAR_NAMES[value]} 아이콘` : `아이콘 ${value}`, rarity: SHOP_AVATAR_RARITY[value] };
  if (kind === 'theme') { const t = PROFILE_THEMES.find(o => o.key === value); return { kind, value, label: `${t?.label || value} 테마`, color: t?.color, gradient: t?.gradient, rarity: t?.rarity }; }
  const f = PROFILE_FRAMES.find(o => o.key === value);
  return { kind, value, label: f?.label || value, rarity: f?.rarity };
}

const token = useAccountToken();
const data = ref({ loading: true, error: '', summary: null });
const busy = ref('');
const message = ref(null);

watch(token, (value, _before, onCleanup) => {
  if (!value) { data.value = { loading: false, error: '', summary: null }; return; }
  const controller = new AbortController();
  data.value = { ...data.value, loading: true, error: '' };
  // 출석은 접속하면 자동으로 받는다(AutoAttend). 여기서도 먼저 불러 두면 잔액과 출석 표시가 바로 맞는다. 하루 한 번만 들어간다
  api.post('/points/attend', null, { headers: membershipHeaders(), signal: controller.signal, timeout: 30000 }).catch(() => null)
    .then(() => api.get('/points', { headers: membershipHeaders(), signal: controller.signal, timeout: 30000 }))
    .then(({ data: summary }) => { data.value = { loading: false, error: '', summary }; })
    .catch(() => { if (!controller.signal.aborted) data.value = { loading: false, error: '포인트를 불러오지 못했어요. 새로고침해 주세요.', summary: null }; });
  onCleanup(() => controller.abort());
}, { immediate: true });

const buy = async (item) => {
  const { label } = describe(item.key);
  if (!window.confirm(`${label}을(를) ${item.price.toLocaleString()}P에 살까요?`)) return;
  busy.value = item.key; message.value = null;
  try {
    const { data: summary } = await api.post('/points/shop', { item: item.key }, { headers: membershipHeaders(), timeout: 15000 });
    data.value = { loading: false, error: '', summary };
    message.value = { ok: true, text: `${label}을(를) 샀어요. 내 계정의 "프로필 꾸미기"에서 바로 쓸 수 있어요.` };
  } catch (error) {
    message.value = { ok: false, text: error?.response?.data?.error || '사지 못했어요. 잠시 후 다시 시도해 주세요.' };
  } finally { busy.value = ''; }
};

const s = computed(() => data.value.summary);
// 종류별 상점 칸. 보여 줄 값(이름, 희귀도, 보유, 부족)을 미리 계산해 두고, 아이템이 없는 종류는 뺀다
const sections = computed(() => {
  const summary = s.value;
  const owned = summary?.owned || [];
  return KINDS.map(({ kind, title, note }) => ({
    kind, title, note,
    list: (summary?.shop || []).filter(i => i.key.startsWith(`${kind}:`)).map(item => {
      const d = describe(item.key);
      return {
        item, d,
        has: owned.includes(item.key),
        short: summary.balance < item.price,
        swatch: d.color ? { '--swatch': d.color, ...(d.gradient && { '--swatch-bg': d.gradient }) } : undefined,
      };
    }),
  })).filter(section => section.list.length);
});
const buyLabel = row => (row.has ? '보유 중' : busy.value === row.item.key ? '사는 중…' : row.short ? `${(row.item.price - s.value.balance).toLocaleString()}P 부족` : '사기');
</script>

<template>
  <div class="ps fade-in">
    <header class="page-header">
      <h1>포인트 상점</h1>
      <p>모은 포인트로 프로필을 꾸며 보세요. 포인트 모으는 법은 <RouterLink to="/quests">오늘의 퀘스트</RouterLink>에서 봐요.</p>
    </header>

    <div v-if="!token" class="ps-card ps-empty">
      <p>포인트는 로그인한 계정에 쌓여요. 지금까지 푼 문제와 승급한 몫도 로그인하면 하루 100문제씩 이어서 받아요.</p>
      <RouterLink to="/account#settings" class="ds-btn ds-btn--primary ds-btn--sm">로그인하기</RouterLink>
    </div>
    <template v-else>
      <section class="ps-hero" aria-label="내 포인트">
        <span class="ps-coin" aria-hidden="true"><i>P</i></span>
        <div class="ps-balance">
          <span>내 포인트</span>
          <strong>{{ s ? s.balance.toLocaleString() : data.loading ? '…' : '–' }}<small>P</small></strong>
        </div>
        <div class="ps-attend">
          <span>{{ s?.streak ? `${s.streak}일 연속 출석 중` : '출석은 접속하면 자동이에요' }}</span>
          <b :class="s?.attendedToday ? 'on' : ''">{{ !s ? '…' : s.attendedToday ? '✓ 오늘 출석 완료' : '오늘 출석을 확인하는 중' }}</b>
        </div>
      </section>
      <p v-if="s?.pendingSolved > 0" class="ps-message" role="status">하루에 {{ s.dailySolvedCap.toLocaleString() }}문제까지 포인트로 쌓여요. 남은 {{ s.pendingSolved.toLocaleString() }}문제 몫은 내일부터 이어서 들어와요.</p>
      <p v-if="data.error" class="ps-message bad" role="alert">{{ data.error }}</p>
      <p v-if="message" :class="['ps-message', { bad: !message.ok }]" :role="message.ok ? 'status' : 'alert'">{{ message.text }}</p>
    </template>

    <!-- 상점에는 포인트와 아이템만 둔다. 오늘의 퀘스트와 포인트 받는 법은 /quests 화면에서 본다 -->
    <section v-for="section in sections" :key="section.kind" class="ps-section">
      <div class="ps-section-head"><h2>{{ section.title }}</h2><span>{{ section.note }}</span></div>
      <Shelf :label="section.title">
        <li v-for="row in section.list" :key="row.item.key" :class="['ps-item', { owned: row.has }, row.d.rarity ? rarityClass(row.d.rarity) : '']">
          <span v-if="row.d.rarity" class="ps-rarity">{{ row.d.rarity }}</span>
          <div class="ps-preview" :style="row.swatch" aria-hidden="true">
            <span v-if="section.kind === 'avatar'" :class="['ps-emoji', row.d.rarity ? `avatar-${rarityClass(row.d.rarity)}` : '']">{{ row.d.value }}</span>
            <span v-if="section.kind === 'theme'" class="ps-swatch" />
            <span v-if="section.kind === 'frame'" :class="['pf-avatar', `frame-${row.d.value}`]" :style="{ '--pf-size': '44px' }">🍪</span>
          </div>
          <b>{{ row.d.label }}</b>
          <span class="ps-price">{{ row.item.price.toLocaleString() }}P</span>
          <button type="button" :class="['ds-btn', 'ds-btn--sm', row.has ? 'ds-btn--ghost' : 'ds-btn--secondary']" :disabled="row.has || row.short || !!busy" @click="buy(row.item)">{{ buyLabel(row) }}</button>
        </li>
      </Shelf>
    </section>

    <section v-if="s" class="ps-section">
      <div class="ps-section-head"><h2>포인트 내역</h2><span>최근 30건</span></div>
      <ul v-if="s.history.length" class="ps-history">
        <li v-for="(h, i) in s.history" :key="`${h.at}-${i}`">
          <span class="ps-history-reason">{{ REASONS[h.reason] || h.reason }}</span>
          <span class="ps-history-memo">{{ h.memo }}</span>
          <time :datetime="h.at">{{ new Date(h.at).toLocaleDateString('ko-KR') }}</time>
          <b :class="h.amount < 0 ? 'minus' : ''">{{ h.amount > 0 ? '+' : '' }}{{ h.amount.toLocaleString() }}P</b>
        </li>
      </ul>
      <p v-else class="ps-none">아직 포인트 내역이 없어요.</p>
    </section>
  </div>
</template>
