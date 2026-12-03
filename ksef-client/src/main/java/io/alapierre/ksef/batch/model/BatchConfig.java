package io.alapierre.ksef.batch.model;

import java.nio.file.Path;

/**
 * Ustawienia przygotowania paczki wsadowej.
 *
 * @param outputDir Katalog zapisu zaszyfrowanych części.
 * @param maxPartSize Maksymalny rozmiar części ZIP w bajtach przed szyfrowaniem.
 * @param cleanup Czy usunąć tymczasowy, niezaszyfrowany plik ZIP po przetworzeniu.
 * @author Adrian Lapierre {@literal al@alapierre.io}
 * Copyrights by original author 26.11.2025
 */
public record BatchConfig(
        Path outputDir,
        int maxPartSize,
        boolean cleanup
) {
}
