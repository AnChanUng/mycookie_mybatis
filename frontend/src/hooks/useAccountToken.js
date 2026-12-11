import { onScopeDispose, ref } from 'vue';
import { account, onAccountChange } from '../sync';

// 로그인한 계정의 토큰을 ref로 돌려준다(로그인하지 않았으면 ''). 로그인, 로그아웃, 다른 탭의 계정 변경을 따라간다.
// React의 useSyncExternalStore(onAccountChange, () => account()?.token || '') 자리에 쓴다
export function useAccountToken() {
  const token = ref(account()?.token || '');
  const off = onAccountChange(() => { token.value = account()?.token || ''; });
  onScopeDispose(off);
  return token;
}
