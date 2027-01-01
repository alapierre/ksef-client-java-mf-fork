package pl.akmf.ksef.sdk.system.headerobservation;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

// Konfiguruje, które nagłówki odpowiedzi HTTP mają być zgłaszane przez ResponseHeaderCaptureHandler
// Domyślnie wyłączona.
@Getter
@Setter
public class ResponseHeaderObservationOptions {

    // Włącza obserwację nagłówków odpowiedzi. Domyślnie wyłączone.
    public boolean enabled = false;

    // Nazwy nagłówków odpowiedzi, o których zgłaszane będą zdarzenia. Porównanie bez uwzględniania
    // wielkości liter. Domyślnie zawiera nagłówki ostrzeżeń systemowych API KSeF; można dodać
    // kolejne bez zmian w kodzie klienta. np. w application.yaml
    public Set<String> headerNames = new HashSet<>(Collections.singleton("X-System-Warning"));

    /** Maksymalna liczba zapamiętanych odpowiedzi. Zero wyłącza limit. */
    @Setter(AccessLevel.NONE)
    public int maxCapturedEntries = ResponseHeaderCaptureHandler.DEFAULT_MAX_ENTRIES;

    public void setMaxCapturedEntries(int maxCapturedEntries) {
        if (maxCapturedEntries < 0) {
            throw new IllegalArgumentException("maxCapturedEntries must be non-negative");
        }
        this.maxCapturedEntries = maxCapturedEntries;
    }

    public ResponseHeaderObservationOptions() {
    }

    public ResponseHeaderObservationOptions(boolean enabled, Set<String> headerNames) {
        this.enabled = enabled;
        this.headerNames = headerNames;
    }
}
