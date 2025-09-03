# Dockerfile for the Main BLC Website

# 1. Start with a lightweight base image that has Java 17 installed.
FROM openjdk:17-jdk-slim

# 2. Switch to the 'root' user to install software.
USER root

# ✅ --- THIS IS THE FIX --- ✅
# 3. Install the font configuration libraries that Apache POI needs.
RUN apt-get update && apt-get install -y libfontconfig1 fontconfig \
    && rm -rf /var/lib/apt/lists/*

# 2. Set a working directory inside the container.
WORKDIR /app

# 3. Copy your JAR file into the container.
#    IMPORTANT: Replace 'your-main-app.jar' with the exact name of your main app's JAR file.
COPY target/BrainLogicClub_TGI-1.0.jar app.jar

# 4. Tell Docker which port your application will listen on.
EXPOSE 1111

# 5. This is the command that will run when the container starts.
ENTRYPOINT ["java", "-Djava.awt.headless=true", "-jar", "app.jar"]