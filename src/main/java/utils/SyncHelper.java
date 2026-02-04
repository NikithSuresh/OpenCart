package utils;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

public class SyncHelper {
    // Latch used by Scenario A to wait until B signals deletion
    public static final CountDownLatch itemDeletedLatch = new CountDownLatch(1);

    // B will put the deleted item price (string) here so A can optionally use it
    public static final AtomicReference<String> deletedItemPrice = new AtomicReference<>(null);
}