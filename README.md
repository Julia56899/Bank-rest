# Bank REST

Bank REST — это REST API для управления банковскими картами, реализованное на Spring Boot с PostgreSQL. Приложение поддерживает регистрацию и аутентификацию через JWT, разграничение прав между администратором и пользователем, переводы между картами, а также фильтрацию и постраничную выдачу карт.

Возможности:
- Регистрация и вход с выдачей JWT токена
- Роли ADMIN и USER с разными правами доступа
- Создание, блокировка, активация и удаление карт (администратор)
- Просмотр своих карт с фильтрацией по статусу и пагинацией (пользователь)
- Запрос блокировки карты пользователем
- Переводы между своими картами
- Маскировка номеров карт в ответах API
- Шифрование паролей BCrypt
- Миграции базы данных через Liquibase
- Документация API через Swagger UI

Технологический стек:

Backend: Java 17, Spring Boot 3.2.0, Spring Security, Spring Data JPA

База данных: PostgreSQL 15 — основное хранилище данных. Liquibase — управление миграциями: все изменения структуры БД хранятся как пронумерованные SQL файлы и применяются автоматически при запуске.

Безопасность: JWT (jjwt 0.9.1) — токен выдаётся при входе и передаётся в заголовке каждого запроса. BCrypt — хеширование паролей.

Инструменты: Maven, Docker, Swagger (springdoc-openapi), JUnit 5, Mockito


Структура проекта:


bank-rest/
├── src/main/java/com/example/bankrest/
│   ├── BankRestApplication.java
│   ├── auth/
│   │   ├── AuthController.java       # регистрация и вход
│   │   ├── JwtService.java           # генерация и проверка JWT токена
│   │   ├── LoginRequest.java
│   │   └── LoginResponse.java
│   ├── card/
│   │   ├── Card.java                 # сущность карты
│   │   ├── CardController.java       # эндпоинты для пользователя
│   │   ├── CardDTO.java              # ответ с замаскированным номером
│   │   ├── CardRepository.java       # запросы к БД, пагинация
│   │   └── CardService.java          # бизнес-логика карт
│   ├── config/
│   │   └── SecurityConfig.java       # настройка Spring Security
│   ├── exception/
│   │   └── GlobalException.java      # глобальная обработка ошибок
│   ├── security/
│   │   └── JwtFilter.java            # фильтр проверки токена на каждый запрос
│   ├── transfer/
│   │   ├── TransferController.java
│   │   ├── TransferRequest.java
│   │   └── TransferService.java      # логика перевода с @Transactional
│   └── user/
│       ├── User.java
│       ├── UserController.java
│       ├── UserDTO.java
│       ├── UserRepository.java
│       └── UserService.java
├── src/main/resources/
│   ├── application.properties
│   └── db/migration/
│       ├── changelog-master.xml
│       ├── 001-create-users.sql
│       ├── 002-create-cards.sql
│       └── 003-add-user-id-to-cards.sql
├── src/test/java/com/example/bankrest/
│   ├── auth/
│   │   └── AuthControllerTest.java
│   ├── card/
│   │   ├── CardControllerTest.java
│   │   └── CardServiceTest.java
│   └── transfer/
│       ├── TransferControllerTest.java
│       └── TransferServiceTest.java
├── docker-compose.yml
└── pom.xml


Как запустить проект:

А. Запуск через Docker (рекомендуется)

Убедитесь что установлены Docker и Docker Compose.

Клонируйте репозиторий:

```
git clone https://github.com/Julia56899/Bank-rest.git
cd Bank-rest
```

Запустите базу данных:

```
docker-compose up -d
```

Запустите приложение:

```
./mvnw spring-boot:run
```

Приложение будет доступно по адресу: http://localhost:8080

Swagger UI: http://localhost:8080/swagger-ui/index.html

Б. Запуск локально

Установите PostgreSQL и создайте базу данных:

```sql
CREATE DATABASE bankrest;
```

Настройки подключения в src/main/resources/application.properties уже указаны по умолчанию:

```
spring.datasource.url=jdbc:postgresql://localhost:5432/bankrest
spring.datasource.username=postgres
spring.datasource.password=postgres
```

Запустите проект:

```
./mvnw spring-boot:run
```

Liquibase автоматически создаст все таблицы при первом запуске.


Эндпоинты:

Аутентификация (открытые, токен не нужен):

```
POST /auth/register   — регистрация, возвращает JWT токен
POST /auth/login      — вход, возвращает JWT токен
```

Карты (нужен токен в заголовке Authorization: Bearer <token>):

```
GET  /api/cards                  — все карты пользователя
GET  /api/cards/paged            — карты с пагинацией и фильтром по статусу
GET  /api/cards/{id}             — карта по id
GET  /api/cards/{id}/balance     — баланс карты
POST /api/cards/{id}/block       — запрос блокировки карты
```

Переводы:

```
POST /api/transfers              — перевод между своими картами
```


Примеры запросов:

Шаг 1 — Регистрация:

```
POST http://localhost:8080/auth/register
Content-Type: application/json

{
  "userName": "julia",
  "email": "julia@mail.com",
  "password": "password123"
}
```

Ответ: JWT токен в виде строки. Сохраните его — он нужен для всех следующих запросов.

Шаг 2 — Получить карты с пагинацией:

```
GET http://localhost:8080/api/cards/paged?userId=1&page=0&size=5&status=ACTIVE
Authorization: Bearer <ваш_токен>
```

Параметры: page — номер страницы (начиная с 0), size — карт на странице, status — необязательный фильтр (ACTIVE, BLOCKED, EXPIRED).

Шаг 3 — Перевод между картами:

```
POST http://localhost:8080/api/transfers
Authorization: Bearer <ваш_токен>
Content-Type: application/json

{
  "fromCardId": 1,
  "toCardId": 2,
  "amount": 500.0,
  "description": "перевод"
}
```

Перевод пройдёт только если обе карты активны и принадлежат одному пользователю.


Запуск тестов:

```
./mvnw test
```

Тестируется:
- TransferServiceTest — логика переводов: успешный перевод, недостаточно средств, чужие карты, заблокированная карта, некорректная сумма, карта не найдена
- CardServiceTest — маскировка номеров, получение карт, блокировка, баланс, создание карты
- TransferControllerTest — HTTP слой переводов
- CardControllerTest — HTTP слой карт, проверка 401 без токена
- AuthControllerTest — регистрация и вход, включая граничные случаи


Разработчик: Юлия
GitHub: @Julia56899
