# 백엔드 스터디 카페

스터디원이 과제를 제출하고 댓글과 답글로 피드백을 주고받는 웹 서비스의 백엔드 저장소입니다. 스터디장이 프론트엔드를 맡고, 백엔드 스터디원은 회차별 공통 요구사항을 각자 구현합니다.

## 구현 범위

| 영역 | 계획된 기능 |
| --- | --- |
| 회원 | 명지대 Google 계정 로그인, 첫 가입, 서버 세션과 로그아웃, 내 정보, 회원 목록·검색, 탈퇴 |
| 과제 | 제목·본문 제출, 전체 및 내 과제 목록·검색, 상세 조회, 작성자 수정·삭제 |
| 피드백 | 과제별 댓글·한 단계 답글 작성 및 조회, 작성자 수정·삭제 |
| 사이드바 | 활동 회원 수와 전체 과제 수 조회 |

초기 과제는 로컬·테스트 환경에서 테스트 회원을 작성자로 사용해 구현합니다. 외부 공개 전에는 명지대 Google 로그인과 서버 세션을 연동해 가입부터 과제 제출·피드백·로그아웃·탈퇴까지 검증합니다.

## 회차별 구현 계획

| 회차 | 범위 |
| --- | --- |
| 1회차 | Spring Boot와 MySQL 로컬 환경 구성, 과제 제출·목록·상세 |
| 2회차 | 과제 검색, 내 과제 목록, 과제 수정, 사이드바 요약 |
| 3회차 | 댓글·답글 작성·조회·수정·삭제, 과제 삭제 |
| 4회차 | 학교 계정 로그인, 첫 가입과 서버 세션, 로그아웃, 내 정보·회원 목록, 탈퇴 |

## 예정 기술 스택

| 영역 | 기술 |
| --- | --- |
| 백엔드 | Java, Spring Boot, Gradle Wrapper |
| 데이터 | MySQL, Spring Data JPA |
| 인증·인가 | Google OpenID Connect, Spring Security, 서버 세션 |
| API 문서 | springdoc-openapi, Swagger UI |
| 개발 환경 | Docker |

## 로컬 실행

JDK 21과 Docker Compose가 필요합니다. Docker Desktop을 사용하는 경우 먼저 실행해 둡니다.

### 버전을 맞추는 파일

- `gradlew`와 `gradlew.bat`은 `gradle/wrapper/gradle-wrapper.properties`에 지정된 Gradle 9.5.1을 내려받아 실행합니다. 별도로 Gradle을 설치할 필요가 없습니다.
- `build.gradle`의 `java.toolchain`은 컴파일과 테스트에 쓸 JDK의 메이저 버전을 21로 지정합니다. 설치한 JDK는 `java -version`으로 확인합니다.
- `compose.yaml`은 MySQL 이미지 버전을 `8.4.13.1`로 지정합니다. MySQL은 컨테이너 안에서 3306번 포트를 사용하고, Spring Boot는 내 컴퓨터의 `127.0.0.1:3307`로 접속합니다.

### MySQL과 Spring Boot 실행

저장소 루트에서 실행합니다. `.env`가 이미 있다면 기존 파일을 사용합니다.

```bash
cp .env.example .env
docker compose up -d --wait
./gradlew bootRun --args='--spring.profiles.active=local'
```

Windows PowerShell에서는 `cp` 대신 `Copy-Item`, `./gradlew` 대신 `.\gradlew.bat`을 사용합니다.

Compose는 `.env`의 설정으로 처음 실행할 때 `backend_study_cafe` DB와 개발용 계정을 만듭니다. Spring Boot는 `local` 프로필에서 같은 `.env`를 읽어 일반 사용자로 접속합니다. 예시 값은 개인 로컬 개발용이며 `.env`는 Git에서 제외됩니다. 값을 바꿀 때는 두 도구가 같은 값으로 읽을 수 있도록 따옴표 없는 `이름=값` 형식을 사용합니다.

`docker compose ps`에서 MySQL이 `healthy`인지 확인합니다. Spring Boot 로그의 `HikariPool-1 - Start completed`는 DB 연결 풀이 시작됐다는 뜻이고, `Tomcat started on port 8080`은 웹 서버가 시작됐다는 뜻입니다. 3307번 포트가 사용 중이면 `.env`의 `MYSQL_PORT`를 바꿉니다.

Spring Boot는 `Ctrl+C`, MySQL은 `docker compose down`으로 종료합니다. 일반 종료 후에도 DB 데이터는 `mysql-data` 볼륨에 남습니다. DB·계정 초기화 값은 빈 볼륨에서 처음 실행할 때 적용됩니다.

### 데이터베이스 테이블과 테스트 회원

Spring Boot를 `local` 프로필로 시작하면 [`schema.sql`](src/main/resources/schema.sql)이 회원(`members`), 과제(`assignment_posts`), 댓글(`comments`) 순서로 필요한 테이블을 만듭니다. `CREATE TABLE IF NOT EXISTS`는 빈 DB를 준비하는 용도이며, 기존 테이블의 구조를 바꾸려면 별도의 `ALTER TABLE`이 필요합니다.

`local` 프로필은 `week1-author@example.test` 이메일로 `1회차 테스트 회원`을 준비합니다. 이미 있는 회원은 재사용합니다. 과제 제출 API를 구현할 때는 이 이메일로 회원을 조회해 반환된 `member_id`를 `author_id`에 사용합니다.

`./gradlew test`는 H2 메모리 DB에서 Spring 시작만 확인합니다. 실제 스키마와 로컬 회원을 확인하려면 Docker의 MySQL에 연결한 상태에서 `local` 프로필로 실행합니다.

## 스터디 진행 방식

2주 간격으로 총 4회 진행합니다.

1. **구현과 PR 제출** — 과제 배정 후 5일 이내에 구현하고, 정상 동작과 실패 사례를 직접 확인해 PR에 기록합니다.
2. **상호 리뷰** — 제출 후 2일 동안 백엔드 PR마다 작성자를 제외한 팀원이 리뷰 댓글을 한 개 이상 남깁니다. 프론트엔드 PR 리뷰는 선택입니다.
3. **답변·수정 및 병합** — 이어지는 2일 동안 리뷰에 답변하고 수정합니다. 합의한 사례를 다시 확인한 뒤 `dev`에 병합합니다.
4. **프론트엔드 연동과 발표** — 스터디장은 병합 후 5일 동안 프론트엔드를 연동합니다. 모임에서 스터디원은 PR·API 명세·실행 결과 중 하나를 바탕으로 구현 선택과 새로 배운 내용을 설명합니다.

## 브랜치와 커밋

- `main`에는 시연·배포용으로 검증한 버전을 둡니다. `dev`는 기능을 모아서 확인하는 브랜치입니다.
- `dev`에서 회차별 브랜치를 만들고 `feat/weekN-깃허브아이디` 형식으로 이름을 정합니다. 예를 들어 `octocat`의 1회차 브랜치는 `feat/week1-octocat`입니다.
- 기능 PR을 열 때는 `base`를 `dev`, `compare`를 자기 작업 브랜치로 선택합니다.
- 커밋은 `타입(범위): 제목` 형식으로 작성하며 범위는 생략할 수 있습니다. 예를 들어 `feat(member): 회원 등록 API 추가`, `docs: 회원 기능 명세서 추가`처럼 적습니다.

### 작업 브랜치 시작

```bash
git clone --branch dev https://github.com/backend-study-winter/backend-study-cafe-be.git
cd backend-study-cafe-be
git switch -c feat/week1-octocat
```

## 프로젝트 문서

- [노션 기획서 및 협업 규칙](https://app.notion.com/p/41497daea4da8054bda0d205817cb17d)
- [노션 회차별 일정안](https://app.notion.com/p/43697daea4da81f28eb3d374dced30e4)
- [기능 명세서](docs/feature-spec.md) · [API 명세서](docs/api-spec.md) · [ERD](docs/erd.md)
