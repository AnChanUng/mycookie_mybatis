# 면접 연습 단독 페이지

`src/pages/InterviewPracticePage.vue`만 띄우는 정적 사이트입니다. 백엔드 없이 동작하며 GitHub Pages(`gh-pages` 브랜치)로 배포합니다.

- 주소: https://anchanung.github.io/mycookie_mybatis/
- 되는 것: 랜덤 질문, 카테고리 필터, 질문 노트, 모범답안, 녹음·재생·다운로드
- 숨긴 것(`src/standalone.css`): AI 음성 인식·채점(서버 필요), 전체 사이트로 가는 링크

## 빌드

```sh
cd frontend
npm ci
npm run build:interview   # 결과: frontend/dist-interview/
```

## 배포

`dist-interview/`의 내용을 `gh-pages` 브랜치 루트에 올립니다(`.nojekyll` 포함).

```sh
cd frontend/dist-interview
touch .nojekyll
git init -b gh-pages && git add -A && git commit -m "Deploy interview page"
git push -f https://github.com/AnChanUng/mycookie_mybatis.git gh-pages
```
