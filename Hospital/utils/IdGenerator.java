package utils;

import java.util.UUID;

/** Creates short unique ids such as CON-3F9A12BC or RX-77AB01EF. */
public final class IdGenerator {

    private IdGenerator() {
    }

    public static String next(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }
}
