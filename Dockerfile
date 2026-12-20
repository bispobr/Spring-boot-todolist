FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/todolist-0.0.1-SNAPSHOT.jar /app/todolist.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/todolist.jar"]
