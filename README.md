# Voting Application – Spring Boot

---

# 🇵🇱 Wersja polska

## 📌 Opis zadania

Celem projektu było przygotowanie **prostej aplikacji backendowej w Spring Boot**, która umożliwia **rejestrację głosów w wielu instancjach wyborów**.

Aplikacja została zaprojektowana z naciskiem na:
- poprawną logikę biznesową,
- czytelną i warstwową architekturę,
- wykorzystanie DTO i walidacji,
- testowalność kodu.

Projekt został wykonany jako **zadanie rekrutacyjne**, jednak jego struktura pozwala na dalszy rozwój.

---

## 🧑‍🤝‍🧑 Zarządzanie wyborcami

- Dodawanie nowych wyborców
- Blokowanie i odblokowywanie wyborców
- Zablokowany wyborca nie może oddać głosu

---

## 🗳️ Zarządzanie wyborami

- Każde wybory to osobna instancja (np. „Wybory na Wójta w 2025”)
- Możliwość definiowania opcji głosowania (np. kandydatów)
- Każda instancja wyborów posiada własny zestaw opcji

---

## ✅ Głosowanie

- Wyborca może oddać głos **tylko raz** w danej instancji wyborów
- Każda instancja wyborów ma własne opcje głosowania
- System uniemożliwia wielokrotne głosowanie tego samego użytkownika

---

## 🌐 API REST

- Aplikacja wystawia REST API
- Komunikacja odbywa się w formacie JSON
- Dane zapisywane są w relacyjnej bazie danych (MySQL)

---

## 🛠️ Technologie

- Java 21
- Spring Boot 4
- Spring Data JPA / Hibernate
- MySQL 8
- Docker
- JUnit 5
- Mockito
- Testcontainers
- Swagger / OpenAPI

---

## 🐳 Baza danych (Docker)

Baza danych uruchamiana jest w kontenerze Dockera. Przykładowe uruchomienie:

```bash
docker run -d \
  -e MYSQL_ROOT_PASSWORD=password \
  -e MYSQL_DATABASE=votingdb \
  --name mysqldb \
  -p 3307:3306 \
  mysql:8.0
  ```

Aplikacja domyślnie łączy się z bazą:
```
jdbc:mysql://localhost:3307/votingdb
```
---

## 📄 Swagger / OpenAPI

Aplikacja udostępnia Swaggera, który umożliwia:
- przeglądanie endpointów,
- testowanie API bez użycia zewnętrznych narzędzi,
- podgląd struktur danych.

Po uruchomieniu aplikacji:
http://localhost:8080/swagger-ui.html

---

## 🧪 Testy

Projekt zawiera:
- testy jednostkowe (serwisy, walidacje),
- testy integracyjne (REST API + baza danych),
- testy integracyjne oparte o Testcontainers.

---

## ⚠️ Uproszczenia

- Security ma charakter **przykładowy** (zahardcodowany token)
- Brak frontendu – projekt skupia się na backendzie
- Przyjęto założenie niewielkiej skali danych (lokalne wybory)

---

## 🚀 Możliwe kierunki rozwoju (TODO)

- Możliwość aktualizacji wyborów **tylko przed ich rozpoczęciem**
- Dodanie mechanizmu cache (np. Redis)
- Rozwiązanie problemów **N+1** przy dużej liczbie danych
- Rozbudowa security:
    - prawdziwe logowanie użytkowników,
    - generowanie i walidacja tokenów (JWT)
- Role użytkowników (admin / voter)

---

# 🇬🇧 English version

## 📌 Project Overview

The goal of this project was to create a **simple Spring Boot backend application** that allows **registering votes in multiple election instances**.

The application focuses on:
- clean business logic,
- layered architecture,
- DTO usage and validations,
- testability and code quality.

The project was created as a **recruitment task**, but its structure allows further development.

---

## 🧑‍🤝‍🧑 Voter Management

- Creating new voters
- Blocking and unblocking voters
- Blocked voters are not allowed to vote

---

## 🗳️ Election Management

- Each election is a separate instance (e.g. “Mayor Election 2025”)
- Ability to define voting options (e.g. candidates)
- Each election has its own set of voting options

---

## ✅ Voting

- A voter can vote **only once** in a given election
- Each election instance has its own voting options
- Multiple voting by the same voter is prevented

---

## 🌐 REST API

- The application exposes a REST API
- Communication is done using JSON
- Data is stored in a relational database (MySQL)

---

## 🛠️ Technology Stack

- Java 21
- Spring Boot 4
- Spring Data JPA / Hibernate
- MySQL 8
- Docker
- JUnit 5
- Mockito
- Testcontainers
- Swagger / OpenAPI

---

## 🐳 Database (Docker)

The database is run inside a Docker container. Example setup:

```bash
docker run -d \
  -e MYSQL_ROOT_PASSWORD=password \
  -e MYSQL_DATABASE=votingdb \
  --name mysqldb \
  -p 3307:3306 \
  mysql:8.0
  ```

Default database connection:
```
jdbc:mysql://localhost:3307/votingdb
```

---

## 📄 Swagger / OpenAPI

Swagger is available for:
- browsing available endpoints,
- testing the API manually,
- inspecting request and response models.

After starting the application:
http://localhost:8080/swagger-ui.html

---

## 🧪 Tests

The application includes:
- unit tests (services, validations),
- integration tests (REST API + database),
- integration tests based on Testcontainers.

---

## ⚠️ Simplifications

- Security is **simplified** (hardcoded token example)
- No frontend included – backend only
- Assumes relatively small data scale (local elections)

---

## 🚀 Possible Future Improvements (TODO)

- Allow election updates **only before start date**
- Add caching mechanism (e.g. Redis)
- Solve **N+1 query issues** for larger datasets
- Improve security:
    - real user authentication,
    - JWT token generation and validation
- User roles (admin / voter)

---

## 📬 Final note

This project was prepared as a **recruitment assignment**, but its architecture allows it to evolve into a production-ready application.
