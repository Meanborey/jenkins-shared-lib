# spring.Dockerfile (gradle)
ARG GRADLE_VERSION=7.6
FROM gradle:${GRADLE_VERSION} AS builder
WORKDIR /app
# Copy necessary directory
COPY build.gradle ./build.gradle
COPY settings.gradle ./settings.gradle
COPY src ./src
# COPY . . 
RUN gradle clean build -x test \
    && executable_jar="$(find build/libs -maxdepth 1 -type f -name '*.jar' ! -name '*-plain.jar' -print -quit)" \
    && test -n "$executable_jar" \
    && cp "$executable_jar" /app/app.jar
# -x test : means skip the test
# serve
FROM eclipse-temurin:17-jdk
ARG PORT=8080
ENV PORT=${PORT}
WORKDIR /app
COPY --from=builder /app/app.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar","app.jar","--server.port=${PORT}"]