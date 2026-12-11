<script setup>
import { computed, onMounted, onUnmounted, ref, shallowRef } from 'vue';
import { RouterLink } from 'vue-router';
import api from '../api';
import { account } from '../sync';
import { visitorId } from '../track';
import TierBadge from './TierBadge.vue';
import ProfileAvatar from './ProfileAvatar.vue';
import { usePublicLooks } from '../profileStore';
import ProfileName from './ProfileName.vue';
import RankMedal from './RankMedal.vue';
import TierGuide from './TierGuide.vue';
import './HomeRank.css';
import { holdSplash } from '../splash';

// 첫 화면 맨 위 "실시간 순위" 카드. 1~3위 시상대만 보여 주고, 내가 4위 아래면 내 순위 한 줄을 아래에 고정한다.
// 읽기만 한다(문제 수 보고 · 기기 동기화는 전체 순위 화면의 SolveRank가 맡는다).
// 서버가 잠들어 있어도 첫 화면이 늦어지지 않게, 마지막으로 받은 순위를 먼저 보여 주고 새 순위로 바꾼다
const CACHE = 'home-rank:v1';
const LIST = 5;
const PODIUM_ORDER = [1, 0, 2]; // 2위 · 1위 · 3위 순서로 놓아 1위가 가운데 오게 한다

function readCache() {
  try {
    const v = JSON.parse(localStorage.getItem(CACHE));
    return v && Array.isArray(v.top) ? v : null;
  } catch { return null; }
}

const rank = shallowRef(readCache());
const failed = ref(false);

const controller = new AbortController();
onMounted(() => {
  const headers = { 'X-Visitor-Id': visitorId(), ...(account() ? { Authorization: `Bearer ${account().token}` } : {}) };
  const request = api.get('/rank/solved', { headers, signal: controller.signal, timeout: 90000 });
  // 저장해 둔 순위가 없으면 첫 로딩 대기 화면이 이 응답을 기다린다(순위 칸이 나중에 끼어들며 화면이 밀리지 않게)
  if (!readCache()) holdSplash(request);
  request
    .then(({ data }) => {
      if (!data || !Array.isArray(data.top)) return;
      rank.value = data;
      try { localStorage.setItem(CACHE, JSON.stringify({ top: data.top, totalSolvers: data.totalSolvers, totalSolved: data.totalSolved, me: data.me })); } catch { /* 저장 못 해도 화면은 그대로 */ }
    })
    .catch(() => { if (!controller.signal.aborted) failed.value = true; });
});
onUnmounted(() => controller.abort());

// 로그인한 계정은 순위에 계정 닉네임으로 나오므로, 서버가 '나'를 못 짚어도 닉네임으로 찾아 표시한다
const top = computed(() => {
  const myName = account()?.nickname;
  const mark = r => ({ ...r, me: r.me || (!!myName && r.nickname === myName) });
  return (rank.value?.top.slice(0, LIST) || []).map(mark);
});
const podium = computed(() => PODIUM_ORDER.map(i => top.value[i]).filter(Boolean));
const me = computed(() => top.value.find(r => r.me) || (rank.value?.me ? { ...rank.value.me, me: true } : null));
const looks = usePublicLooks(() => [...top.value.map(r => r.nickname), me.value?.nickname]);
const toPodium = computed(() => {
  const third = top.value[2];
  return me.value && me.value.rank > 3 && third ? Math.max(1, third.count - me.value.count + 1) : null;
});
const initial = nickname => [...String(nickname || '?')][0];
</script>

<template>
  <section class="hr" aria-labelledby="hr-title">
    <header class="hr-head">
      <h2 id="hr-title"><i class="hr-live" aria-hidden="true" />실시간 순위</h2>
      <span v-if="rank" class="hr-total">함께 {{ (rank.totalSolved || 0).toLocaleString() }}문제</span>
      <span class="hr-actions"><TierGuide /><RouterLink to="/rank" class="hr-more">전체 보기</RouterLink></span>
    </header>

    <p v-if="!rank" class="hr-empty" role="status">{{ failed ? '순위를 불러오지 못했어요.' : '순위를 불러오는 중…' }}</p>
    <template v-else>
      <ol class="hr-podium" aria-label="1위부터 3위">
        <li v-for="r in podium" :key="r.rank" :class="[`hr-step p${r.rank}`, { me: r.me }]" :value="r.rank">
          <RankMedal :rank="r.rank" class-name="hr-medal" />
          <!-- 프로필 아이콘을 크게. 고른 아이콘이 없으면 닉네임 첫 글자 -->
          <span class="hr-face">
            <ProfileAvatar v-if="looks[r.nickname]?.avatar" :look="looks[r.nickname]" :size="r.rank === 1 ? 56 : 48" />
            <span v-else class="hr-initial" aria-hidden="true">{{ initial(r.nickname) }}</span>
          </span>
          <!-- 닉네임 오른쪽에 등급 -->
          <span class="hr-pname" :title="r.nickname">
            <b><ProfileName :nickname="r.nickname" /></b>
            <TierBadge :tier="r.tier" :division="r.division" />
          </span>
          <span class="hr-pcount"><b>{{ Number(r.count).toLocaleString() }}</b>문제</span>
        </li>
      </ol>
      <RouterLink v-if="me && me.rank > 3" to="/rank" class="hr-mine">
        <span class="hr-mine-rank">{{ me.rank }}위</span>
        <TierBadge :tier="me.tier" :division="me.division" />
        <span class="hr-name"><ProfileAvatar :look="looks[me.nickname]" :size="24" /><ProfileName :nickname="me.nickname" /><em>나</em></span>
        <span class="hr-mine-gap">{{ Number(me.count).toLocaleString() }}문제{{ toPodium ? `, 3위까지 ${toPodium.toLocaleString()}문제` : '' }}</span>
      </RouterLink>
      <p v-if="!me" class="hr-hint">문제를 풀면 내 순위가 여기 생겨요</p>
    </template>
  </section>
</template>
