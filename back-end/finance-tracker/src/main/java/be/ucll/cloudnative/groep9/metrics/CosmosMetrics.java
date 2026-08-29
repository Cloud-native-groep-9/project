package be.ucll.cloudnative.groep9.metrics;

import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.DoubleAdder;

public final class CosmosMetrics {
    private static final AtomicLong OPERATIONS = new AtomicLong();
    private static final DoubleAdder REQUEST_UNITS = new DoubleAdder();
    private static final AtomicLong REPOSITORY_CALLS = new AtomicLong();

    public static void record(double requestCharge) {
        OPERATIONS.incrementAndGet();
        REQUEST_UNITS.add(requestCharge);
    }

    public static long getOperations() {
        return OPERATIONS.get();
    }

    public static double getRequestUnits() {
        return REQUEST_UNITS.sum();
    }

    public static void recordCall(){
        REPOSITORY_CALLS.incrementAndGet();
    }

    public static long getRepositoryCalls(){
        return REPOSITORY_CALLS.get();
    }
}
