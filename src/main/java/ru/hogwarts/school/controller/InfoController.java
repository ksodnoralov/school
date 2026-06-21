package ru.hogwarts.school.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.stream.Stream;

@RestController
@RequestMapping("/info")
public class InfoController {

    private static final Logger logger = LoggerFactory.getLogger(InfoController.class);

    @Value("${server.port}")
    private int serverPort;

    @GetMapping("/port")
    public int getServerPort() {
        logger.info("Was invoked method for get server port");
        logger.debug("Current server port: {}", serverPort);
        return serverPort;
    }

    @GetMapping("/sum")
    public int getParallelSum() {
        logger.info("Was invoked method for get parallel sum");

        long startTime = System.currentTimeMillis();

        // ✅ Используем parallel() для ускорения вычислений
        int sum = Stream.iterate(1, a -> a + 1)
                .limit(1_000_000)
                .parallel()
                .reduce(0, Integer::sum);

        long endTime = System.currentTimeMillis();
        logger.info("Sum calculated in {} ms", endTime - startTime);
        logger.debug("Sum result: {}", sum);

        return sum;
    }

}
