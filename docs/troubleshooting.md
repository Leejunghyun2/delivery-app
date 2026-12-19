# 트러블슈팅 기록

## 1. 404, 405, 400 에러가 전부 500으로 나옴

`@ExceptionHandler(Exception.class)`로 전역 처리를 걸었더니 Spring이 원래 처리하던 예외까지 다 잡아서 500으로 내려줬다.
`NoResourceFoundException`, `HttpRequestMethodNotSupportedException`, `HttpMessageNotReadableException` 처리기를 따로 추가해서 해결.
`Exception` 처리기는 마지막에 걸리는 용도로만 써야 한다.

## 2. 메뉴 등록 시 `Connection is read-only`

서비스 클래스에 `@Transactional(readOnly = true)`를 걸어 두고, 등록 메서드에 `@Transactional`을 빼먹었다.
읽기 전용 커넥션으로 INSERT를 하려다 실패한 것. 쓰기 메서드에 `@Transactional` 추가해서 해결.

## 3. 테이블명 오타 수정 후 FK 에러

`sotres`로 오타 난 테이블명을 `stores`로 고쳤는데, `menu_items`의 FK가 계속 `sotres`를 참조하고 있었다.
`ddl-auto: update`는 기존 FK를 수정하지 않는다. 테이블을 drop하고 다시 생성해서 해결.

## 4. LazyInitializationException (직접 재현)

트랜잭션 밖에서 LAZY로 가져온 `store`에 접근해 봤다.
`getId()`는 프록시가 이미 갖고 있어서 괜찮았지만, `getName()`은 DB 조회가 필요해서 `no Session` 에러가 났다.
엔티티는 트랜잭션 안에서 DTO로 바꿔서 반환하는 걸로 정리. `open-in-view`는 끈 상태 유지.

## 5. 가게 목록 N+1

가게 3개 조회에 쿼리가 4번 나갔다. 가게마다 `owner.getName()`을 호출하면서 사장님을 하나씩 조회했기 때문.
처음엔 사장님이 1명뿐이라 1차 캐시 때문에 안 보였고, 사장님을 3명으로 늘리니까 드러났다.

세 가지 방법을 비교

| 방법 | 쿼리 수 |
|---|---|
| `join fetch` | 1 |
| `@EntityGraph` | 1 |
| `default_batch_fetch_size` | 2 (`in`으로 묶어서 조회) |

batch size는 전역 설정으로 켜 두고, 가게 목록은 `join fetch`로 1번에 가져오도록 했다.


## 6. @WebMvcTest에서 `JPA metamodel must not be empty`

Controller 테스트를 처음 돌렸는데 컨텍스트 로딩에서 실패했다.
메인 클래스에 붙여 둔 `@EnableJpaAuditing`이 원인이었다. `@WebMvcTest`는 웹 계층만 올리는데 메인 클래스는 읽기 때문에, JPA가 없는 상태에서 Auditing 설정이 실행됐다.
`@EnableJpaAuditing`을 `JpaAuditingConfig`로 분리해서 해결. 메인 클래스에는 `@SpringBootApplication`만 두는 게 맞다.
`@DataJpaTest`는 반대로 Auditing이 필요해서 `@Import`로 불러왔다.


## 7. Repository 테스트가 로컬 MySQL에 의존

`@DataJpaTest`가 개발용 MySQL에 붙어서 돌아가고 있었다. CI 서버에는 이 DB가 없어서 그대로는 실패한다.
Testcontainers로 테스트할 때만 `mysql:8.4` 컨테이너를 띄우도록 바꿨다. `@ServiceConnection`이 접속 정보를 자동으로 연결해 준다.
반복되는 설정은 `@RepositoryTest` 메타 어노테이션으로 묶었다. 개발 DB를 꺼 둔 상태에서도 전체 테스트가 통과하는 걸 확인했다.

## 8. Security를 붙였는데 Controller 테스트가 그대로 통과

Security와 JWT를 적용한 뒤 `MenuControllerTest`를 돌렸는데 3개 모두 통과했다.
토큰 없이 메뉴 등록을 요청하는 테스트가 401이 아니라 400으로 끝나고 있었다. 테스트 안에서는 Security가 아예 동작하지 않았던 것.
Boot 4부터 테스트 설정이 기술별 모듈로 나뉘었는데 `spring-security-test`만 넣고 `spring-boot-starter-security-test`는 빠져 있었다.
스타터로 바꾸니 테스트가 실패했고 `@Import`로 `SecurityConfig`를 넣고 `JwtProvider`는 `@MockitoBean`으로 대신했다.
로그인 사용자는 `.with(authentication(...))`로 필터와 같은 형태(principal = userId)로 넣었다. 401, 403 테스트도 추가.
초록이라고 다 믿으면 안 되고 실패해야 할 상황에서 실패하는지도 봐야 한다.


## 9. STS에서 QueryDSL Q클래스를 못 찾음

`./gradlew compileJava`로는 `QStore`, `QUser`가 생기는데 STS에서는 `QUser cannot be resolved`가 계속 떴다.
STS는 자체 컴파일러를 쓰고 Q클래스를 `.apt_generated`에서 찾는데 그 폴더가 비어 있었다.
Gradle이 Q클래스를 `src/main/generated`에 만들도록 바꾸고 그 폴더를 소스 폴더로 등록해서 해결. `.gitignore`에도 추가.

## 10. 더미 데이터의 한글이 빈칸으로 저장됨

Git Bash에서 `winpty`로 접속한 mysql에 SQL을 붙여넣었더니 한글 부분만 사라졌다. `--default-character-set=utf8mb4`를 줘도 같았음.
터미널 입력 단계에서 깨진 것이라 영어로 다시 넣었다. 한글이 들어가는 SQL은 .sql 파일로 실행하거나 DB 툴을 쓰는 게 안전하다.