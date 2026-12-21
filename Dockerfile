FROM eclipse-temurin:25-jdk AS build
WORKDIR /build
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline
COPY src src
ARG GIT_COMMIT=unknown
RUN ./mvnw -B -q -DskipTests -Dgit.commit=${GIT_COMMIT} package \
    && cp target/santatrackr-*.jar app.jar

FROM eclipse-temurin:25-jre
WORKDIR /app
RUN useradd --system --uid 10001 santa && mkdir -p /app/data && chown santa /app/data
COPY --from=build /build/app.jar app.jar
USER santa
ENV SPRING_PROFILES_ACTIVE=prod
EXPOSE 8080
ENTRYPOINT ["java", "-Xmx256m", "-Djava.awt.headless=true", "-jar", "app.jar"]
