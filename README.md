# 🤖 HoBot

> **LLM-powered AI chatbot built with Spring Boot, Spring AI, Google Gemini, and MySQL, featuring persistent conversation memory, session management, rate limiting, and a responsive web interface.**

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-green)
![Spring AI](https://img.shields.io/badge/Spring-AI-brightgreen)
![Google Gemini](https://img.shields.io/badge/LLM-Google%20Gemini-blueviolet)
![MySQL](https://img.shields.io/badge/MySQL-Database-blue)
![Maven](https://img.shields.io/badge/Maven-Build-red)

---

## 📖 Overview

HoBot is a full-stack AI chatbot that leverages **Google Gemini Large Language Models (LLMs)** through **Spring AI** to deliver intelligent conversational experiences. The application maintains persistent chat sessions, stores conversation history, and provides a scalable backend architecture suitable for real-world AI applications.

Unlike basic chatbot implementations that simply forward prompts to an AI model, HoBot introduces structured session management, conversation persistence, rate limiting, and clean service-oriented architecture to simulate production-grade AI systems.

---

## ✨ Features

*  LLM-powered conversations using Google Gemini
*  Spring AI integration for model orchestration
*  Persistent conversation memory
*  Session-based chat management
*  Historical chat retrieval
*  RESTful API architecture
*  Built-in rate limiting
*  Global exception handling
*  MySQL-backed persistence layer
*  Responsive user interface
*  Clean layered architecture
*  Maven-based project structure

---

## 🏛 Architecture

## 🏛 Architecture

```text
┌─────────────────────────┐
│  Web Client (UI)        │
│  HTML • CSS • JS        │
└───────────┬─────────────┘
            │
            ▼
┌─────────────────────────┐
│ Spring Boot REST API    │
│ Controllers            │
└───────────┬─────────────┘
            │
            ▼
┌─────────────────────────┐
│ Chat Service Layer      │
│ Business Logic          │
└───────────┬─────────────┘
            │
     ┌──────┴──────┐
     ▼             ▼

┌───────────┐  ┌────────────────┐
│ Spring AI │  │ MySQL Database │
└─────┬─────┘  └────────────────┘
      │
      ▼
┌─────────────────────────┐
│ Google Gemini LLM       │
└─────────────────────────┘
```


---

## 🛠 Tech Stack

| Category | Technologies |
|-----------|-------------|
| **Programming Language** | Java 21 |
| **Backend Framework** | Spring Boot 3.5 |
| **AI Framework** | Spring AI |
| **Large Language Model** | Google Gemini |
| **Persistence Layer** | Spring Data JPA, Hibernate |
| **Database** | MySQL |
| **Frontend** | HTML5, CSS3, JavaScript |
| **Build Tool** | Maven |
| **Development Tools** | Git, GitHub, IntelliJ IDEA, Postman |
---

## 📂 Project Structure

```text
HoBot
│
├── src
│   ├── main
│   │   ├── java/com/chatbot
│   │   │   ├── controller
│   │   │   ├── service
│   │   │   ├── repository
│   │   │   ├── model
│   │   │   ├── config
│   │   │   └── ratelimit
│   │   │
│   │   └── resources
│   │       ├── static
│   │       └── application.properties
│   │
│   └── test
│
├── pom.xml
├── mvnw
└── README.md
```

---

##  Getting Started

### Prerequisites

* Java 21+
* Maven
* MySQL
* Google Gemini API Key

---

### Clone the Repository

```bash
git clone https://github.com/deependra2109/HoBot.git
cd HoBot
```

---

### Configure MySQL

Create a database:

```sql
CREATE DATABASE hobot;
```

Configure datasource properties:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/hobot
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
```

---

### Configure Gemini API

Add your Gemini API key:

```properties
spring.ai.openai.api-key=YOUR_API_KEY
```

---

### Run the Application

Using Maven:

```bash
mvn spring-boot:run
```

Or:

```bash
./mvnw spring-boot:run
```

Application will start at:

```text
http://localhost:8080
```

---

## 📡 API Endpoints

| Method   | Endpoint               | Description                                                   |
| -------- | ---------------------- | ------------------------------------------------------------- |
| **POST** | `/chat`                | Generates AI responses using Google Gemini through Spring AI. |
| **GET**  | `/history/{sessionId}` | Retrieves conversation history for a specific session.        |
| **GET**  | `/sessions`            | Returns all available chat sessions.                          |

---

##  How HoBot Works

1. User submits a message.
2. Spring Boot receives the request.
3. Chat Service processes user input.
4. Spring AI forwards the prompt to Gemini.
5. Gemini generates an AI response.
6. Conversation is persisted in MySQL.
7. Session history remains available for future retrieval.
8. Response is returned to the frontend.






##  Why HoBot?

Most chatbot projects simply send prompts to an AI model and return responses.

HoBot extends beyond basic prompt-response interactions by implementing:

* Persistent chat memory
* Session-aware conversations
* Database-backed history
* API protection through rate limiting
* Spring AI abstraction layer
* Maintainable enterprise-style architecture

This project demonstrates how modern Java applications can integrate Large Language Models into scalable, production-oriented systems.

---



---
## 📄 License

**All Rights Reserved.**  
This project is protected. No part of this codebase may be copied, reused, distributed, or modified without explicit written permission from the author.


---

Author

Deependra Kumar
💻 Passionate about Full Stack Ai engineering and building scalable systems

[![LinkedIn](https://img.shields.io/badge/LinkedIn-blue?logo=linkedin&logoColor=white&style=for-the-badge)](https://www.linkedin.com/in/deependra-kumar21/)
[![GitHub](https://img.shields.io/badge/GitHub-black?logo=github&logoColor=white&style=for-the-badge)](https://github.com/deependra2109)
