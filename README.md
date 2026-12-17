# 나의쿠키

개발자 취업 준비를 돕는 학습 사이트입니다. 컴퓨터공학 전공 문제와 면접 질문을 풀고, 답을 쓰면 핵심 키워드로 채점해 줍니다.

## 기술 스택

| 구분 | 사용 기술 |
| --- | --- |
| 🎨 화면 | ![Vue](https://img.shields.io/badge/Vue_3.5-4FC08D?logo=vuedotjs&logoColor=white) ![Vue Router](https://img.shields.io/badge/Vue_Router_4-4FC08D?logo=vuedotjs&logoColor=white) ![Vite](https://img.shields.io/badge/Vite_8-646CFF?logo=vite&logoColor=white) ![axios](https://img.shields.io/badge/axios-5A29E4?logo=axios&logoColor=white) ![markdown-it](https://img.shields.io/badge/markdown--it-000000?logo=markdown&logoColor=white) |
| ☕ 서버 | ![Java](https://img.shields.io/badge/Java_17-007396?logo=openjdk&logoColor=white) ![Spring Boot](https://img.shields.io/badge/Spring_Boot_3.5-6DB33F?logo=springboot&logoColor=white) ![MyBatis](https://img.shields.io/badge/MyBatis_3-DC382D) ![Swagger](https://img.shields.io/badge/springdoc_OpenAPI-85EA2D?logo=swagger&logoColor=black) ![Gradle](https://img.shields.io/badge/Gradle-02303A?logo=gradle&logoColor=white) |
| 🗄️ 데이터 | ![PostgreSQL](https://img.shields.io/badge/PostgreSQL_16-4169E1?logo=postgresql&logoColor=white) ![H2](https://img.shields.io/badge/H2_(개발,_테스트)-1E3A8A) ![Redis](https://img.shields.io/badge/Redis_(선택)-FF4438?logo=redis&logoColor=white) ![Kafka](https://img.shields.io/badge/Kafka_(선택)-231F20?logo=apachekafka&logoColor=white) |
| 🧪 테스트 | ![JUnit](https://img.shields.io/badge/JUnit_5-25A162?logo=junit5&logoColor=white) ![Testcontainers](https://img.shields.io/badge/Testcontainers-291A3F?logo=testcontainers&logoColor=white) ![ESLint](https://img.shields.io/badge/ESLint_9-4B32C3?logo=eslint&logoColor=white) |
| 🏠 실행 환경 | ![Docker](https://img.shields.io/badge/Docker_Compose-2496ED?logo=docker&logoColor=white) |

Redis와 Kafka는 선택입니다. 꺼 두면 짧게 사는 상태는 서버 메모리에, 느린 후속 작업은 바로 처리로 대신합니다.

## 아키텍처

```mermaid
flowchart LR
    user([브라우저])

    subgraph front[화면: Vue 3]
        router[vue-router<br/>주소별 페이지]
        pages[pages, components<br/>composable]
        store[sync.js<br/>로그인 상태, 기기 기록 동기화]
    end

    subgraph back[서버: Spring Boot]
        ctrl[Controller<br/>/api/v1]
        svc[Service<br/>채점, 학습 기록, 인증]
        mapper[Mapper 인터페이스<br/>CrudMapper]
        xml[(mapper/*.xml<br/>SQL)]
        err[CookieExceptionHandler<br/>code, error 응답]
        jobs[Scheduler<br/>기술블로그 수집, 학습 메일]
    end

    pg[(PostgreSQL)]
    redis[(Redis, 선택)]
    kafka[[Kafka, 선택]]
    ext[외부<br/>OAuth, SMTP, RSS]

    user --> router --> pages
    pages <--> store
    pages -- axios /api/v1 --> ctrl
    ctrl --> svc --> mapper --> xml --> pg
    ctrl -. 오류 .-> err
    svc -. 요청 제한, 접속자 수 .-> redis
    svc -. 후속 작업 이벤트 .-> kafka
    jobs --> svc
    svc --> ext
```

- 화면은 Vite로 빌드한 정적 파일이고, 개발 중에는 Vite 개발 서버가 `/api` 요청을 서버로 넘깁니다.
- 서버는 Controller, Service, Mapper 세 층으로 나눕니다. SQL은 모두 `resources/mapper/*.xml`에 두고, 표 정의는 `db/schema.sql` 한 곳에서 관리합니다.
- 오류는 `CookieErrorCode`로 정의하고 `CookieExceptionHandler`가 `{code, error}` 한 모양으로 응답합니다.

## WBS

| 단계 | 작업 | 내용 | 상태 |
| --- | --- | --- | --- |
| 1. 기반과 문제 풀이 | 1.1 서버 기반 | Spring Boot, MyBatis 설정, 표 정의(schema.sql), 공통 오류 응답 | 완료 |
| | 1.2 분류와 문제 API | 분류 목록, 분류별 문제, 문제 상세, 없는 문제와 분류는 404 | 완료 |
| | 1.3 채점 | 답안 키워드 채점(포함, 놓친 키워드, 점수, 등급) | 완료 |
| | 1.4 화면 기본 틀 | Vue 3 앱, 라우터, 홈, 문제 목록, 문제 풀이, 모범답안 마크다운 | 완료 |
| | 1.5 실행 환경 | DB 없이 띄우는 local 프로필, 환경변수 예시, README | 완료 |
| 2. 계정과 학습 기록 | 2.1 가입과 로그인 | 간편 로그인, 토큰 발급과 폐기, 닫힌 비밀번호 가입 | 완료 |
| | 2.2 학습 기록 동기화 | 북마크, 풀이 기록을 계정에 저장하고 기기와 합치기 | 완료 |
| | 2.3 로그인 상태 확인 | 서버가 받지 않는 토큰은 자동 로그아웃 | 완료 |
| 3. 시험과 노트 | 3.1 기업별 문제집 | 기업별 모의고사, 영역별 점수, 오답 해설 | 완료 |
| | 3.2 CS 노트 | 전공 노트 목록과 상세 | 완료 |
| | 3.3 면접 연습 | 인성, 기술 면접 질문 연습 | 완료 |
| 4. 함께 하는 기능 | 4.1 랭킹과 대결 | 랭킹, 실시간 대결 | 점검 예정 |
| | 4.2 라운지와 포인트 | 라운지 대화, 포인트와 티어 | 점검 예정 |
| | 4.3 학습 메일과 도우미 | 학습 메일 구독, 학습 도우미 | 점검 예정 |

## ERD

학습과 계정의 핵심 표입니다(`backend/src/main/resources/db/schema.sql` 기준). 표를 고치면 이 그림도 같이 고칩니다.

```mermaid
erDiagram
    users ||--o{ social_accounts : "간편 로그인"
    users ||--o{ auth_tokens : "로그인 토큰"
    users ||--o{ email_tokens : "메일 확인"
    users ||--o{ exam_progress : "문제집 풀이 기록"
    users ||--o{ user_question_progress : "문항별 학습"
    users ||--o| user_profiles : "프로필"
    users ||--o{ account_roles : "권한"
    users |o--o{ answers : "서술형 답안"
    categories |o--o{ questions : "분류"
    questions ||--o{ user_question_progress : ""
    questions |o--o{ answers : ""

    users {
        bigint id PK
        varchar nickname UK
        varchar email UK "null 허용"
        varchar password
        varchar base_tier
        timestamp created_at
    }
    social_accounts {
        bigint id PK
        bigint user_id FK "user_id + provider 유일"
        varchar provider "provider + provider_user_id 유일"
        varchar provider_user_id
        varchar email
    }
    auth_tokens {
        bigint id PK
        bigint user_id FK
        varchar token_hash UK
        timestamp created_at
    }
    email_tokens {
        bigint id PK
        bigint user_id FK
        varchar purpose "VERIFY_EMAIL, RESET_PASSWORD"
        varchar token_hash UK
        timestamp expires_at
    }
    exam_progress {
        bigint id PK
        bigint user_id FK "user_id + company 유일"
        varchar company
        text data "문항별 풀이 JSON"
        int solved_count
    }
    user_question_progress {
        bigint id PK
        bigint user_id FK "user_id + question_id 유일"
        bigint question_id FK
        int study_count
        boolean bookmarked
    }
    user_profiles {
        bigint id PK
        bigint user_id UK "외래 키 제약 없음"
        varchar avatar
        varchar bio
        varchar theme
    }
    account_roles {
        bigint id PK
        bigint user_id "user_id + role 유일"
        varchar role "ADMIN, OWNER, TEAM"
    }
    answers {
        bigint id PK
        bigint user_id FK "null 허용"
        bigint question_id FK "null 허용"
        text user_answer
        int score
        text matched_keywords
        text missed_keywords
    }
    questions {
        bigint id PK
        bigint category_id FK "null 허용"
        varchar title
        text content
        text answer
        varchar difficulty "BASIC, INTERMEDIATE, ADVANCED"
    }
    categories {
        bigint id PK
        varchar name
        varchar slug UK
        int display_order
    }
```

그 밖에 기술블로그(`news_articles`), 학습 메일(`newsletter_*`), 랭킹과 대결(`duels`, `arcade_scores`), 포인트(`point_accounts`, `point_history`) 같은 표가 있습니다. 전체 정의는 `schema.sql`을 봅니다.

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
