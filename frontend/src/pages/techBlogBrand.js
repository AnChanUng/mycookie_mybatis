// 회사마다 알아보기 쉬운 색. 목록에 없는 회사는 이름으로 정해진 색을 쓴다
const BRAND = {
  네이버: '#03c75a', 카카오: '#e0a800', 카카오페이: '#e0a800', 카카오뱅크: '#e0a800', LINE: '#06c755', 쿠팡: '#e52528',
  배민: '#2ac1bc', 무신사: '#5b5f66', 토스: '#3182f6', 당근: '#ff6f0f', 올리브영: '#9bce26', 요기요: '#fa0050',
  여기어때: '#e5097f', G마켓: '#00a650', 롯데ON: '#e60012', 인프랩: '#00c471', NHN: '#2f6fe4', 하이퍼커넥트: '#7b61ff', 왓챠: '#ff0558',
};
const PALETTE = ['#3b82f6', '#f59e0b', '#10b981', '#ef4444', '#8b5cf6', '#06b6d4', '#ec4899', '#f97316'];
export const brandColor = name => BRAND[name] || PALETTE[[...(name || '')].reduce((n, c) => n + c.codePointAt(0), 0) % PALETTE.length];

// 요약이 제목을 되풀이하거나 너무 짧으면(한두 글자) 보여 주지 않는다
export const usefulSummary = item => {
  const s = (item.summary || '').trim();
  if (s.length < 20) return '';
  return s.startsWith(item.title) ? '' : s;
};
