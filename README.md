# Credit Calculator Android (Кредитный помощник)

Android-клиент для расчёта кредитов, просмотра истории и досрочного погашения.
Приложение является частью экосистемы проекта [credit-telegram-bot](https://github.com/degtuareva/credit-telegram-bot) (https://github.com/degtuareva/credit-telegram-bot).

## ✨ Возможности

*   **Калькулятор:** Расчёт аннуитетных и дифференцированных платежей.
*   **График платежей:** Детальная таблица с разбивкой по месяцам (долг, проценты, остаток).
*   **История:** Сохранение расчётов локально (Room) и синхронизация с сервером.
*   **Досрочное погашение:** Расчёт экономии и нового графика (через API).
*   **Тёмная тема:** Полная поддержка DayNight.
*   **Валидация:** Проверка ввода на клиенте и сервере.

## 🛠 Технологический стек

*   **Язык:** Java 11+
*   **Архитектура:** MVVM (частично), Activity-based
*   **Сеть:** Retrofit 2, Gson, OkHttp
*   **База данных:** Room (SQLite)
*   **UI:** Material Design 3, ViewBinding (или findViewById)
*   **Асинхронность:** Callback (Retrofit), Executor (для Room)

## 🚀 Начало работы

### Требования
*   Android Studio (последняя версия)
*   JDK 11 или выше
*   Запущенный backend (см. [инструкцию по запуску](https://github.com/degtuareva/credit-telegram-bot)).

### Установка и запуск
1.  Клонируйте репозиторий:
    ```bash
    git clone https://github.com/degtuareva/credit-calculator-android.git

Откройте проект в Android Studio.

Важно: Настройте адрес сервера в RetrofitClient.java:

Для эмулятора: http://10.0.2.2:8080/

Для реального телефона: http://<IP-вашего-компьютера>:8080/

Запустите приложение на эмуляторе или устройстве.

🔗 Связь с Backend
Приложение работает с REST API, описанным в MiniAppController бэкенда.

Авторизация: Передаётся JWT-токен в заголовке Authorization: Bearer <token>.

Эндпоинты:

POST /api/auth/login — вход.

POST /api/mini-app/calculations — расчёт кредита.

GET /api/mini-app/history — история расчётов.

POST /api/mini-app/calculations/early-repayment — досрочное погашение.

🏗 Структура проекта
text
com.example.myapplication/
├── calculator/       # Бизнес-логика (Аннуитет, Дифференциал)
├── data/             # Слой данных
│   ├── model/        # DTO для API (Request/Response)
│   └── network/      # Retrofit, ApiService, Interceptor
├── database/         # Room (Entity, Dao, Database)
├── ui/               # Activity и адаптеры
│   ├── MainActivity.java
│   ├── HistoryActivity.java
│   └── EarlyRepaymentActivity.java
└── utils/            # Вспомогательные классы
🔐 Безопасность
Токены хранятся в SharedPreferences (в продакшене рекомендуется EncryptedSharedPreferences).

Для работы с http:// (без SSL) в AndroidManifest.xml настроен network_security_config (только для локальной разработки).