import { createRouter, createWebHistory, START_LOCATION } from 'vue-router';
import api from '../api';
import { MAINTENANCE } from '../maintenance';
import { applySeo } from '../seo';

// 예전 주소를 새 주소로 보낸다. 주소 값(?a=)과 #은 넘기지 않는다
const moved = (path, hash = '') => () => ({ path, query: {}, hash });

// 예전 기업 소식(/news)은 기술블로그 화면의 뉴스룸으로 합쳤다. 회사 고르기 같은 주소 값은 그대로 넘긴다.
// 예전 주소의 회사가 기술블로그에만 있으면(예: 토스) 뉴스룸 대신 기술블로그로 보내 회사 조건을 지킨다
async function newsRedirect(to) {
  const first = value => (Array.isArray(value) ? value[0] : value);
  const company = first(to.query.company) || '';
  let kind = 'newsroom';
  if (company) {
    try {
      const { data } = await api.get('/news', { params: { kind: 'newsroom', page: 0, size: 1 }, timeout: 15000 });
      kind = (data.companies || []).includes(company) ? 'newsroom' : 'tech';
    } catch { kind = 'newsroom'; }
  }
  const query = { ...to.query };
  if (kind === 'tech') delete query.kind; else query.kind = kind;
  return { path: '/tech-blogs', query, replace: true };
}

// 평소 주소. 바깥 틀(머리말, 푸터)은 Layout이 그리고, 안쪽 화면은 Layout의 <RouterView />에 들어간다
const siteRoutes = [
  {
    path: '/',
    component: () => import('../components/Layout.vue'),
    children: [
      { path: '', component: () => import('../pages/Main.vue') },
      // AI 학습 코치는 내렸다. 예전 주소는 첫 화면으로 보낸다
      { path: 'study-coach', redirect: '/' },
      { path: 'intro', component: () => import('../pages/Landing.vue') },
      { path: 'all', component: () => import('../pages/Home.vue') },
      { path: 'category/:slug', component: () => import('../pages/CategoryPage.vue') },
      { path: 'question/:id', component: () => import('../pages/QuestionPage.vue') },
      { path: 'account', component: () => import('../pages/AccountPage.vue') },
      { path: 'account/retry', component: () => import('../pages/AccountRetryPage.vue') },
      { path: 'daily/:day', component: () => import('../pages/DailyPracticePage.vue') },
      { path: 'concepts/:slug', component: () => import('../pages/ConceptPage.vue') },
      { path: 'auth/callback', component: () => import('../pages/AuthCallbackPage.vue') },
      { path: 'auth/verify-email', component: () => import('../pages/VerifyEmailPage.vue') },
      { path: 'auth/reset-password', component: () => import('../pages/ResetPasswordPage.vue') },
      { path: 'newsletter/confirm', component: () => import('../pages/NewsletterConfirmPage.vue') },
      { path: 'newsletter/unsubscribe', component: () => import('../pages/NewsletterUnsubscribePage.vue') },
      // 내 학습은 내 계정 안으로 옮겼다. 예전 주소는 그 메뉴로 보낸다
      { path: 'stats', redirect: moved('/account', '#records') },
      { path: 'cs', component: () => import('../pages/CsHubPage.vue') },
      { path: 'cs/:company', component: () => import('../pages/ExamCompanyPage.vue') },
      { path: 'interview', component: () => import('../pages/InterviewPracticePage.vue') },
      { path: 'technical-interview', redirect: moved('/cs') },
      { path: 'ai-interview', redirect: moved('/') },
      { path: 'notes/:id?', component: () => import('../pages/CsNotesPage.vue') },
      // 예전 기업 소식은 기술블로그 화면의 뉴스룸으로 합쳤다. 회사 고르기(?company=)는 그대로 넘긴다
      // beforeEnter가 항상 다른 주소로 보내므로 component는 쓰이지 않는다(라우트 정의에 꼭 있어야 해서 둔다)
      { path: 'news', beforeEnter: newsRedirect, component: () => import('../pages/NotFoundPage.vue') },
      { path: 'web-essentials/:id?', component: () => import('../pages/WebEssentialsPage.vue') },
      { path: 'notes/web-essentials', redirect: to => ({ path: '/web-essentials', query: to.query, hash: to.hash }) },
      { path: 'web', component: () => import('../pages/WebPage.vue') },
      { path: 'tech-blogs', component: () => import('../pages/TechBlogsPage.vue') },
      { path: 'certifications', component: () => import('../pages/CertificationsPage.vue') },
      { path: 'web/practical/architecture/:id?', redirect: moved('/web') },
      { path: 'web/practical/spring-written', component: () => import('../pages/SpringWrittenPractice.vue') },
      { path: 'web/:company', component: () => import('../pages/ExamCompanyPage.vue') },
      { path: 'feedback', component: () => import('../pages/FeedbackPage.vue') },
      { path: 'tiers', component: () => import('../pages/TierShopPage.vue') },
      { path: 'rank', component: () => import('../pages/RankPage.vue') },
      { path: 'shop', component: () => import('../pages/PointShopPage.vue') },
      { path: 'quests', component: () => import('../pages/QuestPage.vue') },
      { path: 'payments/success', component: () => import('../pages/PaymentResultPage.vue'), props: { ok: true } },
      { path: 'payments/fail', component: () => import('../pages/PaymentResultPage.vue'), props: { ok: false } },
      { path: 'ai', component: () => import('../pages/AiPage.vue') },
      { path: 'ai/:company', component: () => import('../pages/ExamCompanyPage.vue') },
      { path: 'major', component: () => import('../pages/MajorPage.vue') },
      { path: 'major/:company', component: () => import('../pages/ExamCompanyPage.vue') },
      { path: 'major-exam', component: () => import('../pages/MajorExamPage.vue') },
      { path: 'exam', component: () => import('../pages/ExamListPage.vue') },
      { path: 'exam/category/:category', component: () => import('../pages/ExamListPage.vue') },
      { path: 'exam/:company', component: () => import('../pages/ExamCompanyPage.vue') },
      // 예전 SSAFY 메뉴. DB 문제집은 웹 개발 아래(/web/db)로 옮겼다
      { path: 'ssafy', redirect: moved('/web') },
      { path: 'ssafy/:rest(.*)*', redirect: moved('/web/db') },
      { path: 'aptitude', component: () => import('../pages/AptitudePage.vue') },
      { path: 'aptitude/:company', component: () => import('../pages/ExamCompanyPage.vue') },
      { path: 'topics', component: () => import('../pages/TopicPage.vue') },
      { path: 'algo', component: () => import('../pages/AlgoPage.vue') },
      { path: 'calc', component: () => import('../pages/CalcPage.vue') },
      { path: 'promotion-exam', component: () => import('../pages/PromotionExamPage.vue') },
      { path: 'bug-hunt', component: () => import('../pages/BugHuntPage.vue') },
      { path: 'duel', component: () => import('../pages/DuelPage.vue') },
      { path: 'duel/:code', component: () => import('../pages/DuelPage.vue') },
      { path: 'ncs', component: () => import('../pages/NcsPage.vue') },
      { path: 'search', component: () => import('../pages/SearchPage.vue') },
      { path: 'weak', component: () => import('../pages/WeakPage.vue') },
      { path: 'changelog', component: () => import('../pages/ChangelogPage.vue') },
      { path: 'terms', component: () => import('../pages/LegalPage.vue'), props: { kind: 'terms' } },
      { path: 'privacy', component: () => import('../pages/LegalPage.vue'), props: { kind: 'privacy' } },
      { path: ':pathMatch(.*)*', component: () => import('../pages/NotFoundPage.vue') },
    ],
  },
];

// 화면 코드는 그 주소에 처음 들어갈 때 불러온다(위 목록의 () => import(...))

// 리뉴얼 안내 기간(maintenance.js)의 주소. 패치노트와 약관만 열고 나머지는 모두 안내 화면으로 보낸다
const open = (path, component, props) => ({
  path,
  component: () => import('../RenewalShell.vue'),
  props: { footer: true },
  children: [{ path: '', component, props }],
});
const maintenanceRoutes = [
  open('/changelog', () => import('../pages/ChangelogPage.vue')),
  open('/terms', () => import('../pages/LegalPage.vue'), { kind: 'terms' }),
  open('/privacy', () => import('../pages/LegalPage.vue'), { kind: 'privacy' }),
  { path: '/:pathMatch(.*)*', component: () => import('../RenewalNotice.vue') },
];

const router = createRouter({
  history: createWebHistory(),
  routes: MAINTENANCE ? maintenanceRoutes : siteRoutes,
  // 링크를 눌러 다른 화면으로 가면 새 화면을 맨 위부터 보여 준다.
  // 뒤로 가기, 앞으로 가기(saved가 있다)는 보던 자리로 돌아가고, #으로 화면 안 특정 칸을 가리키는 주소는 건드리지 않는다.
  // 같은 화면에서 주소 값(?탭=, ?회사= 같은)만 바뀔 때는 보던 자리를 지킨다
  scrollBehavior(to, from, saved) {
    if (saved) return { ...saved, behavior: 'instant' };
    if (to.hash || to.path === from.path) return false;
    // 질문 주소(/notes/:id, /web-essentials/:id)는 화면이 그 질문으로 직접 내려가므로 맨 위로 올리지 않는다
    if (to.params.id && /^\/(notes|web-essentials)\//.test(to.path)) return false;
    // html에 scroll-behavior: smooth가 걸려 있어, 부드럽게 올라가다 새 화면이 그려지며 멈추지 않게 바로 옮긴다
    return { top: 0, left: 0, behavior: 'instant' };
  },
});

// 경로가 바뀌면 제목, 설명을 경로 기본값으로 되돌린다. 새 화면의 usePageMeta가 그 뒤에 덮어쓴다
router.afterEach((to, from, failure) => {
  if (failure || MAINTENANCE) return;
  if (from === START_LOCATION || to.path !== from.path) applySeo(to.path);
});

export default router;
