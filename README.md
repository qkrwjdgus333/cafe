## 로컬 실행
1. `docker compose up -d` (MySQL 8.0)
2. CafeApplication 실행 → http://localhost:8080

> 현재 설정(`ddl-auto: create`, `sql.init.mode: always`)은 **로컬 개발 전용**입니다.
> 앱을 재시작할 때마다 테이블과 데이터가 초기화되고 `data.sql`의 seed가 다시 들어갑니다.
