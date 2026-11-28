# java-bitmap-intersection-bench

[![Build](https://github.com/sproshchaev/java-bitmap-intersection-bench/actions/workflows/check.yml/badge.svg)](https://github.com/sproshchaev/java-bitmap-intersection-bench/actions/workflows/check.yml)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

**Сергей Прощаев**

[![Website](https://img.shields.io/badge/prosoft.pages.dev-blue?logo=googlechrome&logoColor=white)](https://prosoft.pages.dev)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-sproshchaev-0A66C2)](https://www.linkedin.com/in/sproshchaev/)
[![Habr](https://img.shields.io/badge/Habr-sproshchaev-65A3BE?logo=habr&logoColor=white)](https://habr.com/ru/users/sproshchaev/)

---

## 1. Что это

Сравнение `BitSet`, `RoaringBitmap` и отсортированного `int[]` при пересечении множеств.
Число ID одинаковое, меняется их распределение.
Стенд к [статье на Хабре](https://habr.com/ru/companies/otus/articles/1101928/).

## Оглавление

- [Что внутри](#2-что-внутри)
- [Требования](#3-требования)
- [Быстрый старт](#4-быстрый-старт)
- [Использование](#5-использование)
- [Ограничения](#6-ограничения)
- [Лицензия](#7-лицензия)
- [Полезные ссылки](#8-полезные-ссылки)

## 2. Что внутри

- `Input.java` генерирует одинаковые пары входов для всех представлений.
- `IntersectionBench.java` измеряет построение результата пересечения.
- `Report.java` проверяет значения результата и измеряет память входов.
- `expected.txt` содержит эталон проверки, независимый от машины.

## 3. Требования

JDK 25, Maven 3.9, Bash. Maven при первом запуске загружает зависимости из Maven Central.

## 4. Быстрый старт

```bash
./run.sh
```

Скрипт проверит полное совпадение результатов, сверит вывод с эталоном и напечатает размер
одного входного множества в байтах. Память измеряется через JOL с Java agent.

## 5. Использование

Для полного замера времени после быстрого старта:

```bash
java -jar target/benchmarks.jar -rf csv -rff target/intersection.csv -foe true
```

В каждой паре по 65 536 ID на вход, из них 32 768 общих. В `PACKED` объединение заполняет диапазон
с нуля, в `SHIFTED` тот же диапазон целиком смещен. В `SCATTERED` объединение растянуто от нуля
до того же максимального ID, что в `SHIFTED`. При смене сценария относительный порядок
элементов и принадлежность каждому из двух множеств сохраняются.
Шаблон принадлежности повторяется блоками по 64 позиции. Это синтетические данные.

JMH измеряет время получения нового результата в собственном формате каждого представления.
У `BitSet` в замер входит клонирование с последующим `and`, у массива выделяется буфер
по размеру меньшего входа и результат укорачивается до числа совпадений.

## 6. Ограничения

Размер объектов указан для данного запуска JVM и включает достижимые Java-объекты одного входа.
Он не измеряет размер файла, пиковую память процесса или аллокации при пересечении.
Время зависит от железа, JVM и формы данных. В замер времени не входят генерация входов
и их построение. У `RoaringBitmap` входы подготовлены с `runOptimize()` и `trim()`.

## 7. Лицензия

[MIT](LICENSE).

## 8. Полезные ссылки

- [Статья на Хабре](https://habr.com/ru/companies/otus/articles/1101928/)
- [RoaringBitmap](https://github.com/RoaringBitmap/RoaringBitmap/tree/1.3.0)
- [JMH](https://github.com/openjdk/jmh)
- [JOL](https://github.com/openjdk/jol)
