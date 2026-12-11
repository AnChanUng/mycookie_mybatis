<script setup>
import { computed } from 'vue';
import { RouterLink } from 'vue-router';
import { TIER_FRAMES, TIER_THEMES } from '../profileLook';
import { isUnlocked } from '../data/profileOptions';
import MyPageSection from './MyPageSection.vue';
import Row from './Row.vue';

// 내 계정 > 한눈에 보기
const props = defineProps({
  user: { type: Object, required: true },
  profile: { type: Object, required: true },
  m: { type: Object, default: null },
  tierName: { type: String, default: null },
  badges: { type: Object, required: true },
  hasPassword: { type: Boolean, default: true },
  emailInfo: { type: Object, required: true },
  retryCount: { type: Number, default: 0 },
  loading: { type: Boolean, default: false },
});

// 계정과 보안의 한 줄을 펼친 채로 연다. 원본의 <Link state={{ row }}> 자리: vue-router 는 to 안에 state 를 넣는다
const toSettings = row => ({ path: '/account', hash: '#settings', state: { row } });
const themes = computed(() => TIER_THEMES.filter(t => isUnlocked(t.minTier, props.m?.tier)).length);
const frames = computed(() => TIER_FRAMES.filter(f => f.key !== 'none' && isUnlocked(f.minTier, props.m?.tier)).length);
const badgeText = computed(() => (props.badges.loading ? '불러오는 중…' : props.badges.error ? '배지를 불러오지 못했어요'
  : props.badges.values.length ? props.badges.values.map(b => b.name).join(', ') : '부여된 배지가 없어요'));
const tierText = computed(() => (!props.m ? '등급을 불러오는 중…' : props.m.nextThreshold == null ? `${props.tierName}, 최고 등급`
  : `${props.tierName}, 다음 단계까지 ${props.m.remaining.toLocaleString()}문제`));
</script>

<template>
  <!-- 같은 /account 안의 메뉴(#)로 가는 링크라 RouterLink 가 붙이는 aria-current="page" 는 뺀다 -->
  <MyPageSection title="내 프로필" :to="{ hash: '#customize' }">
    <Row icon="user" label="닉네임" :value="user.nickname">
      <template #action><RouterLink class="mypage-row-btn" :to="toSettings('nickname')" :aria-current="undefined">변경</RouterLink></template>
    </Row>
    <Row icon="message" label="한 줄 소개" :value="profile.bio || '아직 없어요'">
      <template #action><RouterLink class="mypage-row-btn" :to="{ hash: '#customize' }" :aria-current="undefined">수정</RouterLink></template>
    </Row>
    <Row icon="palette" label="프로필 꾸미기" :value="`테마 ${themes}개, 테두리 ${frames}개를 쓸 수 있어요`">
      <template #action><RouterLink class="mypage-row-btn is-accent" :to="{ hash: '#customize' }" :aria-current="undefined">꾸미기</RouterLink></template>
    </Row>
    <Row icon="medal" label="교육생 배지" :value="badgeText" />
  </MyPageSection>
  <MyPageSection title="계정과 보안" :to="{ hash: '#settings' }">
    <Row icon="lock" label="비밀번호" :value="hasPassword ? '설정됨' : '아직 없어요'">
      <template #action><RouterLink class="mypage-row-btn" :to="toSettings('password')" :aria-current="undefined">{{ hasPassword ? '변경' : '만들기' }}</RouterLink></template>
    </Row>
    <Row icon="mail" label="비밀번호 찾기 이메일" :value="emailInfo.email || '등록 안 됨'">
      <template #action><RouterLink class="mypage-row-btn" :to="toSettings('email')" :aria-current="undefined">{{ emailInfo.email ? '변경' : '등록' }}</RouterLink></template>
    </Row>
    <Row icon="link" label="간편 로그인" value="소셜 계정 연결">
      <template #action><RouterLink class="mypage-row-btn" :to="toSettings('social')" :aria-current="undefined">관리</RouterLink></template>
    </Row>
  </MyPageSection>
  <MyPageSection title="내 학습" :to="{ hash: '#records' }">
    <Row icon="medal" label="등급" :value="tierText">
      <template #action><RouterLink class="mypage-row-btn" :to="{ hash: '#records' }" :aria-current="undefined">보기</RouterLink></template>
    </Row>
    <Row icon="chart" label="풀이 기록" :value="m ? `누적 ${m.solvedCount.toLocaleString()}문제` : '약한 주제와 최근 푼 문제'">
      <template #action><RouterLink class="mypage-row-btn" :to="{ hash: '#records' }" :aria-current="undefined">보기</RouterLink></template>
    </Row>
    <Row v-if="retryCount > 0" icon="retry" label="오답 다시 풀기" :value="`계정에 남은 오답 ${retryCount}문제`">
      <template #action><RouterLink class="mypage-row-btn" to="/account/retry">풀기</RouterLink></template>
    </Row>
    <Row v-else icon="retry" label="오답노트" :value="loading ? '기록을 불러오는 중…' : '틀린 문제 모아 보기'">
      <template #action><RouterLink class="mypage-row-btn" to="/weak">보기</RouterLink></template>
    </Row>
  </MyPageSection>
</template>
