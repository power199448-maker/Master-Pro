# Master-Pro
Учет заявок


### 4.37.1 Magic Web Center
Requires website API 2.1.6 before upgrading the app. Existing owner credentials, Firebase rules and Worker remain unchanged. See release passport.

### 4.37.2 Magic Web Design
Android UI refresh; website API 2.1.6 unchanged.

### 4.37.3 Magic Web OS
Android presentation only: shared order status chips, finance metrics, action tiles, full-screen lead details. Website API 2.1.6 unchanged.
Мастер PRO 4.37.4 — Magic OS Express (235)
База: 4.37.3 (234). 21.12.2026.
Веб-центр: компактная строка домена, счётчик, сегменты, единые группы по датам, строки с цветной полосой статуса. Автообновление всех вкладок каждые 20 секунд при активном приложении; запрос при onResume; без фонового опроса. Сохранение списка при ошибке связи и позиции прокрутки при изменении данных. Существующие PUSH, серверные API, Firebase Rules и Cloudflare не изменены. Экран обращения и статистика сохранены из 4.37.3.
Инструменты и технологии: Java, Android SDK, Gradle, GitHub Actions, Firebase Firestore/FCM, Cloudflare Worker, REG.RU PHP/Cron; без новых зависимостей.
Проверки: статический quality_check, синтаксический разбор Java, CRC ZIP. Полная сборка Android, визуальный тест и доставка PUSH на устройстве не проверены. Gmail не отправлен.
