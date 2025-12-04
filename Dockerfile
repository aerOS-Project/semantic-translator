# GraalVM CE 22.3.0-b2 Java 22, Scala 3.3.4, SBT 1.10.5
FROM sbtscala/scala-sbt:graalvm-community-22.0.1_1.10.5_3.3.4 as builder
# Copy the project sources
COPY . /app

# Build the project
WORKDIR /app
RUN sbt assembly

# Create the final image
FROM eclipse-temurin:22-jre-alpine
LABEL org.opencontainers.image.authors="Wiesiek Pawłowski <wieslaw.pawlowski@ibspan.waw.pl>"

# Copy the jar
COPY --from=builder /app/target/scala-3.3.4/sem-trans-assembly.jar /app/

RUN mkdir -p /data
COPY --from=builder /app/data/semtrans.sqlite /data/
WORKDIR /app
EXPOSE 8080
ENTRYPOINT ["java", "-Dconfig.resource=nossl.conf", "-jar", "sem-trans-assembly.jar"]

