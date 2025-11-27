````markdown
# Spring Boot Todo API 과제

백엔드 프레임워크 **Spring Boot**를 사용하여 만든 Todo 관리 API 과제입니다.  
다음 요구사항을 만족합니다.

- POST / GET / PUT / DELETE 각각 2개씩 → **총 8개 API**
- **미들웨어(Middleware)** 구현: 요청 로깅 필터
- HTTP 응답 코드 다양성:  
  - 2xx: 200, 201  
  - 4xx: 400, 404  
  - 5xx: 500, 503
- **응답 포맷 통일**:
  ```json
  {
    "status": "success" | "error",
    "data": { ... } | null,
    "message": "설명 메시지",
    "errorCode": "ERROR_CODE" | null
  }
````

---

## 1. 실행 방법

### 1-1. 요구 사항

* JDK 17 이상
* Gradle Wrapper 포함 프로젝트
* IDE: VS Code, IntelliJ 등

### 1-2. 터미널에서 실행

1. VS Code에서 **프로젝트 루트 폴더**를 연다.
   (여기에 `build.gradle`, `gradlew`, `settings.gradle` 등이 있음)

2. VS Code 메뉴 → **View → Terminal** 로 터미널 창을 연다.

3. 운영체제에 따라 아래 명령 실행:

#### 🔹 Windows

```bash
gradlew.bat bootRun
```

또는

```bash
.\gradlew.bat bootRun
```

#### 🔹 macOS / Linux

```bash
./gradlew bootRun
```

필요 시 한 번만 권한 부여:

```bash
chmod +x gradlew
./gradlew bootRun
```

4. 콘솔에 아래와 비슷한 로그가 뜨면 성공:

```text
Started DemoApplication in ... seconds
Tomcat started on port(s): 8080
```

서버 포트: **[http://localhost:8080](http://localhost:8080)**

---

### 1-3. VS Code에서 main 함수로 실행 (선택)

1. `src/main/java/com/example/demo/DemoApplication.java` 열기
2. `public static void main` 왼쪽의 **Run (▶)** 버튼 클릭
3. 콘솔에 `Tomcat started on port(s): 8080` 확인

---

## 2. 프론트엔드 화면으로 확인하기

프론트는 매우 간단한 **정적 HTML**로 구현되어 있으며, 백엔드 API를 직접 호출한다.

* 위치:
  `src/main/resources/static/index.html`

### 2-1. 접속 방법

서버가 켜진 상태에서 브라우저에서 아래 주소로 접속:

> **[http://localhost:8080/index.html](http://localhost:8080/index.html)**

이 화면에서 할 수 있는 것:

* 새 Todo 추가 (POST `/api/todos`)
* Todo 목록 보기 (GET `/api/todos`)
* Todo 완료 처리 (PUT `/api/todos/{id}/complete`)
* Todo 삭제 (DELETE `/api/todos/{id}`)
* 전체 삭제 (DELETE `/api/todos`)

### 2-2. 응답 코드 / 응답 형식 확인 (DevTools)

1. 브라우저에서 `index.html` 페이지를 연다.
2. `F12` 또는 `Ctrl + Shift + I` (macOS: `Cmd + Option + I`) → **개발자도구** 열기
3. 상단 탭에서 **Network** 선택
4. 왼쪽에서 `Fetch/XHR` 필터 선택
5. 화면에서 버튼(추가/삭제/완료 등)을 눌러 요청을 보낸다.
6. Network 리스트에서 요청 선택 → 오른쪽에서 확인:

   * **Headers 탭** → `Status Code: 200 OK`, `404 Not Found`, `500 Internal Server Error` 등 **응답 코드 확인**
   * **Response 탭** → 아래와 같은 통일된 JSON 포맷 확인

     ```json
     {
       "status": "success",
       "data": { ... } | [],
       "message": "Todo list",
       "errorCode": null
     }
     ```

---

## 3. 공통 응답 형식

모든 API는 다음 형태의 JSON으로 응답한다.

```json
{
  "status": "success" | "error",
  "data": { ... } | [ ... ] | null,
  "message": "사람이 읽기 쉬운 설명",
  "errorCode": "에러 코드 문자열 또는 null"
}
```

### 예시 (성공)

```json
{
  "status": "success",
  "data": {
    "id": 1,
    "title": "study spring",
    "description": "homework",
    "completed": false,
    "createdAt": "2025-11-27T12:34:56.789"
  },
  "message": "Todo created",
  "errorCode": null
}
```

### 예시 (실패)

```json
{
  "status": "error",
  "data": null,
  "message": "Todo not found with id: 9999",
  "errorCode": "NOT_FOUND"
}
```

---

## 4. 미들웨어 (Request Logging Filter)

* 클래스: `middleware/RequestLoggingFilter.java`
* 역할: 모든 HTTP 요청에 대해 **요청 메소드, 경로, 응답코드, 처리시간(ms)** 을 로그로 출력

로그 예시 (서버 콘솔):

```text
[GET] /api/todos - 200 (12 ms)
[POST] /api/todos - 201 (8 ms)
[GET] /api/todos/9999 - 404 (3 ms)
[GET] /api/todos?causeError=true - 500 (1 ms)
```

→ 이를 통해 **각 API 호출 시 어떤 응답 코드가 나갔는지** 확인 가능.

---

## 5. API 목록 및 응답 코드

### 기본 정보

* Base URL: `http://localhost:8080`
* 공통 Prefix: `/api/todos`

### API 요약 표

| # | Method | Path                       | 설명                | 성공 코드 | 주요 에러 코드         |
| - | ------ | -------------------------- | ----------------- | ----- | ---------------- |
| 1 | POST   | `/api/todos`               | Todo 1개 생성        | 201   | 400, 500         |
| 2 | POST   | `/api/todos/bulk`          | Todo 여러 개 한 번에 생성 | 201   | 400, 503         |
| 3 | GET    | `/api/todos`               | Todo 전체 목록 조회     | 200   | 500 (쿼리파라미터로 강제) |
| 4 | GET    | `/api/todos/{id}`          | 특정 ID의 Todo 조회    | 200   | 404              |
| 5 | PUT    | `/api/todos/{id}`          | Todo 수정           | 200   | 400, 404         |
| 6 | PUT    | `/api/todos/{id}/complete` | Todo 완료 처리        | 200   | 400, 404         |
| 7 | DELETE | `/api/todos/{id}`          | Todo 1개 삭제        | 200   | 404              |
| 8 | DELETE | `/api/todos`               | 모든 Todo 삭제        | 200   | 500 (쿼리파라미터로 강제) |

---

## 6. 각 API별 확인 방법 (Postman / curl 기준)

### 6-1. 1) POST `/api/todos` – Todo 생성

#### ✅ 정상 케이스 (201 Created)

* Method: **POST**

* URL: `http://localhost:8080/api/todos`

* Body (JSON):

  ```json
  {
    "title": "homework",
    "description": "spring boot"
  }
  ```

* 기대 결과:

  * Status Code: **201 Created**
  * Body:

    ```json
    {
      "status": "success",
      "data": {
        "id": 1,
        "title": "homework",
        "description": "spring boot",
        "completed": false,
        "createdAt": "..."
      },
      "message": "Todo created",
      "errorCode": null
    }
    ```

#### ❌ 실패 케이스 (400 Bad Request)

* Body:

  ```json
  {
    "title": "",
    "description": "no title"
  }
  ```
* 기대 결과:

  * Status: **400 Bad Request**
  * Body:

    ```json
    {
      "status": "error",
      "data": null,
      "message": "Title must not be empty",
      "errorCode": "BAD_REQUEST"
    }
    ```

#### ❌ 실패 케이스 (500 Internal Server Error) – 의도적

* Body:

  ```json
  {
    "title": "error",
    "description": "force 500 error"
  }
  ```
* 기대 결과:

  * Status: **500 Internal Server Error**
  * Body:

    ```json
    {
      "status": "error",
      "data": null,
      "message": "Simulated server error by title 'error'",
      "errorCode": "INTERNAL_SERVER_ERROR"
    }
    ```

---

### 6-2. 2) POST `/api/todos/bulk` – 여러 개 생성

* Method: **POST**
* URL: `http://localhost:8080/api/todos/bulk`

#### ✅ 정상 케이스 (201 Created)

Body:

```json
[
  { "title": "t1", "description": "" },
  { "title": "t2", "description": "" }
]
```

#### ❌ 400 Bad Request – 빈 배열 전송

Body:

```json
[]
```

#### ❌ 503 Service Unavailable – 6개 이상 전송

Body:

```json
[
  { "title": "t1", "description": "" },
  { "title": "t2", "description": "" },
  { "title": "t3", "description": "" },
  { "title": "t4", "description": "" },
  { "title": "t5", "description": "" },
  { "title": "t6", "description": "" }
]
```

---

### 6-3. 3) GET `/api/todos` – 전체 조회

* Method: **GET**
* URL: `http://localhost:8080/api/todos`

#### ✅ 정상 케이스 (200 OK)

```json
{
  "status": "success",
  "data": [
    {
      "id": 1,
      "title": "...",
      "description": "...",
      "completed": false,
      "createdAt": "..."
    }
  ],
  "message": "Todo list",
  "errorCode": null
}
```

#### ❌ 500 Internal Server Error – 의도적

* URL: `http://localhost:8080/api/todos?causeError=true`

---

### 6-4. 4) GET `/api/todos/{id}` – 상세 조회

* Method: **GET**
* URL 예시: `http://localhost:8080/api/todos/1`

#### ✅ 정상 케이스 (200 OK)

#### ❌ 404 Not Found

* URL: `http://localhost:8080/api/todos/9999`

---

### 6-5. 5) PUT `/api/todos/{id}` – 수정

* Method: **PUT**

* URL: `http://localhost:8080/api/todos/1`

* Body:

  ```json
  {
    "title": "edited title",
    "description": "edited description"
  }
  ```

* 성공 시: 200 OK + 수정된 데이터

* 실패 시:

  * 제목 비어있음 → 400 Bad Request
  * 없는 ID → 404 Not Found

---

### 6-6. 6) PUT `/api/todos/{id}/complete` – 완료 처리

* Method: **PUT**

* URL: `http://localhost:8080/api/todos/1/complete`

* 성공 시: 200 OK (`completed: true`)

* 실패 시:

  * 이미 완료된 Todo 다시 완료 요청 → 400 Bad Request
  * 없는 ID → 404 Not Found

---

### 6-7. 7) DELETE `/api/todos/{id}` – 하나 삭제

* Method: **DELETE**

* URL: `http://localhost:8080/api/todos/1`

* 성공 시: 200 OK

* 없는 ID 삭제 시: 404 Not Found

---

### 6-8. 8) DELETE `/api/todos` – 전체 삭제

* Method: **DELETE**
* URL: `http://localhost:8080/api/todos`

#### ✅ 정상 케이스 (200 OK)

모든 Todo 삭제 후:

```json
{
  "status": "success",
  "data": null,
  "message": "All todos deleted",
  "errorCode": null
}
```

#### ❌ 500 Internal Server Error – 의도적

* URL: `http://localhost:8080/api/todos?causeError=true`

---

```
