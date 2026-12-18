# Credit Calculator Android (Кредитный помощник)

Android-клиент для расчёта кредитов, просмотра истории, сравнения кредитов, досрочного погашения и напоминаний.  
Приложение является частью экосистемы проекта [credit-telegram-bot](https://github.com/degtuareva/credit-telegram-bot) и использует общий REST API.

## ✨ Возможности

*   **Калькулятор:** Расчёт аннуитетных и дифференцированных платежей с валидацией ввода.
*   **График платежей:** Детальная таблица с разбивкой по месяцам (долг, проценты, остаток).
*   **Визуализация:** График остатка долга по месяцам (MPAndroidChart).
*   **История:** Сохранение расчётов локально (Room) и синхронизация с сервером.
*   **Сравнение кредитов:** Сравнение двух вариантов (аннуитет/дифференциал).
*   **Досрочное погашение:** Расчёт экономии и нового графика (через API).
*   **Напоминания:** Локальные уведомления о платежах (AlarmManager + BroadcastReceiver).
*   **Биометрия:** Защита входа в Историю по отпечатку пальца (BiometricPrompt).
*   **Экспорт:** Выгрузка истории в CSV и PDF.
*   **Тёмная тема:** Полная поддержка DayNight (светлая/тёмная).
*   **Авторизация:** Вход по email/паролю (JWT), регистрация.
*   **Single Activity Architecture:** Один `MainActivity` + Fragment'ы + нижняя панель навигации.

## 🛠 Технологический стек

*   **Язык:** Java 11+
*   **Архитектура:** MVVM, Single Activity Architecture, Repository, Use Cases
*   **DI:** Hilt (Dagger)
*   **Сеть:** Retrofit 2, Gson, OkHttp
*   **База данных:** Room (SQLite)
*   **UI:** Material Design 3, Fragment'ы, `BottomNavigationView`, `RecyclerView`, `MaterialCardView`
*   **Графики:** MPAndroidChart
*   **Биометрия:** `androidx.biometric:biometric`
*   **Асинхронность:** Retrofit `Callback`, `LiveData`, `ViewModel`
*   **Тестирование:** JUnit 5, Mockito, `InstantTaskExecutorRule`
*   **CI/CD:** GitHub Actions (сборка APK + запуск тестов)
*   **Прочее:** `SharedPreferences` (JWT), `FileProvider` (экспорт), `AlarmManager` (напоминания)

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

Тестовый пользователь
Для входа можно зарегистрироваться через кнопку «Регистрация» (email + пароль, минимум 8 символов) или добавить пользователя вручную в PostgreSQL (таблица users, колонка password_hash — BCrypt).

🔗 Связь с Backend
Приложение работает с REST API, описанным в MiniAppController бэкенда.

Авторизация: JWT-токен передаётся в заголовке Authorization: Bearer <token>.

Эндпоинты:

POST /api/auth/login — вход.

POST /api/auth/register — регистрация.

POST /api/mini-app/calculations — расчёт кредита.

GET /api/mini-app/history — история расчётов.

POST /api/mini-app/calculations/early-repayment — досрочное погашение.

GET /api/mini-app/history/export — экспорт CSV (на сервере).

🏗 Структура проекта
text
com.example.myapplication/
├── calculator/       # Бизнес-логика (Аннуитет, Дифференциал, Фабрика, Валидатор)
├── data/             # Слой данных
│   ├── model/        # DTO для API (Request/Response: Login, Auth, History, EarlyRepayment)
│   ├── network/      # Retrofit, ApiService, RetrofitClient, AuthInterceptor
│   ├── repository/   # CreditRepository, CreditRepositoryImpl
│   └── database/     # Room (Entity, Dao, AppDatabase)
├── domain/           # Use Cases (CalculateCreditUseCase)
├── di/               # Hilt-модули (AppModule)
├── ui/               # Activity/Fragment'ы
│   ├── MainActivity.java
│   ├── LoginActivity.java
│   ├── SplashFragment.java (WelcomeFragment)
│   ├── CalculatorFragment.java
│   ├── HistoryFragment.java
│   ├── ComparisonFragment.java
│   ├── EarlyRepaymentFragment.java
│   └── ReminderFragment.java
├── adapter/          # RecyclerView-адаптеры (PaymentAdapter, HistoryAdapter)
├── viewmodel/        # ViewModel'и (CreditViewModel, HistoryViewModel, ComparisonViewModel, EarlyRepaymentViewModel)
└── utils/            # Вспомогательные классы
🔐 Безопасность
Токены хранятся в SharedPreferences (в продакшене рекомендуется EncryptedSharedPreferences).

Для работы с http:// (без SSL) в AndroidManifest.xml настроен network_security_config (только для локальной разработки).

Биометрия (BiometricPrompt) защищает вход в Историю.

🧪 Тестирование
Unit-тесты: CreditViewModelTest (JUnit + Mockito + InstantTaskExecutorRule).

Запуск: ./gradlew testDebugUnitTest.

CI: GitHub Actions (.github/workflows/android.yml) — при каждом пуше запускаются тесты и собирается debug APK.

📦 Сборка и релиз
Debug APK: ./gradlew assembleDebug.

Release: Build -> Generate Signed Bundle / APK (AAB для Google Play).

Для подписи используется my-release-key.keystore (не коммитить в репозиторий!).

📄 Лицензия Degtuareva Olga.

text

### 🔍 Что добавлено/обновлено

1.  **Single Activity Architecture + Fragment'ы** — отражено в возможностях и структуре.
2.  **Hilt (DI)** — добавлен в стек.
3.  **Биометрия, графики, PDF/CSV-экспорт, напоминания** — добавлены в возможности.
4.  **CI/CD (GitHub Actions)** — добавлен в тестирование.
5.  **Тестовый пользователь** — пояснение, как войти (регистрация или ручная вставка в PostgreSQL).
6.  **Структура проекта** — обновлена под текущие пакеты (`ui/`, `viewmodel/`, `di/`, `domain/`, `data/repository/`).
7.  **Сборка и релиз** — добавлен раздел про keystore и AAB.
