<script setup>
import HubHeader from '../components/HubHeader.vue';
import CertCalendar from '../components/CertCalendar.vue';
import CertTile from './CertTile.vue';
import './CertificationsPage.css';

const AWS_BOOKING = 'https://aws.amazon.com/ko/certification/certification-prep/testing/';
const DATAQ = 'https://www.dataq.or.kr/';

// 분야별로 묶어 한 화면에 모두 보이게 한다. extra는 처음 도전하기 좋은 입문 자격증
const GROUPS = [
  {
    key: 'dev', title: '개발과 보안', icon: '💻', tone: 'var(--tone-exam)',
    items: [
      { name: '정보처리기사', description: '소프트웨어 개발, DB, 정보시스템 기본기', provider: 'Q-Net', href: 'https://www.q-net.or.kr/rcv001.do?id=rcv00103&gSite=Q&gId=' },
      { name: '정보보안기사', description: '시스템, 네트워크, 애플리케이션 보안', provider: 'KCA', href: 'https://www.cq.or.kr/' },
    ],
  },
  {
    key: 'data', title: '데이터와 AI', icon: '📊', tone: 'var(--tone-ai)',
    items: [
      { name: '빅데이터분석기사', description: '데이터 전처리, 분석, 모델링', provider: '데이터자격검정', href: DATAQ },
      { name: 'SQLD', description: '데이터 모델링과 SQL 기본기', provider: '데이터자격검정', href: DATAQ },
      { name: 'ADsP', description: '분석 기획과 통계 기초', provider: '데이터자격검정', href: DATAQ },
      { name: 'AICE Associate', description: 'Python 데이터 분석과 AI 모델링', provider: 'AICE', href: 'https://aice.study/certi/examSchedule' },
    ],
  },
  {
    key: 'cloud', title: '클라우드', icon: '☁️', tone: 'var(--tone-web)',
    items: [
      { name: 'AWS SAA-C03', description: '클라우드 아키텍처 설계', provider: 'AWS', href: AWS_BOOKING },
      { name: 'AWS DVA-C03', description: 'AWS 애플리케이션 개발', provider: 'AWS', href: AWS_BOOKING },
      { name: 'AWS AIF-C01', description: 'AI 개념과 AWS AI 서비스 입문', provider: 'AWS', href: AWS_BOOKING, extra: true },
    ],
  },
  {
    key: 'infra', title: '서버와 네트워크', icon: '🐧', tone: 'var(--tone-cert)',
    items: [
      { name: '리눅스마스터 2급', description: 'Linux 명령어와 시스템 관리', provider: 'KAIT', href: 'https://www.ihd.or.kr/', extra: true },
      { name: '네트워크관리사 2급', description: '네트워크 구축과 운영', provider: '한국정보통신자격협회', href: 'https://www.icqa.or.kr/cn/index.php', extra: true },
    ],
  },
];

const total = GROUPS.reduce((sum, g) => sum + g.items.length, 0);
</script>

<template>
  <div class="fade-in">
    <HubHeader
      art="cert" tone="var(--tone-cert)" eyebrow="자격증" title="추천 자격증"
      desc="개발, 데이터, AI, 클라우드 분야의 자격증을 모았어요. 누르면 공식 접수 사이트가 새 탭에서 열려요."
    />
    <section class="cert-board" :aria-label="`추천 자격증 ${total}개`">
      <div v-for="group in GROUPS" :key="group.key" :class="`cert-group cert-group--${group.key}`" :style="{ '--tone': group.tone }">
        <h2 class="cert-group-title">
          <span class="cert-group-icon" aria-hidden="true">{{ group.icon }}</span>
          {{ group.title }}
          <span class="cert-group-count">{{ group.items.length }}</span>
        </h2>
        <div class="cert-group-list">
          <CertTile v-for="item in group.items" :key="item.name" :item="item" />
        </div>
      </div>
    </section>
    <CertCalendar />
  </div>
</template>
