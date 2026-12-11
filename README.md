# Подбор вузов — Android-приложение (Java)

## 1. Структура проекта

```
PodborVuzov/
├── build.gradle                 корневой: плагин Android 8.10.1
├── settings.gradle
├── gradle.properties
├── gradle/wrapper/gradle-wrapper.properties   Gradle 8.11.1
└── app/
    ├── build.gradle             appcompat, material, recyclerview
    └── src/main/
        ├── AndroidManifest.xml  5 активностей
        ├── java/com/example/podborvuzov/
        │   ├── ui/
        │   │   ├── BaseActivity.java           общий доступ к репозиторию, isAlive()
        │   │   ├── MainActivity.java           экран 1 «Подбор вузов»
        │   │   ├── ResultsActivity.java        экран 2 «Результаты поиска»
        │   │   ├── ProgramDetailActivity.java  экран 3 «Карточка направления»
        │   │   ├── CompareActivity.java        экран 4 «Сравнение»
        │   │   └── FavoritesActivity.java      экран 5 «Избранное»
        │   ├── data/
        │   │   ├── DBHelper.java               SQLiteOpenHelper, схема из 4 таблиц
        │   │   ├── TestDataSeeder.java         тестовые данные: 5 вузов, 15 направлений
        │   │   ├── ProgramRepository.java      все запросы к базе (в фоновом потоке)
        │   │   ├── Program.java                модель направления (Parcelable)
        │   │   └── SearchQuery.java            параметры поиска (Parcelable)
        │   ├── adapter/
        │   │   ├── ProgramAdapter.java         карточки результатов + ViewHolder
        │   │   ├── LoadMoreAdapter.java        подвал «Показать ещё» (через ConcatAdapter)
        │   │   └── FavoriteAdapter.java        карточки избранного + ViewHolder
        │   └── utils/
        │       ├── AppExecutors.java           ExecutorService для БД + Handler главного потока
        │       ├── Chance.java                 enum шанса: подписи, цвета, фон бейджа
        │       ├── ChanceCalculator.java       правило расчёта шанса
        │       ├── Formatters.java             деньги «310 000 ₽», даты «20 июля», дни до срока
        │       ├── UserPrefs.java              SharedPreferences: баллы и фильтры
        │       └── ScoreInputFilter.java       ввод только 0–100
        └── res/
            ├── layout/   activity_main, activity_results, activity_program_detail,
            │             activity_compare, activity_favorites,
            │             item_program, item_favorite, item_load_more
            ├── values/   strings.xml (все тексты), colors.xml, dimens.xml, themes.xml
            ├── color/    chip_bg, chip_stroke, button_text (селекторы состояний)
            ├── drawable/ фоны карточек и бейджей, иконки (поиск, профиль, назад, сердце), иконка приложения
            ├── drawable-anydpi-v26/ic_launcher.xml   адаптивная иконка
            └── menu/menu_profile.xml  меню иконки профиля
```

### Правило шанса (сумма трёх баллов против проходного)

- **Высокий** — сумма выше проходного;
- **Средний** — не выше проходного, но отстаёт меньше чем на 10 баллов;
- **Низкий** — отстаёт на 10 баллов и больше.

Сортировка: высокий → средний → низкий, внутри группы направления с большим запасом баллов идут выше.

## 2. Как запустить

1. Установить Android Studio (последнюю стабильную версию).
2. **File → Open** → выбрать папку `PodborVuzov` (ту, где лежит `settings.gradle`).
3. Дождаться **Gradle Sync**: Студия сама скачает Gradle 8.11.1 и библиотеки. Нужен интернет,
   только при первой синхронизации. Если Студия предложит обновить Android Gradle Plugin,
   можно согласиться.
   - Если ругается на отсутствие SDK 36: **Tools → SDK Manager** → поставить галочку на Android 16 (API 36).
   - Если ругается на JDK: **Settings → Build Tools → Gradle → Gradle JDK** → выбрать встроенный `jbr-21`.
4. Создать эмулятор: **Device Manager → Create Device → Pixel 7 / Pixel 7a → образ API 34–36.
5. Нажать **Run ▶**.

- Версия базы 2: при обновлении старой установки база пересоздаётся без демо-избранного и демо-сравнения.
- Отступы и размеры собраны в `res/values/dimens.xml`, для планшетов отдельно в `res/values-sw600dp/dimens.xml`.
