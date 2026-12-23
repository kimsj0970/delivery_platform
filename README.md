# delivery-platform

배달 플랫폼 MSA (주문 · 배차 · 선착순 쿠폰). 기획서 기준 M0(기반) 단계.

## 목적

이 프로젝트는 대용량 트래픽에서 **동시성 문제 두 가지**를 정확하게 처리하는 것이 목적이다.

1. **선착순 쿠폰**: 정해진 시각에 요청이 한꺼번에 몰려도 정해진 수량만 정확히 발급한다 (Redis Lua 원자 판정 + DB 조건부 UPDATE).
2. **배차 콜 경쟁**: 주문(결제)이 들어오면 콜을 라이더 전원에게 동시에 보내고, 동시에 수락해도 정확히 한 명만 배정한다. 사용자 취소와 수락이 겹쳐도 결과는 배정과 취소 중 하나다.

이 두 가지와 관계없는 단계는 줄이거나 뺐다.

## 뺀 것과 이유

| 뺀 것 | 이유 | 대신 |
| --- | --- | --- |
| payment 서비스 (결제 단계) | 두 목적과 관계가 없고, 결제 취소 보상 흐름만 늘린다 | 주문 생성을 결제 완료로 간주 |
| rider 서비스 | 라이더 정보가 적어 서비스를 나눌 이유가 없다 | member에 `role = RIDER`로 두고, 위치는 member의 위도·경도 |
| 가게의 주문 수락·거절 | 주문이 들어오면 바로 콜이 나가야 경쟁 상황을 곧바로 만들 수 있다. 수락 대기 감시와 거절 보상도 사라진다 | 주문 생성 즉시 배차 요청 |
| 배차 라운드·거리(반경) 기반 후보 선정 | 후보를 고르는 로직은 경쟁과 관계가 없고, 전원에게 보내야 동시 수락 경쟁이 가장 커진다 | 라이더 전원에게 한 번에 콜 |
| 라이더 출근·퇴근 상태, 앱 연결 확인, 콜 거절·픽업 전 취소 | 테스트 목적은 주문(결제) 직후 한꺼번에 몰리는 콜 수락 경쟁뿐이다 | 역할이 RIDER인 회원 전원에게 콜. 라이더는 수락만 한다 |
| 배차 마감(15분 동안 아무도 수락하지 않으면 실패)과 지연 배달 우선순위 | 실제 서비스라면 오래 밀린 배달은 배달비를 올리는 등으로 우선순위를 높이겠지만, 이 프로젝트는 트래픽(수락 몰림) 재현이 목적이라 뺐다. 라이더 전원에게 콜이 가므로 부하 테스트에서는 대부분 바로 수락된다 | 아무도 수락하지 않은 주문은 `DISPATCHING`으로 남는다. 사용자는 배정 전까지 취소할 수 있다 |
| 조리 완료 예상 시간, 픽업·도착 예상 시간(ETA) | 시간 계산 로직만 늘고 수락 경쟁과 관계가 없다. 조리 시간을 기다리면 콜이 늦게 나가 경쟁 상황도 흐려진다 | 주문 즉시 콜. 픽업·완료는 라이더가 API로 알린다 |
| notification 서비스 (웹소켓 실시간 알림) | 실제 서비스라면 새 콜을 라이더에게, 배정·배달 상태를 손님에게 바로 알리기 위해 앱과 웹소켓을 연결해 두고 알림을 보내는 서버가 필요하다. 이 프로젝트는 요청이 몰릴 때 쿠폰 발급과 콜 수락 로직이 어디까지 버티는지 확인하는 부하 테스트가 목적이고 알림을 받을 앱 화면도 없어서 뺐다 | 라이더는 `GET /api/dispatches/open`으로 콜을 조회한다. 부하 테스트에서는 k6가 수락 API를 직접 동시에 호출한다. 필요해지면 `order.events`·`dispatch.events`를 받는 서버만 추가하면 된다 |

- 주문 상태: `CREATED → DISPATCHING → RIDER_ASSIGNED → PICKED_UP → DELIVERED`
- 종료 상태: `CANCELLED`(라이더 배정 전 사용자 취소). 배차 마감이 없으므로 실패 상태는 없다

## 동시성 제어 방식 (낙관적 락을 쓰지 않는 이유)

배차 수락과 선착순 쿠폰은 **Redis Lua로 먼저 판정하고, DB 조건부 UPDATE로 최종 확정**한다. JPA 낙관적 락(`@Version`)과 비관적 락(`SELECT ... FOR UPDATE`)은 쓰지 않는다.

```
라이더 수천 명 이상 동시 수락
  → Redis Lua (한 번에 하나씩 원자 실행): 1명만 1(승리), 나머지 전원은 0(이미 배정)
  → 승자 1명만 DB: UPDATE p_dispatch SET rider_id=?, status='ASSIGNED'
                     WHERE id=? AND status='OFFERING'   (1행이면 확정)
  → DB에서 졌으면(드묾) 정리 Lua로 Redis 표시를 되돌린다
```

| 방식 | 수천 명 이상이 한 건에 몰릴 때 | 판단 |
| --- | --- | --- |
| 비관적 락 | 승자 외 전원이 행 잠금을 기다리며 DB 커넥션을 쥠 → 커넥션 풀 고갈, 다른 API까지 멈춤 | 사용 안 함 |
| 낙관적 락 | 전원이 읽고 UPDATE 시도, 승자 외 전원은 예외 + 롤백. 같은 행 UPDATE는 행 잠금 앞에 줄을 서므로 커넥션 대기도 생김. 행 하나의 버전만 봐서 "라이더당 동시 배달 3건" 같은 여러 행에 걸친 규칙을 못 지킴 | 사용 안 함 |
| **Redis Lua + 조건부 UPDATE** | 경쟁은 Redis 메모리에서 끝나고 DB에는 승자 1명만 감. 배정 여부·취소 여부·라이더 건수를 스크립트 하나에서 원자적으로 확인 | **사용** |

- 낙관적 락은 결과가 틀리지는 않지만, "충돌이 드물다"는 전제의 도구라 충돌이 몰리면 헛일(읽기·UPDATE·롤백)과 커넥션 대기가 쌓인다.
- 조건부 UPDATE(`WHERE status='OFFERING'`)는 상태 값을 버전처럼 쓰는 낙관적 방식의 SQL 한 줄 버전이다. 진 쪽은 예외 없이 0행만 받는다.
- DB 조건부 UPDATE·유니크 제약은 **최종 방어선**이다. Redis가 틀려도(장애·데이터 유실) 두 명 배정이나 수량 초과는 DB가 막는다.

### Redis 단일 장애 지점 대비: Sentinel 자동 전환

Redis가 한 대면 죽는 순간 배차 수락과 쿠폰 발급이 멈춘다. 그래서 Redis를 여러 대로 두고 Sentinel로 자동 전환한다.

```
[Redis 주] ──복제──▶ [Redis 복제본]
      ▲ 감시 (Sentinel 3대, 2대 이상 동의하면 장애로 확정)
주가 죽으면 → 복제본을 새 주로 승격 → Spring이 Sentinel에게 새 주를 물어 자동 재연결
```

- 구성: 주 1 + 복제본 1 + Sentinel 3. Spring은 `spring.data.redis.sentinel.master`, `nodes`만 설정하면 되고 코드는 그대로다.
- 전환에는 수 초가 걸리고, 그동안의 요청은 바로 실패 응답(Redis 타임아웃 짧게)을 받는다. DB로 우회하지 않는다.
- 복제가 비동기라 전환 직전 몇 건이 유실될 수 있다 → DB 최종 방어선이 결과를 지킨다. 복구 후에는 DB 기준으로 Redis 값을 다시 채운다.
- 로컬 주의: 서버를 PC에서 직접 띄우면 Sentinel이 알려 주는 Docker 내부 IP로 접속하지 못한다. announce-ip 설정을 맞추거나 서버도 Docker에서 띄운다.
- 개발은 Redis 1대로 하고, Sentinel 구성은 장애 실험(부하 중 주 Redis 강제 종료 → 전환 시간, 실패 건수, 배정·발급 수 정확성 확인) 단계에서 docker-compose 별도 프로필로 추가한다.

## 기술 스택

- Java 21, Spring Boot 4.1.0, Spring Cloud 2025.1.2
- Gradle 멀티모듈 (Groovy DSL)
- MySQL 8.x (PC에 설치된 것 사용, 서비스별 database 분리. database는 직접 한 번 만들고, 테이블은 JPA가 생성)
- Redis 7, Kafka (KRaft): Docker Compose

## 모듈

| 모듈 | 포트 | 설명 |
| --- | --- | --- |
| `lib` | - | 공통: BaseEntity, BaseResponse, 예외 처리, JWT, Passport, 시큐리티 필터 |
| `config-server` | 8888 | 설정 서버. 모든 서비스의 설정을 내려준다 |
| `eureka-server` | 8761 | 서비스 디스커버리 |
| `gateway-server` | 8000 | 외부 입구. JWT 검증 후 Passport 헤더 발급 |
| `member-server` | 8081 | 손님(USER)·점주(OWNER)·라이더(RIDER) 가입·로그인, 토큰 재발급, 내 정보, 위치 좌표 |
| `store-server` | 8082 | 가게·메뉴 조회, 주문 시점 가격 확인 (`store_db`) |
| `order-server` | 8083 | 주문, 배차 요청 (`order_db`, Kafka) |
| `coupon-server` | 8084 | 선착순 쿠폰 (`coupon_db`, Redis, Kafka) |
| `dispatch-server` | 8085 | 배차 콜 경쟁: 라이더 전원에게 콜, 먼저 수락한 1명 배정, 열린 콜 조회 (`dispatch_db`, Redis, Kafka) |

store는 가게·메뉴 조회, order는 주문 생성, dispatch는 콜 조회·수락·픽업·완료 API가 있다. 주문 조회·취소는 아직 없고, coupon은 엔티티(인덱스 포함)와 설정까지만 있다.

## 테이블과 인덱스

| DB | 테이블 | 인덱스·유니크 |
| --- | --- | --- |
| member_db | `p_member` | `email` 유니크 |
| store_db | `p_store` | `idx_store_owner(owner_id)`, `idx_store_status(status)` |
| store_db | `p_menu` | `idx_menu_store(store_id)` |
| order_db | `p_order` | `uk_order_user_idempotency(user_id, idempotency_key)`, `idx_order_user_created(user_id, created_at)`, `idx_order_status(status)` |
| order_db | `p_order_item` | `idx_order_item_order(order_id)` |
| coupon_db | `p_coupon_policy` | `idx_coupon_policy_opens_at(opens_at)` |
| coupon_db | `p_user_coupon` | `uk_user_coupon_policy_user(policy_id, user_id)`, `uk_user_coupon_event(event_id)`, `idx_user_coupon_user(user_id)` |
| dispatch_db | `p_dispatch` | `uk_dispatch_order(order_id)`, `idx_dispatch_status_requested(status, requested_at)`, `idx_dispatch_rider_status(rider_id, status)` |
| order·coupon·dispatch | `p_outbox` | `idx_outbox_status_created(status, created_at)` |
| order·dispatch | `p_processed_event` | PK `event_id`, `idx_processed_event_processed_at(processed_at)` |

## 인증 흐름

1. 클라이언트 → 게이트웨이: `Authorization: Bearer {accessToken}`
2. 게이트웨이: JWT 검증 → JWT는 지우고, 서명한 Passport 헤더 + 사용자 헤더(`User-Id`, `User-Role`)를 붙여 서비스로 전달
3. 서비스: `PassportAuthenticationFilter`가 Passport 서명을 검증하고 SecurityContext에 사용자 설정
4. 서비스 코드에서는 `SecurityUtils.getCurrentUserId()`로만 사용자 ID를 얻는다 (요청 본문 값 금지)

게이트웨이를 거치지 않고 서비스를 직접 호출하면 Passport가 없어 401이 난다.

## 설정 관리 (config-server)

각 서비스의 `application.yml`에는 서비스 이름과 config-server 주소만 있다. 포트, DB, JWT·Passport 키, 게이트웨이 라우트는 전부 config-server가 내려준다.

| 파일 | 받는 쪽 |
| --- | --- |
| `config-server/src/main/resources/config/application.yml` | 모든 서비스 공통 (Eureka 주소, JWT, Passport) |
| `config-server/src/main/resources/config/{서비스 이름}.yml` | 해당 서비스 (같은 키는 이쪽이 우선) |

- `config/` 폴더는 비밀값이 들어가므로 Git에 올리지 않는다 (`.gitignore`)
- 처음 클론했다면 `config-server/config-example/`의 파일을 `config-server/src/main/resources/config/`로 복사한다
- 설정을 바꾸면 config-server를 다시 빌드·재시작한 뒤 해당 서비스를 재시작한다 (classpath에서 읽기 때문)
- 서비스 추가 시: `config/{서비스 이름}.yml`을 만들고, 서비스 `build.gradle`에 `spring-cloud-starter-config`를 넣는다

## 실행 순서

config-server → eureka-server → 나머지 순서로 띄운다. config-server가 없으면 다른 서버는 기동에 실패한다.

처음 한 번 로컬 MySQL에 database를 만든다 (테이블은 서버가 뜰 때 JPA가 만든다).

```sql
CREATE DATABASE member_db;
CREATE DATABASE store_db;
CREATE DATABASE order_db;
CREATE DATABASE coupon_db;
CREATE DATABASE dispatch_db;
```

```bash
# 1. 인프라 (Redis, Kafka)
docker compose -f docker/docker-compose.yml up -d

# 2. 서버 (IntelliJ에서 각 Application 실행, 또는)
./gradlew :config-server:bootRun
./gradlew :eureka-server:bootRun
./gradlew :gateway-server:bootRun
./gradlew :member-server:bootRun
./gradlew :store-server:bootRun      # order, coupon, dispatch도 같은 방식
```

- 설정 확인: http://localhost:8888/member-server/default

- Eureka 화면: http://localhost:8761 (띄운 서버들이 모두 보이면 정상)
- Kafka UI: http://localhost:8090

## 목데이터 (로컬)

member-server와 store-server는 뜰 때 `src/main/resources/data.sql`을 실행해 목데이터를 넣는다.
`ddl-auto: create`라 켤 때마다 테이블이 새로 만들어지고 목데이터도 다시 들어간다 (`spring.sql.init.mode: always` + `spring.jpa.defer-datasource-initialization: true`로 JPA가 테이블을 만든 뒤 실행).
`ddl-auto`를 `update`로 바꾸면 이미 있는 데이터와 겹쳐 에러가 나므로, 그때는 `spring.sql.init.mode: never`로 끈다.

| 계정 | 역할 | 수 | 비밀번호 |
| --- | --- | --- | --- |
| `owner1~3@test.com` | OWNER (가게 1~3의 점주) | 3 | `password1` |
| `user1~5@test.com` | USER (강남역 근처 배달 위치) | 5 | `password1` |
| `rider1~10@test.com` | RIDER | 10 | `password1` |
| `admin1@test.com` | ADMIN (쿠폰 정책 등록용, 회원가입으로는 못 만듦) | 1 | `password1` |

| 가게 | 점주 | 메뉴 5개 |
| --- | --- | --- |
| 강남 치킨 | owner1 | 후라이드·양념·간장 치킨, 치즈볼, 콜라 |
| 선릉 피자 | owner2 | 페퍼로니·포테이토·불고기 피자, 스파게티, 코울슬로 |
| 역삼 분식 | owner3 | 떡볶이, 순대, 튀김, 김밥, 라면 |

- ID는 고정 UUIDv7이다. store의 `owner_id`는 member `data.sql`의 점주 ID와 같은 값을 쓴다.
- 부하 테스트용 대량 데이터(손님 5,000명, 라이더 99명 등)는 k6 준비 단계에서 따로 넣는다.

## 동작 확인

```bash
# 회원가입 (role: USER / OWNER / RIDER)
curl -X POST http://localhost:8000/api/members/signup \
  -H "Content-Type: application/json" \
  -d '{"email":"user1@test.com","password":"password1"}'

# 로그인 → accessToken, refreshToken
curl -X POST http://localhost:8000/api/members/login \
  -H "Content-Type: application/json" \
  -d '{"email":"user1@test.com","password":"password1"}'

# 내 정보
curl http://localhost:8000/api/members/me -H "Authorization: Bearer {accessToken}"

# 내 위치 변경 (손님: 배달받을 위치, 라이더: 현재 위치)
curl -X PATCH http://localhost:8000/api/members/me/location \
  -H "Authorization: Bearer {accessToken}" -H "Content-Type: application/json" \
  -d '{"latitude":37.5665,"longitude":126.9780}'

# 토큰 재발급
curl -X POST http://localhost:8000/api/members/reissue-token \
  -H "Content-Type: application/json" \
  -d '{"refreshToken":"{refreshToken}"}'
```

## 환경 변수 (config 파일 안의 `${...}`, 기본값은 로컬용)

| 변수 | 기본값 | 쓰는 곳 |
| --- | --- | --- |
| `CONFIG_SERVER_URL` | `http://localhost:8888` | config-server를 제외한 모든 서버 |
| `JWT_SECRET` | 로컬용 문자열 | gateway, member (같은 값) |
| `PASSPORT_SECRET` | 로컬용 문자열 | gateway, 모든 서비스 (같은 값) |
| `EUREKA_URL` | `http://localhost:8761/eureka` | gateway, 서비스 |
| `DB_HOST` / `DB_USER` / `DB_PASSWORD` | `localhost` / `root` / `root` | config-example의 member 설정. 실제 `config/member-server.yml`에는 본인 MySQL 계정을 직접 적는다 |

## 규칙

- database는 처음 한 번 직접 만든다 (`CREATE DATABASE member_db;`). 테이블은 JPA가 만든다. 서비스는 자기 database(URL에 적힌 것)만 쓰고 다른 서비스의 database를 조회하지 않는다
- 테이블은 JPA가 엔티티를 보고 만든다. `ddl-auto`는 config-server의 `{서비스}.yml`에서 `${JPA_DDL_AUTO:create}`로 두며 (켤 때마다 테이블을 새로 만듦), 환경 변수 `JPA_DDL_AUTO`로 `create`/`create-drop`/`validate`/`none`으로 바꿀 수 있다
- ID는 UUIDv7 (`@UuidGenerator(style = VERSION_7)`, DB는 `BINARY(16)`)
- 관리 대상 테이블은 `BaseEntity`, 이력·이벤트성 테이블은 `BaseTimeEntity`
- 예상된 실패는 `BusinessException(에러코드)` → WARN 한 줄. 예상 못 한 예외만 ERROR + 스택 트레이스
- `/internal/**`는 서비스 간 호출 전용 (게이트웨이가 외부 요청을 막음)
