package pl.akmf.ksef.sdk.system.headerobservation;

import java.net.URI;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ResponseHeaderCaptureHandler {

    public static final int DEFAULT_MAX_ENTRIES = 10_000;

    private final int maxEntries;
    private long evictedCount;
    private final Set<String> subscribedHeaders = ConcurrentHashMap.newKeySet();

    // Access under this handler's monitor so getAndClear can hand off the entire map.
    private LinkedHashMap<String, Map<String, List<String>>> store = new LinkedHashMap<>();

    public ResponseHeaderCaptureHandler() {
        this(DEFAULT_MAX_ENTRIES);
    }

    /** Zero disables the limit. A positive limit retains the newest entries. */
    public ResponseHeaderCaptureHandler(int maxEntries) {
        if (maxEntries < 0) {
            throw new IllegalArgumentException("maxEntries must be non-negative");
        }
        this.maxEntries = maxEntries;
    }

    public synchronized int size() {
        return store.size();
    }

    /** Total number of entries evicted since construction, including across buffer drains. */
    public synchronized long getEvictedCount() {
        return evictedCount;
    }

    public void subscribe(String header) {
        subscribedHeaders.add(header.toLowerCase(Locale.ROOT));
    }

    public void unsubscribe(String header) {
        subscribedHeaders.remove(header.toLowerCase(Locale.ROOT));
    }

    public void capture(HttpRequest request, HttpHeaders headers) {
        if (subscribedHeaders.isEmpty()) return;

        String requestKey = buildRequestKey(request);
        Map<String, List<String>> captured = new HashMap<>();

        for (String h : subscribedHeaders) {

            List<String> headerValues = headers.allValues(h);
            if (!headerValues.isEmpty()) {
                captured.put(h, List.copyOf(headerValues));
            }
        }

        if (!captured.isEmpty()) {
            synchronized (this) {
                store.put(requestKey, Map.copyOf(captured));
                if (maxEntries > 0 && store.size() > maxEntries) {
                    store.pollFirstEntry();
                    evictedCount++;
                }
            }
        }
    }

    /**
     * Returns a snapshot of the current entries. To consume entries while requests are
     * in flight, use {@link #getAndClear()}.
     */
    public synchronized Map<String, Map<String, List<String>>> getCaptured() {
        return new LinkedHashMap<>(store);
    }

    /**
     * Atomically removes and returns all current entries. Entries captured after the handoff
     * are available to the next caller.
     */
    public synchronized Map<String, Map<String, List<String>>> getAndClear() {
        var entries = store;
        store = new LinkedHashMap<>();
        return entries;
    }

    /** Discards all current entries. */
    public synchronized void clear() {
        store.clear();
    }

    private String buildRequestKey(HttpRequest request) {
        URI uri = request.uri();
        return request.method() + " " + uri.getPath()
                + (uri.getQuery() != null ? "?" + uri.getQuery() : "")
                + " :: " + UUID.randomUUID();
    }
}
