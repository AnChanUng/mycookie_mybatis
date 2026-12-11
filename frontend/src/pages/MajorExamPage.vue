<script setup>
import { computed, ref } from 'vue';
import { RouterLink } from 'vue-router';

const subjects = [
  {
    id: 'os',
    name: '운영체제',
    emoji: '🖥️',
    notes: [
      {
        title: '변수와 스레드',
        lines: [
          { type: 'h', text: '변수' },
          { type: 'li', text: 'code : 실행할 프로그램 코드' },
          { type: 'br' },
          { type: 'h', text: '스레드' },
          { type: 'p', text: '스레드가 독립적으로 가지는 것 : stack, PC(Program Counter), 레지스터' },
          { type: 'p', text: '스레드가 공유하는 것 : heap, data, code' },
        ],
      },
    ],
  },
  {
    id: 'ds',
    name: '자료구조',
    emoji: '🏗️',
    notes: [],
  },
  {
    id: 'db',
    name: '데이터베이스',
    emoji: '🗄️',
    notes: [],
  },
  {
    id: 'se',
    name: '소프트웨어공학',
    emoji: '📐',
    notes: [],
  },
  {
    id: 'dc',
    name: '데이터통신',
    emoji: '📡',
    notes: [],
  },
  {
    id: 'nw',
    name: '네트워크',
    emoji: '🌐',
    notes: [],
  },
];

const activeTab = ref('os');
const current = computed(() => subjects.find(s => s.id === activeTab.value));
</script>

<template>
  <div class="fade-in">
    <div class="page-header">
      <RouterLink to="/major" class="back-link">← 전공필기</RouterLink>
      <h1>전공필기 요약노트</h1>
      <p>금융공기업(코스콤, 금융결제원) 대비</p>
    </div>

    <div class="major-tabs">
      <button
        v-for="s in subjects"
        :key="s.id"
        :class="`major-tab ${activeTab === s.id ? 'active' : ''}`"
        @click="activeTab = s.id"
      >
        {{ s.name }}
      </button>
    </div>

    <div class="major-content">
      <template v-if="current && current.notes.length > 0">
        <div v-for="(note, idx) in current.notes" :key="idx" class="major-note-section">
          <h2 class="major-note-title">{{ note.title }}</h2>
          <div class="major-note-body">
            <template v-for="(line, i) in note.lines" :key="i">
              <h3 v-if="line.type === 'h'" class="note-subtitle">{{ line.text }}</h3>
              <div v-else-if="line.type === 'li'" class="note-bullet">- {{ line.text }}</div>
              <div v-else-if="line.type === 'p'" class="note-line">{{ line.text }}</div>
              <div v-else-if="line.type === 'br'" class="note-spacer" />
            </template>
          </div>
        </div>
      </template>
      <div v-else class="empty">
        <div class="empty-icon">📋</div>
        아직 정리된 내용이 없습니다
      </div>
    </div>
  </div>
</template>
