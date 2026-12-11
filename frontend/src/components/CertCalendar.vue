<script setup>
import { computed, ref } from 'vue';
import { CHECKED_AT, EVENTS, FIRST_MONTH, KINDS, LAST_MONTH, PENDING } from '../data/certSchedule';
import { dayLabel, koreanDay } from '../data/todayCs';
import './CertCalendar.css';

const WEEKDAYS = ['일', '월', '화', '수', '목', '금', '토'];
const pad = n => String(n).padStart(2, '0');

function addMonth(month, step) {
  const [y, m] = month.split('-').map(Number);
  const d = new Date(Date.UTC(y, m - 1 + step, 1));
  return `${d.getUTCFullYear()}-${pad(d.getUTCMonth() + 1)}`;
}

const short = day => {
  const d = new Date(`${day}T00:00:00Z`);
  return `${d.getUTCMonth() + 1}.${d.getUTCDate()}(${WEEKDAYS[d.getUTCDay()]})`;
};

// 달력 칸에 적을 말. 접수 기간은 시작일과 마감일에만 적어 칸이 가득 차지 않게 한다
function labelOn(event, day) {
  if (event.kind === 'apply') {
    if (day === event.start) return '접수 시작';
    return day === event.end ? '접수 마감' : null;
  }
  return day >= event.start && day <= event.end ? KINDS[event.kind] : null;
}

const today = dayLabel(koreanDay());
const firstShown = () => {
  const now = today.slice(0, 7);
  if (now < FIRST_MONTH) return FIRST_MONTH;
  return now > LAST_MONTH ? LAST_MONTH : now;
};
const month = ref(firstShown());
const year = computed(() => Number(month.value.split('-')[0]));
const mon = computed(() => Number(month.value.split('-')[1]));
const blank = computed(() => new Date(Date.UTC(year.value, mon.value - 1, 1)).getUTCDay());
const list = computed(() => EVENTS.filter(e => e.start.slice(0, 7) <= month.value && e.end.slice(0, 7) >= month.value)
  .sort((a, b) => a.start.localeCompare(b.start)));
// 날마다 그 칸에 적을 일정 칩(적을 말이 있는 일정만)
const days = computed(() => {
  const length = new Date(Date.UTC(year.value, mon.value, 0)).getUTCDate();
  return Array.from({ length }, (_, i) => {
    const day = `${month.value}-${pad(i + 1)}`;
    return { day, chips: list.value.map(e => ({ e, label: labelOn(e, day) })).filter(c => c.label) };
  });
});
</script>

<template>
  <section class="cert-cal" aria-labelledby="cert-cal-title">
    <div class="cert-cal-head">
      <button type="button" :disabled="month <= FIRST_MONTH" aria-label="이전 달" @click="month = addMonth(month, -1)">‹</button>
      <h2 id="cert-cal-title" aria-live="polite">{{ year }}년 {{ mon }}월 시험 일정</h2>
      <button type="button" :disabled="month >= LAST_MONTH" aria-label="다음 달" @click="month = addMonth(month, 1)">›</button>
    </div>
    <!-- 달력은 눈으로 훑는 용도라 읽기 도구에는 아래 목록을 읽어 준다 -->
    <div class="cert-cal-grid" aria-hidden="true">
      <span v-for="w in WEEKDAYS" :key="w" class="cert-cal-week">{{ w }}</span>
      <span v-for="i in blank" :key="`blank-${i}`" />
      <div v-for="d in days" :key="d.day" :class="['cert-cal-day', { today: d.day === today }]">
        <b>{{ Number(d.day.slice(8)) }}</b>
        <span v-for="c in d.chips" :key="c.e.cert + c.e.title" :class="`cert-cal-chip ${c.e.kind}`" :title="`${c.e.cert} ${c.e.title}`"><em>{{ c.label }}</em> {{ c.e.cert }}</span>
      </div>
    </div>
    <ul v-if="list.length" class="cert-cal-list">
      <li v-for="e in list" :key="e.cert + e.title">
        <span :class="`cert-cal-chip ${e.kind}`">{{ KINDS[e.kind] }}</span>
        <time :datetime="e.start">{{ short(e.start) }}{{ e.end !== e.start ? ` ~ ${short(e.end)}` : '' }}</time>
        <a :href="e.href" target="_blank" rel="noopener noreferrer"><b>{{ e.cert }}</b> {{ e.title }}<span class="sr-only"> (공식 일정, 새 탭에서 열림)</span></a>
      </li>
    </ul>
    <p v-else class="cert-cal-empty">이 달에 확인된 일정이 없어요.</p>
    <p class="cert-cal-note">
      {{ CHECKED_AT.replaceAll('-', '.') }}에 시험 기관 발표를 확인했어요. 일정은 바뀔 수 있으니 접수 전에 공식 사이트를 확인하세요. AWS 자격증은 원하는 날짜를 골라 예약해요.
    </p>
    <p class="cert-cal-note">
      2027년 일정을 아직 확인하지 못한 곳: <span v-for="(p, i) in PENDING" :key="p.name">{{ i > 0 ? ', ' : '' }}<a :href="p.href" target="_blank" rel="noopener noreferrer">{{ p.name }}</a></span>
    </p>
  </section>
</template>
