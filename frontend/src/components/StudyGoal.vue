<script setup>
import { computed, ref } from 'vue';
import { RouterLink } from 'vue-router';
import { daysLeft, loadExams, saveExams } from '../schedule';

const WEEKDAYS = ['일', '월', '화', '수', '목', '금', '토'];

// 시험 일정 · D-day를 한 줄로 보여 준다. 문제은행이 걸린 시험은 그 은행으로 이어지고,
// "편집"으로 일정을 직접 넣고 뺄 수 있다. 지난 시험은 줄에서 자동으로 빠진다
const exams = ref(loadExams());
const editing = ref(false);
const banks = ref(null); // 편집을 열 때만 문제은행 목록을 불러온다

const update = (next) => { exams.value = next; saveExams(next); };
const change = (i, patch) => update(exams.value.map((e, n) => (n === i ? { ...e, ...patch } : e)));

const openEditor = () => {
  editing.value = true;
  if (banks.value) return;
  import('../data/examQuestions')
    .then(m => { banks.value = m.COMPANIES.filter(c => c.ready).map(c => ({ name: c.name, to: m.companyPath(c) })); })
    .catch(() => { banks.value = []; });
};

// 문제은행을 고르면 주소를 걸고, 이름이 비어 있으면 그 은행 이름으로 채운다
const linkBank = (i, to) => {
  const bank = banks.value?.find(b => b.to === to);
  change(i, { to: to || undefined, ...(bank && !exams.value[i].name.trim() ? { name: bank.name } : {}) });
};

const upcoming = computed(() => exams.value
  .map(e => {
    const day = new Date(`${e.date}T00:00:00`);
    return { ...e, left: daysLeft(e.date), when: `${day.getMonth() + 1}.${day.getDate()} (${WEEKDAYS[day.getDay()]})` };
  })
  .filter(e => e.name.trim() && e.left !== null && e.left >= 0)
  .sort((a, b) => a.left - b.left));
</script>

<template>
  <div class="goal-strip">
    <span class="goal-label">시험 일정</span>
    <!-- 문제은행이 걸려 있으면 링크, 아니면 글자만 -->
    <component :is="e.to ? RouterLink : 'span'" v-for="(e, i) in upcoming" :key="i" :to="e.to || undefined" class="goal-exam" :title="e.when">
      <span class="goal-title">{{ e.name }}</span>
      <span class="goal-dday">{{ e.left === 0 ? 'D-DAY' : `D-${e.left}` }}</span>
    </component>
    <span v-if="upcoming.length === 0" class="goal-none">등록된 일정이 없습니다</span>
    <button type="button" class="goal-edit" @click="editing ? (editing = false) : openEditor()">{{ editing ? '닫기' : '편집' }}</button>
  </div>

  <div v-if="editing" class="goal-editor">
    <div v-for="(e, i) in exams" :key="i" class="goal-row">
      <input type="text" placeholder="시험 이름" maxlength="20" :value="e.name" @input="change(i, { name: $event.target.value })" />
      <input type="date" :value="e.date" @input="change(i, { date: $event.target.value })" />
      <!-- 고른 값은 option의 selected로 맞춘다(목록이 나중에 도착해도 지금 걸린 연결이 그대로 골라져 있게) -->
      <select @change="linkBank(i, $event.target.value)">
        <option value="" :selected="!e.to">문제집 연결 안 함</option>
        <!-- 목록을 아직 못 받았어도 지금 걸린 연결은 지워지지 않게 그대로 보여 준다 -->
        <option v-if="e.to && !banks?.some(b => b.to === e.to)" :value="e.to" selected>연결됨</option>
        <option v-for="b in banks || []" :key="b.to" :value="b.to" :selected="b.to === e.to">{{ b.name }}</option>
      </select>
      <button type="button" class="goal-del" aria-label="일정 삭제" @click="update(exams.filter((_, n) => n !== i))">✕</button>
    </div>
    <div class="goal-editor-foot">
      <button type="button" class="goal-edit" @click="update([...exams, { name: '', date: '' }])">+ 일정 추가</button>
      <span>문제집을 연결하면 그 문제집 화면에 하루 목표가 나옵니다. 일정은 이 브라우저에 저장됩니다.</span>
    </div>
  </div>
</template>
