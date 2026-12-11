import { onMounted } from 'vue';

// 메일 링크로 들어오는 화면들(VerifyEmailPage, ResetPasswordPage, NewsletterLinkPage)이 같이 쓰는 도우미.
// 원본 AuthEmailPage.jsx 안에 있던 것을 화면을 파일마다 나누면서 이리로 옮겼다
export const errorText = (error, fallback) => error?.response?.data?.error || fallback;

// 메일 링크로 들어오는 화면. 토큰은 읽자마자 주소창에서 지워 기록이나 다른 사이트로 새지 않게 한다.
// setup 에서 한 번 부른다. 돌려주는 값은 문자열(없으면 '')
export function useLinkToken(name = 'token') {
  const token = new URLSearchParams(window.location.search).get(name) || '';
  onMounted(() => {
    if (token) window.history.replaceState(window.history.state, '', window.location.pathname);
  });
  return token;
}
