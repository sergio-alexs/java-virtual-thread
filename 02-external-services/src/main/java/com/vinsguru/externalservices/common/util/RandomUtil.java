package com.vinsguru.externalservices.common.util;

import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;

public class RandomUtil {
    public static int intValue(int min, int max) {
        return ThreadLocalRandom.current().nextInt(min, max);
    }

    public static double doubleValue(int min, int max) {
        return Math.floor(ThreadLocalRandom.current().nextDouble((double)min, (double)max) * (double)100.0F) / (double)100.0F;
    }

    public static LocalDate date(int max) {
        return LocalDate.now().plusDays((long)intValue(1, max));
    }

    public static void sleep(int millis) {
        try {
            Thread.sleep((long)millis);
        } catch (Exception var2) {
        }

    }
}
