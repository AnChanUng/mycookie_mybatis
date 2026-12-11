# 나의쿠키 (Vue + MyBatis)

개발자 취업 준비 학습 사이트 "나의쿠키"의 공개 화면을 **Vue 3 + Spring Boot + MyBatis**로 옮긴 프로젝트입니다.
원본은 React + Spring Data JPA로 만들어져 있고, 이 저장소는 같은 기능을 다른 기술로 다시 구성한 공부용 버전입니다.

| 구분 | 원본 | 이 저장소 |
|---|---|---|
| 화면 | React 19, react-router | Vue 3 (`<script setup>`), vue-router 4 |
| 데이터 접근 | Spring Data JPA (Hibernate) | MyBatis (매퍼 인터페이스 + XML) |
| 표 만들기 | Hibernate `ddl-auto` | `db/schema.sql` (`spring.sql.init`) |
| DB | PostgreSQL | PostgreSQL (테스트는 H2) |

## 실행 방법

준비물: JDK 17, Node.js 22, Docker(로컬 DB용)

```bash
docker compose up -d
```

```bash
cd backend && ./gradlew bootRun
```

```bash
cd frontend && npm install && npm run dev
```

- 화면: http://localhost:5173 , API: http://localhost:8080/api/v1
- 개발 서버는 `/api` 요청을 백엔드(8080)로 넘깁니다(`frontend/vite.config.js`의 proxy).
- 백엔드가 처음 뜰 때 `db/schema.sql`로 표를 만들고, `resources/content`의 문제를 DB에 넣습니다.
- 새 가입은 소셜 로그인으로만 받게 되어 있습니다. 로컬에서 닉네임과 비밀번호로 가입하려면
  `PASSWORD_SIGNUP_ENABLED=true`로 백엔드를 띄운 뒤 `POST /api/v1/auth/register`를 부릅니다.

## 폴더 구조

```
backend/
  src/main/java/com/csstudy/backend/
    controller, service, dto, entity ...   기능 코드
    mapper/                                MyBatis 매퍼 인터페이스 (CrudMapper + 표마다 하나)
  src/main/resources/
    mapper/*.xml                           SQL
    db/schema.sql                          표 정의
    content/                               문제 원본(마크다운)
frontend/
  src/pages, src/components                Vue 화면 (.vue 198개)
  src/router/index.js                      주소 목록
  src/hooks, src/*.js                      composable, 공용 모듈
  src/data                                 문제 은행과 노트 데이터
```

## JPA에서 MyBatis로 옮기며 바뀐 점

- **저장은 직접 부른다.** JPA는 객체 값을 바꾸면 트랜잭션이 끝날 때 알아서 반영하지만, MyBatis는 `save`(또는 `update`)를 불러야 반영됩니다.
- **공통 동작은 `CrudMapper`에 모았다.** `insert`, `update`, `findById` 같은 SQL은 매퍼 XML에 있고, `save`, `saveAll`, `delete` 같은 묶음 동작은 `CrudMapper`의 default 메서드입니다.
- **쿼리 메서드 이름 대신 SQL.** `findByNickname` 같은 메서드도 XML에 SQL을 직접 적었습니다.
- **연관 객체는 nested select.** `@ManyToOne`은 resultMap의 `association`에서 다른 매퍼의 `findById`를 부릅니다.
- **여러 열을 묶은 결과는 Row 클래스.** `List<Object[]>`로 받던 집계 결과는 `*Row` 클래스로 받습니다.
- **페이지 나누기는 `limit`.** `Pageable` 대신 `int limit` 인자를 넘깁니다.
- **잠금은 `for update`.** `@Lock` 대신 SQL에 적었습니다.
- **1차 캐시 범위는 statement.** 잠금 뒤 다시 읽을 때 예전 값이 나오지 않게 `local-cache-scope: statement`로 두었습니다.
- **표는 `schema.sql`이 만든다.** 실행 중에 열을 고쳐 주지 않으므로, 엔티티에 열을 더하면 `schema.sql`도 함께 고칩니다.

## React에서 Vue로 옮기며 바뀐 점

- 함수 컴포넌트 하나가 `.vue` 파일 하나입니다. 한 파일 안에 있던 작은 컴포넌트는 따로 나눴습니다.
- `useState` → `ref`, `useMemo` → `computed`, `useEffect` → `watch`, `onMounted`, `onBeforeUnmount`
- 콜백 prop(`onClose`) → 이벤트(`@close`), `children`과 렌더 함수 prop → 슬롯
- 커스텀 훅 → composable (`src/hooks`)
- `react-markdown` → `markdown-it` + `dompurify` (`src/components/Markdown.vue`)
- 문제 객체는 `shallowRef`로만 다룹니다. 그림 해설이 객체 자체를 키로 찾기 때문에 `reactive`로 감싸면 찾지 못합니다.

## 옮기지 않은 것

- 로그인한 특정 권한만 볼 수 있던 화면과 그 API, 관리자 화면
- 빌드 때 주소별 HTML을 미리 만드는 검색 노출용 단계(prerender)

## 동작하지 않는 것

로컬에서 실제 PostgreSQL에 붙여 화면을 눌러 보며 확인한 결과입니다.

**외부 서비스 키가 없어서 꺼져 있는 기능** (키를 환경 변수로 넣으면 켜지지만, 켠 상태는 확인하지 못했습니다)

| 기능 | 지금 보이는 모습 |
|---|---|
| 쿠키 도우미, 문제 화면의 "쿠키에게 물어보기" | 버튼이 보이지 않음 |
| 면접 음성 인식과 AI 채점 | 버튼 비활성 |
| 학습 코치의 AI 계획 | "AI 연결이 준비되지 않았어요" 안내 후 기본 계획 사용 |
| 소셜 로그인(새 가입) | 제공자 목록이 비어 가입 안내만 보임 |
| 메일(이메일 등록, 비밀번호 재설정, 학습 메일 구독) | 버튼 비활성이거나 메일이 가지 않음 |
| 결제(등급 구매) | "결제를 준비하고 있어요" 안내, 버튼 비활성 |
| 기술블로그 글 모음, 홈 Shorts | 수집기가 꺼져 있어 빈 상태 |

**알려진 문제**

- 없는 질문 번호나 분류를 요청하면 서버가 404가 아니라 500을 냅니다(화면에는 "찾을 수 없습니다"로 보입니다).
- 폐기된 로그인 토큰이 브라우저에 남으면 로그인한 것처럼 보이면서 요청이 401로 실패합니다. 다시 로그인하면 됩니다.
- 질문 상세의 모범답안이 마크다운 기호(`###`, `**`) 그대로 보입니다.
- 홈 화면의 장식이 화면 폭보다 넓게 잡힙니다(가로 스크롤은 막혀 있습니다).

**확인하지 못한 것**

- 위 외부 서비스가 켜진 상태의 성공 경로
- Chromium 외의 브라우저, 실제 모바일 기기
- Redis, Kafka를 켠 구성(기본은 꺼져 있고 메모리로 동작합니다)
- Docker 이미지 빌드(`backend/Dockerfile`, `frontend/Dockerfile`)

## 확인한 것

- 백엔드 테스트 335개 중 실패 0개, 건너뜀 22개 (`./gradlew test`, H2)
- 프론트 `npm run build`, `npm run lint`, `npm run check:sfc` 통과
- 공개 주소 54개를 브라우저로 열어 오류 없이 그려지는 것
- 문제 풀이와 이어풀기, 풀이 기록의 서버 저장, 오답노트, 승급 시험, 로그인과 계정 설정, 프로필 꾸미기, 채팅, 친구, 1:1 대화, 대결, 상점, 퀘스트, 순위, 건의 제출
