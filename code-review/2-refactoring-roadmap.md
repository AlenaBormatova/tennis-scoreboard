# Роадмап рефакторинга по файлам

Это упорядоченный список файлов, которые следует исправлять в соответствии с замечаниями в комментариях. Рекомендую двигаться последовательно.

Файлы, не указанные в списке, можно исправлять в любом порядке.

### Шаг 1: Entity и слой доступа к данным

- `/entity/Player.java`
- `/entity/Match.java`
- `/dao/impl/PlayerDaoImpl.java`
- `/dao/MatchDao.java`
- `/dao/impl/MatchDaoImpl.java`

### Шаг 2: Доменные модели

- `/domain/GamePoint.java`
- `/domain/Game.java`
- `/domain/RegularGame.java`
- `/domain/TieBreak.java`
- `/domain/Match.java`
- `/domain/Set.java`

### Шаг 3: Сервисный слой

- `/service/PlayerService.java`
- `/service/OngoingMatchesService.java`
- `/service/FinishedMatchesService.java`

### Шаг 4: Контроллер

- `/controller/MatchController.java`

### Шаг 5: Конфигурация, мапперы, валидаторы, обработка исключений

- `/config/*`
- `/mapper/MatchScoreMapper.java`
- `/mapper/FinishedMatchMapper.java`
- `/exception/ApiExceptionHandler.java`
- `/exception/PlayerNotInMatchException.java`
- `/exception/MatchAlreadyOverException.java`

### Шаг 6: Тесты

- `/test/java/com/meow/domain/RegularGameTest.java`
- `/test/java/com/meow/domain/TieBreakTest.java`
- `/test/java/com/meow/domain/SetTest.java`
- `/test/java/com/meow/domain/MatchTest.java`
