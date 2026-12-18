// 면접 연습 페이지만 단독으로 띄우는 진입점(백엔드 없이 정적 사이트로 배포)
import { createApp, h } from 'vue'
import { createRouter, createWebHashHistory, RouterView } from 'vue-router'
import '../../src/index.css'
import '../../src/styles/ds.css'
import '../../src/App.css'
import '../../src/exam.css'
import '../../src/styles/inner.css'
import '../../src/styles/v2.css'
import '../../src/styles/v2-shared.css'
import '../../src/styles/v2-pages.css'
import './standalone.css'
import InterviewPracticePage from '../../src/pages/InterviewPracticePage.vue'

const router = createRouter({
  history: createWebHashHistory(),
  routes: [
    { path: '/', component: InterviewPracticePage },
    { path: '/:rest(.*)*', redirect: '/' },
  ],
})

const App = { render: () => h('main', { class: 'interview-standalone' }, [h(RouterView)]) }
createApp(App).use(router).mount('#root')
