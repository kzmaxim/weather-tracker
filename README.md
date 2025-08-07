# Weather Viewer ☀️🌧️

**Weather Viewer** — веб-приложение для просмотра текущей погоды в избранных локациях. Пользователь может зарегистрироваться, авторизоваться и добавлять в список интересующие его города, чтобы видеть актуальную температуру по каждому из них.

## 📍 Функциональность

- Регистрация и авторизация пользователей
- Работа с сессиями и cookies (без Spring Security)
- Поиск локаций по названию
- Добавление и удаление локаций из списка
- Получение текущей погоды через OpenWeatherMap API
- Просмотр списка добавленных локаций с температурой
- Интеграция с PostgreSQL/MySQL
- Шаблоны страниц на Thymeleaf + Bootstrap 5
- Интеграционные тесты (JUnit 5, моки)
- Ручной деплой на Tomcat

## 🧱 Стек технологий

- Java 17+
- Spring MVC (без Spring Security)
- Hibernate (ORM)
- Thymeleaf (шаблонизатор)
- Bootstrap 5 (адаптивный UI)
- PostgreSQL / MySQL / MariaDB
- Flyway (миграции БД)
- RestTemplate / HttpClient (для работы с OpenWeather API)
- Jackson (десериализация JSON)
- Maven / Gradle
- JUnit 5 + Mockito (интеграционные тесты)

## 🧪 Тестирование

- Интеграционные тесты на работу с пользователями, сессиями, OpenWeather API
- Использование in-memory БД для тестов
- Две конфигурации: dev и test

## ☁️ Деплой

- WAR-файл деплоится на внешний сервер Linux с Tomcat
- Установка зависимостей: JRE, Tomcat, PostgreSQL/MySQL
- Приложение доступно по адресу:  
  `http://<server_ip>:8080/<app_name>`

## 🔑 Работа с OpenWeather API

- Используется [Geocoding API](https://openweathermap.org/api/geocoding-api) для поиска локаций
- Используется [Current Weather Data](https://openweathermap.org/current) для получения температуры
- Требуется API ключ: https://home.openweathermap.org/api_keys

## 📂 Структура проекта

- `src/main/java` — код приложения
- `src/main/resources/db/migration` — миграции Flyway
- `src/main/resources/templates` — страницы Thymeleaf
- `src/test` — интеграционные тесты

## 🔗 Полезные ссылки

- Проектная страница Roadmap: [Проект #5: Weather Viewer](https://zhukovsd.github.io/java-backend-learning-course/projects/weather-viewer/)
- Верстка и шаблоны: [HTML-макеты](https://github.com/zhukovsd/weather-viewer-html-layouts)
- Документация OpenWeatherMap: https://openweathermap.org/api

## 🚀 Запуск проекта локально

```bash
# Клонировать проект
git clone https://github.com/your-username/weather-viewer.git
cd weather-viewer

# Настроить БД и переменные окружения

# Собрать проект
./mvnw package

# Запустить на локальном Tomcat или через embedded сервер
```

## 🛠️ Roadmap проекта

Этот проект — **пятый** в [Java Backend Learning Course](https://zhukovsd.github.io/java-backend-learning-course/).

