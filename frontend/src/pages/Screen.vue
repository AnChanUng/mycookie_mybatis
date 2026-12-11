<script setup>
// 구역마다 보여 줄 큰 화면. 화면에 들어오면 안의 장면이 반복 재생된다
// Vue: 원본 Landing.jsx 안에 있던 컴포넌트를 따로 뺐다
defineProps({ kind: { type: String, required: true } });

const EXAM_OPTIONS = ['상호 배제', '점유와 대기', '선점 가능', '순환 대기'];
const APT_PICKS = [36, 40, 42, 48];
const BLOG_POSTS = [
  ['결제 API에서 중복 요청 막기', '멱등성 키 설계'],
  ['대규모 트래픽에서 캐시 다루기', '캐시 스탬피드 대응'],
  ['쿠버네티스로 무중단 배포하기', '롤링 업데이트 실전'],
  ['검색 서비스 응답을 절반으로', '색인 구조 개선기'],
  ['MSA에서 트랜잭션 나누기', '사가 패턴 적용기'],
];
// 같은 목록을 두 번 이어 붙여 끊김 없이 흐르게 한다
const BLOG_ROWS = [0, 1].flatMap(k => BLOG_POSTS.map(([t, s]) => ({ key: `${k}${t}`, t, s })));
</script>

<template>
  <div v-if="kind === 'exam'" class="ls ls-exam">
    <span class="ls-chip">금융공기업 IT, 1회</span>
    <strong>교착상태가 일어나는 네 가지 조건이 아닌 것은?</strong>
    <span v-for="(o, i) in EXAM_OPTIONS" :key="o" :class="`ls-opt o${i}`"><i>{{ i + 1 }}</i>{{ o }}</span>
    <span class="ls-result">정답이에요. 비선점이어야 교착상태가 생겨요</span>
  </div>
  <div v-else-if="kind === 'web'" class="ls ls-code">
    <!-- pre 안의 공백은 그대로 그려지므로 줄 사이를 띄우지 않고 한 줄로 붙여 쓴다 -->
    <pre><span class="l1">@Transactional</span><span class="l2">public void order(Long id) {</span><span class="l3">  stock.decrease(id);</span><span class="l4 bug">  mail.send(user);</span><span class="l5">}</span></pre>
    <span class="ls-note">롤백되어도 메일은 이미 나가요. 커밋 뒤에 보내도록 고쳐 볼까요?</span>
  </div>
  <div v-else-if="kind === 'ai'" class="ls ls-ai">
    <div class="ls-ai-chart">
      <small>학습 손실과 검증 손실</small>
      <svg viewBox="0 0 300 120" preserveAspectRatio="none">
        <path class="train" d="M0 10 C60 60, 120 90, 300 108" />
        <path class="valid" d="M0 18 C60 62, 110 78, 160 74 S250 50, 300 36" />
      </svg>
    </div>
    <strong>검증 손실이 다시 오르기 시작했어요. 무엇을 의심해야 할까요?</strong>
    <span class="ls-chip ok">과적합</span>
  </div>
  <div v-else-if="kind === 'aptitude'" class="ls ls-apt">
    <div class="ls-timer"><svg viewBox="0 0 44 44"><circle cx="22" cy="22" r="19" /><circle class="run" cx="22" cy="22" r="19" /></svg><b>0:42</b></div>
    <div>
      <small>수리, 수열</small>
      <strong>2, 6, 12, 20, 30, ( ? )</strong>
      <div class="ls-apt-picks"><span v-for="n in APT_PICKS" :key="n" :class="n === 42 ? 'right' : ''">{{ n }}</span></div>
    </div>
  </div>
  <div v-else-if="kind === 'interview'" class="ls ls-iv">
    <span class="ls-chip">운영체제</span>
    <strong>프로세스와 스레드는 메모리 측면에서 무엇이 다른가요?</strong>
    <div class="ls-wave"><i v-for="i in 24" :key="i" :style="{ animationDelay: `${((i - 1) % 6) * 0.12}s` }" /></div>
    <span class="ls-rec"><b /> 내 답변 녹음 중 0:12</span>
    <span class="ls-answer">스레드는 같은 프로세스의 코드, 데이터, 힙을 함께 쓰고 스택만 따로 가져요.</span>
  </div>
  <div v-else-if="kind === 'blog'" class="ls ls-blog">
    <small class="ls-blog-head">따끈한 새 글</small>
    <div class="ls-blog-feed">
      <div v-for="row in BLOG_ROWS" :key="row.key" class="ls-blog-row"><span class="ls-thumb" /><span><b>{{ row.t }}</b><small>{{ row.s }}</small></span></div>
    </div>
  </div>
  <!-- 쿠키 도우미 -->
  <div v-else class="ls ls-chat">
    <p class="q">③번은 왜 틀렸어요?</p>
    <p class="a">③은 선점 가능이라서 틀렸어요. 교착상태는 자원을 빼앗을 수 없는 비선점일 때 생겨요.</p>
    <p class="q q2">그럼 교착상태는 어떻게 막아요?</p>
    <p class="a a2">네 조건 중 하나만 깨면 돼요. 예를 들어 자원에 순서를 매겨 순환 대기를 없애요.</p>
  </div>
</template>
