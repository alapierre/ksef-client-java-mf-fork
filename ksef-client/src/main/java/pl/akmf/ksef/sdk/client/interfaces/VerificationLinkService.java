package pl.akmf.ksef.sdk.client.interfaces;

import pl.akmf.ksef.sdk.client.model.qrcode.ContextIdentifierType;

import java.security.PrivateKey;
import java.time.LocalDate;

public interface VerificationLinkService {

    /**
     * Buduje link do weryfikacji faktury w systemie KSeF.
     *
     * @param nip NIP sprzedawcy podany na fakturze.
     * @param issueDate Data wystawienia faktury.
     * @param invoiceHash Skrót SHA-256 pliku XML faktury zakodowany w Base64.
     * @return Adres weryfikacyjny faktury do umieszczenia w kodzie QR.
     */
    String buildInvoiceVerificationUrl(String nip, LocalDate issueDate, String invoiceHash);

    /**
     * Buduje podpisany link do weryfikacji certyfikatu wystawcy faktury offline.
     *
     * @param sellerNip NIP sprzedawcy podany na fakturze.
     * @param contextIdentifierType Typ identyfikatora kontekstu wystawcy.
     * @param contextIdentifierValue Wartość identyfikatora tego kontekstu.
     * @param certificateSerial Numer seryjny certyfikatu KSeF wystawcy w zapisie szesnastkowym.
     * @param invoiceHash Skrót SHA-256 pliku XML faktury zakodowany w Base64.
     * @param privateKey Klucz prywatny RSA lub EC odpowiadający certyfikatowi wystawcy.
     * @return Podpisany adres weryfikacyjny certyfikatu do umieszczenia w kodzie QR.
     */
    String buildCertificateVerificationUrl(String sellerNip, ContextIdentifierType contextIdentifierType, String contextIdentifierValue, String certificateSerial, String invoiceHash, PrivateKey privateKey);
}
