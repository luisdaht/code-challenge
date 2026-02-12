FROM amazoncorretto:17

WORKDIR /app

COPY . .

RUN ./gradlew clean test bootJar --no-daemon

EXPOSE 8080

CMD ["java","-jar","build/libs/code-challenge-0.0.1-SNAPSHOT.jar"]
