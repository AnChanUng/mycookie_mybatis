import { createApp, nextTick } from 'vue'
import './index.css'
import './styles/ds.css'
import App from './App.vue'
import router from './router'
import { splashReady } from './splash'

createApp(App).use(router).mount('#root')

// 첫 화면 코드가 다 불러와져 그려진 뒤에 첫 로딩 대기 화면(index.html의 #boot-splash)을 걷어 낸다.
// 첫 이동이 실패해도 걷어 낸다
const ready = () => nextTick(splashReady)
router.isReady().then(ready, ready)
