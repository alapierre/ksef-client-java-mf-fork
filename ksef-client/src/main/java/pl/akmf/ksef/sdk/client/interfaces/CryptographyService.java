package pl.akmf.ksef.sdk.client.interfaces;

import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.auth.EncryptedKsefToken;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateEnrollmentsInfoResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CsrResult;
import pl.akmf.ksef.sdk.client.model.certificate.publickey.PublicKeyCertificate;
import pl.akmf.ksef.sdk.client.model.session.EncryptionData;
import pl.akmf.ksef.sdk.client.model.session.EncryptionInfo;
import pl.akmf.ksef.sdk.client.model.session.FileMetadata;
import pl.akmf.ksef.sdk.system.KsefIntegrationMode;
import pl.akmf.ksef.sdk.system.SystemKSeFSDKException;

import java.io.InputStream;
import java.io.OutputStream;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.time.Instant;

public interface CryptographyService {
    /**
     * Przygotowuje dane szyfrowania sesji KSeF.
     *
     * @return Klucz AES, wektor inicjalizujący i dane zaszyfrowanego klucza do wniosku o otwarcie sesji.
     * @throws SystemKSeFSDKException jeśli nie uda się wygenerować danych sesji lub zaszyfrować klucza AES.
     */
    EncryptionData getEncryptionData() throws SystemKSeFSDKException;

    /** Pobiera aktualny certyfikat MF i ponownie szyfruje ten sam klucz AES, zachowując IV. */
    default EncryptionInfo refreshEncryptionInfo(EncryptionData data) throws ApiException {
        throw new UnsupportedOperationException("Session key rotation is not supported");
    }

    /**
     * Szyfruje token KSeF wraz ze znacznikiem czasu wyzwania przy użyciu RSA.
     *
     * @param ksefToken Token KSeF używany do uwierzytelnienia.
     * @param challengeTimestamp Znacznik czasu wyzwania uwierzytelniającego zwrócony przez KSeF.
     * @return Zaszyfrowane bajty tokena i znacznika czasu.
     * @throws SystemKSeFSDKException jeśli nie uda się odczytać klucza KSeF lub zaszyfrować danych.
     */
    @Deprecated
    byte[] encryptKsefTokenWithRSAUsingPublicKey(String ksefToken, Instant challengeTimestamp) throws SystemKSeFSDKException;

    /**
     * Szyfruje token KSeF wraz ze znacznikiem czasu wyzwania przy użyciu ECIES.
     *
     * @param ksefToken Token KSeF używany do uwierzytelnienia.
     * @param challengeTimestamp Znacznik czasu wyzwania uwierzytelniającego zwrócony przez KSeF.
     * @return Zaszyfrowane bajty tokena i znacznika czasu.
     * @throws SystemKSeFSDKException jeśli nie uda się odczytać klucza KSeF lub zaszyfrować danych.
     */
    @Deprecated
    byte[] encryptKsefTokenWithECDsaUsingPublicKey(String ksefToken, Instant challengeTimestamp) throws SystemKSeFSDKException;

    byte[] encryptKsefTokenUsingPublicKey(String ksefToken, Instant challengeTimestamp);

    /** Szyfruje token i zwraca identyfikator tego samego klucza, również podczas rotacji. */
    default EncryptedKsefToken encryptKsefTokenWithKeyId(String token, Instant timestamp) throws ApiException {
        return encryptKsefTokenWithKeyId(token, timestamp, false);
    }

    /**
     * Przy forceRefresh pobiera certyfikaty z KSeF przed szyfrowaniem, nawet gdy klucz jest nadal ważny.
     * Błąd pobrania certyfikatów jest przekazywany do wywołującego.
     */
    default EncryptedKsefToken encryptKsefTokenWithKeyId(String token, Instant timestamp,
                                                        boolean forceRefresh) throws ApiException {
        throw new UnsupportedOperationException("Token encryption with publicKeyId is not supported");
    }

    byte[] encryptUsingPublicKey(byte[] content);

    /**
     * Szyfruje dane kluczem publicznym KSeF przy użyciu RSA.
     *
     * @param content Bajty do zaszyfrowania.
     * @return Zaszyfrowane bajty.
     * @throws SystemKSeFSDKException jeśli nie uda się odczytać klucza KSeF lub zaszyfrować danych.
     */
    @Deprecated
    byte[] encryptWithRSAUsingPublicKey(byte[] content) throws SystemKSeFSDKException;

    /**
     * Szyfruje dane kluczem publicznym KSeF przy użyciu ECIES.
     *
     * @param content Bajty do zaszyfrowania.
     * @return Zaszyfrowane bajty.
     * @throws SystemKSeFSDKException jeśli nie uda się odczytać klucza KSeF lub zaszyfrować danych.
     */
    @Deprecated
    byte[] encryptWithECDsaUsingPublicKey(byte[] content) throws SystemKSeFSDKException;

    /**
     * Deszyfrowanie danych przy użyciu AES-256 w trybie CBC z PKCS7.
     *
     * @param encryptedPackagePart - Zaszyfrowany plik w formie tablicy bajtów.
     * @param cipherKey            - Klucz symetryczny
     * @param cipherIv             - Wektor inicjalizujący (IV) klucza symetrycznego
     * @return - Odszyfrowany plik w formie tablicy bajtów.
     */
    byte[] decryptBytesWithAes256(byte[] encryptedPackagePart, byte[] cipherKey, byte[] cipherIv);

    /**
     * Deszyfrowanie danych przy użyciu AES-256 w trybie CBC z PKCS7.
     *
     * @param encryptedPackagePart - Input stream - zaszyfrowany.
     * @param output               - Output stream - odszyfrowany.
     * @param cipherKey            - Klucz symetryczny.
     * @param cipherIv             - Wektor inicjalizujący (IV) klucza symetrycznego.
     */
    void decryptStreamBytesWithAes256(InputStream encryptedPackagePart, OutputStream output, byte[] cipherKey, byte[] cipherIv);

    /**
     * Szyfrowanie danych przy użyciu AES-256 w trybie CBC z PKCS7 paddingiem.
     *
     * @param content - Plik w formie byte array
     * @param key     - Klucz symetryczny
     * @param iv      - Wektor IV klucza symetrycznego
     * @return Zaszyfrowany plik w formie byte array
     * @throws SystemKSeFSDKException jeśli nie uda się zainicjalizować szyfru lub zaszyfrować danych.
     */
    byte[] encryptBytesWithAES256(byte[] content, byte[] key, byte[] iv) throws SystemKSeFSDKException;

    /**
     * @param input  - strumień wejściowy niezaszyfrowany
     * @param output - strumień wyjściowy zaszyfrowany
     * @param key    - Klucz symetryczny
     * @param iv     - Wektor IV klucza symetrycznego
     * @throws SystemKSeFSDKException jeśli nie uda się zainicjalizować szyfru lub przetworzyć strumienia.
     */
    void encryptStreamWithAES256(InputStream input, OutputStream output, byte[] key, byte[] iv) throws SystemKSeFSDKException;

    /**
     * Generuje parę kluczy RSA i podpisuje wniosek certyfikacyjny.
     *
     * @param certificateInfo Dane podmiotu pobrane z KSeF, w tym opcjonalny atrybut OU ograniczający kontekst certyfikatu.
     * @return Wniosek PKCS#10 i klucz prywatny PKCS#8, oba w postaci bajtów DER.
     * @throws SystemKSeFSDKException jeśli nie uda się wygenerować kluczy, podpisać lub zakodować wniosku.
     */
    CsrResult generateCsrWithRsa(CertificateEnrollmentsInfoResponse certificateInfo) throws SystemKSeFSDKException;

    /**
     * Generuje parę kluczy EC i podpisuje wniosek certyfikacyjny.
     *
     * @param certificateInfo Dane podmiotu pobrane z KSeF, w tym opcjonalny atrybut OU ograniczający kontekst certyfikatu.
     * @return Wniosek PKCS#10 i klucz prywatny PKCS#8, oba w postaci bajtów DER.
     * @throws SystemKSeFSDKException jeśli nie uda się wygenerować kluczy, podpisać lub zakodować wniosku.
     */
    CsrResult generateCsrWithEcdsa(CertificateEnrollmentsInfoResponse certificateInfo) throws SystemKSeFSDKException;

    /**
     * Zwraca metadane plik: rozmiar i hash SHA256.
     *
     * @param file - Plik w formie byte array
     * @return - FileMetadata
     * @throws SystemKSeFSDKException jeśli algorytm SHA-256 jest niedostępny.
     */
    FileMetadata getMetaData(byte[] file) throws SystemKSeFSDKException;

    /**
     * Zwraca metadane pliku: rozmiar i hash SHA256 dla strumienia bez buforowania całej zawartości w pamięci.
     *
     * @param inputStream - Strumień pliku.
     * @return - FileMetadata
     * @throws SystemKSeFSDKException jeśli nie uda się odczytać strumienia lub obliczyć skrótu SHA-256.
     */
    FileMetadata getMetaData(InputStream inputStream) throws SystemKSeFSDKException;

    /**
     * Odczytuje klucz publiczny z certyfikatu X.509.
     *
     * @param certificatePem Tekst certyfikatu w formacie PEM.
     * @return Klucz publiczny zawarty w certyfikacie.
     * @throws SystemKSeFSDKException jeśli nie uda się odczytać certyfikatu.
     */
    PublicKey parsePublicKeyFromCertificatePem(String certificatePem) throws SystemKSeFSDKException;

    /**
     * Odczytuje klucz prywatny RSA.
     *
     * @param privateKey Bajty DER niezaszyfrowanego klucza PKCS#8.
     * @return Klucz prywatny RSA.
     * @throws SystemKSeFSDKException jeśli nie uda się odtworzyć klucza z przekazanych danych.
     */
    PrivateKey parseRsaPrivateKeyFromPem(byte[] privateKey) throws SystemKSeFSDKException;

    /**
     * Odczytuje klucz prywatny EC.
     *
     * @param privateKey Bajty DER niezaszyfrowanego klucza PKCS#8.
     * @return Klucz prywatny EC.
     * @throws SystemKSeFSDKException jeśli nie uda się odtworzyć klucza z przekazanych danych.
     */
    PrivateKey parseEcdsaPrivateKeyFromPem(byte[] privateKey) throws SystemKSeFSDKException;

    /**
     * Odszyfrowuje klucz prywatny zapisany jako PKCS#8.
     *
     * @param pemBytes Bajty PEM z blokiem {@code ENCRYPTED PRIVATE KEY}.
     * @param password Hasło do odszyfrowania klucza.
     * @return Odszyfrowany klucz prywatny.
     * @throws SystemKSeFSDKException jeśli nie uda się odczytać lub odszyfrować klucza.
     * @throws IllegalArgumentException jeśli blok PEM nie zawiera zaszyfrowanego klucza PKCS#8.
     */
    PrivateKey parseEncryptedEcdsaPrivateKeyFromPem(byte[] pemBytes, char[] password);

    /**
     * Odczytuje certyfikat X.509 z tablicy bajtów.
     *
     * @param certBytes Dane zakodowanego certyfikatu X.509.
     * @return Odczytany certyfikat.
     * @throws CertificateException jeśli dane nie zawierają poprawnego certyfikatu X.509.
     */
    X509Certificate parseCertificateFromBytes(byte[] certBytes) throws CertificateException;

    /**
     * Odczytuje certyfikat X.509 z tekstu PEM.
     *
     * @param pem Treść certyfikatu zakodowana w Base64, opcjonalnie z nagłówkiem i stopką PEM.
     * @return Odczytany certyfikat.
     * @throws CertificateException jeśli zdekodowane dane nie zawierają poprawnego certyfikatu X.509.
     * @throws IllegalArgumentException jeśli treść certyfikatu nie jest poprawnym Base64.
     */
    X509Certificate parseCertificate(String pem) throws CertificateException;

    /**
     * Pobiera certyfikaty kluczy publicznych z KSeF. Jeśli pobranie się nie powiedzie,
     * usługa przechodzi w tryb offline, a przyczynę zwraca {@link #getOfflineModeCause()}.
     */
    void initCryptographyService();

    /**
     * Zwraca status serwisu (w razie nieudanego pobrania certyfikatów podczas inicjowania serwisu jest ustawiony na OFFLINE).
     * Możliwe jest wtedy ponowne wywyłanie usługi initCryptographyService() w celu próby inicjalizacji serwisu
     * <p>
     * Zwraca status serwisu (w razie nieudanego pobrania certyfikatów podczas inicjowania serwisu jest ustawiony na OFFLINE)
     */
    KsefIntegrationMode getKsefIntegrationMode();

    /**
     * Zwraca powód przejścia w tryb OFFLINE
     */
    Exception getOfflineModeCause();

    // Certyfikat używany do szyfrowania klucza symetrycznego w formacie PEM.
    String getSymmetricKeyEncryptionPem();

    // Certyfikat używany do szyfrowania tokenu KSeF w formacie PEM.
    String getKsefTokenPem();

    // Certyfikat używany do szyfrowania klucza symetrycznego w formie PublicKeyCertificate.
    PublicKeyCertificate getSymmetricKeyEncryption();

    // Certyfikat używany do szyfrowania tokenu KSeF w formie PublicKeyCertificate.
    PublicKeyCertificate getKsefToken();

    // Certyfikat używany do szyfrowania symetrycznego klucza AES.
    X509Certificate getSymmetricKeyCertificate() throws CertificateException;

    // Certyfikat używany do szyfrowania tokena KSeF.
    X509Certificate getKsefTokenCertificate() throws CertificateException;
}
