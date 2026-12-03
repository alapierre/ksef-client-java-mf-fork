package io.alapierre.ksef.batch.model;

import java.nio.file.Path;
import java.util.Base64;
import java.util.List;

/**
 * Pliki i metadane przygotowane do wysyłki wsadowej.
 *
 * @param zipPath Ścieżka do niezaszyfrowanego ZIP lub {@code null}, jeśli plik nie został zachowany.
 * @param zipSize Rozmiar archiwum ZIP w bajtach przed szyfrowaniem.
 * @param zipHash Skrót SHA-256 archiwum ZIP przed szyfrowaniem, zakodowany w Base64.
 * @param parts Metadane zaszyfrowanych części w kolejności wysyłki.
 * @param invoiceHashes Nazwy i skróty plików faktur w archiwum.
 * @param iv Bajty wektora inicjalizującego użytego do szyfrowania części.
 * @param encryptedCipherKey Klucz AES zaszyfrowany kluczem publicznym KSeF i zakodowany w Base64.
 * @author Adrian Lapierre {@literal al@alapierre.io}
 * Copyrights by original author 26.11.2025
 */
public record BatchResult(
        Path zipPath,
        long zipSize,
        String zipHash,
        List<BatchPartInfo> parts,
        List<InvoiceHash> invoiceHashes,

        byte[] iv,
        String encryptedCipherKey
) {

    public String encodedIv() {
        return Base64.getEncoder().encodeToString(iv);
    }

}
