# 나의쿠키

개발자 취업 준비를 돕는 학습 사이트입니다. 컴퓨터공학 전공 문제와 면접 질문을 풀고, 답을 쓰면 핵심 키워드로 채점해 줍니다.

## 기술 스택

| 구분 | 사용 기술 |
|---|---|
| 화면 | Vue 3 (`<script setup>`), vue-router 4, Vite |
| 서버 | Spring Boot 3.5, Java 17 |
| 데이터 접근 | MyBatis (매퍼 인터페이스 + XML) |
| DB | PostgreSQL (개발 PC와 테스트는 H2 PostgreSQL 호환 모드) |
| 선택 구성 | Redis(짧게 사는 상태), Kafka(느린 후속 작업). 꺼 두면 메모리와 바로 처리로 동작 |

## 주요 기능

- 분류별 면접 문제 목록과 문제 상세
- 답안 작성과 키워드 채점(포함한 키워드, 놓친 키워드, 점수와 등급)
- 모범답안 보기(마크다운)
- 전공필기, 웹 개발, 기업별 문제집, CS 노트, 면접 연습

## 실행 방법

준비물: JDK 17 이상, Node.js 22 이상

### 1. 서버

DB 없이 바로 띄우려면 `local` 프로필을 씁니다. H2 메모리 DB에 표를 만들고 문제와 분류를 넣습니다(끄면 내용이 사라집니다).

```bash
cd backend
./gradlew bootRun --args='--spring.profiles.active=local'
```

PostgreSQL을 쓰려면 루트의 `docker-compose.yml`로 DB를 띄우고 기본 프로필로 실행합니다.

```bash
docker compose up -d
cd backend && ./gradlew bootRun
```

환경변수는 `backend/.env.example`을 참고합니다. 비밀 값은 저장소에 넣지 않고 실행 환경에서 넣습니다.

### 2. 화면

```bash
cd frontend
npm install
npm run dev
```

- 화면: http://localhost:5173 , API: http://localhost:8080/api/v1
- 개발 서버는 `/api` 요청을 서버(8080)로 넘깁니다(`frontend/vite.config.js`의 proxy). 다른 주소의 서버를 쓰려면 `BACKEND_URL`을 넣습니다.

## 폴더 구조

```
backend/
  src/main/java/com/csstudy/backend/
    controller, service, dto, entity    기능 코드
    mapper/                             MyBatis 매퍼 인터페이스(CrudMapper + 표마다 하나)
    exception/                          오류 코드(CookieErrorCode)와 공통 오류 응답
  src/main/resources/
    mapper/*.xml                        SQL
    db/schema.sql                       표 정의
    content/                            문제 원문(마크다운)
frontend/
  src/pages, src/components             화면
  src/router/index.js                   주소 목록
  src/hooks                             composable
  src/data                              문제 은행과 노트 데이터
```

## 개발 규칙

- 오류는 `CookieErrorCode`에 한 줄 추가하고 `throw new CookieException(CookieErrorCode.이름)`으로 던집니다. 응답은 `{code, error}` 한 모양입니다.
- 표를 바꾸면 `db/schema.sql`과 해당 매퍼 XML을 함께 고칩니다. 객체 값을 바꾼 뒤에는 `save`(또는 `update`)를 불러야 DB에 반영됩니다.

## 테스트

```bash
cd backend && ./gradlew test
cd frontend && npm run build && npm run lint
```
