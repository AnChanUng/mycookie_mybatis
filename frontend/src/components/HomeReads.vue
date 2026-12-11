<script setup>
import { computed, ref } from 'vue';
import { RouterLink } from 'vue-router';
import { addToShelf, loadShelf, toggleShelf } from '../techBlogShelf';
import LineIcon from './LineIcon.vue';
import Thumb from './Thumb.vue';
import { usePicks, usePosts } from './homeReadsPosts';
import './HomeReads.css';

// 첫 화면의 읽을거리: 흐르는 소식 띠(HomeTicker)와 "이번 주 읽을거리"(HomeReads).
// 기업 기술블로그(/tech-blogs)가 매일 모으는 새 글을 쓴다. 뉴스룸 글은 빼고 개발 글만 고른다.
// 이번 주 읽을거리는 매주 LLM이 지난 일주일 글에서 골라 둔 추천(GET /news/picks)을 한 줄 이유와 함께 먼저 쓰고, 추천이 없으면 최신 글을 쓴다.
// 글을 열면 "읽은 글", 책갈피를 누르면 "나중에 읽기"에 담겨 기술블로그 화면과 같은 기록을 쓴다
// Vue: 소식 띠는 HomeTicker.vue, 썸네일은 Thumb.vue, 글 불러오기는 homeReadsPosts.js로 나눴다
const shortDate = iso => { const d = new Date(iso); return Number.isNaN(d.getTime()) ? '' : `${d.getMonth() + 1}월 ${d.getDate()}일`; };

/** "이번 주 읽을거리": 가장 새 글 하나를 크게, 다음 네 글은 목록으로 */
const posts = usePosts();
const picks = usePicks();
const saved = ref(new Set(loadShelf('saved').map(a => a.url)));
// 추천을 불러오는 동안(undefined)은 그리지 않아 최신 글이 잠깐 보였다 바뀌지 않게 한다
const list = computed(() => {
  if (picks.value === undefined) return null;
  const all = picks.value || posts.value;
  return all && all.length >= 3 ? all.slice(0, 5) : null;
});
const first = computed(() => list.value[0]);
const rest = computed(() => list.value.slice(1));
const toggle = post => { saved.value = new Set(toggleShelf('saved', post).map(a => a.url)); };
const open = post => addToShelf('read', post);
</script>

<template>
  <section v-if="list" class="mn-section rd" aria-labelledby="rd-title">
    <div class="mn-section-head">
      <h2 id="rd-title">이번 주 읽을거리</h2>
      <span class="mn-note">{{ picks ? '취업 준비에 도움 될 기술블로그 글을 골랐어요' : '기업 기술블로그 새 글' }}</span>
      <RouterLink to="/tech-blogs" class="mn-section-more">전체 보기 <LineIcon name="chevron" :size="14" /></RouterLink>
    </div>
    <div class="rd-grid">
      <a class="rd-feature" :href="first.url" target="_blank" rel="noopener noreferrer" @click="open(first)">
        <Thumb :post="first" big />
        <span class="rd-meta">{{ first.source }}<i />{{ shortDate(first.publishedAt) }}</span>
        <b class="rd-title">{{ first.title }}</b>
        <span v-if="first.reason" class="rd-why">{{ first.reason }}</span>
        <span v-if="first.topics?.length > 0" class="rd-topics"><i v-for="t in first.topics" :key="t">{{ t }}</i></span>
        <small v-if="!first.reason && first.summary" class="rd-summary">{{ first.summary }}</small>
      </a>
      <ul class="rd-list">
        <li v-for="post in rest" :key="post.url" class="rd-row">
          <a :href="post.url" target="_blank" rel="noopener noreferrer" @click="open(post)">
            <Thumb :post="post" />
            <span class="rd-row-text">
              <span class="rd-meta">{{ post.company }}<i />{{ shortDate(post.publishedAt) }}</span>
              <b class="rd-title">{{ post.title }}</b>
              <span v-if="post.reason" class="rd-why">{{ post.reason }}</span>
            </span>
          </a>
          <button type="button" :class="['rd-save', { on: saved.has(post.url) }]" :aria-pressed="saved.has(post.url)"
            :aria-label="saved.has(post.url) ? '나중에 읽기에서 빼기' : '나중에 읽기에 담기'" @click="toggle(post)">
            <svg width="18" height="18" viewBox="0 0 20 20" aria-hidden="true"><path d="M5 3h10v14l-5-3.5L5 17z" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linejoin="round" /></svg>
          </button>
        </li>
      </ul>
    </div>
  </section>
</template>
