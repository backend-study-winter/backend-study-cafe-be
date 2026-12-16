# 백엔드 스터디 카페

스터디원이 과제를 제출하고 댓글과 답글로 피드백을 주고받는 서비스의 백엔드입니다. 스터디원은 회차별로 배정된 API를 구현하고 서로의 PR을 리뷰합니다. 스터디장은 프론트엔드를 담당합니다.

## 1. 작업 브랜치 만들기

Git, JDK 21, Docker Compose가 필요합니다. `java -version`과 `docker compose version`으로 확인하고, Docker Desktop을 쓴다면 실행해 둡니다. Gradle은 저장소의 Wrapper를 사용합니다.

```sh
git clone --branch dev https://github.com/backend-study-winter/backend-study-cafe-be.git
cd backend-study-cafe-be
```

이미 내려받았다면 저장소 폴더에서 `git switch dev`와 `git pull --ff-only origin dev`를 실행합니다. 최신 `dev`에 `gradlew`, `compose.yaml`, `.env.example`이 있는지 확인하세요. 이 파일들은 로컬 개발 환경을 구성하는 공통 파일입니다. 파일이 없다면 스터디장에게 반영 시점을 확인하고, 파일이 올라온 `dev`를 받은 뒤 브랜치를 만듭니다.

```sh
git switch -c feat/week1-octocat
```

`octocat`은 본인 GitHub 아이디로 바꿉니다. 한 회차의 기능은 이 브랜치에 모읍니다.

## 2. 로컬에서 실행하기

이후 명령은 저장소 루트에서 실행합니다. 처음 한 번만 `.env.example`을 `.env`로 복사합니다. 이미 `.env`가 있으면 기존 파일을 사용하세요.

| 환경 | 복사 명령 |
| --- | --- |
| macOS / Linux | `cp .env.example .env` |
| Windows PowerShell | `Copy-Item .env.example .env` |

예시 값으로 실행할 수 있습니다. Docker Compose와 Spring Boot의 `local` 프로필이 같은 `.env`를 읽습니다. 값을 바꿀 때는 따옴표 없이 `이름=값`으로 적습니다. `.env`는 Git에서 제외됩니다.

```sh
docker compose up -d --wait
docker compose ps
```

MySQL이 `healthy`이면 Spring Boot를 실행합니다.

**macOS / Linux**

```sh
./gradlew test
./gradlew bootRun --args='--spring.profiles.active=local'
```

**Windows PowerShell**

```powershell
.\gradlew.bat test
.\gradlew.bat bootRun --args='--spring.profiles.active=local'
```

초기 `test`는 H2 메모리 DB를 사용해 Spring이 시작되는지 확인합니다. 실제 MySQL 연결은 `local`로 실행했을 때 확인할 수 있습니다. 기본 DB 주소는 `127.0.0.1:3307`, 서버 주소는 `http://localhost:8080`입니다. 로그에 `Started StudyCafeApplication`이 표시되면 서버가 시작된 상태입니다. 초기 상태에서 루트 경로 `/`는 404를 반환합니다.

서버가 시작될 때 [`schema.sql`](src/main/resources/schema.sql)이 `members`, `assignment_posts`, `comments` 테이블을 준비합니다. `local` 프로필은 활동 상태의 테스트 회원 `week1-author@example.test`를 준비합니다. 과제 제출 시 서버에서 이 이메일로 회원을 조회하고, 조회한 `member_id`를 `assignment_posts.author_id`에 저장하세요.

| 상황 | 확인할 것 |
| --- | --- |
| Docker에 연결할 수 없음 | Docker Desktop 또는 Docker 엔진이 실행 중인지 확인합니다. |
| MySQL이 `healthy`가 되지 않음 | `docker compose logs mysql`로 원인을 확인합니다. |
| 3307번 포트가 사용 중 | `.env`의 `MYSQL_PORT`를 비어 있는 포트로 바꾸고 MySQL을 다시 실행합니다. |
| 8080번 포트가 사용 중 | 기존 서버를 종료하거나 `bootRun`의 `--args`에 `--server.port=8081`을 추가합니다. |

작업을 마치면 Spring Boot는 `Ctrl+C`, MySQL은 `docker compose down`으로 종료합니다. DB 데이터는 `mysql-data` 볼륨에 남습니다. DB 이름과 계정의 초기값은 빈 볼륨에서 첫 실행할 때 적용됩니다.

## 3. 1회차 과제 구현하기

[회차별 일정안](https://app.notion.com/p/43697daea4da81f28eb3d374dced30e4)의 1회차에서 담당 범위를 확인합니다. 요청·응답 JSON과 오류 코드는 [API 명세서](docs/api-spec.md), 기능 동작과 테이블 관계는 [기능 명세서](docs/feature-spec.md)와 [ERD](docs/erd.md)를 참고합니다. 데이터 접근에는 Spring Data JPA를 사용합니다.

| 기능 | API | 1회차 구현 범위 |
| --- | --- | --- |
| 과제 제출 F-11 | `POST /api/posts` | `title`과 `content`의 앞뒤 공백을 제거한 뒤 제목 2~100자, 본문 1~10,000자를 검사합니다. 테스트 회원을 작성자로 저장하고 `201 Created`, `Location` 헤더, 생성된 `postId`를 반환합니다. |
| 과제 목록 F-07 | `GET /api/posts` | `page`는 0부터 시작하고 기본 페이지 크기는 10, 최대는 50입니다. 작성일 최신순으로 정렬하고 같은 시각이면 `postId`가 큰 글부터 반환합니다. |
| 과제 상세 F-10 | `GET /api/posts/{postId}` | 제목·본문·작성자·작성 및 수정 시각 등을 명세 형식으로 반환합니다. 없는 과제는 `404 POST_NOT_FOUND`로 응답합니다. |
| 사이드바 요약 F-18 | `GET /api/summary` | 활동 회원 수 `activeMemberCount`와 전체 과제 수 `postCount`를 반환합니다. |

목록과 상세의 `commentCount`는 1회차에서 `0`을 반환합니다. 2회차에는 검색과 내 과제 목록 등을 구현하고, 3회차에는 댓글 목록과 실제 댓글 집계를 연결합니다. 1~3회차는 로컬·테스트 회원으로 작업하며, 명지대 Google 로그인과 서버 세션은 4회차에 연결합니다.

### PR 전에 직접 확인할 것

- 정상 제출이 `201`을 반환하고, 응답의 `postId`로 조회하면 같은 제목·본문과 작성자가 나옵니다. 제출 전후의 요약을 비교하면 `postCount`가 1 늘어납니다.
- 과제를 여러 건 등록해 목록의 최신순, 같은 작성 시각에서의 ID 내림차순, 페이지 이동을 확인합니다.
- 공백만 있는 제목은 `400 INVALID_INPUT`, 존재하지 않는 과제 상세 요청은 `404 POST_NOT_FOUND`를 반환합니다.

## 4. PR 올리고 리뷰하기

1. 기능 단위로 커밋합니다. 커밋 첫 줄은 `타입: 제목` 형식으로 50자 이내에 작성합니다. 예를 들어 `feat: 과제 제출 API 추가`처럼 적습니다.
2. `git push -u origin feat/week1-octocat`으로 본인 브랜치를 올립니다. GitHub에서 `base`는 `dev`, `compare`는 본인 브랜치로 지정합니다.
3. PR에 변경 내용, 주요 구현 선택과 이유, 검증 방법을 적습니다. 정상·실패 사례의 기대 결과와 실제 결과를 남기면 리뷰어가 같은 입력으로 확인할 수 있습니다.
4. 다른 팀원의 백엔드 PR마다 리뷰 댓글을 한 개 이상 남기고, 본인 PR에 받은 댓글에 답변합니다. 스터디 모임에서는 본인 코드의 선택 이유와 새로 배운 내용 한 가지 이상을 설명합니다. AI를 활용한 코드도 직접 검증하고 동작과 예외 처리를 설명할 수 있어야 합니다.

스터디는 격주로 총 4회 진행합니다. 회차별 마감은 [일정안](https://app.notion.com/p/43697daea4da81f28eb3d374dced30e4), 진행 방식과 커밋·리뷰 규칙은 [Notion 기획서](https://app.notion.com/p/41497daea4da8054bda0d205817cb17d)에서 확인하세요.
