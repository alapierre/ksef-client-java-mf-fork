package io.alapierre.ksef.batch.model;

/**
 * Faktura przekazana do przygotowania paczki wsadowej.
 *
 * @param id Identyfikator faktury w systemie wywołującym.
 * @param fileName Nazwa pliku XML w archiwum ZIP.
 * @param content Bajty pliku XML faktury.
 * @param hash Skrót faktury przekazany przez źródło danych.
 * @author Adrian Lapierre {@literal al@alapierre.io}
 * Copyrights by original author 26.11.2025
 */
public record InvoiceItem(
        String id,
        String fileName,
        byte[] content,
        String hash
) {
}
