# coffee-order-system

다수 서버 환경에서도 안정적으로 동작하는 커피숍 주문 시스템입니다.

동시성 · 데이터 일관성 · 확장성을 핵심 설계 기준으로 삼았습니다.

---
## 목차

1. [기술 스택](#기술-스택)
2. [ERD](#erd)
3. [API 명세](#api-명세)
4. [동시성 전략](#동시성-전략)
5. [데이터 일관성 전략](#데이터-일관성-전략)
6. [데이터 플랫폼 전송 전략](#데이터-플랫폼-전송-전략)
7. [주요 설계 결정 및 트레이드오프](#주요-설계-결정-및-트레이드오프)
8. [테스트 전략](#테스트-전략)
9. [프로젝트 실행 방법](#프로젝트-실행-방법)
10. [트러블슈팅 TIL](#트러블슈팅-til)

---

## 기술 스택

| 분류 | 기술 |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.x |
| ORM | Spring Data JPA, QueryDSL |
| Database | MySQL 8.x |
| Cache / Lock | Redis, Redisson |
| Build | Gradle |
| Test | JUnit 5, Mockito |

---

## ERD
![coffee_order_erd.png](images/coffee_order_erd.png)

## API 명세

<details>
<summary>유저</summary>

### 유저

| Method | URI | 설명 |
|---|---|---|
| POST | `/api/users` | 유저 생성 |

**Request**
```json
{
  "userKey": "user_001"
}
```

**Response** `201 Created`
```json
{
  "success": true,
  "data": {
    "id": 1,
    "userKey": "user_001"
  }
}
```

</details>

---

<details>
<summary>메뉴</summary>

### 메뉴

| Method | URI | 설명 |
|---|---|---|
| POST | `/api/menus` | 메뉴 생성 |
| GET | `/api/menus?category=COFFEE&page=0&size=10` | 메뉴 목록 조회 (카테고리 필터, 페이징) |
| GET | `/api/menus/{menuId}` | 메뉴 단건 조회 |

**메뉴 생성 Request**
```json
{
  "name": "아메리카노",
  "description": "진한 에스프레소",
  "price": 4500,
  "category": "COFFEE"
}
```

**메뉴 목록 조회 Response** `200 OK`
```json
{
  "success": true,
  "data": {
    "content": [
      {
        "id": 1,
        "name": "아메리카노",
        "description": "진한 에스프레소",
        "price": 4500,
        "category": "커피",
        "isAvailable": true
      }
    ],
    "pageNumber": 0,
    "pageSize": 10,
    "totalElements": 1,
    "totalPages": 1
  }
}
```

> `category` 쿼리 파라미터 생략 시 전체 메뉴 조회

</details>

---

<details>
<summary>포인트</summary>

### 포인트

| Method | URI | 설명 |
|---|---|---|
| POST | `/api/points/charge` | 포인트 충전 |

**Request**
```json
{
  "userKey": "user_001",
  "amount": 10000
}
```

**Response** `200 OK`
```json
{
  "success": true,
  "data": {
    "userKey": "user_001",
    "balance": 10000,
    "charged": 10000
  }
}
```

</details>

---

<details>
<summary>주문</summary>

### 주문

| Method | URI | 설명 |
|---|---|---|
| POST | `/api/orders` | 주문/결제 |

**Request**
```json
{
  "userKey": "user_001",
  "menuId": 1
}
```

**Response** `201 Created`
```json
{
  "success": true,
  "data": {
    "orderId": 1,
    "userKey": "user_001",
    "menuId": 1,
    "menuName": "아메리카노",
    "amount": 4500,
    "status": "COMPLETED"
  }
}
```

</details>

---

<details>
<summary>인기 메뉴</summary>

### 인기 메뉴

| Method | URI | 설명 |
|---|---|---|
| GET | `/api/ranking/menu` | 최근 7일 인기 메뉴 TOP 3 조회 |

**Response** `200 OK`
```json
{
  "success": true,
  "data": [
    { "rank": 1, "menuId": 1, "menuName": "아메리카노", "orderCount": 42 },
    { "rank": 2, "menuId": 2, "menuName": "카페라떼",   "orderCount": 31 },
    { "rank": 3, "menuId": 3, "menuName": "레몬에이드", "orderCount": 18 }
  ]
}
```

</details>


### 에러 응답 형식

```json
{
  "success": false,
  "data": null,
  "status": "409",
  "message": "이미 존재하는 사용자 식별값입니다"
}
```

---

## 동시성 전략

같은 포인트 도메인이더라도 충전과 차감의 **비즈니스 성격이 다르기 때문에** 의도적으로 다른 전략을 선택했다.

<details>
<summary>포인트 충전 - Optimistic Lock + AOP 재시도</summary>

### 포인트 충전 - Optimistic Lock + AOP 재시도

충전은 동시 요청이 **모두 성공해야 한다.** 충돌이 발생하면 재시도로 해결하는 Optimistic Lock이 적합하다.

```
[서버 A] balance=1000, 5000 충전 시도 → version=1 저장
[서버 B] balance=1000, 3000 충전 시도 → version 충돌 감지
                                        → AOP Aspect에서 재시도
                                        → balance=6000 읽어서 3000 충전
결과: 1000 + 5000 + 3000 = 9000원 (유실 없음)
```

`@OptimisticLock` AOP와 `@Transactional`을 **반드시 다른 빈으로 분리**해야 한다. 같은 클래스에 두면 Spring AOP Self-Invocation으로 Aspect가 동작하지 않는다.

```
PointService (@OptimisticLock — 바깥 프록시)
  └── PointTransactionService (@Transactional — 안쪽 프록시)
```

버전 충돌 발생 시 `@Transactional`이 롤백되고, `@OptimisticLock` Aspect가 예외를 캐치해 새 트랜잭션으로 재시도한다.

</details>

<details>
<summary>포인트 차감 - Redis 분산 락 (Redisson)</summary>

### 포인트 차감 - Redis 분산 락 (Redisson)

차감은 동시 요청이 **중복 성공하면 안 된다.** 잔액 부족 상황에서 재시도하면 계속 실패만 하므로 즉시 실패 반환이 적합하다.

```
[서버 A] "lock:order:user:user_001" 락 획득 → 차감 처리 중
[서버 B] 락 획득 시도 → waitTime=0 → 즉시 409 반환
[서버 A] 차감 완료 → 락 해제
```

- `key` : `"lock:order:user:{userKey}"` — 유저별 락 분리, 다른 유저 요청에 영향 없음
- `waitTime = 0` : 락 획득 실패 시 즉시 실패 반환
- `leaseTime = 3000ms` : 서버 다운 시 자동 락 해제 (데드락 방지)

락 키는 SpEL로 동적 생성된다.

```java
@RedissonLock(key = "'order:user:' + #request.userKey")
public CreateOrderResponse createOrder(CreateOrderRequest request) {
    return orderTransactionService.createOrder(request);
}
```
</details>

---

## 데이터 일관성 전략

<details>
<summary>포인트 금액</summary>

### 포인트 금액

`point_accounts.balance` 변경과 `point_transactions` 이력 기록을 **단일 트랜잭션**으로 처리한다. 어느 하나라도 실패하면 전체 롤백된다.

</details>

<details>
<summary>주문과 결제를 단일 트랜잭션으로 처리</summary>

### 주문과 결제를 단일 트랜잭션으로 처리

주문 생성과 포인트 차감을 별도 API로 분리하면 중간 실패 시 PENDING 주문이 남는 정합성 문제가 생긴다.

실무에서 주문과 결제를 분리하는 이유는 외부 PG사 연동, 다양한 결제 수단 등이 있지만,
이 과제는 포인트 단일 결제 · 내부 DB 연산이라 세 조건이 해당하지 않아 단일 트랜잭션으로 처리하였다.

```
포인트 차감 + 주문 저장 + 이력 기록 → 단일 트랜잭션
→ 잔액 부족 시 셋 다 롤백
→ Order.status가 COMPLETED로만 존재 (PENDING 없음)
```

</details>

---

## 데이터 플랫폼 전송 전략

주문 성공 시 `userKey`, `menuId`, `결제금액`을 데이터 수집 플랫폼으로 전송한다.

<details>
<summary>트랜잭션 밖에서 비동기 전송</summary>

### 트랜잭션 밖에서 비동기 전송

전송 로직을 트랜잭션 안에 넣으면 두 가지 문제가 생긴다.

1. **전송 실패 시 주문이 롤백** - 분석 목적의 부가 기능 오류가 핵심 비즈니스 흐름을 취소시킨다.
2. **DB 커넥션 점유** - 외부 HTTP 호출 대기 중 트랜잭션이 열린 상태로 커넥션을 점유한다.

또한 단순히 트랜잭션 종료 후 전송하는 방식도 문제가 있다. **트랜잭션 종료 ≠ 커밋 성공**이기 때문에 롤백된 주문이 플랫폼에 전송될 수 있다.

`@TransactionalEventListener(AFTER_COMMIT)`으로 커밋이 성공했을 때만 이벤트가 실행되도록 하고, `@Async`로 별도 스레드에서 처리해 주문 응답 지연을 방지했다.

```
주문 트랜잭션 커밋 완료
        ↓
OrderEventListener (별도 스레드)
        ↓
MockDataPlatformClient.send(userKey, menuId, amount)
```

`DataPlatformClient` 인터페이스로 추상화해두어 실서비스 전환 시 Mock 구현체만 실제 HTTP 클라이언트로 교체하면 된다.

</details>

---

## 주요 설계 결정 및 트레이드오프

<details>
<summary>메뉴 카테고리 - enum 선택</summary>

### 메뉴 카테고리 - enum 선택

카페의 메뉴 카테고리(`COFFEE, TEA, ADE, DESSERT`)는 자주 바뀌지 않는 고정값에 가깝다. 카테고리가 동적으로 추가·변경되는 도메인이라면 별도 테이블로 분리하는 것이 맞지만, 이 프로젝트에서는 해당하지 않는다고 판단해 enum으로 정의했다.

`EnumType.ORDINAL` 대신 `EnumType.STRING`을 사용해 enum 순서 변경 시 DB 데이터가 깨지는 위험을 방지했다.

</details>


<details>
<summary>포인트 금액 자료형 - int 선택</summary>

### 포인트 금액 자료형 - int 선택

`BigDecimal`은 소수점 정밀도 관리가 필요한 경우(달러, 환율, 비율 계산)에 적합하다. 원화는 소수점이 없고, 이 과제는 단순 가감산만 이루어지므로 `int`로 충분하다고 판단했다.

실서비스 전환 시에는 오버플로우 방지를 위해 `long`으로 변경을 고려한다.

</details>

<details>
<summary>Kafka 미도입</summary>

### Kafka 미도입

Kafka가 필요한 핵심 조건은 ①메시지 유실 불허, ②다중 컨슈머, ③발행/소비 속도 차이 세 가지다.
<br/>
이 프로젝트는 세 조건 중 어느 것도 해당하지 않는다.
<br/>
도입 비용 대비 얻는 것이 명확하지 않은 상황에서 Kafka를 도입하는 것은 운영 복잡도만 높이는 오버엔지니어링이라 판단해 제외했다.
<br/>
현재 요구사항은 `@TransactionalEventListener + @Async` 조합으로 충분히 충족된다.

</details>

<details>
<summary>Redis · DB 간 데이터 일관성 한계</summary>

### Redis · DB 간 데이터 일관성 한계

Redis score 증가와 DB 주문 저장은 단일 트랜잭션으로 묶을 수 없다. 
DB 커밋 성공 후 Redis 장애가 발생하면 주문은 저장됐지만 score가 반영되지 않는 불일치가 생길 수 있다. 
실서비스라면 주기적 배치로 DB 집계값과 Redis score를 동기화하거나, 주문 완료 이벤트 기반으로 score를 별도 처리하는 방식을 고려할 수 있다.

</details>

---

## 테스트 전략

### 기능 테스트

각 서비스의 성공 케이스를 `@SpringBootTest` 통합 테스트로 검증했다.

| 테스트 클래스 | 주요 검증 항목 |
|---|---|
| `UserServiceTest` | 유저 생성, 포인트 계좌 자동 생성, 중복 userKey 예외 |
| `MenuServiceTest` | 메뉴 생성, 중복 이름 예외, 전체/카테고리 페이징 조회, 단건 조회 |
| `PointServiceTest` | 포인트 충전 성공/실패, 이력 기록, 동시성 3건 |
| `OrderServiceTest` | 주문 성공/실패, 트랜잭션 롤백 검증, 동시성 2건 |
| `DataPlatformEventTest` | 커밋 후 전송 검증, 롤백 시 미전송 검증 |

### 동시성 테스트
`CountDownLatch`와 `ExecutorService`를 활용해 다수 스레드가 동시에 요청하는 상황을 재현했다. 카운트 변수는 스레드 안전성을 위해 `AtomicInteger`를 사용했다.

**포인트 충전 동시성 테스트**
```
5개 스레드가 동시에 1000원씩 충전
→ Optimistic Lock + 재시도로 모두 성공
→ 최종 잔액 5000원 (유실 없음)
```

**주문 동시성 테스트**
```
잔액 4500원(메뉴 가격)인 상태에서 5개 스레드 동시 주문
→ 분산 락으로 1개만 성공, 4개는 즉시 실패
→ 최종 잔액 0원, 주문 1건만 저장
```
 
---

## 프로젝트 실행 방법

### 사전 요구사항

- Java 17
- Docker (MySQL, Redis 실행용)

### 환경 설정

```yaml
# application.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/coffeeorder
    username: root
    password: password
  data:
    redis:
      host: localhost
      port: 6379
```

### 실행

```bash
# MySQL, Redis 실행
docker run -d -p 3306:3306 -e MYSQL_ROOT_PASSWORD=password -e MYSQL_DATABASE=coffeeorder mysql:8
docker run -d -p 6379:6379 redis
 
# 애플리케이션 실행
./gradlew bootRun
```

### Postman 테스트 순서

```
1. POST /api/users          → 유저 생성
2. POST /api/menus          → 메뉴 생성 (여러 개)
3. POST /api/points/charge  → 포인트 충전
4. POST /api/orders         → 주문/결제
5. GET  /api/ranking/menu   → 인기 메뉴 조회
```
 

---

## 트러블슈팅 TIL
https://velog.io/@dlql6717/TIL-커피숍-주문-시스템-트러블슈팅