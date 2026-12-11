<script setup>
import { computed, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { COMPANIES, EXAM_CATEGORIES, companyPath } from '../data/examQuestions';
import { usePageMeta } from '../seo';
import CompanyExam from './CompanyExam.vue';
import { HUB_NAMES, companyDescription } from './exam/examUtil';

const route = useRoute();
const router = useRouter();

const company = computed(() => {
  const key = route.params.company;
  return COMPANIES.find(c => c.slug === key || c.key === key);
});
const ready = computed(() => !!company.value?.ready);
// 같은 문제집이 여러 주소(/exam, /web, /cs 등)로 열려도 정규 주소는 메뉴가 쓰는 주소(companyPath) 하나로 모은다
usePageMeta(() => (ready.value
  ? { title: `${company.value.name} 필기 문제집`, description: companyDescription(company.value), path: companyPath(company.value) }
  : {}));
// 없는 문제집이거나 아직 준비되지 않았으면 목록으로 돌려보낸다(원본의 <Navigate to="/exam" replace />)
watch(ready, (ok) => { if (!ok) router.replace('/exam'); }, { immediate: true });

const back = computed(() => {
  const category = EXAM_CATEGORIES.find(c => c.key === company.value?.category);
  return category?.hub ? { to: `/${category.hub}`, label: `← ${HUB_NAMES[category.hub] || category.name}` }
    : category ? { to: `/exam/category/${category.key}`, label: `← ${category.name}` } : undefined;
});
</script>

<template>
  <!-- 주소만 바뀌어 다른 문제집으로 넘어가면 풀이 화면을 새로 만든다 -->
  <CompanyExam v-if="ready" :key="company.key" :company="company" :back="back" />
</template>
