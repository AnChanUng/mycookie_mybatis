<script setup>
import { computed } from 'vue';
import { account } from '../../sync';
import { useAccountToken } from '../../hooks/useAccountToken';

// 풀이 화면 맨 위(돌아가기 링크, 틀린문제·북마크 바로가기, 제목, 저장 위치 안내).
// 원본은 CompanyExamWithProgress 안의 header(title, links) 함수였다. Vue에서는 컴포넌트로 뺐다
defineProps({
  back: { type: Object, required: true },
  title: { type: String, default: '' },
  links: { type: Boolean, default: true },
  view: { type: String, default: '' }, // 지금 화면 이름(wrongbook, markbook 이면 그 버튼을 켠 모양으로)
  wrongCount: { type: Number, default: 0 }, // 한 번이라도 틀린 문제 수
  markCount: { type: Number, default: 0 },
});
const emit = defineEmits(['book']); // 'wrongbook' | 'markbook'

// 로그인, 로그아웃을 따라 다시 그리도록 토큰을 읽어 둔다
const token = useAccountToken();
const user = computed(() => { void token.value; return account(); });
</script>

<template>
  <div class="page-header exam-page-header">
    <RouterLink :to="back.to" class="back-link">{{ back.label }}</RouterLink>
    <div v-if="links" class="exam-books">
      <button
        type="button"
        :class="`exam-book wrong${view === 'wrongbook' ? ' on' : ''}${wrongCount ? ' has' : ''}`"
        :disabled="!wrongCount"
        :title="wrongCount ? '틀린 문제는 자동으로 쌓여요. 한 번이라도 틀린 문제를 모아 봅니다' : '아직 틀린 문제가 없습니다. 문제를 틀리면 자동으로 쌓입니다'"
        @click="emit('book', 'wrongbook')"
      >
        <span class="n">{{ wrongCount }}</span>
        <span class="t"><i aria-hidden="true">✕</i>틀린문제</span>
      </button>
      <button
        type="button"
        :class="`exam-book mark${view === 'markbook' ? ' on' : ''}${markCount ? ' has' : ''}`"
        :disabled="!markCount"
        :title="markCount ? '내가 ★로 고른, 다시 풀고 싶은 문제 모아보기' : '아직 북마크한 문제가 없습니다. 다시 풀고 싶은 문제에 ☆를 눌러 두세요'"
        @click="emit('book', 'markbook')"
      >
        <span class="n">{{ markCount }}</span>
        <span class="t"><i aria-hidden="true">★</i>북마크</span>
      </button>
    </div>
    <h1>{{ title }}</h1>
    <div v-if="user" class="exam-sync cloud"><i />{{ user.nickname }} 계정에 저장돼서 다른 기기에서도 같은 기록을 볼 수 있어요</div>
    <div v-else class="exam-sync local"><i />지금은 이 브라우저에만 저장돼요. 로그인하면 다른 기기에서도 이어서 풀 수 있어요</div>
  </div>
</template>
