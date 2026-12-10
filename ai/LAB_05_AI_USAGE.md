# AI usage disclosure — Lab 05

Codex був консультантом для аналізу методики, checkpoints, коду, тестів,
документації та CI. Не було вигадано шостого CSV-стовпця: persistence-модель
точно повторює п'ять полів варіанта 22. `done` відображається у `TaskStatus`,
а відновлення `taskKind` із формату без відповідного стовпця не заявляється.

Студент має перевірити код, запустити Maven/JAR за потреби та пояснити
generics, reflection, CSV-екранування, checked exception cause і round-trip.
