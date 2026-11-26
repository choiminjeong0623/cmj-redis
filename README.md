# cmj-redis

> ⚠️ **참고용 예시 코드입니다.** 실제 프로젝트 코드가 아니며, 면접 대비를 위해 기억하는 구조와 대화로 확정한 사항을 바탕으로 다시 짠 것입니다. 빌드·실행은 검증하지 않았습니다.

## 역할
Redis에 저장해야 할 값(다국어 라벨, 정책 값, 공통 코드 등)을 **정의**해 두고, 서버가 **뜰 때** DB에서 읽어 Redis에 올리는 독립 서버입니다.

| 확인 정도 | 내용 |
|---|---|
| ✅ | 별도 스프링 프로젝트였고, 따로 떠 있는 서버였음 |
| ✅ | 라벨·공통 코드 등 Redis에 저장할 값을 이 프로젝트에 다 정의해 두었음 |
| ✅ | 라벨을 고치면 이 서버를 **재기동**해서 Redis에 반영했음 |
| 🟩 | 컨트롤러(업무용 API)는 없었던 것 같음 |
| ⚠️ | 세션 키도 여기서 정의했는지, 다른 서비스와 키 이름을 어떻게 공유했는지, 테마도 여기서 올렸는지는 미확인 |

## 구조
| 파일 | 하는 일 |
|---|---|
| `RedisKeys.java` | 어떤 키에 어떤 모양으로 넣는지 한곳에 정의 |
| `loader/RedisLoader.java` | 값 한 종류를 맡는 적재기 인터페이스 — 새 종류가 생기면 구현체만 추가 |
| `loader/LabelLoader.java` | TB_LABEL → `label:{LANG}`, `label:POLICY` |
| `loader/CommonCodeLoader.java` | 공통 코드 → `code:{GRP}:{LANG}` (⚠️ 테이블은 예시) |
| `loader/ThemeLoader.java` | TB_PORTAL_THEME → `theme:{PORTAL}` (⚠️ 여기서 올렸는지 미확인) |
| `loader/StartupLoadRunner.java` | 기동할 때 모든 적재기를 차례로 실행 |

## 다른 서비스와의 관계
- **cmj-redis**: DB에서 읽어 Redis에 **씀** (기동할 때)
- **cmj-portal-app, cmj-security-server**: Redis에서 **읽기만** 함 (라벨·정책 값)
- **세션**(`session:{userId}`): 로그인 때 시큐리티 서버가 공통 보안 라이브러리(cmj-common-security)를 통해 직접 저장 — 이 서버와 무관

## 면접 꼬리 질문 대비 (📘 개선안 — 실제로 하지 않은 일)
- "라벨 하나 고치는데 재기동해야 하면 불편하지 않나요?" → 관리자가 저장할 때 그 키만 바로 갱신하거나, 갱신 요청을 메시지로 받아 재기동 없이 다시 적재하도록 바꿀 수 있음
- "재기동 중 Redis를 지우고 다시 넣는 사이에 읽으면요?" → 지우기와 넣기를 MULTI/EXEC로 묶어 빈 값이 보이지 않게 함 (예시 코드에 반영)

## 이름 변경 안내
실제 고객사·국가를 드러내는 이름은 모두 `cmj-choiminjeong` 형태의 예시 이름으로 바꿨습니다.
- 고객사 이름 → `cmj-choiminjeong` (예: `cmj-choiminjeong 직원`, `ad.cmj-choiminjeong.example`, `hr-db.cmj-choiminjeong.internal`)
- 국가 시간대 → 설정값 `cmj.batch.zone` (예시 값 `Asia/Seoul`)
- 국가·정치 관련 설명 → "고객사 요청" 같은 일반 표현

## 관련 저장소
| 저장소 | 역할 |
|---|---|
| cmj-common-security | 공통 보안 라이브러리 (서버) — Redis 세션·요청마다 세션·권한 검사 |
| cmj-gateway | 게이트웨이 — JWT 서명·만료 확인 |
| cmj-auth-server | 토큰 발급 (OAuth2) |
| cmj-security-server | 로그인 규칙 |
| cmj-portal-app | 포털·관리자 API |
| cmj-spring-batch | 인사 동기화 배치 |
| cmj-redis | Redis에 저장할 값(라벨·공통 코드 등) 정의 + 기동 시 DB→Redis 적재 |
| cmj-frontend-common | 공통 화면 코드 |
| cmj-frontend-service | 업무 화면 코드 |
