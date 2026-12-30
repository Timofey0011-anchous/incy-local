# INCY Local

Приватный монорепозиторий локальных модификаций VPN-клиента INCY. Поддерживаются Android 4.0.9 (416, ARMv7/ARM64, API 24+) и Windows 3.9.13 Local 1 (x64, Setup и portable). Основные дополнения — раздел «Серверы VLESS» с PIN, профиль RoscomVPN, фиксированные суточные обновления и сортировка по имени.

На Android и Windows карточки VPN и раскрытые списки не показывают описание и объявление провайдера. Повторный импорт не нужен.

## Быстрый старт

Для новой сессии прочитать [AGENTS.md](AGENTS.md), [карту проекта](PROJECT_CONTEXT.md) и начало [истории](CHANGELOG.md). Каталоги `android/` и `windows/` содержат исходники локальных изменений и тесты. В `shared/` лежат общие стартовые геобазы, в `coretest/` — автономная проверка Xray.

Нужны Windows x64, PowerShell 7.4+, Git, JDK 25 с javac и jar. Для Windows нужны 7z в PATH и csc .NET Framework 4 x64. Для Android установите SDK Platform 37.0, Build Tools 37.0.0 и Platform Tools. ANDROID_HOME должен указывать на SDK. Для подписи INCY_SIGNING_DIR должен указывать на **внешний** каталог прежней пары incymod.p12 и incymod.dpapi под той же учётной записью Windows. Без неё доступны подготовка и компиляция до unsigned.apk, выпуск обновления невозможен.

~~~powershell
# Из корня свежего клона. Можно выбрать только одну платформу.
./prepare.ps1 -Platform all
./windows/build-windows.ps1 -SetupOnly
./windows/test-windows.ps1
./android/build-android.ps1
~~~

Подготовка скачивает оригинальные релизы и зависимости в игнорируемый каталог `.cache/`, проверяет SHA-256 и создаёт рабочие деревья. При отсутствии сети можно заранее заполнить кэш файлами из списка в prepare.ps1. Параметры платформы — android, windows или all. Для повторной подготовки используйте свежий клон. Для обычных изменений Java и overlay достаточно повторной сборки.

С ключом `-SetupOnly` в outputs попадает только установщик. Для дополнительного ZIP запустите сборку без ключа.

Каждая сборка запрашивает четырёхзначный PIN со скрытым вводом. Для совместимости введите прежнее значение на обеих платформах. Для автоматизации поддерживается переменная процесса INCY_LOCAL_PIN из локального хранилища секретов. Не передавайте её в аргументах команд. Сборочные каталоги и пакеты содержат производные PIN, держите их вне Git.

## Установка и запуск

В Windows при включении TUN из обычной установки INCY Local или ZIP подтвердите запрос UAC для `app\resources\bin\incy-worker.exe` из своей копии клиента. Службу другой установки INCY удалять или отключать не требуется.

В `outputs/` выберите APK, Setup или архив Windows. На Android установите APK на выделенное устройство с разрешённой отладкой. На Windows перед обновлением закройте клиент через трей. В Setup выберите прежнюю папку INCY Local. При обновлении известных сборок 3.9.12 установщик сохраняет config и оставляет резервные копии app.previous и incy.exe.previous. При обновлении с первого Setup 3.9.13 заменяется только JAR с сохранением прежнего файла. Для запуска откройте incy.exe. Добавьте подписку или ключ, выберите сервер и подтвердите системный запрос VPN. Полная блокировка вне VPN на Android требует отдельной настройки ОС.

~~~powershell
$serial = Read-Host 'ADB serial тестового устройства'
& "$env:ANDROID_HOME/platform-tools/adb.exe" -s $serial install -r outputs/INCY-Local-4.0.9-Final.apk
./android/test-android.ps1 -Serial $serial
~~~

Для проверки обновления Windows заранее задайте INCY_PREVIOUS_ZIP с абсолютным путём к доверенной прошлой portable-сборке. Без неё Setup тестирует переустановку текущего выпуска. Для отдельного теста ядра нужны Node.js 24 и Xray для Windows в PATH или абсолютный путь в XRAY_EXE. Из каталога coretest выполните `node finaltest.cjs`.

## Происхождение

База — [INCY Android 4.0.9](https://github.com/INCY-DEV/incy-platforms/releases/tag/android-v4.0.9) и [Desktop 3.9.13](https://github.com/INCY-DEV/incy-platforms/releases/tag/desktop-v3.9.13). Полные исходники оригинального приложения и встроенного ядра в этих материалах отсутствуют. Исходные уведомления поставок остаются при восстановлении. Для ZXing сохранена [лицензия](windows/LICENSE-ZXing.txt). ASM 9.9 используется как инструмент сборки. Геоданные — [GeoIP](https://github.com/hydraponique/roscomvpn-geoip) и [GeoSite](https://github.com/hydraponique/roscomvpn-geosite) из профиля RoscomVPN. Права на сторонние компоненты остаются у их владельцев. Разрешение на публичное распространение не установлено.
