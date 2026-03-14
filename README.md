# Домашнее задание: Централизованное логирование (ELK)

## Формулировка задачи и ТЗ

Развернуть ELK-стек с помощью Docker Compose и настроить запись и отображение логов из Spring Boot приложения.

**Требования:**
- Docker Compose с сервисами: Elasticsearch, Logstash, Kibana, Filebeat
- Spring Boot приложение с `logstash-logback-encoder` и настройкой `filebeatAppender` в `logback-spring.xml`
- Логи пишутся в файл и экспортируются в ELK; отображение в Kibana (Discover, index pattern)
- Данные Elasticsearch (в т.ч. настройки Kibana) сохраняются в volume и выкладываются в репозиторий для проверки ревьювером

---

## Описание решения

Цепочка: **Spring Boot** → запись логов в файл `./log/application.log` в формате JSON (LogstashEncoder) → **Filebeat** читает файл и отправляет в **Logstash** → **Logstash** передаёт в **Elasticsearch** → просмотр в **Kibana**.

### Структура каталогов

```
.
├── docker-compose.yml       # ELK + Filebeat
├── elasticsearch-data/      # Данные Elasticsearch (индексы, .kibana) — для ревьювера
├── filebeat/
│   └── filebeat.yml         # Конфигурация Filebeat
├── logstash/
│   └── pipeline/
│       └── logstash.conf    # Pipeline: Beats → Elasticsearch
├── log/                     # Файлы логов приложения (создаются при запуске)
├── src/
│   └── main/
│       ├── java/ru/netology/centerlog/
│       │   ├── Application.java
│       │   └── controller/LogController.java
│       └── resources/
│           ├── application.properties
│           └── logback-spring.xml
├── pom.xml
└── README.md
```

### Переменные и компоненты

| Компонент | Назначение |
|-----------|------------|
| **Elasticsearch** | Хранение и поиск логов; порт 9200. Данные в `./elasticsearch-data`. |
| **Logstash** | Приём логов от Filebeat (порт 5044), отправка в Elasticsearch. |
| **Kibana** | Web-интерфейс для просмотра логов; порт 5601. |
| **Filebeat** | Чтение `./log/*.log` и отправка в Logstash. |
| **filebeatAppender** | Appender в logback: запись в `./log/application.log` в JSON (LogstashEncoder). |
| **LogController** | `GET /generate?count=N` — целевое действие, создаёт N записей в логе. |

**Пример запроса:** `curl "http://localhost:8080/generate?count=10"` — создаёт 10 записей в логе.

---

## Инструкция по запуску

### 1. Подготовка данных Elasticsearch (первый запуск)

Каталог `elasticsearch-data` должен быть доступен на запись для пользователя Elasticsearch (uid 1000). На Linux/macOS:

```bash
mkdir -p elasticsearch-data
sudo chown -R 1000:1000 elasticsearch-data
```

(Если не делать `chown`, при первом запуске контейнер может выйти с ошибкой доступа.)

### 2. Запуск приложения

```bash
mvn spring-boot:run
```

Проверка записи логов в файл:

```bash
curl "http://localhost:8080/generate?count=5"
cat log/application.log
```

В `log/application.log` должны появиться строки в формате JSON.

### 3. Запуск ELK и Filebeat

```bash
docker compose up -d
```

Дождаться готовности Elasticsearch и Kibana (около 1–2 минут). Проверить:

- Elasticsearch: http://localhost:9200  
- Kibana: http://localhost:5601  

### 4. Настройка Kibana

1. Открыть http://localhost:5601
2. В меню слева: **Stack Management** → **Data Views** → **Create data view**
3. **Name:** например, «Логи приложения». **Index pattern:** `spring-logs-*` (индекс задаётся в Logstash: `spring-logs-%{+YYYY.MM.dd}`)
4. **Timestamp field:** выбрать `@timestamp`
5. Нажать **Save data view to Kibana**
6. Перейти в **Discover**, выбрать созданный data view — отобразятся логи приложения. При необходимости задать поля для сортировки по умолчанию в настройках представления

### 5. Проверка автоматического появления новых логов

Выполнить снова:

```bash
curl "http://localhost:8080/generate?count=20"
```

Через несколько секунд новые записи должны появиться в Kibana (Discover) без дополнительных действий.

### 6. Сохранение данных для ревьювера

После настройки index pattern и проверки отображения логов каталог `elasticsearch-data` содержит индексы и настройки Kibana. Добавить его в репозиторий и закоммитить (в `.gitignore` каталог `elasticsearch-data` не исключён):

```bash
git add elasticsearch-data
git commit -m "Данные Elasticsearch и настройки Kibana для проверки"
git push
```

---

## Чек-лист самопроверки

- [ ] Логи записываются в файл `log/application.log`
- [ ] В Elasticsearch появляется индекс `spring-logs-*`, он доступен в Kibana для создания data view
- [ ] После настройки data view логи отображаются в Kibana (Discover)
- [ ] Новые логи после повторного вызова `/generate` отображаются в Kibana автоматически

---

## История версий

| Версия | Изменения |
|--------|-----------|
| 1.0.0 | Первая версия: Docker Compose (Elasticsearch, Logstash, Kibana, Filebeat), Spring Boot приложение с logstash-logback-encoder и filebeatAppender, конфигурации Filebeat и Logstash, README с инструкцией по запуску и настройке Kibana (Data view, Discover). |
