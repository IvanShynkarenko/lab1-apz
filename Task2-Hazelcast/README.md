# Task 2 — Hazelcast: Distributed Map та Bounded Queue

Реалізація завдання: розгортання та робота з розподіленими in-memory структурами даних на основі Hazelcast (Distributed Map, блокування, Bounded Queue).

## Вимоги

- **Java 17+** (JDK)
- Maven 3.6+ (або використовуйте `./mvnw` — Maven Wrapper у проєкті)

### Якщо Java не встановлена (macOS)

```bash
# Варіант 1: Homebrew
brew install openjdk@17
# Додайте в ~/.zshrc: export PATH="/opt/homebrew/opt/openjdk@17/bin:$PATH"

# Варіант 2: завантажити з Adoptium (Eclipse Temurin)
# https://adoptium.net/ — виберіть macOS та JDK 17
```

## 1) Встановлення та налаштування Hazelcast

Hazelcast підключається як Maven-залежність (див. `pom.xml`):

```xml
<dependency>
    <groupId>com.hazelcast</groupId>
    <artifactId>hazelcast</artifactId>
    <version>5.6.0</version>
</dependency>
```

Бінарні збірки для окремого запуску нод: https://hazelcast.com/open-source-projects/downloads/

## 2) Запуск кластера з 3 нод

**Варіант A — три ноди в одному JVM (embedded):**

```bash
cd Task2-Hazelcast
mvn compile exec:java -Dexec.mainClass="ucu.apz.hazelcast.ClusterRunner"
```

Будуть запущені 3 члени кластера на портах 5701, 5702, 5703. Не закривайте це вікно — далі підключаються клієнти.

**Важливо:** Не відкривайте `http://localhost:5701` у браузері — порти 5701–5703 використовуються протоколом Hazelcast (не HTTP). Для перегляду кластера та розподілу ключів використовуйте **Hazelcast Management Center** (див. п.3).

**Варіант B — три окремі процеси:**  
Завантажте Hazelcast з офіційного сайту, налаштуйте `hazelcast.yaml` (приклад у `src/main/resources/hazelcast.yaml`) з різними портами для кожної ноди та запустіть три інстанси.

## 3) Демонстрація Distributed Map

1. Запустіть кластер (ClusterRunner).
2. У **іншому** терміналі:

```bash
mvn compile exec:java -Dexec.mainClass="ucu.apz.hazelcast.DistributedMapDemo"
```

У мапу `capitals` буде записано 1000 значень (ключі 0..999). Розподіл ключів по нодах можна переглянути в **Hazelcast Management Center** (https://docs.hazelcast.com/management-center/5.6/getting-started/install).

- Відключення однієї ноди: розподіл даних зміститься (партиції мігрують).
- Відключення двох нод послідовно / одночасно: можлива втрата даних, якщо партиції не мали backup. Щоб уникнути втрат — збільшити `backup-count` для мапи та використовувати backup на інших нодах.

## 4–7) Інкремент по одному ключу: без lock, песимістичний та оптимістичний lock

Кластер має бути запущений. У **трьох** терміналах одночасно виконайте (замість `NO_LOCK` можна вказати `PESSIMISTIC` або `OPTIMISTIC`):

**Термінал 1:**
```bash
mvn compile exec:java -Dexec.mainClass="ucu.apz.hazelcast.MapIncrementDemo" -Dexec.args="NO_LOCK 0"
```

**Термінал 2:**
```bash
mvn compile exec:java -Dexec.mainClass="ucu.apz.hazelcast.MapIncrementDemo" -Dexec.args="NO_LOCK 1"
```

**Термінал 3:**
```bash
mvn compile exec:java -Dexec.mainClass="ucu.apz.hazelcast.MapIncrementDemo" -Dexec.args="NO_LOCK 2"
```

- **NO_LOCK:** очікується втрата оновлень → кінцеве значення менше 30_000.
- **PESSIMISTIC** та **OPTIMISTIC:** кінцеве значення має бути 30_000; порівняйте час виконання (зазвичай оптимістичний швидший).

## 8) Bounded Queue (10 елементів)

Черга `bounded-queue` налаштована в кластері з `max-size: 10`. Один продюсер записує 1..100, два споживачі читають.

1. Запустіть кластер (ClusterRunner).
2. Запустіть **два** споживачі (у двох терміналах):

```bash
mvn compile exec:java -Dexec.mainClass="ucu.apz.hazelcast.BoundedQueueConsumer" -Dexec.args="1"
```

```bash
mvn compile exec:java -Dexec.mainClass="ucu.apz.hazelcast.BoundedQueueConsumer" -Dexec.args="2"
```

3. Запустіть **один** продюсер:

```bash
mvn compile exec:java -Dexec.mainClass="ucu.apz.hazelcast.BoundedQueueProducer"
```

Значення з черги будуть розподілені між двома споживачами (який споживач що візьме — залежить від порядку викликів `take()`). Якщо продюсер запустити без споживачів, після заповнення черги (10 елементів) виклик `put()` буде блокуватися.

## Збірка JAR

```bash
mvn package
```

Запуск кластера з JAR (з кореня проєкту):

```bash
java -cp target/hazelcast-task2-1.0-SNAPSHOT.jar:target/lib/* ucu.apz.hazelcast.ClusterRunner
```

Аналогічно можна запускати інші main-класи, підставляючи потрібний `ucu.apz.hazelcast.<ClassName>`.

## Протокол (для звіту)

- Посилання на репозиторій з цим кодом.
- Вміст консолі (скопійований вивід) для кожного пункту.
- Скріншоти та повідомлення, за якими видно:
  - розподіл ключів по нодах у Management Center;
  - зміну розподілу після відключення нод;
  - кінцеві значення та час для NO_LOCK / PESSIMISTIC / OPTIMISTIC;
  - поведінку Bounded Queue (запис/читання, блокування при заповненій черзі без споживачів).

## Структура проєкту

- `ClusterRunner` — запуск 3 нод у одному JVM та конфіг Bounded Queue.
- `ClientConfigFactory` — налаштування клієнта для підключення до кластера.
- `DistributedMapDemo` — запис 1000 записів у Distributed Map.
- `MapIncrementDemo` — інкремент по одному ключу (no lock / pessimistic / optimistic).
- `BoundedQueueProducer` / `BoundedQueueConsumer` — продюсер і споживачі для Bounded Queue.
