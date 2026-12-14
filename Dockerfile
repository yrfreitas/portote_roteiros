FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080

# O conteiner sobe em modo demonstracao por padrao: banco em memoria, sem
# depender de variavel nenhuma, para que um clone recem-publicado nunca
# suba quebrado. Definir SPRING_PROFILES_ACTIVE na plataforma sobrescreve
# isto e manda o sistema para o PostgreSQL de DB_URL.
ENV SPRING_PROFILES_ACTIVE=demo

ENTRYPOINT ["java", "-jar", "app.jar"]