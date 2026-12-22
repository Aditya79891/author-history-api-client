## How to Run

**Prerequisites:** JDK 21, Maven, Git, and an internet connection.

1. Clone the repo:
   ```
   git clone https://github.com/Aditya79891/author-history-api-client.git
   cd author-history-api-client
   ```
2. Start the application:
   ```
   mvn spring-boot:run
   ```
   (Or run `AuthorHistoryApiClientApplication` from IntelliJ.)
3. Call the API:
   ```
   curl http://localhost:8080/api/authors/epaga/history
   ```
4. Run the tests:
   ```
   mvn clean test
   ```

The server runs on port 8080. If that port is busy, add `server.port=8081` to `application.properties`.
