import { onMounted, onUnmounted, ref } from 'vue';
import api from '../api';

// 첫 화면의 읽을거리(HomeTicker, HomeReads)가 함께 쓰는 글 불러오기.
// 기업 기술블로그(/tech-blogs)가 매일 모으는 새 글을 쓴다. 뉴스룸 글은 빼고 개발 글만 고른다.
// Vue: 원본 HomeReads.jsx 안의 usePosts, usePicks 훅. 컴포넌트를 파일 둘로 나누면서 함께 쓰는 부분을 여기로 옮겼다
const isDevPost = item => item?.url && item?.title && !/뉴스룸|newsroom/i.test(item.source || '');

let shared = null; // 띠와 읽을거리가 한 번만 불러오게 같은 요청을 나눠 쓴다
function loadPosts() {
  if (!shared) {
    shared = api.get('/news', { params: { page: 0, kind: 'tech' }, timeout: 15000 })
      .then(({ data }) => (data?.items || []).filter(isDevPost))
      .catch(() => []);
  }
  return shared;
}

/** 새 글 목록. 불러오는 중에는 null. 돌려주는 값: ref */
export function usePosts() {
  const posts = ref(null);
  let alive = true;
  onMounted(() => { loadPosts().then(list => { if (alive) posts.value = list; }); });
  onUnmounted(() => { alive = false; });
  return posts;
}

// 이번 주 추천. 3개보다 적거나 못 불러오면 null(최신 글로 대신한다). 불러오는 중에는 undefined
// 서버처럼 한국 시간 월요일로 주를 나눠, 주가 바뀌면 화면을 새로고침하지 않아도 새 추천을 다시 받는다
const weekKey = () => {
  const kst = new Date(Date.now() + 9 * 3600_000);
  kst.setUTCDate(kst.getUTCDate() - ((kst.getUTCDay() + 6) % 7));
  return kst.toISOString().slice(0, 10);
};
let sharedPicks = null;
let sharedWeek = '';
/** 돌려주는 값: ref */
export function usePicks() {
  const picks = ref(undefined);
  let alive = true;
  onMounted(() => {
    const week = weekKey();
    if (!sharedPicks || sharedWeek !== week) {
      sharedWeek = week;
      sharedPicks = api.get('/news/picks', { timeout: 15000 })
        .then(({ data }) => { const items = (data?.items || []).filter(isDevPost); return items.length >= 3 ? items : null; })
        .catch(() => null);
    }
    sharedPicks.then(list => { if (alive) picks.value = list; });
  });
  onUnmounted(() => { alive = false; });
  return picks;
}
