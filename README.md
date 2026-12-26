# Credit Calculator Android (Кредитный помощник)

![Android CI](https://github.com/degtuareva/My_First_Android_Launcher/actions/workflows/android.yml/badge.svg)

Нативное Android-приложение (Java) для расчёта кредитов, просмотра истории, сравнения вариантов, досрочного погашения и напоминаний о платежах.  
Является частью экосистемы [credit-telegram-bot](https://github.com/degtuareva/credit-telegram-bot) и использует общий REST API (Spring Boot).

---

## ✨ Возможности

*   **Калькулятор:** Расчёт аннуитетных и дифференцированных платежей с валидацией.
*   **График платежей:** Таблица с разбивкой по месяцам + векторный график остатка долга (MPAndroidChart).
*   **История:** Локальное сохранение (Room) + синхронизация с сервером (Retrofit).
*   **Сравнение кредитов:** Сравнение двух вариантов (аннуитет/дифференциал).
*   **Досрочное погашение:** Расчёт экономии через API.
*   **Напоминания:** Локальные (AlarmManager) + push-уведомления (FCM).
*   **Биометрия:** Защита входа в Историю по отпечатку пальца (BiometricPrompt).
*   **Экспорт:** Выгрузка истории в CSV и PDF (с графиком).
*   **Тёмная тема:** Полная поддержка DayNight.
*   **Авторизация:** Вход по email/паролю (JWT), регистрация.
*   **Single Activity Architecture:** Один `MainActivity` + Fragment'ы + нижняя панель навигации.
*   **Push-уведомления:** FCM + автоматические напоминания на сервере (Spring Boot).

---

## 🛠 Технологический стек

*   **Язык:** Java 11+
*   **Архитектура:** MVVM, Single Activity Architecture, Repository, Use Cases
*   **DI:** Hilt (Dagger)
*   **Сеть:** Retrofit 2, Gson, OkHttp
*   **База данных:** Room (SQLite)
*   **UI:** Material Design 3, Fragment'ы, `BottomNavigationView`, `RecyclerView`, `MaterialCardView`
*   **Графики:** MPAndroidChart
*   **Биометрия:** `androidx.biometric:biometric`
*   **Push:** Firebase Cloud Messaging (FCM)
*   **Асинхронность:** Retrofit `Callback`, `LiveData`, `ViewModel`
*   **Тестирование:** JUnit, Mockito, `InstantTaskExecutorRule`
*   **CI/CD:** GitHub Actions (сборка APK + запуск тестов)
*   **Прочее:** `SharedPreferences` (JWT, FCM-токен), `FileProvider` (экспорт), `AlarmManager` (напоминания)

---

## 🚀 Начало работы

### Требования
*   Android Studio (последняя версия)
*   JDK 11 или выше
*   Запущенный backend (см. [инструкцию по запуску](https://github.com/degtuareva/credit-telegram-bot))
*   `google-services.json` в `app/` (для FCM)

### Установка и запуск
1.  Клонируйте репозиторий:
    ```bash
    git clone https://github.com/degtuareva/My_First_Android_Launcher.git
Откройте проект в Android Studio.

Важно: Настройте адрес сервера в RetrofitClient.java:

Для эмулятора: http://10.0.2.2:8080/

Для реального телефона: http://<IP-вашего-компьютера>:8080/

Убедитесь, что в app/ лежит google-services.json.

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

POST /api/mini-app/user/fcm-token — сохранение FCM-токена.

POST /api/mini-app/reminders — создание напоминания.

POST /api/mini-app/push/send — отправка push (для теста).

📱 Push-уведомления (FCM)
Как работает
При входе приложение получает FCM-токен (FirebaseMessaging.getInstance().getToken()).

Токен отправляется на сервер (POST /api/mini-app/user/fcm-token).

Сервер сохраняет его в users.fcm_token.

ReminderScheduler на сервере (раз в минуту) проверяет напоминания и отправляет push через Firebase Admin SDK.

Приложение получает push в MyFirebaseMessagingService и показывает уведомление.

Как создать напоминание
Через приложение: ReminderFragment (локальное напоминание через AlarmManager).

Через API: POST /api/mini-app/reminders с телом {"creditRequestId": 1, "remindAt": "2026-12-21T20:00:00"}.

Проверка push
Войдите в приложение (токен отправится на сервер).

Создайте напоминание через API (или подождите локальное).

Когда remind_at наступит, ReminderScheduler отправит push.

На эмуляторе появится уведомление «Напоминание о платеже».

📄 Экспорт в PDF/CSV
CSV
В HistoryFragment (или через API /api/mini-app/history/export) можно выгрузить историю в CSV.

PDF
В CalculatorFragment кнопка «Экспорт в PDF»:

Создаёт PdfDocument.

Рисует заголовок, таблицу и векторный график (LineChart.measure()/layout()/draw()).

Сохраняет в кэш и открывает диалог «Поделиться» через FileProvider.

🔐 Биометрия
В HistoryFragment при открытии Истории:

Проверяется BiometricManager.canAuthenticate().

Если биометрия доступна — показывается BiometricPrompt.

После успешной аутентификации загружается история.

На эмуляторе нужно зарегистрировать отпечаток (Настройки → Безопасность → Pixel Imprint) и симулировать касание через Extended Controls → Fingerprint.

🏗 Структура проекта
text
com.example.myapplication/
├── calculator/       # Бизнес-логика (Аннуитет, Дифференциал, Фабрика, Валидатор)
├── data/             # Слой данных
│   ├── model/        # DTO для API (Login, Auth, History, EarlyRepayment, FcmToken)
│   ├── network/      # Retrofit, ApiService, RetrofitClient, AuthInterceptor
│   ├── repository/   # CreditRepository, CreditRepositoryImpl
│   └── database/     # Room (Entity, Dao, AppDatabase)
├── domain/           # Use Cases (CalculateCreditUseCase)
├── di/               # Hilt-модули (AppModule)
├── ui/               # Activity/Fragment'ы
│   ├── MainActivity.java
│   ├── LoginActivity.java
│   ├── WelcomeFragment.java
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

google-services.json не коммитится в публичный репозиторий (или добавляется в Secrets).

🧪 Тестирование
Unit-тесты: CreditViewModelTest, HistoryViewModelTest, ComparisonViewModelTest (JUnit + Mockito + InstantTaskExecutorRule).

Запуск: ./gradlew testDebugUnitTest.

CI: GitHub Actions (.github/workflows/android.yml) — при каждом пуше запускаются тесты и собирается debug APK.

📦 Сборка и релиз
Debug APK: ./gradlew assembleDebug.

Release: Build -> Generate Signed Bundle / APK (AAB для Google Play).

Для подписи используется my-release-key.keystore (не коммитить в репозиторий!).

📄 Лицензия Degtuareva