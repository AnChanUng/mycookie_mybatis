<script setup>
import { computed, onMounted, onUnmounted, ref, shallowRef, useTemplateRef, watch } from 'vue';
import { RouterLink } from 'vue-router';
import { REELS_PROFILE, mergeReels, nextReelAt, onInstagram, publishedReels, reelEmbedUrl, viewLabel } from '../data/interviewReels';
import LineIcon from './LineIcon.vue';
import ReelEmbed from './ReelEmbed.vue';
import ReelCard from './ReelCard.vue';
import { fetchLive } from './homeReelsLive';
import './HomeReels.css';

// 홈 맨 아래 "Shorts" 줄. 인스타그램에 올린 신입 백엔드 면접 퀴즈 릴스를 사이트 안에서 바로 보여 준다.
// 게시된 편은 카드 자리에 인스타그램 공식 재생기(iframe)를 그대로 띄워, 누르면 그 자리에서 재생된다(영상은 인스타그램 재생기 안에서 재생).
// 재생기는 화면 가까이 왔을 때만 불러와(loading="lazy") 첫 화면 무게를 그대로 둔다. 주소가 아직 없는 편은 썸네일 카드로 프로필 릴스 목록을 연다.
// 서버가 인스타그램에서 10분마다 읽어 둔 새 릴스(GET /reels)를 저장소 목록과 합쳐, 올리기만 하면 주소를 적지 않아도 맨 왼쪽에 뜬다.
// 재생기와 썸네일 카드는 ReelEmbed.vue, ReelCard.vue에 있다

// 인스타그램이 지금 돌려주는 편(서버의 GET /reels)만 재생기로 보여 준다. 인스타그램에서 지우거나 보관(숨김)한 편은
// 서버 목록에서 빠지므로 저장소에 주소가 적혀 있어도 띄우지 않는다(지운 편이 빈 재생기로 보이지도 않는다).
// 서버가 답하기 전에는 줄을 그리지 않아(items가 null) 숨긴 편이 잠깐 비치지 않게 하고,
// 서버가 실패하면 마지막으로 받은 목록을 그대로 둔다(한 번도 못 받았으면 줄을 그리지 않는다)
const live = shallowRef({ list: mergeReels(), items: null });
const now = ref(Date.now());
const tick = ref(0);
watch(tick, (_value, _old, onCleanup) => {
  let alive = true;
  fetchLive().then(items => {
    if (!alive) return;
    if (items !== null) live.value = { list: mergeReels(items), items };
    now.value = Date.now();
  });
  onCleanup(() => { alive = false; });
}, { immediate: true });
// 화면을 띄워 둔 채로도 새 편이 나타나게 다시 묻는다: 다음 편 공개 시각이 되면, 그리고 막 공개됐는데
// 서버가 아직 주소를 못 받은 편이 있으면 5분 뒤에(서버는 10분마다 인스타그램을 읽는다)
watch([now, live], (_value, _old, onCleanup) => {
  const at0 = now.value;
  const recent = r => !r.url && Date.parse(r.publishAt) <= at0 && at0 - Date.parse(r.publishAt) < 3600_000;
  const waiting = live.value.items !== null && live.value.list.some(recent);
  const at = nextReelAt(at0, live.value.list);
  const delays = [waiting ? 5 * 60_000 : null, at === null ? null : at - at0 + 1000].filter(v => v !== null);
  if (!delays.length) return;
  const id = setTimeout(() => { tick.value += 1; }, Math.min(Math.max(Math.min(...delays), 1000), 2 ** 31 - 1));
  onCleanup(() => clearTimeout(id));
}, { immediate: true });

const reels = computed(() => (live.value.items === null ? [] : onInstagram(publishedReels(now.value, live.value.list, { needUrl: true }), live.value.items)));
const shelf = useTemplateRef('shelf');
// previous, next: 그쪽으로 더 넘길 것이 있는지. pages, page: 한 번에 보이는 만큼을 한 쪽으로 쳤을 때 전체 쪽 수와 지금 쪽(위의 점에 쓴다)
const edges = ref({ previous: false, next: false, pages: 1, page: 0 });
// 한 번에 보이는 너비를 한 쪽으로 쳐서 전체 쪽 수와 지금 쪽을 센다. 끝까지 넘겼으면 마지막 쪽이다
function pageOf(list) {
  const view = list.clientWidth || 1;
  const pages = Math.max(1, Math.ceil((list.scrollWidth - 1) / view));
  const atEnd = list.scrollLeft + view >= list.scrollWidth - 1;
  return { pages, page: atEnd ? pages - 1 : Math.min(pages - 1, Math.round(list.scrollLeft / view)) };
}

// 줄의 양 끝에 더 볼 것이 있는지 잰다. 편 수가 바뀌면(줄이 새로 그려지면) 다시 건다
let unbindShelf = null;
function bindShelf() {
  unbindShelf?.();
  unbindShelf = null;
  const list = shelf.value;
  if (!list) return;
  const measure = () => {
    edges.value = {
      previous: list.scrollLeft > 1,
      next: list.scrollLeft + list.clientWidth < list.scrollWidth - 1,
      ...pageOf(list),
    };
  };
  measure();
  const observer = new ResizeObserver(measure);
  observer.observe(list);
  list.addEventListener('scroll', measure, { passive: true });
  unbindShelf = () => {
    observer.disconnect();
    list.removeEventListener('scroll', measure);
  };
}
onMounted(bindShelf);
watch(() => reels.value.length, bindShelf, { flush: 'post' });
onUnmounted(() => unbindShelf?.());

// 점을 누르면 그 쪽으로 간다
function goPage(page) {
  const list = shelf.value;
  list.scrollTo({ left: page * list.clientWidth });
}

function moveShelf(direction) {
  const list = shelf.value;
  const cards = list.children;
  if (cards.length < 2) return;
  const step = cards[1].offsetLeft - cards[0].offsetLeft;
  const visible = Math.max(1, Math.floor(list.clientWidth / step));
  list.scrollBy({ left: direction * visible * step });
}
</script>

<template>
  <section v-if="reels.length" class="mn-section rl" aria-labelledby="rl-title">
    <div class="mn-section-head">
      <h2 id="rl-title">Shorts</h2>
      <span class="mn-note">신입 백엔드 면접</span>
      <!-- 몇 쪽이 있고 지금 어디인지 보여 주는 점(제목 줄 오른쪽, 더 보기 앞). 한 쪽에 다 보이면 그리지 않는다 -->
      <div v-if="edges.pages > 1" class="rl-dots" role="group" aria-label="Shorts 쪽 고르기">
        <button v-for="(_, i) in edges.pages" :key="i" type="button" class="rl-dot" :aria-label="`${i + 1}번째 쪽, 전체 ${edges.pages}쪽`"
          :aria-current="i === edges.page ? 'true' : undefined" @click="goPage(i)" />
      </div>
      <a :href="REELS_PROFILE" target="_blank" rel="noopener noreferrer" class="mn-section-more">인스타그램에서 보기 <LineIcon name="chevron" :size="14" /></a>
    </div>
    <div :class="['rl-carousel', { 'has-previous': edges.previous, 'has-next': edges.next }]">
      <ul ref="shelf" class="rl-shelf">
        <li v-for="r in reels" :key="r.id" class="rl-item">
          <ReelEmbed v-if="reelEmbedUrl(r)" :reel="r" />
          <ReelCard v-else :reel="r" />
          <span v-if="viewLabel(r.views)" class="rl-views"><LineIcon name="play" :size="12" />{{ viewLabel(r.views) }}</span>
          <RouterLink v-if="r.practice" class="rl-practice" :to="`/search?q=${encodeURIComponent(r.practice)}`">이 문제 풀어 보기 <LineIcon name="chevron" :size="14" /></RouterLink>
        </li>
      </ul>
      <button v-if="edges.previous" type="button" class="rl-arrow rl-arrow--previous"
        aria-label="이전 Shorts 보기" @click="moveShelf(-1)"><LineIcon name="chevron" :size="22" /></button>
      <button v-if="edges.next" type="button" class="rl-arrow rl-arrow--next"
        aria-label="다음 Shorts 보기" @click="moveShelf(1)"><LineIcon name="chevron" :size="22" /></button>
    </div>
  </section>
</template>
