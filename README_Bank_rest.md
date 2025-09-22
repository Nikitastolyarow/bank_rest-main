# Система управления банковскими картами

## Обзор
Система управления банковскими картами — это REST API, разработанный на Spring Boot
для управления банковскими картами и переводами. API поддерживает аутентификацию пользователей (JWT), 
ролевой доступ (ADMIN, USER), операции CRUD для карт и переводы между собственными картами пользователя. 
Используется PostgreSQL, Liquibase для миграций и OpenAPI для документации.

## Возможности
- Аутентификация пользователей и авторизация на основе JWT.
- Ролевой доступ: `ADMIN` (управление картами) и `USER` (просмотр/блокировка своих карт, перевод денег).
- Управление картами: создание, просмотр, блокировка, активация, удаление.
- Переводы между собственными картами пользователя.
- Шифрование номеров карт (AES/GCM) и маскировка (**** **** **** 1234).
- Пагинированный список карт с поиском по последним 4 цифрам.
- Swagger UI для документации API.
- Деплой в Docker с PostgreSQL.

## Требования
- Java 17+
- Maven
- Docker и Docker Compose
- PostgreSQL 15

## Установка
1. Склонируйте репозиторий:
   ```bash
   git clone 
   
2. Настройте переменные окружения в application.yml или docker-compose.yml.
3. Соберите проект:
   ```bash
   mvn clean package
4. Запустите приложение с помощью Docker Compose:
   ```bash
   docker-compose up --build
5. Доступ к API: http://localhost:8080.
6. Просмотр документации API: http://localhost:8080/swagger-ui.html.

## Конечные точки API

- POST /auth/login: Аутентификация и получение JWT-токена.
- POST /api/cards: Создание новой карты (только для ADMIN).
- GET /api/cards: Получение пагинированного списка карт (для ADMIN или USER).
- PUT /api/cards/{id}/block: Блокировка карты (для ADMIN или USER).
- PUT /api/cards/{id}/activate: Активация карты (только для ADMIN).
- DELETE /api/cards/{id}: Удаление карты (только для ADMIN).
- POST /api/cards/transfer: Перевод денег между собственными картами (только для USER).

## Пример запроса

curl -X POST http://localhost:8080/auth/login \
-H "Content-Type: application/json" \
-d '{"username":"testuser","password":"testpass"}'

## Структура проекта

- src/main/java/com/example/bankcards: Исходный код (контроллеры, сервисы, сущности и т.д.).

- src/main/resources:
   - application.yml: Конфигурация приложения.
   - openapi.yaml: Спецификация OpenAPI.
   - db/migration: Миграции Liquibase.
   - Dockerfile_back: Dockerfile для backend.
   - docker-compose.yml: Конфигурация Docker Compose.

## Тестирование

### Запуск юнит-тесты:
      ```bash
      mvn test

## Дополнительная документация

- README_Docs.md: Документация API и использование Swagger UI.
- README_Migration.md: Руководство по миграциям Liquibase.
- README_Resources.md: Описание конфигураций и ресурсов.