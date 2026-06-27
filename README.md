# Moolbo

물보앱은 우리 서버의 데이터를 자연어로 쉽게 조회하기 위한 운영 데이터 질의 에이전트 API입니다.

사용자는 “최근 주문 건수 보여줘”, “상품 카테고리별 매출 알려줘”처럼 자연어로 질문하고, 물보앱은 서버 스키마와 도메인 카탈로그를 참고해 적절한 SQL 후보를 만든 뒤 안전성 검사를 거쳐 조회 결과를 반환합니다.

이 저장소는 공개 가능한 예제를 위해 회사 식별자, 내부 서비스명, 실제 업무 스키마, 내부 DB명을 제거하고 샘플 커머스 도메인으로 대체한 버전입니다.

## 핵심 기능

- 자연어 질문을 SQL 후보로 변환하는 질의 흐름
- 서버 스키마와 도메인 카탈로그 기반 컨텍스트팩 생성
- 읽기 전용 SQL만 허용하는 안전성 검증
- 실행 전 SQL 미리보기와 검증 실패 사유 반환
- 외부 DB 없이 실행 가능한 샘플 응답 모드
- PostgreSQL 연결을 통한 실제 조회 모드
- Spring Boot 기반 HTTP API

## 동작 흐름

```text
사용자 질문
  -> 질문과 관련된 도메인, 테이블, 컬럼 탐색
  -> 서버 스키마와 카탈로그를 담은 컨텍스트팩 생성
  -> 컨텍스트팩을 바탕으로 SQL 후보 생성
  -> 읽기 전용 SQL 여부와 차단 컬럼 포함 여부 검증
  -> 실행 전 SQL 미리보기 생성
  -> 조회 실행
  -> 결과 반환
```

## 아키텍처

```text
HTTP API
  -> 질문 처리 흐름
  -> 스키마/카탈로그 컨텍스트
  -> SQL 후보 생성
  -> SQL 안전성 검증
  -> 조회 실행
  -> 응답 반환
```

물보앱은 HTTP API를 통해 질문을 받고, 질문 처리 흐름 안에서 스키마 탐색, SQL 생성, 안전성 검증, 조회 실행을 순서대로 수행합니다. 스키마와 도메인 카탈로그는 AI가 질문을 SQL로 바꿀 때 참고하는 핵심 컨텍스트이며, 컬럼 정책은 민감하거나 허용되지 않은 데이터가 조회되지 않도록 제한하는 기준입니다.

## 데이터 컨텍스트

공개 버전의 물보앱은 샘플 커머스 도메인을 기준으로 동작합니다.

- 주문: 주문 상태, 주문 금액, 주문 일시
- 고객: 고객 식별자, 가입 일시
- 상품: 상품 식별자, 카테고리

실제 회사 데이터는 포함하지 않으며, 공개 가능한 샘플 스키마만 사용합니다.

## 실행 방법

필요 환경:

- Java 21
- Gradle

로컬 실행:

```bash
cd projects/Moolbo/Moolbo
gradle bootRun
```

기본 설정은 외부 DB 없이 샘플 응답 모드로 실행됩니다. 실행 후 다음 API를 호출할 수 있습니다.

```bash
curl http://localhost:8080/health
```

```bash
curl -X POST http://localhost:8080/api/questions \
  -H 'Content-Type: application/json' \
  -d '{"requesterId":"study-user","question":"최근 주문 건수 보여줘"}'
```

응답에는 처리 상태, 메시지, 질문에 매칭된 컨텍스트팩, 실행 전 SQL 미리보기, 조회 결과 rows가 포함됩니다.

## 실제 DB 연결

실제 PostgreSQL 데이터베이스에 연결하려면 다음 환경 변수를 지정합니다.

```bash
cd projects/Moolbo/Moolbo

OPS_AGENT_ANALYTICS_DB_ENABLED=true \
OPS_AGENT_ANALYTICS_DB_URL='jdbc:postgresql://localhost:5432/study_ops' \
OPS_AGENT_ANALYTICS_DB_USERNAME='study' \
OPS_AGENT_ANALYTICS_DB_PASSWORD='study' \
gradle bootRun
```

주요 설정값:

- `SERVER_PORT`: 서버 포트, 기본값 `8080`
- `OPS_AGENT_ALLOWED_REQUESTER_IDS`: 허용 요청자 목록, 기본값 `study-user`
- `OPS_AGENT_ANALYTICS_DB_ENABLED`: 실제 DB 연결 여부, 기본값 `false`
- `OPS_AGENT_ANALYTICS_DB_URL`: PostgreSQL JDBC URL
- `OPS_AGENT_ANALYTICS_DB_USERNAME`: DB 사용자명
- `OPS_AGENT_ANALYTICS_DB_PASSWORD`: DB 비밀번호
- `OPS_AGENT_ANALYTICS_DB_POOL_SIZE`: DB 커넥션 풀 크기, 기본값 `3`

## 안전성 정책

물보앱은 운영 데이터 조회를 전제로 하므로 기본 정책은 보수적으로 잡습니다.

- `SELECT` 또는 `WITH`로 시작하는 읽기 전용 SQL만 허용
- `INSERT`, `UPDATE`, `DELETE`, `DROP`, `ALTER`, `TRUNCATE` 등 변경 문장 차단
- 세미콜론으로 여러 문장을 이어 붙인 SQL 차단
- 차단 컬럼 포함 SQL 차단
- 조회 결과가 과도하게 커지지 않도록 row limit 적용
