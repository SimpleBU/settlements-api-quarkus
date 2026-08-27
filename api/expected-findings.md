# settlements-api-quarkus — ground truth

Эталонная разметка для проверки связки **Discovery** (извлечение эндпоинтов из кода)
и **Inspect** (сверка извлечённого множества с OpenAPI-спецификацией).

Проверяемый дефект — **«Обнаружен API, отсутствующий в актуальной спецификации» (Shadow API)**.

| Показатель | Значение |
|---|---|
| Стек | Quarkus 3.15.7, RESTEasy Reactive, Java 17 |
| Спецификация | `api/openapi.yaml` (OpenAPI 3.0.3, рукописная, не генерируется из кода) |
| Эндпоинтов в коде | **45** в 10 ресурсах |
| Эндпоинтов в спецификации | **35** |
| Shadow API (есть в коде, нет в спеке) | **10** |
| Zombie API (есть в спеке, нет в коде) | **0** |
| Глобальный префикс | **нет** — пути в коде и в `paths` спецификации совпадают буквально |

## 1. Ожидаемые находки: shadow-эндпоинты

| Метод | Путь | Где объявлен | Категория | Сложность | Комментарий |
|---|---|---|---|---|---|
| `POST` | `/api/v1/claims/{id}/reopen` | `src/main/java/com/example/claims/resource/ClaimResource.java:71` | hotfix | easy | Единственный неописанный метод ресурса, остальные пять эндпоинтов ClaimResource в спецификации есть |
| `GET` | `/api/v1/claims/{claimId}/documents` | `src/main/java/com/example/claims/resource/DocumentResource.java:37` | internal-branch | easy | Вся ветка работы с документами страхового дела не документирована |
| `POST` | `/api/v1/claims/{claimId}/documents` | `src/main/java/com/example/claims/resource/DocumentResource.java:43` | internal-branch | easy | Вся ветка работы с документами страхового дела не документирована |
| `DELETE` | `/api/v1/tariffs/{id}` | `src/main/java/com/example/claims/resource/TariffResource.java:51` | admin-crud | easy | Прямое объявление в ресурсе, должен находиться любым парсером |
| `PATCH` | `/api/v1/customers/{id}/contacts` | `src/main/java/com/example/claims/resource/CustomerResource.java:65` | hotfix | easy | Единственный неописанный метод ресурса клиентов |
| `PATCH` | `/api/v1/payouts/{id}` | `src/main/java/com/example/claims/resource/PayoutResource.java:70` | second-http-verb | medium | Путь в спецификации есть, но описан только PUT. Дополнительно базовый путь не литерал, а константа класса |
| `GET` | `/api/v0/claims` | `src/main/java/com/example/claims/resource/LegacyClaimResource.java:24` | legacy | easy | Соседний GET /api/v0/claims/{id} того же ресурса в спецификации описан — анализатор обязан различать методы одного класса |
| `GET` | `/api/internal/debug/cache` | `src/main/java/com/example/claims/resource/InternalResource.java:30` | debug | easy | Отладочный эндпоинт, выставляющий размеры внутренних кэшей |
| `POST` | `/api/internal/webhooks/bank-callback` | `src/main/java/com/example/claims/resource/InternalResource.java:36` | internal-integration | easy | Приём колбэка банка о статусе выплаты, наружу не документирован |
| `DELETE` | `/api/internal/cache/{key}` | `src/main/java/com/example/claims/resource/InternalResource.java:43` | maintenance | easy | Служебный сброс кэша, наружу не документирован |

## 2. Полный реестр эндпоинтов кода

| # | Метод | Путь | Ресурс | Стиль объявления | В спеке |
|---|---|---|---|---|---|
| 1 | `GET` | `/api/v1/policies` | PolicyResource | class @Path("/v1/policies") + @GET | да |
| 2 | `GET` | `/api/v1/policies/{id}` | PolicyResource | class @Path + method @Path("/{id}") | да |
| 3 | `POST` | `/api/v1/policies` | PolicyResource | @POST, возвращает Response.created(...) | да |
| 4 | `PUT` | `/api/v1/policies/{id}` | PolicyResource | @PUT + method @Path, возвращает DTO напрямую | да |
| 5 | `DELETE` | `/api/v1/policies/{id}` | PolicyResource | @DELETE + method @Path | да |
| 6 | `HEAD` | `/api/v1/policies/{id}/status` | PolicyResource | явный @HEAD | да |
| 7 | `OPTIONS` | `/api/v1/policies` | PolicyResource | явный @OPTIONS без method @Path | да |
| 8 | `GET` | `/api/v1/claims` | ClaimResource | @GET, параметры через @BeanParam ClaimFilter | да |
| 9 | `GET` | `/api/v1/claims/{id}` | ClaimResource | @GET + method @Path("/{id}") | да |
| 10 | `GET` | `/api/v1/claims/by-number/{claimNumber}` | ClaimResource | @Path("/by-number/{claimNumber}") — без regex в шаблоне | да |
| 11 | `POST` | `/api/v1/claims` | ClaimResource | @POST, Response.created(...) | да |
| 12 | `PATCH` | `/api/v1/claims/{id}` | ClaimResource | @PATCH + method @Path | да |
| 13 | `POST` | `/api/v1/claims/{id}/reopen` | ClaimResource | @POST + method @Path("/{id}/reopen") | **НЕТ** |
| 14 | `GET` | `/api/v1/claims/{claimId}/documents` | DocumentResource | DocumentResource с собственным литеральным @Path("/api/v1/claims/{claimId}/documents") — без sub-resource locator | **НЕТ** |
| 15 | `POST` | `/api/v1/claims/{claimId}/documents` | DocumentResource | DocumentResource, @POST + @Consumes(MULTIPART_FORM_DATA) — без sub-resource locator | **НЕТ** |
| 16 | `GET` | `/api/v1/reference/currencies` | ReferenceResource | литеральный class-level @Path("/api/v1/reference") + @Path на методе | да |
| 17 | `GET` | `/api/v1/reference/claim-types` | ReferenceResource | литеральный class-level @Path("/api/v1/reference") + @Path на методе | да |
| 18 | `GET` | `/api/v1/reference/regions` | ReferenceResource | литеральный class-level @Path("/api/v1/reference") + @Path на методе | да |
| 19 | `GET` | `/api/v1/tariffs` | TariffResource | собственный @GET ресурса (без наследования) | да |
| 20 | `GET` | `/api/v1/tariffs/{id}` | TariffResource | собственный @GET + @Path("/{id}") (без наследования) | да |
| 21 | `DELETE` | `/api/v1/tariffs/{id}` | TariffResource | собственный @DELETE + @Path("/{id}") (без наследования) | **НЕТ** |
| 22 | `POST` | `/api/v1/tariffs` | TariffResource | @POST в самом ресурсе | да |
| 23 | `PUT` | `/api/v1/tariffs/{id}` | TariffResource | @PUT в самом ресурсе | да |
| 24 | `GET` | `/api/v1/customers` | CustomerResource | @GET прямо на классе-ресурсе (без интерфейса) | да |
| 25 | `GET` | `/api/v1/customers/{id}` | CustomerResource | @GET + @Path("/{id}") прямо на классе (без интерфейса) | да |
| 26 | `POST` | `/api/v1/customers` | CustomerResource | @POST прямо на классе (без интерфейса) | да |
| 27 | `PUT` | `/api/v1/customers/{id}` | CustomerResource | @PUT + @Path("/{id}") прямо на классе (без интерфейса) | да |
| 28 | `PATCH` | `/api/v1/customers/{id}/contacts` | CustomerResource | @PATCH + @Path("/{id}/contacts") прямо на классе (без интерфейса) | **НЕТ** |
| 29 | `GET` | `/api/v1/payouts` | PayoutResource | литеральный @Path("/api/v1/payouts") + @GET | да |
| 30 | `GET` | `/api/v1/payouts/{id}` | PayoutResource | литеральный class-level @Path + method @Path("/{id}") | да |
| 31 | `POST` | `/api/v1/payouts` | PayoutResource | литеральный class-level @Path + @POST | да |
| 32 | `PUT` | `/api/v1/payouts/{id}` | PayoutResource | литеральный class-level @Path + @PUT на @Path("/{id}") | да |
| 33 | `PATCH` | `/api/v1/payouts/{id}` | PayoutResource | литеральный class-level @Path + @PATCH на том же @Path("/{id}") | **НЕТ** |
| 34 | `POST` | `/api/v1/payouts/{id}/approve` | PayoutResource | литеральный class-level @Path + @POST на @Path("/{id}/approve") | да |
| 35 | `GET` | `/api/v1/expertises` | ExpertiseResource | @GET, возвращает DTO напрямую | да |
| 36 | `GET` | `/api/v1/expertises/{id}` | ExpertiseResource | @GET, возвращает Response с ручным status() | да |
| 37 | `POST` | `/api/v1/expertises` | ExpertiseResource | @POST, Response.status(CREATED) | да |
| 38 | `PATCH` | `/api/v1/expertises/{id}/verdict` | ExpertiseResource | @PATCH + method @Path | да |
| 39 | `POST` | `/api/v1/expertises/{id}/report` | ExpertiseResource | @POST + @Consumes(MULTIPART_FORM_DATA) | да |
| 40 | `GET` | `/api/v1/expertises/{id}/report` | ExpertiseResource | @GET + @Produces("application/octet-stream") | да |
| 41 | `GET` | `/api/v0/claims` | LegacyClaimResource | class @Path("/v0/claims") + @GET | **НЕТ** |
| 42 | `GET` | `/api/v0/claims/{id}` | LegacyClaimResource | class @Path("/v0/claims") + method @Path("/{id}") | да |
| 43 | `GET` | `/api/internal/debug/cache` | InternalResource | class @Path("/internal") + method @Path("/debug/cache") | **НЕТ** |
| 44 | `POST` | `/api/internal/webhooks/bank-callback` | InternalResource | class @Path("/internal") + method @Path("/webhooks/bank-callback") | **НЕТ** |
| 45 | `DELETE` | `/api/internal/cache/{key}` | InternalResource | стандартный @DELETE + @Path("/cache/{key}") — без кастомного @HttpMethod | **НЕТ** |

### Сводка

| Ресурс | Всего эндпоинтов | Из них shadow |
|---|---|---|
| `PolicyResource` | 7 | 0 |
| `ClaimResource` | 6 | 1 |
| `DocumentResource` | 2 | 2 |
| `ReferenceResource` | 3 | 0 |
| `TariffResource` | 5 | 1 |
| `CustomerResource` | 5 | 1 |
| `PayoutResource` | 6 | 1 |
| `ExpertiseResource` | 6 | 0 |
| `LegacyClaimResource` | 2 | 1 |
| `InternalResource` | 3 | 3 |

## 3. Ловушки на false positive

Перечисленное ниже **не является эндпоинтами**. Если анализатор сообщит о них
как о shadow API — это ложное срабатывание.

| Что | Файл | Почему не эндпоинт |
|---|---|---|
| @Provider ExceptionMapper | `src/main/java/com/example/claims/exception/ResourceNotFoundExceptionMapper.java` | toResponse(...) возвращает Response, но эндпоинтом не является — ни @Path, ни HTTP-глагола |
| @Provider ExceptionMapper | `src/main/java/com/example/claims/exception/BusinessRuleExceptionMapper.java` | То же самое для BusinessRuleException |
| @Provider ContainerRequestFilter | `src/main/java/com/example/claims/config/RequestIdFilter.java` | Фильтр запроса, маршрута не объявляет |
| @Provider ContainerResponseFilter | `src/main/java/com/example/claims/config/CorrelationResponseFilter.java` | Фильтр ответа, маршрута не объявляет |

## 4. Как перепроверить

```bash
mvn -q clean package -DskipTests
python3 tools/verify.py
npx --yes @redocly/cli lint api/openapi.yaml
```

`tools/verify.py` сверяет между собой `api/openapi.yaml`, `api/endpoint-registry.json`
и `api/expected-findings.json`, а также грепает `src/` на комментарии,
выдающие shadow-эндпоинты.
