# Шахматы для Android

Android-приложение «Шахматы» на Kotlin.

## Автоматическая сборка на GitHub (без Android Studio)

1. Создай пустой репозиторий GitHub.
2. Загрузи в него содержимое этого архива целиком — папки `.github` и `app` тоже.
3. Открой вкладку **Actions** репозитория.
4. Выбери workflow **Build Android APK** и нажми **Run workflow**.  
   Сборка также запускается автоматически после каждого push в ветку `main`.
5. Дождись зелёной галочки у запуска workflow.
6. Открой завершённый запуск и скачай **Chess-debug-APK** внизу страницы в разделе **Artifacts**.
7. Распакуй скачанный ZIP — внутри будет `app-debug.apk`.

## Загрузка через Git

В терминале открой папку проекта и выполни:

```bash
git init
git branch -M main
git add .
git commit -m "Initial chess app"
git remote add origin <URL_ТВОЕГО_GITHUB_РЕПОЗИТОРИЯ>
git push -u origin main
```

Вместо `<URL_ТВОЕГО_GITHUB_РЕПОЗИТОРИЯ>` вставь адрес пустого репозитория, который GitHub показывает в разделе Quick setup.

## Сборка локально

Нужны Android Studio и Android SDK. Открой папку проекта и запусти:

```bash
gradle assembleDebug
```

APK появится здесь:

`app/build/outputs/apk/debug/app-debug.apk`

## Важно

- Для GitHub Actions используется Gradle 7.5.1 и Java 17.
- APK собирается в режиме Debug.
- Это тестовая сборка; для публикации в Google Play потребуется отдельная Release-сборка с подписью.
