# Dockerfile for the Main BLC Website

FROM openjdk:17-jdk-slim

USER root

RUN apt-get update && apt-get install -y libfontconfig1 fontconfig \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

COPY target/BrainLogicClub_TGI-1.0.jar app.jar

EXPOSE 1111

ENTRYPOINT ["java", "-Djava.awt.headless=true", "-jar", "app.jar"]