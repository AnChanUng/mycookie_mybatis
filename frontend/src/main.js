import { createApp, nextTick } from 'vue'
import './index.css'
import './styles/ds.css'
import App from './App.vue'
import router from './router'
import { splashReady } from './splash'
import { verifyAccount } from './sync'

createApp(App).use(router).mount('#root')

// 저장된 로그인이 아직 유효한지 확인한다(화면을 막지 않는다)
verifyAccount()

// 첫 화면 코드가 다 불러와져 그려진 뒤에 첫 로딩 대기 화면(index.html의 #boot-splash)을 걷어 낸다.
// 첫 이동이 실패해도 걷어 낸다
const ready = () => nextTick(splashReady)
router.isReady().then(ready, ready)
