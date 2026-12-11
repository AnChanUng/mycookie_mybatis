// 문제 풀이 화면(ExamCompanyPage 와 그 하위 컴포넌트)이 함께 쓰는 값과 도우미.
// 원본은 ExamCompanyPage.jsx 한 파일 안에 있었고, Vue로 옮기며 컴포넌트를 파일로 나누면서 따로 뺐다
import { CPP_GROUPS } from '../../data/examQuestions';

export const CIRC = ['①', '②', '③', '④', '⑤'];

// 단답형·서술형(kind)은 보기 없이 답을 직접 써 보고 모범답안과 비교한다. 답은 'r'(맞음) / 'w'(틀림)으로 기록
export const isRight = (q, a) => (q.kind ? a === 'r' : a === q.a);
export const normAns = (s) => s.replace(/[\s()[\]{}.,·'"`_-]/g, '').toLowerCase();

// 따로 상단 메뉴를 가진 분류(hub)에서 풀이 화면을 열었을 때 돌아갈 메뉴 이름
export const HUB_NAMES = { ssafy: 'SSAFY', aptitude: 'NCS/인적성', major: '필기이론', web: '웹', ai: 'AI', cs: 'CS와 면접' };

export const shuffle = (arr) => {
  const a = arr.slice();
  for (let i = a.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [a[i], a[j]] = [a[j], a[i]];
  }
  return a;
};
export const fmtDate = (ts) => {
  const d = new Date(ts);
  const p = (n) => String(n).padStart(2, '0');
  return `${d.getFullYear()}.${p(d.getMonth() + 1)}.${p(d.getDate())} ${p(d.getHours())}:${p(d.getMinutes())}`;
};
export const modeLabel = (sections, mode, sec, sets) =>
  mode === 'exam' ? '모의고사'
    : mode === 'set' ? sets?.find(s => s.key === sec)?.name || '회차별 모의고사'
    : mode === 'wrong' ? '오답 다시 풀기'
    : mode === 'marked' ? '북마크 다시 풀기'
    : mode === 'recall' ? '응시 후기 복원 문제'
    : mode === 'pick' ? `고른 영역 연습: ${String(sec || '').split(',').map(k => sections[k]?.name).filter(Boolean).join(', ')}`
    : mode === 'unit' ? `단원별 문제집: ${sections[sec]?.name || ''}`
    : mode === 'cpp' ? `C++ 집중 문제집: ${sec === 'all' ? '전체' : CPP_GROUPS[sec]?.name || ''}`
    : `영역별 연습: ${sections[sec]?.name || ''}`;

// 한 회사 화면에 복기 기반 문제와 예상문제가 함께 있으면 시작 카드마다 어느 쪽인지 표시한다
export const KINDS = {
  recall: '복기문제',
  predicted: '예상문제',
  mixed: '복기 + 예상 혼합',
};

// 검색 결과와 공유 미리보기에 쓸 한두 문장 설명(약 120자)
export function companyDescription(company) {
  const text = `${company.name} 필기 대비 문제집. ${company.meta || ''}. ${company.lede || ''}`.replace(/\s*·\s*/g, ', ').replace(/\s+/g, ' ').trim();
  return text.length > 120 ? `${text.slice(0, 119)}…` : text;
}
