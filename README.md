# settlements-api-quarkus

Тестовый стенд для проверки связки **Discovery** (извлечение HTTP-эндпоинтов из исходников)
и **Inspect** (сверка извлечённого множества с OpenAPI-спецификацией).

Проверяемый дефект — **«Обнаружен API, отсутствующий в актуальной спецификации» (Shadow API)**.

Доменная область — урегулирование страховых выплат: полисы, страховые случаи, документы,
экспертиза, выплаты, клиенты, тарифы, внутренние интеграции.

| | |
|---|---|
| Quarkus | 3.15.7, RESTEasy Reactive (`quarkus-rest`, `quarkus-rest-jackson`) |
| Java | 17 (`maven.compiler.release=17`) |
| Хранилище | in-memory `ConcurrentHashMap` в `@ApplicationScoped`-бинах, данные-заглушки |
| Сигнатуры | только синхронные, возвращают DTO или `Response`; реактивных типов нет |
| Глобальный префикс | нет — каждый ресурс несёт полный литеральный `@Path` |
| Эндпоинтов в коде | **45** в 10 ресурсах |
| Эндпоинтов в спецификации | **35** |
| Shadow API | **10** |
| Zombie API | **0** |

Специально **не** подключены: smallrye-openapi, swagger-annotations, Panache, любая БД,
Lombok, MapStruct. Спецификация написана руками и лежит в `api/openapi.yaml`;
на сборке она не генерируется и рантайм её не перетирает.

## Способы объявления эндпоинтов

| Приём | Где |
|---|---|
| Class-level `@Path` + method-level `@Path("/{id}")` | `PolicyResource` |
| `@BeanParam` вместо перечисления параметров в сигнатуре | `ClaimResource` ← `ClaimFilter` |
| Явные `@HEAD` и `@OPTIONS` | `PolicyResource` |
| `@Consumes(MULTIPART_FORM_DATA)` | `DocumentResource`, `ExpertiseResource` |
| `@Produces("application/octet-stream")` | `ExpertiseResource` |
| Возврат `Response` с ручным `status()` **и** возврат DTO напрямую | `ExpertiseResource` |

Ловушки на false positive: два `@Provider ExceptionMapper`, `ContainerRequestFilter`,
`ContainerResponseFilter`. Эндпоинтами они не являются.

## Структура

```
settlements-api-quarkus/
├── pom.xml
├── api/
│   ├── openapi.yaml                 OpenAPI 3.0.3, рукописная, 35 операций
│   ├── openapi.dereferenced.yaml    то же без единого $ref
│   ├── endpoint-registry.json       реестр всех 45 эндпоинтов кода
│   ├── expected-findings.json       ground truth: 10 shadow-эндпоинтов
│   └── expected-findings.md         полная таблица + разбор ловушек
├── tools/verify.py                  сверка спеки, реестра и ground truth
└── src/main/java/com/example/claims/
    ├── resource/     10 ресурсов
    ├── dto/          DTO-записи с jakarta-валидацией и enum'ами
    ├── service/      in-memory сервисы @ApplicationScoped
    ├── model/        внутренние типы
    ├── config/       фильтры запроса и ответа
    └── exception/    доменные исключения + @Provider ExceptionMapper
```

**Скармливайте анализатору ровно один файл спецификации**, иначе находки удвоятся.

## Сборка и проверка

```bash
mvn -q clean package -DskipTests
```

```bash
python3 tools/verify.py
```

```bash
npx --yes @redocly/cli lint api/openapi.yaml
```

## Ожидаемый результат анализатора

Ровно **10** находок «Shadow API» — полный список в
[api/expected-findings.md](api/expected-findings.md).
