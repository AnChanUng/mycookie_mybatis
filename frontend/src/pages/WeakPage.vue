<script setup>
import { computed } from 'vue';
import { RouterLink } from 'vue-router';
import { allQuestions } from '../data/examQuestions';
import { ACCOUNT_BANKS, bankPath } from '../accountRecords';
import { dailyWrongRows } from '../dailyPracticeRecords';
import { recordsVersion } from '../hooks/useExamProgress';
import DailyWrongSection from './DailyWrongSection.vue';
import PracticalLink from './PracticalLink.vue';
import BarRow from './BarRow.vue';
import Tile from './Tile.vue';
import WrongNote from './WrongNote.vue';
import './DailyPracticePage.css';
import './WeakPage.css';

// 문제은행마다 따로 쌓이는 풀이 기록을 한자리에 모아, 어느 영역이 약한지 보여 준다.
// 이 브라우저의 기록을 읽는다. 로그인해 있으면 공통 틀이 다른 기기 기록을 받아 여기에 합쳐 두고(useProgressPull), 합쳐지면 다시 센다.
// 계정에 저장되는 문제집(ACCOUNT_BANKS: 공개 문제은행, 주제별 통합, 버그 찾기)만 돈다
function readStats(key) {
  try {
    const raw = localStorage.getItem(`exam-progress:${key}`);
    return raw ? (JSON.parse(raw) || {}) : {};
  } catch {
    return {};
  }
}

const rate = (c, w) => (c + w ? Math.round(c / (c + w) * 100) : null);

// 은행이 달라도 영역 이름이 같으면 한 줄로 합친다 (예: 여러 은행의 "데이터베이스")
function collect() {
  const areas = new Map();
  const topics = new Map();
  const banks = [];
  const wrongs = []; // 한 번이라도 틀린 문제를 문제집 구분 없이 한 목록으로
  let seen = 0, correct = 0, wrong = 0, total = 0, marks = 0, lastAt = 0;

  for (const bank of ACCOUNT_BANKS) {
    const saved = readStats(bank.key);
    const stats = saved.stats || {};
    const questions = allQuestions(bank);
    let bankSeen = 0, bankC = 0, bankW = 0, bankOpen = 0, bankEver = 0;

    for (const q of questions) {
      total++;
      const s = stats[q.id];
      if (!s || !(s.c || s.w)) continue;
      seen++;
      bankSeen++;
      correct += s.c;
      wrong += s.w;
      bankC += s.c;
      bankW += s.w;
      if (s.last === 'w') bankOpen++;
      if (s.w > 0) { bankEver++; wrongs.push({ key: `${bank.key}:${q.id}`, bank, q, s }); }
      if ((s.at || 0) > lastAt) lastAt = s.at || 0;

      const areaName = bank.sections?.[q.sec]?.name || q.sec || '기타';
      const area = areas.get(areaName) || { name: areaName, c: 0, w: 0, open: 0, banks: new Set() };
      area.c += s.c;
      area.w += s.w;
      if (s.last === 'w') area.open++;
      area.banks.add(bank.key);
      areas.set(areaName, area);

      if (q.topic) {
        const topic = topics.get(q.topic) || { name: q.topic, area: areaName, c: 0, w: 0 };
        topic.c += s.c;
        topic.w += s.w;
        topics.set(q.topic, topic);
      }
    }

    marks += Object.values(saved.marks || {}).filter(m => m?.on).length;
    // 아직 손대지 않은 문제은행도 넣어서 전체 진도를 한눈에 보게 한다
    if (bank.ready !== false) {
      banks.push({
        key: bank.key, name: bank.name, seen: bankSeen, total: questions.length,
        percent: rate(bankC, bankW), open: bankOpen, ever: bankEver,
        to: bankPath(bank),
      });
    }
  }

  const byWeakest = (a, b) => rate(a.c, a.w) - rate(b.c, b.w) || (b.c + b.w) - (a.c + a.w);
  return {
    seen, total, correct, wrong, marks, lastAt,
    percent: rate(correct, wrong),
    areas: [...areas.values()].sort(byWeakest),
    // 한 번만 푼 주제는 정답률이 0% 아니면 100%라 판단에 쓸 수 없어 2회 이상만 본다
    topics: [...topics.values()].filter(t => t.c + t.w >= 2).sort(byWeakest).slice(0, 15),
    banks: banks.sort((a, b) => b.open - a.open || b.seen - a.seen),
    everWrong: banks.reduce((n, b) => n + b.ever, 0),
    wrongs,
  };
}

const fmtDay = (ts) => {
  if (!ts) return '–';
  const d = new Date(ts);
  return `${d.getFullYear()}.${String(d.getMonth() + 1).padStart(2, '0')}.${String(d.getDate()).padStart(2, '0')}`;
};

// 다른 기기 기록을 받아 합쳤거나 계정이 바뀌면 다시 센다(기록은 저장소에 있어 바뀐 횟수로만 다시 읽는다)
const s = computed(() => { void recordsVersion.value; return collect(); });
const daily = computed(() => { void recordsVersion.value; return dailyWrongRows(); });
const worst = computed(() => s.value.areas[0]);
const hasExam = computed(() => s.value.seen > 0);
const openTotal = computed(() => s.value.banks.reduce((n, b) => n + b.open, 0));
</script>

<template>
  <div v-if="!s.seen && !daily.length" class="fade-in">
    <div class="page-header">
      <RouterLink to="/" class="back-link">← 홈으로</RouterLink>
      <h1>오답노트</h1>
    </div>
    <section class="weak-hero">
      <p class="weak-hero-k">다시 풀 문제</p>
      <p class="weak-hero-n"><b>0</b>문제</p>
      <RouterLink class="weak-hero-cta" to="/exam">문제 풀러 가기<span aria-hidden="true">→</span></RouterLink>
      <p class="weak-hero-empty">아직 풀이 기록이 없습니다. 틀린 문제는 여기에 자동으로 모여요.</p>
    </section>
    <PracticalLink />
  </div>

  <div v-else class="fade-in">
    <div class="page-header">
      <RouterLink to="/" class="back-link">← 홈으로</RouterLink>
      <h1>오답노트</h1>
    </div>

    <WrongNote :rows="s.wrongs" />

    <DailyWrongSection v-if="daily.length > 0" :rows="daily" />

    <details v-if="hasExam" class="weak-analysis">
      <summary>학습 분석 보기 <small>정답률, 약한 영역, 문제은행별 진도{{ s.lastAt ? `, 마지막 풀이 ${fmtDay(s.lastAt)}` : '' }}</small></summary>
      <div class="exam-stats">
        <Tile k="푼 문제" :v="s.seen" unit=" 문제" :sub="`전체 ${s.total}문제 중 ${Math.round(s.seen / s.total * 100)}%`" />
        <Tile k="전체 정답률" :v="s.percent" unit=" %" :sub="`맞힘 ${s.correct}, 틀림 ${s.wrong}`" />
        <Tile k="다시 풀 문제" :v="openTotal" unit=" 문제" sub="마지막 풀이에서 틀린 문제" />
        <Tile k="북마크" :v="s.marks" unit=" 문제" sub="별표로 표시해 둔 문제" />
      </div>

      <p v-if="worst && worst.c + worst.w >= 3" class="weak-worst">가장 약한 영역은 <b>{{ worst.name }}</b>, 정답률 {{ rate(worst.c, worst.w) }}%</p>

      <div class="section-title">영역별 정답률</div>
      <ul class="weak-bars">
        <BarRow v-for="a in s.areas" :key="a.name" :name="a.name" :pct="rate(a.c, a.w)" :meta="`${a.c + a.w}회 풀이${a.open ? `, 틀린 상태 ${a.open}` : ''}`" />
      </ul>

      <template v-if="s.topics.length > 0">
        <div class="section-title">약한 세부 주제</div>
        <ul class="weak-bars">
          <BarRow v-for="t in s.topics" :key="t.name" :name="t.name" :pct="rate(t.c, t.w)" :meta="`${t.area}, ${t.c + t.w}회 풀이`" />
        </ul>
      </template>

      <div class="section-title">문제은행별 진도</div>
      <ul class="weak-banks">
        <li v-for="b in s.banks" :key="b.key">
          <RouterLink :to="b.to">
            <span class="weak-bank-name">{{ b.name }}<small>{{ b.seen }} / {{ b.total }}문제{{ b.seen ? `, 정답률 ${b.percent}%` : '' }}</small></span>
            <span class="weak-bar" aria-hidden="true"><i :style="{ width: `${Math.round(b.seen / b.total * 100)}%` }" /></span>
            <span class="weak-bank-go">{{ !b.seen ? '시작하기' : b.open ? `오답 ${b.open}` : '이어서 풀기' }}</span>
          </RouterLink>
        </li>
      </ul>
    </details>
    <PracticalLink />
  </div>
</template>
