# Test Task Rostelecom

Автотесты для мобильных приложений (Alchemy и VK Video) с использованием Appium.

# Стек: Appium, Java 22, Selenide, Android Studio (Android 11 / api 30), Maven.

# Как запустить
1.  Запустите эмулятор Android (Android Studio) (Tools → AVD Manager → Запустить эмулятор (Pixel 4 API 30))
2.  Запустите Appium Server (appium --address 127.0.0.1 --port 4723)
3.  Установите тестируемые приложения (DropBox https://www.dropbox.com/scl/fo/ho8aip8ydsu35uh1o3qaf/AOH-_fvdHdTCyKux4zhiwF8?rlkey=wf289shblkj0l52xsavvghww6&st=8vgug8ly&dl=0)
4.  Запуск тестов (mvn clean test)
    Тестовые сценарии

5. Alchemy Test:
1.  Открытие приложения

2.  Play

3.  Лампа

4.  Claim 2 hints (т.к. реклама не находилась и не работала в эмуляторе)

5.  Проверка Hits 4 = 4

6.  Выход на рабочий стол
    
    VK Video Test:
1. Открытие приложения

2. Пропуск авторизации

3. Выбор видео

4. Проверка воспроизведения

    
 