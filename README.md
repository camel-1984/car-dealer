# Car Dealer

Микросервисный бэкенд автосалона на Java. При оформлении заказа сервис заказов проверяет автомобиль в каталоге по gRPC. После оплаты склад получает событие через RabbitMQ и сообщает, может ли выполнить заказ.

Код разделён на сценарии, доменные модели и адаптеры.

## Как проходит запрос

Order Service проверяет JWT от Keycloak и разрешение на `POST /orders/stock`. Сценарий через [клиент gRPC](order-service/src/main/java/org/example/orderservice/adapters/out/grpc/) проверяет наличие автомобиля в Storage Service и сохраняет заказ со статусом `CREATED` в PostgreSQL. Каталог принадлежит Storage Service, который предоставляет [контракт gRPC](storage-service/src/main/proto/inventory.proto). Отдельно при переходе заказа в `PAID` Order Service сохраняет событие в outbox в той же транзакции. Фоновый обработчик публикует его в RabbitMQ, а Storage Service возвращает решение по наличию.

## Запуск

Нужны Docker с Compose, JDK 21 для Gradle и `jq` для примера.

```bash
docker compose up -d --build
./gradlew build
```

Создание заказа на автомобиль из начальных данных Liquibase. `client` и `password` заданы в демонстрационном realm.

```bash
TOKEN=$(curl -fsS localhost:8080/realms/camel-1984/protocol/openid-connect/token \
  -d grant_type=password -d client_id=camel-app -d username=client -d password=password \
  | jq -er .access_token)
curl -fsS -X POST localhost:8081/orders/stock \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"carId":"30000000-0000-0000-0000-000000000001"}' | jq
```

Ожидаемый ответ — HTTP `201` с `id`, `carId` и `status: CREATED`. Описание API — в [Order Service](http://localhost:8081/swagger-ui/index.html) и [Storage Service](http://localhost:8082/swagger-ui/index.html).

`./gradlew integrationTest` запускает тесты JUnit 5 и Testcontainers. [Сценарии Order Service](order-service/src/integrationTest/) проверяют каталог gRPC и обработку заказов, [сценарии Storage Service](storage-service/src/integrationTest/) проверяют складской gRPC API.
