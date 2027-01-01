package pl.akmf.ksef.sdk.api;

import org.junit.Test;
import pl.akmf.ksef.sdk.system.headerobservation.ResponseHeaderCaptureHandler;

import java.net.URI;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.Assert.*;

public class ResponseHeaderBufferTest {
    private static final HttpRequest REQUEST = HttpRequest.newBuilder(URI.create("https://example.invalid/test")).build();

    private static void capture(ResponseHeaderCaptureHandler buffer, int sequence) {
        var headers = HttpHeaders.of(Map.of("X-Test", List.of(Integer.toString(sequence))), (k, v) -> true);
        buffer.capture(REQUEST, headers);
    }

    @Test
    public void defaultLimitEvictsOldestAndZeroDisablesLimit() {
        assertThrows(IllegalArgumentException.class, () -> new ResponseHeaderCaptureHandler(-1));
        var limited = new ResponseHeaderCaptureHandler();
        var unlimited = new ResponseHeaderCaptureHandler(0);
        limited.subscribe("x-test");
        unlimited.subscribe("x-test");
        for (int i = 0; i <= 10_000; i++) {
            capture(limited, i);
            capture(unlimited, i);
        }
        assertEquals(10_000, limited.size());
        assertEquals(List.of("1"), limited.getCaptured().values().iterator().next().get("x-test"));
        assertEquals(10_001, unlimited.size());
        assertEquals(0, unlimited.getEvictedCount());
        limited.clear();
        assertEquals(0, limited.size());
        assertEquals(1, limited.getEvictedCount());
    }

    @Test(timeout = 15000)
    public void concurrentDrainsAndEvictionsAccountForEveryResponseExactlyOnce() throws Exception {
        var buffer = new ResponseHeaderCaptureHandler(16);
        buffer.subscribe("x-test");
        var start = new CountDownLatch(1);
        var drained = new HashSet<String>();
        try (var pool = Executors.newFixedThreadPool(5)) {
            var writers = new ArrayList<Future<?>>();
            for (int writer = 0; writer < 4; writer++) {
                int offset = writer * 500;
                writers.add(pool.submit(() -> {
                    start.await();
                    for (int i = 0; i < 500; i++) {
                        capture(buffer, offset + i);
                        assertTrue(buffer.size() <= 16);
                    }
                    return null;
                }));
            }
            start.countDown();
            while (writers.stream().anyMatch(writer -> !writer.isDone())) {
                buffer.getAndClear().values().forEach(entry -> assertTrue(drained.add(entry.get("x-test").getFirst())));
                Thread.yield();
            }
            for (var writer : writers) writer.get();
        }
        buffer.getAndClear().values().forEach(entry -> assertTrue(drained.add(entry.get("x-test").getFirst())));
        assertEquals(2000L, drained.size() + buffer.getEvictedCount());
        assertEquals(0, buffer.size());
    }
}
