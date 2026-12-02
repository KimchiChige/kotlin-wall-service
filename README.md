# Kotlin Wall Service: Nullable и вложения

Продолжение учебного проекта с постами. Решены обе задачи: nullable-свойства и пять типов вложений.

## Требования

- JDK 17.
- Интернет при первом запуске: Gradle Wrapper скачивает Gradle и зависимости.
- Устанавливать Gradle отдельно не нужно.

## Запуск тестов

В терминале VS Code, открытом в корне проекта:

Windows PowerShell:

```powershell
.\gradlew.bat clean test
```

Linux / macOS:

```bash
bash ./gradlew clean test
```

HTML-отчёт Gradle создаётся в `build/reports/tests/test/index.html`.
При push в `main` и при Pull Request в `main` тесты запускаются также в GitHub Actions.

## Задача 1: Nullable

В `Post` могут отсутствовать:

- `createdBy: Int?` — автор, создавший запись;
- `replyOwnerId: Int?` и `replyPostId: Int?` — данные записи, на которую отвечают;
- `copyright: String?` — источник;
- `signerId: Int?` — подпись автора.

Значение по умолчанию — `null`, а не условный `0` или пустая строка. Обязательные данные и счётчики остаются non-null.

## Задача 2: Attachments

`Post.attachments` — массив `Array<Attachment>`, по умолчанию пустой.
Интерфейс `Attachment` объявляет `val type: String`.
Тип задаётся в теле каждого наследника и не передаётся в конструктор, поэтому нельзя случайно создать фото с типом `video`.

| Вложение | Отдельная модель данных | type |
| --- | --- | --- |
| `PhotoAttachment` | `Photo` | `photo` |
| `VideoAttachment` | `Video` | `video` |
| `AudioAttachment` | `Audio` | `audio` |
| `DocumentAttachment` | `Document` | `doc` |
| `LinkAttachment` | `Link` | `link` |

У разных вложений разные данные: например, у видео есть продолжительность, у документа — размер и расширение. JSON-парсер для задания не требуется.

Пример:

```kotlin
val post = Post(
    text = "Пост с вложениями",
    copyright = null,
    attachments = arrayOf(
        PhotoAttachment(
            Photo(1, 1, "https://example.com/small.jpg", "https://example.com/photo.jpg")
        ),
        VideoAttachment(Video(2, 1, "Видео", 30))
    )
)
val added = WallService.add(post)
val updated = WallService.update(added.copy(text = "Новый текст"))
```

## WallService

- Хранит записи во внутреннем массиве `Array<Post>`.
- `add(post)` создаёт копию с новым уникальным ID и возвращает сохранённый пост.
- `update(post)` ищет запись по ID и заменяет её; возвращает `true`, если запись найдена, иначе `false`.
- `getById(id)` возвращает сохранённую запись либо `null`.
- `clear()` очищает записи и сбрасывает ID; используется для независимости тестов.

Существующая семантика `update` сохранена: заменяется переданный пост целиком, включая переданные поля. Для изменения отдельных полей используется `copy`.

## Автотесты

Проверяются уникальные ID, неизменность исходного поста, успешное и неуспешное обновление, nullable-поля и переходы `null ↔ значение`, независимость записей и очистка сервиса.

Для вложений проверяются все пять значений `type`, специфичные данные, пустой массив по умолчанию, сохранение смешанного массива, замена и удаление вложений, а также сохранение вложений при изменении текста.

Особенность Kotlin: массивы в data-классах сравниваются по ссылке. Поэтому содержимое `attachments` в тестах сравнивается через `assertContentEquals`.
