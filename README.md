# Микросервисы с gRPC

Этот проект демонстрирует архитектуру микросервисов с использованием gRPC, Spring Boot, Lombok и PostgreSQL. Проект включает два микросервиса: User Service и Order Service.

## 🏗️ Архитектура проекта

```
MicroserviceswithgRPC/
├── proto/                          # Protocol Buffer определения
│   ├── src/main/proto/
│   │   ├── user.proto             # gRPC сервис для пользователей
│   │   └── order.proto             # gRPC сервис для заказов
│   └── pom.xml
├── user-service/                   # User Service микросервис
│   ├── src/main/java/
│   │   └── com/microservices/user/
│   │       ├── entity/            # JPA сущности
│   │       ├── repository/         # Spring Data JPA репозитории
│   │       ├── service/            # Бизнес-логика
│   │       ├── grpc/              # gRPC сервисы
│   │       └── UserServiceApplication.java
│   ├── src/main/resources/
│   │   └── application.yml
│   ├── Dockerfile
│   └── pom.xml
├── order-service/                  # Order Service микросервис
│   ├── src/main/java/
│   │   └── com/microservices/order/
│   │       ├── entity/            # JPA сущности
│   │       ├── repository/        # Spring Data JPA репозитории
│   │       ├── service/           # Бизнес-логика
│   │       ├── grpc/             # gRPC сервисы
│   │       └── OrderServiceApplication.java
│   ├── src/main/resources/
│   │   └── application.yml
│   ├── Dockerfile
│   └── pom.xml
├── scripts/
│   └── build.sh                   # Скрипт для сборки проекта
├── docker-compose.yml             # Docker Compose конфигурация
├── .dockerignore
├── pom.xml                        # Родительский POM
└── README.md
```

## 🚀 Технологии

- **Java 17** - Основной язык программирования
- **Spring Boot 3.2.0** - Фреймворк для микросервисов
- **gRPC 1.58.0** - Высокопроизводительный RPC фреймворк
- **Protocol Buffers 3.24.4** - Сериализация данных
- **PostgreSQL 15** - Реляционная база данных
- **Lombok** - Уменьшение boilerplate кода
- **Docker & Docker Compose** - Контейнеризация
- **Maven** - Управление зависимостями

## 📋 Функциональность

### User Service
- ✅ Создание пользователя
- ✅ Получение пользователя по ID
- ✅ Обновление пользователя
- ✅ Удаление пользователя
- ✅ Получение всех пользователей с пагинацией

### Order Service
- ✅ Создание заказа
- ✅ Получение заказа по ID
- ✅ Обновление заказа
- ✅ Удаление заказа
- ✅ Получение заказов пользователя
- ✅ Получение всех заказов с пагинацией

## 🛠️ Установка и запуск

### Предварительные требования

- Java 17+
- Maven 3.6+
- Docker & Docker Compose
- Git

### Локальная разработка

1. **Клонирование репозитория:**
```bash
git clone <repository-url>
cd MicroserviceswithgRPC
```

2. **Сборка проекта:**
```bash
# Использование скрипта сборки
./scripts/build.sh

# Или ручная сборка
mvn clean install -DskipTests
```

3. **Запуск баз данных:**
```bash
# PostgreSQL для User Service
docker run -d --name user-db \
  -e POSTGRES_DB=userdb \
  -e POSTGRES_USER=user \
  -e POSTGRES_PASSWORD=password \
  -p 5432:5432 \
  postgres:15-alpine

# PostgreSQL для Order Service
docker run -d --name order-db \
  -e POSTGRES_DB=orderdb \
  -e POSTGRES_USER=order \
  -e POSTGRES_PASSWORD=password \
  -p 5433:5432 \
  postgres:15-alpine
```

4. **Запуск микросервисов:**
```bash
# User Service (порт 8081, gRPC 9091)
cd user-service
mvn spring-boot:run

# Order Service (порт 8082, gRPC 9092)
cd order-service
mvn spring-boot:run
```

### Docker Compose (рекомендуется)

1. **Сборка и запуск всех сервисов:**
```bash
docker-compose up --build
```

2. **Запуск в фоновом режиме:**
```bash
docker-compose up -d --build
```

3. **Остановка сервисов:**
```bash
docker-compose down
```

## 🔌 Порты и эндпоинты

| Сервис | HTTP порт | gRPC порт | База данных |
|--------|-----------|-----------|-------------|
| User Service | 8083 | 9093 | PostgreSQL:5434 |
| Order Service | 8084 | 9094 | PostgreSQL:5435 |

## 📡 gRPC API

### User Service gRPC методы:
- `CreateUser(CreateUserRequest) -> UserResponse`
- `GetUser(GetUserRequest) -> UserResponse`
- `UpdateUser(UpdateUserRequest) -> UserResponse`
- `DeleteUser(DeleteUserRequest) -> DeleteUserResponse`
- `GetAllUsers(GetAllUsersRequest) -> GetAllUsersResponse`

### Order Service gRPC методы:
- `CreateOrder(CreateOrderRequest) -> OrderResponse`
- `GetOrder(GetOrderRequest) -> OrderResponse`
- `UpdateOrder(UpdateOrderRequest) -> OrderResponse`
- `DeleteOrder(DeleteOrderRequest) -> DeleteOrderResponse`
- `GetOrdersByUser(GetOrdersByUserRequest) -> GetOrdersByUserResponse`
- `GetAllOrders(GetAllOrdersRequest) -> GetAllOrdersResponse`

## 🧪 Тестирование

### Тестирование gRPC сервисов

Используйте gRPC клиенты для тестирования:

1. **BloomRPC** - GUI клиент для gRPC
2. **grpcurl** - CLI инструмент для gRPC
3. **Postman** - с поддержкой gRPC

### Пример тестирования с grpcurl:

```bash
# Создание пользователя
grpcurl -plaintext -d '{
  "username": "john_doe",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe"
}' localhost:9093 com.microservices.user.UserService/CreateUser

# Получение пользователя
grpcurl -plaintext -d '{"id": 1}' localhost:9093 com.microservices.user.UserService/GetUser

# Создание заказа
grpcurl -plaintext -d '{
  "userId": 1,
  "productName": "Laptop",
  "price": 999.99,
  "quantity": 1
}' localhost:9094 com.microservices.order.OrderService/CreateOrder
```

## 🎯 Преимущества архитектуры

### 1. **Высокая производительность gRPC**
- **Бинарная сериализация** - быстрее JSON в 3-5 раз
- **HTTP/2** - мультиплексирование, сжатие заголовков
- **Streaming** - поддержка потоковой передачи данных
- **Типизированные контракты** - строгая типизация API

### 2. **Микросервисная архитектура**
- **Независимое развертывание** - каждый сервис может обновляться отдельно
- **Масштабируемость** - горизонтальное масштабирование по потребности
- **Технологическое разнообразие** - разные технологии для разных сервисов
- **Отказоустойчивость** - изоляция отказов

### 3. **Spring Boot экосистема**
- **Автоконфигурация** - минимум конфигурации
- **Встроенные метрики** - Actuator для мониторинга
- **Безопасность** - Spring Security
- **Тестирование** - TestContainers для интеграционных тестов

### 4. **Lombok преимущества**
- **Меньше boilerplate кода** - автоматическая генерация геттеров/сеттеров
- **Читаемость** - чистый и понятный код
- **Производительность** - аннотации компилируются в байт-код

### 5. **PostgreSQL**
- **ACID транзакции** - надежность данных
- **JSON поддержка** - гибкость схемы
- **Индексы** - высокая производительность запросов
- **Расширяемость** - множество расширений

### 6. **Docker контейнеризация**
- **Консистентность** - одинаковое окружение везде
- **Портативность** - запуск на любой платформе
- **Изоляция** - изолированные контейнеры
- **Масштабирование** - легкое масштабирование

## 🔧 Конфигурация

### Настройка баз данных

Создайте базы данных:
```sql
-- Для User Service
CREATE DATABASE userdb;
CREATE USER user WITH PASSWORD 'password';
GRANT ALL PRIVILEGES ON DATABASE userdb TO user;

-- Для Order Service
CREATE DATABASE orderdb;
CREATE USER order WITH PASSWORD 'password';
GRANT ALL PRIVILEGES ON DATABASE orderdb TO order;
```

### Переменные окружения

| Переменная | Описание | По умолчанию |
|------------|----------|--------------|
| `SPRING_DATASOURCE_URL` | URL базы данных | jdbc:postgresql://localhost:5432/userdb |
| `SPRING_DATASOURCE_USERNAME` | Имя пользователя БД | user |
| `SPRING_DATASOURCE_PASSWORD` | Пароль БД | password |
| `GRPC_SERVER_PORT` | Порт gRPC сервера | 9091/9092 |

## 📊 Мониторинг и логирование

### Spring Boot Actuator
- **Health checks** - `/actuator/health`
- **Метрики** - `/actuator/metrics`
- **Информация** - `/actuator/info`

### Логирование
- **Structured logging** - JSON формат логов
- **Log levels** - настраиваемые уровни логирования
- **Correlation IDs** - трассировка запросов

## 🚀 Развертывание в продакшене

### Kubernetes манифесты
```yaml
# Пример для User Service
apiVersion: apps/v1
kind: Deployment
metadata:
  name: user-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: user-service
  template:
    metadata:
      labels:
        app: user-service
    spec:
      containers:
      - name: user-service
        image: user-service:latest
        ports:
        - containerPort: 8081
        - containerPort: 9091
        env:
        - name: SPRING_DATASOURCE_URL
          value: "jdbc:postgresql://postgres:5432/userdb"
```

### CI/CD Pipeline
1. **Build** - Maven сборка
2. **Test** - Unit и интеграционные тесты
3. **Package** - Docker образы
4. **Deploy** - Kubernetes развертывание



