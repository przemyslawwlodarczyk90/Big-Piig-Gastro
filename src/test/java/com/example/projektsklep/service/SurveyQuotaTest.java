package com.example.projektsklep.service;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class SurveyQuotaTest {

    private static Clock day(String date) {
        return Clock.fixed(Instant.parse(date + "T12:00:00Z"), ZoneOffset.UTC);
    }

    @Test
    void limitsEachUserAndTheWholeApplicationPerDay() {
        var quota = new SurveyQuota(2, 3, day("2026-01-01"));
        assertTrue(quota.tryAcquire("a"));
        assertTrue(quota.tryAcquire("a"));
        assertFalse(quota.tryAcquire("a"), "limit uzytkownika");
        assertTrue(quota.tryAcquire("b"));
        assertFalse(quota.tryAcquire("c"), "limit globalny");
    }

    @Test
    void countersResetOnTheNextDay() {
        var clock = new java.util.concurrent.atomic.AtomicReference<>(day("2026-01-01"));
        var quota = new SurveyQuota(1, 1, new Clock() {
            @Override public java.time.ZoneId getZone() { return ZoneOffset.UTC; }
            @Override public Clock withZone(java.time.ZoneId zone) { return this; }
            @Override public Instant instant() { return clock.get().instant(); }
        });
        assertTrue(quota.tryAcquire("a"));
        assertFalse(quota.tryAcquire("a"));
        clock.set(day("2026-01-02"));
        assertTrue(quota.tryAcquire("a"));
    }
}
