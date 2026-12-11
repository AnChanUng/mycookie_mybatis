<script setup>
// 첫 화면 뒤로 흐르는 기능 화면 조각들(영상의 장면처럼 세 줄이 서로 다른 속도로 흐른다)
// Vue: 원본 Landing.jsx 안에 있던 컴포넌트를 따로 뺐다
const REEL = [
  [['전공필기', '교착상태가 일어나는 네 가지 조건이 아닌 것은?'], ['웹 개발', '@Transactional 안에서 메일을 보내면?'], ['인적성', '수열의 다음 수를 고르세요'], ['기술면접', 'TCP와 UDP는 무엇이 다른가요?']],
  [['AI', '과적합을 줄이는 방법이 아닌 것은?'], ['기술블로그', '결제 API에서 중복 요청 막기'], ['쿠키 도우미', '③번은 왜 틀렸어요?'], ['실시간 대결', '같은 10문제로 1:1 대결']],
  [['오답노트', '틀린 문제만 모아 다시 풀기'], ['웹노트', 'JPA 변경 감지는 언제 일어날까요?'], ['전공노트', '프로세스와 스레드의 메모리 차이'], ['내 학습', '연속 학습 12일째']],
];
</script>

<template>
  <div class="lp-reel" aria-hidden="true">
    <div v-for="(col, i) in REEL" :key="i" :class="`lp-reel-col c${i}`">
      <div v-for="([tag, text], j) in [...col, ...col]" :key="j" class="lp-reel-card">
        <small>{{ tag }}</small>
        <b>{{ text }}</b>
        <span class="lp-reel-line" /><span class="lp-reel-line short" />
      </div>
    </div>
  </div>
</template>
