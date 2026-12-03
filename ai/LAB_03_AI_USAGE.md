# Використання AI / Codex — Lab 03

Codex використовувався як асистент у межах контрольованих checkpoint-ів: для аналізу
методики, проєктування ієрархії, реалізації погоджених малих кроків, написання focused tests,
документації та аналізу реальних результатів Maven/SpotBugs.

Студент погодив модель `ProjectTask` / `DevelopmentTask` / `TestingTask`, mapping legacy
five-field CSV до `DevelopmentTask`, додаткове поле `taskKind` і формули priority score.
Після реального Windows `verify` Codex виправив знайдений SpotBugs
`CT_CONSTRUCTOR_THROW` переносом спільної validation до аргументу `super(...)`; SpotBugs не
вимикався і suppression не використовувався.

Студент сам виконав команди на Windows та надав оригінальні screenshots. Він відповідає за
розуміння і пояснення коду, поліморфізму, equality/hashCode, тестів і GitHub workflow.
