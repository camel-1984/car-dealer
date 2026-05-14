# Camel-1984: Microservices Architecture Demo

## Обзор проекта
Современное демонстрационное приложение на базе микросервисной архитектуры. Проект демонстрирует лучшие практики разработки распределенных.

## Основные технологии
- **Язык программирования:** Java 21
- **Фреймворк:** Spring Boot 3.5.0
- **Базы данных:** PostgreSQL 16
- **Межсервисное взаимодействие:** gRPC
- **Брокер сообщений:** RabbitMQ
- **Безопасность:** Keycloak (OAuth2 Resource Server, JWT)
- **Миграции БД:** Liquibase
- **Контейнеризация:** Docker & Docker Compose
- **Тестирование:** JUnit 5, Testcontainers

## Архитектура
Проект состоит из двух основных микросервисов:

1.  **Order Service (Порт 8081):**
    - Управляет жизненным циклом заказов.
    - Взаимодействует со `Storage Service` через gRPC.
    - Реализует паттерн **Transactional Outbox** для публикации событий в RabbitMQ.
2.  **Storage Service (Порт 8082, gRPC 9090):**
    - Управляет инвентарем и хранением товаров.
    - Предоставляет gRPC API для других сервисов.
    - Обрабатывает события из RabbitMQ.

## Быстрый запуск

### Требования
- Docker и Docker Compose
- JDK 21

### Запуск инфраструктуры
```bash
docker-compose up -d
```

### Документация API (Swagger)
- Order Service: http://localhost:8081/swagger-ui.html
- Storage Service: http://localhost:8082/swagger-ui.html

## Сборка и тестирование
Сборка проекта:
```bash
./gradlew build
```
Запуск интеграционных тестов:
```bash
./gradlew integrationTest
```
