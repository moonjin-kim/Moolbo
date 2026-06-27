# Moolbo

개인 학습용으로 분리한 운영 데이터 질의 에이전트 API입니다.

회사 식별자, 내부 서비스명, 실제 업무 스키마, 내부 DB명은 제거했고 샘플 커머스 도메인으로 대체했습니다.

## 포함한 것

- 자연어 질문을 SQL 후보로 바꾸는 흐름
- 스키마/카탈로그 기반 컨텍스트팩 생성
- 읽기 전용 SQL 안전성 검증
- 실행 전 승인 미리보기
- 기본 Fake executor와 선택형 JDBC executor
- Spring Boot HTTP API

## 실행

```bash
gradle bootRun
```

기본 실행은 외부 DB 없이 Fake executor를 사용합니다.

```bash
curl -X POST http://localhost:8080/api/questions \
  -H 'Content-Type: application/json' \
  -d '{"requesterId":"study-user","question":"최근 주문 건수 보여줘"}'
```

## 실제 DB 연결

```bash
OPS_AGENT_ANALYTICS_DB_ENABLED=true \
OPS_AGENT_ANALYTICS_DB_URL='jdbc:postgresql://localhost:5432/study_ops' \
OPS_AGENT_ANALYTICS_DB_USERNAME='study' \
OPS_AGENT_ANALYTICS_DB_PASSWORD='study' \
gradle bootRun
```

## 개선 후보

- LLM gateway를 OpenAI/Gemini 등으로 교체
- SQL parser 기반 검증으로 강화
- 세션/감사 로그 저장소를 PostgreSQL로 분리
- Slack, Discord 같은 협업툴 어댑터 추가
- 샘플 스키마를 직접 만든 사이드 프로젝트 도메인으로 교체
