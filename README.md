# Brain Logic Club - Main Web Application

This repository contains the source code for the main web application of the Brain Logic Club, a platform for members to engage in club activities, manage their profiles, and participate in online coding and MCQ exams.

This application serves as the primary service in a microservice-based online judge system. It handles all user interactions, data persistence, and communicates with its companion microservice, the [**BLC Judge Engine**](https://github.com/Amit0302/BrainLogicClub-JudgeEngine), for secure code execution.

---

## Key Features

-   👤 **User Authentication & Management:** Secure registration and login system with role-based access (Admin, Student) and profile management.
-   📅 **Event Management:** Admins can create and manage club events, and users can view and register for them.
-   🏆 **Online Coding Exams:** A secure, timed exam environment where students can solve problems in Java, C++, and Python.
-   ❓ **MCQ (Multiple Choice Question) Exams:** A time-based, competitive MCQ exam system.
-   📊 **Leaderboards & Results:** Students can view their detailed results and see leaderboards for completed exams.
-   📧 **Email Notifications:** Automated email verification for new user registrations.
-   🔑 **Secure Password Reset:** A token-based "Forgot Password" functionality.
-   🐳 **Fully Dockerized:** The entire application and its dependent services are containerized for easy deployment and scalability.

---

## System Architecture

This project is part of a two-service system designed to securely evaluate user-submitted code.

1.  **Main Web App (This Repository):** The core application. It provides the user interface, manages all data in the MySQL database, and sends code submissions to a message queue.
2.  **Judge Engine (Separate Repository):** A backend microservice that listens for new submissions on the message queue. It securely compiles and runs the code in an isolated environment, evaluates it against test cases, and sends the results back to the main web app.



**The flow for a code submission is as follows:**
1.  A student submits code through the web application.
2.  The main app sends the submission details to a **RabbitMQ** queue.
3.  The **Judge Engine** picks up the message, compiles/runs the code, and evaluates the output.
4.  The Judge Engine sends the final results back to the main app via a REST API callback.
5.  The main app receives the results, saves them to the database, and notifies the user's browser in real-time using **WebSockets**.

---

## Tech Stack

-   **Backend:** Spring Boot, Spring Security, Spring Data JPA
-   **Frontend:** Thymeleaf, HTML, CSS, JavaScript, CodeMirror
-   **Database:** MySQL
-   **Communication:** REST APIs, RabbitMQ, WebSockets
-   **DevOps:** Docker, Docker Compose

---

## Getting Started

To run this project, you will need the following installed on your machine:

-   JDK 17
-   Maven
-   MySQL Server
-   Docker Desktop

### 1. Configuration

Before running the application, you must configure your local settings.

1.  In the `src/main/resources/` directory, rename the file `application.properties.template` to `application.properties`.
2.  Open the new `application.properties` file and fill in your local database credentials, email passwords, and API keys.

### 2. Build the Project

Open a terminal in the project's root directory and run the following Maven command to build the executable JAR file.

```bash
mvn clean package
```

### 3. Running the Application

There are two ways to run the project:

#### A) Locally (For the Main App only)

You can run the main web application directly using Java. Note that this will **not** start the Judge Engine, so the exam features will not be fully functional.

```bash
java -jar target/BrainLogicClub_TGI-1.0.jar
```

#### B) With Docker (Recommended - Runs the Entire System)

This is the recommended way to run the project as it starts both the main app and the judge engine.

1.  Make sure you have also cloned and built the **BLC Judge Engine** project so you have both the `blc-main-app` and `blc-judge-engine` Docker images locally.
2.  In the project's root directory, find the `docker-compose.yml.template` file and **rename it** to `docker-compose.yml`.
3.  Open the new `docker-compose.yml` file and replace the placeholder values (like `<your_db_name>` and `<path_to_your_local_uploads_folder>`) with your local settings.
4.  Run the following command from the same directory:

```bash
docker-compose up -d
```

The application will then be available at **`http://localhost:1111`**.
