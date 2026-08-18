# Bài 1 - Spring Boot Profiles cho Hybrid AI

Project cấu hình AI Logistics Incident Reporter chạy hai môi trường:

- `local`: dùng Ollama tại `http://localhost:11434` với model `qwen2.5-coder:7b`.
- `cloud`: dùng OpenRouter qua chuẩn OpenAI-compatible API với model `google/gemini-2.5-flash`.

## Chạy ứng dụng

```bash
./gradlew bootRun
```

Mặc định ứng dụng chạy profile `local` vì `application.properties` có:

```properties
spring.profiles.active=local
```

Chạy profile cloud:

```bash
ROUTER_API_KEY=<your-openrouter-key> ./gradlew bootRun --args='--spring.profiles.active=cloud'
```

Kiểm tra cấu hình đang hoạt động:

```bash
curl http://localhost:8080/api/v1/incident/config
```

## Cơ chế nạp profile động của Spring Boot

Spring Boot luôn đọc `application.properties` trước để lấy cấu hình chung, trong đó có `spring.application.name` và profile mặc định `spring.profiles.active=local`.

Khi ứng dụng khởi động, giá trị của `spring.profiles.active` quyết định các file cấu hình bổ sung sẽ được nạp theo quy ước `application-{profile}.properties`. Vì vậy:

- `--spring.profiles.active=local` làm Spring Boot nạp thêm `application-local.properties`.
- `--spring.profiles.active=cloud` làm Spring Boot nạp thêm `application-cloud.properties`.

Các property trong file profile đang active có độ ưu tiên cao hơn cấu hình chung. Với Spring AI, property `spring.ai.model.chat` quyết định auto-configuration nào được bật:

- `spring.ai.model.chat=ollama` khởi tạo bean `OllamaChatModel`.
- `spring.ai.model.chat=openai` khởi tạo bean `OpenAiChatModel`.

Nhờ vậy mã Java không cần đổi khi chuyển môi trường. Chỉ cần thay tham số dòng lệnh `--spring.profiles.active`, Spring Boot sẽ nạp đúng property set và Spring AI sẽ tạo bean chat model tương ứng.

Project cũng đặt `spring.ai.model.embedding/image/audio/moderation=none` trong cấu hình chung vì bài tập chỉ cần chat model. Cách này tránh việc các starter Spring AI tự khởi tạo thêm bean không dùng đến.

## Minh chứng console

### Profile local

Sau khi chạy:

```bash
./gradlew bootRun --args='--spring.profiles.active=local'
```

Log console thực tế:

```text
2026-08-18T22:42:45.250+07:00  INFO 3412 --- [ai-logistics-incident-reporter] [           main] o.e.s.Session04Ex01Application           : Starting Session04Ex01Application using Java 21.0.6 with PID 3412 (/Users/hoangluong/Documents/Session04_Ex01/build/classes/java/main started by hoangluong in /Users/hoangluong/Documents/Session04_Ex01)
2026-08-18T22:42:45.252+07:00  INFO 3412 --- [ai-logistics-incident-reporter] [           main] o.e.s.Session04Ex01Application           : The following 1 profile is active: "local"
2026-08-18T22:42:45.791+07:00  INFO 3412 --- [ai-logistics-incident-reporter] [           main] o.s.boot.tomcat.TomcatWebServer          : Tomcat initialized with port 8080 (http)
2026-08-18T22:42:46.253+07:00  INFO 3412 --- [ai-logistics-incident-reporter] [           main] o.s.boot.tomcat.TomcatWebServer          : Tomcat started on port 8080 (http) with context path '/'
2026-08-18T22:42:46.256+07:00  INFO 3412 --- [ai-logistics-incident-reporter] [           main] o.e.s.Session04Ex01Application           : Started Session04Ex01Application in 1.257 seconds (process running for 1.487)
```

Endpoint `/api/v1/incident/config` trả về:

```json
{"llmModel":"qwen2.5-coder:7b","chatModelBean":"OllamaChatModel","activeProfiles":["local"],"llmProvider":"ollama","applicationName":"ai-logistics-incident-reporter"}
```

### Profile cloud

Sau khi chạy:

```bash
ROUTER_API_KEY=dummy-key ./gradlew bootRun --args='--spring.profiles.active=cloud'
```

Log console thực tế:

```text
2026-08-18T22:45:22.557+07:00  INFO 3714 --- [ai-logistics-incident-reporter] [           main] o.e.s.Session04Ex01Application           : Starting Session04Ex01Application using Java 21.0.6 with PID 3714 (/Users/hoangluong/Documents/Session04_Ex01/build/classes/java/main started by hoangluong in /Users/hoangluong/Documents/Session04_Ex01)
2026-08-18T22:45:22.559+07:00  INFO 3714 --- [ai-logistics-incident-reporter] [           main] o.e.s.Session04Ex01Application           : The following 1 profile is active: "cloud"
2026-08-18T22:45:23.063+07:00  INFO 3714 --- [ai-logistics-incident-reporter] [           main] o.s.boot.tomcat.TomcatWebServer          : Tomcat initialized with port 8080 (http)
2026-08-18T22:45:23.816+07:00  INFO 3714 --- [ai-logistics-incident-reporter] [           main] o.s.boot.tomcat.TomcatWebServer          : Tomcat started on port 8080 (http) with context path '/'
2026-08-18T22:45:23.821+07:00  INFO 3714 --- [ai-logistics-incident-reporter] [           main] o.e.s.Session04Ex01Application           : Started Session04Ex01Application in 1.524 seconds (process running for 1.752)
```

Endpoint `/api/v1/incident/config` trả về:

```json
{"chatModelBean":"OpenAiChatModel","llmModel":"google/gemini-2.5-flash","applicationName":"ai-logistics-incident-reporter","llmProvider":"openai","activeProfiles":["cloud"]}
```
