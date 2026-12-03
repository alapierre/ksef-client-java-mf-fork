package io.alapierre.ksef.batch.model;

import java.nio.file.Path;

/**
 * Metadane zaszyfrowanej części paczki.
 *
 * @param index Numer porządkowy części, liczony od 1.
 * @param cipherPath Ścieżka do pliku z zaszyfrowaną częścią.
 * @param cipherSize Rozmiar zaszyfrowanej części w bajtach.
 * @param cipherHash Skrót SHA-256 zaszyfrowanej części zakodowany w Base64.
 * @author Adrian Lapierre {@literal al@alapierre.io}
 * Copyrights by original author 26.11.2025
 */
public record BatchPartInfo(
        int index,
        Path cipherPath,
        long cipherSize,
        String cipherHash
) {
}
