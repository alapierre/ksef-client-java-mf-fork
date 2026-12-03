package io.alapierre.ksef.batch.model;

/**
 * Skrót faktury powiązany z wpisem w archiwum ZIP.
 *
 * @param fileName Nazwa pliku faktury w archiwum.
 * @param hash Skrót przekazany wraz z fakturą.
 * @author Adrian Lapierre {@literal al@alapierre.io}
 * Copyrights by original author 26.11.2025
 */
public record InvoiceHash(
        String fileName,
        String hash
) {
}
