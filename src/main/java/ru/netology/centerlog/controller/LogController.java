package ru.netology.centerlog.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Контроллер для целевого действия: генерация логов по запросу.
 * GET /generate?count=N создаёт N записей в логе (для проверки записи в файл и отображения в Kibana).
 */
@RestController
public class LogController {

    private static final Logger log = LoggerFactory.getLogger(LogController.class);

    @GetMapping("/generate")
    public ResponseEntity<String> generate(@RequestParam(name = "count", defaultValue = "10") int count) {
        log.info("Получен запрос на генерацию логов, count={}", count);
        for (int i = 0; i < count; i++) {
            log.info("Запись лога #{}", i + 1);
        }
        log.info("Генерация логов завершена, всего записей: {}", count);
        return ResponseEntity.ok("Success! Создано записей в логе: " + count);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        log.info("Проверка состояния приложения");
        return ResponseEntity.ok("OK");
    }
}
