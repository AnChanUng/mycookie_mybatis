<script setup>
import { computed, h, ref, watch } from 'vue';
import { linkedProviders, OAUTH_LABELS, oauthProviders, startOAuth } from '../sync';

// 소셜(구글 · 네이버 · 카카오) · 깃허브 로그인 버튼. 서버에 키가 등록된 제공자만 보인다.
// 로그아웃 상태: 로그인 카드 맨 위에 버튼을 두 열로 나란히 놓고 구분선을 붙인다. 새 가입은 여기서만 된다(처음 들어온 소셜 계정 → 닉네임 정하기).
// 로그인 상태: 아직 연결하지 않은 제공자를 작은 "연결" 버튼으로 보여 준다
const props = defineProps({
  user: { type: Object, default: null },
});

// GitHub 로고(Octicons mark-github, MIT). 글자만으로는 알아보기 어려워 로고를 쓴다
const GITHUB_PATH = 'M8 0C3.58 0 0 3.58 0 8c0 3.54 2.29 6.53 5.47 7.59.4.07.55-.17.55-.38 0-.19-.01-.82-.01-1.49-2.01.37-2.53-.49-2.69-.94-.09-.23-.48-.94-.82-1.13-.28-.15-.68-.52-.01-.53.63-.01 1.08.58 1.23.82.72 1.21 1.87.87 2.33.66.07-.52.28-.87.51-1.07-1.78-.2-3.64-.89-3.64-3.95 0-.87.31-1.59.82-2.15-.08-.2-.36-1.02.08-2.12 0 0 .67-.21 2.2.82.64-.18 1.32-.27 2-.27s1.36.09 2 .27c1.53-1.04 2.2-.82 2.2-.82.44 1.1.16 1.92.08 2.12.51.56.82 1.27.82 2.15 0 3.07-1.87 3.75-3.65 3.95.29.25.54.73.54 1.48 0 1.07-.01 1.93-.01 2.2 0 .21.15.46.55.38A8.01 8.01 0 0016 8c0-4.42-3.58-8-8-8z';
// 제공자 표시. 각 회사 색 위에 한 글자(깃허브는 로고)를 얹는다
const MARKS = { google: 'G', naver: 'N', kakao: 'K', ssafy: 'S' };
// 원본의 MARKS[p](JSX 값) 자리. 템플릿에서 <ProviderMark :provider="p" /> 로 쓴다
const ProviderMark = ({ provider }) => (provider === 'github'
  ? h('svg', { viewBox: '0 0 16 16', width: '1.5em', height: '1.5em', fill: 'currentColor', focusable: 'false' }, [h('path', { d: GITHUB_PATH })])
  : MARKS[provider]);
ProviderMark.props = ['provider'];
// 로그아웃 화면에서 크게 보여 줄 대표 제공자. 없으면(키가 안 들어 있으면) 목록 첫 번째가 대표가 된다
const PRIMARY_PROVIDER = 'google';
const name = p => (p === 'ssafy' ? 'SSAFY' : OAUTH_LABELS[p]);

const providers = ref([]);
const loaded = ref(false);
const linked = ref([]);
const busy = ref('');
const message = ref('');

watch(() => props.user, (user, _old, onCleanup) => {
  let stale = false;
  oauthProviders().then(list => { if (!stale) providers.value = list; }).catch(() => {}).finally(() => { if (!stale) loaded.value = true; });
  if (user) linkedProviders().then(list => { if (!stale) linked.value = list; }).catch(() => {});
  onCleanup(() => { stale = true; });
}, { immediate: true });

async function go(provider) {
  busy.value = provider; message.value = '';
  try { await startOAuth(provider); }
  catch (error) { message.value = error?.response?.data?.error || '로그인 화면을 열지 못했습니다. 잠시 후 다시 시도해 주세요.'; busy.value = ''; }
}

// 로그아웃 상태: 대표 하나는 큰 버튼, 나머지는 이름을 붙인 동그란 아이콘 한 줄(제공자가 늘어도 아이콘만 하나씩 는다)
const primary = computed(() => (providers.value.includes(PRIMARY_PROVIDER) ? PRIMARY_PROVIDER : providers.value[0]));
const others = computed(() => providers.value.filter(p => p !== primary.value));
</script>

<template>
  <!-- 새 가입은 간편 로그인으로만 받으므로, 로그아웃 상태에서 쓸 수 있는 제공자가 없으면 그 사실을 알린다 -->
  <template v-if="!providers.length">
    <p v-if="user" class="account-hint">아직 연결할 수 있는 간편 로그인이 없어요.</p>
    <p v-else-if="loaded" class="account-hint" role="status">지금은 간편 로그인을 쓸 수 없어 새 가입을 받지 못해요. 이미 계정이 있다면 아래에서 로그인해 주세요.</p>
  </template>
  <!-- 로그인 상태: 아직 연결하지 않은 제공자를 작은 버튼으로 -->
  <div v-else-if="user" class="social-login">
    <div class="social-login-buttons">
      <template v-for="p in providers" :key="p">
        <span v-if="linked.includes(p)" :class="`social-btn ${p} linked`"><i class="social-mark" aria-hidden="true">✓</i>{{ OAUTH_LABELS[p] }} 연결됨</span>
        <button v-else type="button" :class="`social-btn ${p}`" :disabled="!!busy" @click="go(p)">
          <i class="social-mark" aria-hidden="true"><ProviderMark :provider="p" /></i>
          {{ busy === p ? '이동 중…' : `${OAUTH_LABELS[p]} 연결하기` }}
        </button>
      </template>
    </div>
    <p v-if="message" class="auth-message" role="alert">{{ message }}</p>
  </div>
  <div v-else class="social-login social-login--row">
    <button type="button" :class="`social-btn social-primary ${primary}`" :disabled="!!busy" @click="go(primary)">
      <i class="social-mark" aria-hidden="true"><ProviderMark :provider="primary" /></i>
      {{ busy === primary ? '이동 중…' : `${name(primary)}로 시작하기` }}
    </button>
    <div v-if="others.length > 0" class="social-icons" role="group" aria-label="다른 간편 로그인">
      <button v-for="p in others" :key="p" type="button" :class="`social-icon ${p}`" :disabled="!!busy"
        :aria-label="`${name(p)}로 시작하기`" :title="`${name(p)}로 시작하기`" @click="go(p)">
        <i class="social-mark" aria-hidden="true"><template v-if="busy === p">…</template><ProviderMark v-else :provider="p" /></i>
        <span aria-hidden="true">{{ name(p) }}</span>
      </button>
    </div>
    <p v-if="message" class="auth-message" role="alert">{{ message }}</p>
    <div class="auth-divider" aria-hidden="true" />
  </div>
</template>
