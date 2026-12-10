# Інформаційна система планування та контролю вивезення твердих побутових відходів (Варіант 7)

Курсовий проєкт з дисципліни «Кросплатформне програмування».

## Архітектура та технології
* **Мова програмування:** Java 21
* **Збірка:** Apache Maven (багатомодульна структура: `server` та `client`)
* **База даних:** MySQL 8.0+ (`waste_management_v07`), JDBC (`mysql-connector-j`)
* **Серверна частина:** Java Servlets API 4.0, Jackson (`jackson-databind`), розгортання `.war` на **Apache Tomcat 9**
* **Клієнтська частина:** JavaFX 21 (`javafx-controls`), `java.net.http.HttpClient`, фонова обробка через `javafx.concurrent.Task`
* **Тестування:** JUnit 5 (`junit-jupiter`)

## Структура репозиторію
* `database.sql` — DDL-скрипт створення бази даних, таблиць (`container_sites`, `vehicles`, `removal_requests`, `trips`) та тестових даних
* `sites_import.csv` — приклад CSV-файлу для фонового імпорту контейнерних майданчиків
* `server/` — вебсерверний модуль (моделі, DAO, сервісний шар, розрахунок інтегрального показника $I$, сервлети `/api/*`, модульні тести)
* `client/` — десктопний клієнт на JavaFX

## Інструкція із запуску

### 1. Ініціалізація бази даних MySQL
Виконайте скрипт `database.sql` на локальному сервері MySQL:
```bash
mysql -u root < database.sql