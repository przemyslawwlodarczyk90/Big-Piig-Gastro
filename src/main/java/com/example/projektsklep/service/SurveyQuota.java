package com.example.projektsklep.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Dzienny limit platnych wywolan AI. Licznik jest w pamieci: wystarcza przy jednej
 * instancji aplikacji, a restart jedynie go zeruje. Budzet u dostawcy jest drugim bezpiecznikiem.
 */
@Component
public class SurveyQuota {

    private final int perUserLimit;
    private final int globalLimit;
    private final Clock clock;
    private final Map<String, Integer> usedByUser = new HashMap<>();
    private LocalDate day;
    private int usedGlobally;

    @Autowired
    public SurveyQuota(@Value("${app.ai.daily-limit-per-user:5}") int perUserLimit,
                       @Value("${app.ai.daily-limit-global:50}") int globalLimit) {
        this(perUserLimit, globalLimit, Clock.systemDefaultZone());
    }

    SurveyQuota(int perUserLimit, int globalLimit, Clock clock) {
        this.perUserLimit = perUserLimit;
        this.globalLimit = globalLimit;
        this.clock = clock;
    }

    public synchronized boolean tryAcquire(String user) {
        LocalDate today = LocalDate.now(clock);
        if (!today.equals(day)) {
            day = today;
            usedByUser.clear();
            usedGlobally = 0;
        }
        if (usedGlobally >= globalLimit || usedByUser.getOrDefault(user, 0) >= perUserLimit) {
            return false;
        }
        usedGlobally++;
        usedByUser.merge(user, 1, Integer::sum);
        return true;
    }
}
