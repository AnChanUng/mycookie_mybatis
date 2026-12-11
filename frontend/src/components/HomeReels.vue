<script setup>
import { computed, onMounted, onUnmounted, ref, shallowRef, useTemplateRef, watch } from 'vue';
import { RouterLink } from 'vue-router';
import { REELS_PROFILE, mergeReels, nextReelAt, publishedReels, reelEmbedUrl, viewLabel } from '../data/interviewReels';
import LineIcon from './LineIcon.vue';
import ReelEmbed from './ReelEmbed.vue';
import ReelCard from './ReelCard.vue';
import { fetchLive } from './homeReelsLive';
import './HomeReels.css';

// 홈 맨 아래 "Shorts" 줄. 인스타그램에 올린 신입 백엔드 면접 퀴즈 릴스를 사이트 안에서 바로 보여 준다.
// 게시된 편은 카드 자리에 인스타그램 공식 재생기(iframe)를 그대로 띄워, 누르면 그 자리에서 재생된다(영상은 인스타그램 재생기 안에서 재생).
// 재생기는 화면 가까이 왔을 때만 불러와(loading="lazy") 첫 화면 무게를 그대로 둔다. 주소가 아직 없는 편은 썸네일 카드로 프로필 릴스 목록을 연다.
// 서버가 인스타그램에서 10분마다 읽어 둔 새 릴스(GET /reels)를 저장소 목록과 합쳐, 올리기만 하면 주소를 적지 않아도 맨 왼쪽에 뜬다.
// 서버가 꺼져 있거나 늦으면 저장소 목록만으로 그린다(실패는 null).
// Vue: 재생기와 썸네일 카드는 ReelEmbed.vue, ReelCard.vue로 나눴다

// 주소가 아직 없는 편(썸네일 카드)은 서버가 실패했을 때(down)만 보여 준다. 서버를 기다리는 동안과 서버가 답한 뒤에는
// 주소가 생긴 편만 재생기로 보여, 오후 6시 공개 직후 카드 하나만 재생기들 사이에 섞여 보이지 않게 한다
const live = shallowRef({ list: mergeReels(), down: false });
const now = ref(Date.now());
const tick = ref(0);
watch(tick, (_value, _old, onCleanup) => {
  let alive = true;
  fetchLive().then(items => {
    if (!alive) return;
    live.value = items === null ? { ...live.value, down: true } : { list: mergeReels(items), down: false };
    now.value = Date.now();
  });
  onCleanup(() => { alive = false; });
}, { immediate: true });
// 화면을 띄워 둔 채로도 새 편이 나타나게 다시 묻는다: 다음 편 공개 시각이 되면, 그리고 막 공개됐는데
// 서버가 아직 주소를 못 받은 편이 있으면 5분 뒤에(서버는 10분마다 인스타그램을 읽는다)
watch([now, live], (_value, _old, onCleanup) => {
  const at0 = now.value;
  const recent = r => !r.url && Date.parse(r.publishAt) <= at0 && at0 - Date.parse(r.publishAt) < 3600_000;
  const waiting = !live.value.down && live.value.list.some(recent);
  const at = nextReelAt(at0, live.value.list);
  const delays = [waiting ? 5 * 60_000 : null, at === null ? null : at - at0 + 1000].filter(v => v !== null);
  if (!delays.length) return;
  const id = setTimeout(() => { tick.value += 1; }, Math.min(Math.max(Math.min(...delays), 1000), 2 ** 31 - 1));
  onCleanup(() => clearTimeout(id));
}, { immediate: true });

const reels = computed(() => publishedReels(now.value, live.value.list, { needUrl: !live.value.down }));
const shelf = useTemplateRef('shelf');
const edges = ref({ previous: false, next: false });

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
      <a :href="REELS_PROFILE" target="_blank" rel="noopener noreferrer" class="mn-section-more">인스타그램에서 보기 <LineIcon name="chevron" :size="14" /></a>
    </div>
    <div class="rl-carousel">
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
