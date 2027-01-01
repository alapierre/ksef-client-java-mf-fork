package pl.akmf.ksef.sdk.client.interfaces;

import pl.akmf.ksef.sdk.api.services.SessionKeyRotation;
import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.KsefErrors;
import pl.akmf.ksef.sdk.client.model.UpoVersion;
import pl.akmf.ksef.sdk.client.model.auth.AuthKsefTokenRequest;
import pl.akmf.ksef.sdk.client.model.auth.AuthOperationStatusResponse;
import pl.akmf.ksef.sdk.client.model.auth.AuthStatus;
import pl.akmf.ksef.sdk.client.model.auth.AuthStatusRev2;
import pl.akmf.ksef.sdk.client.model.auth.AuthenticationChallengeResponse;
import pl.akmf.ksef.sdk.client.model.auth.AuthenticationToken;
import pl.akmf.ksef.sdk.client.model.auth.AuthenticationTokenRev2;
import pl.akmf.ksef.sdk.client.model.auth.AuthenticationTokenRefreshResponse;
import pl.akmf.ksef.sdk.client.model.auth.AuthenticationTokenStatus;
import pl.akmf.ksef.sdk.client.model.auth.AuthorTokenIdentifier;
import pl.akmf.ksef.sdk.client.model.auth.ContextIdentifier;
import pl.akmf.ksef.sdk.client.model.auth.GenerateTokenResponse;
import pl.akmf.ksef.sdk.client.model.auth.KsefTokenRequest;
import pl.akmf.ksef.sdk.client.model.auth.KsefTokenRequestRev2;
import pl.akmf.ksef.sdk.client.model.auth.QueryTokensFiltersRev2;
import pl.akmf.ksef.sdk.client.model.auth.QueryTokensResponse;
import pl.akmf.ksef.sdk.client.model.auth.QueryTokensResponseRev2;
import pl.akmf.ksef.sdk.client.model.auth.SignatureResponse;
import pl.akmf.ksef.sdk.client.model.auth.TokenLimitsResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateContextIdentifierType;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateEnrollmentResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateEnrollmentStatusResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateEnrollmentsInfoResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateLimitsResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateListRequest;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateListResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateMetadataListResponse;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateRevokeRequest;
import pl.akmf.ksef.sdk.client.model.certificate.QueryCertificatesRequest;
import pl.akmf.ksef.sdk.client.model.certificate.SendCertificateEnrollmentRequest;
import pl.akmf.ksef.sdk.client.model.certificate.publickey.PublicKeyCertificate;
import pl.akmf.ksef.sdk.client.model.collectiveidentifier.CollectiveIdentifierInvoicesQueryRequest;
import pl.akmf.ksef.sdk.client.model.collectiveidentifier.CollectiveIdentifierInvoicesQueryResponse;
import pl.akmf.ksef.sdk.client.model.collectiveidentifier.CollectiveIdentifiersByKsefNumberQueryResponse;
import pl.akmf.ksef.sdk.client.model.collectiveidentifier.CollectiveIdentifiersQueryRequest;
import pl.akmf.ksef.sdk.client.model.collectiveidentifier.CollectiveIdentifiersQueryResponse;
import pl.akmf.ksef.sdk.client.model.collectiveidentifier.GenerateCollectiveIdentifierRequest;
import pl.akmf.ksef.sdk.client.model.collectiveidentifier.GenerateCollectiveIdentifierResponse;
import pl.akmf.ksef.sdk.client.model.internalid.CreateInternalIdRequest;
import pl.akmf.ksef.sdk.client.model.internalid.QueryInternalIdsRequest;
import pl.akmf.ksef.sdk.client.model.internalid.QueryInternalIdsResponse;
import pl.akmf.ksef.sdk.client.model.internalid.UpdateInternalIdRequest;
import pl.akmf.ksef.sdk.client.model.invoice.InitAsyncInvoicesQueryResponse;
import pl.akmf.ksef.sdk.client.model.invoice.InvoiceDownloadResponse;
import pl.akmf.ksef.sdk.client.model.invoice.InvoiceExportFilters;
import pl.akmf.ksef.sdk.client.model.invoice.InvoiceExportRequest;
import pl.akmf.ksef.sdk.client.model.invoice.InvoiceExportStatus;
import pl.akmf.ksef.sdk.client.model.invoice.InvoicePackagePart;
import pl.akmf.ksef.sdk.client.model.invoice.InvoiceQueryFilters;
import pl.akmf.ksef.sdk.client.model.invoice.QueryInvoiceMetadataResponse;
import pl.akmf.ksef.sdk.client.model.limit.ChangeContextLimitRequest;
import pl.akmf.ksef.sdk.client.model.limit.ChangeSubjectCertificateLimitRequest;
import pl.akmf.ksef.sdk.client.model.limit.GetContextLimitResponse;
import pl.akmf.ksef.sdk.client.model.limit.GetRateLimitResponse;
import pl.akmf.ksef.sdk.client.model.limit.GetSubjectLimitResponse;
import pl.akmf.ksef.sdk.client.model.limit.SetRateLimitsRequest;
import pl.akmf.ksef.sdk.client.model.permission.OperationResponse;
import pl.akmf.ksef.sdk.client.model.permission.PermissionAttachmentStatusResponse;
import pl.akmf.ksef.sdk.client.model.permission.PermissionStatusInfo;
import pl.akmf.ksef.sdk.client.model.permission.entity.GrantEntityPermissionsRequest;
import pl.akmf.ksef.sdk.client.model.permission.euentity.EuEntityPermissionsGrantRequest;
import pl.akmf.ksef.sdk.client.model.permission.euentity.GrantEUEntityRepresentativePermissionsRequest;
import pl.akmf.ksef.sdk.client.model.permission.indirect.GrantIndirectEntityPermissionsRequest;
import pl.akmf.ksef.sdk.client.model.permission.person.GrantPersonPermissionsRequest;
import pl.akmf.ksef.sdk.client.model.permission.proxy.GrantAuthorizationPermissionsRequest;
import pl.akmf.ksef.sdk.client.model.permission.search.EntityAuthorizationPermissionsQueryRequest;
import pl.akmf.ksef.sdk.client.model.permission.search.EntityPermissionsQueryRequest;
import pl.akmf.ksef.sdk.client.model.permission.search.EuEntityPermissionsQueryRequest;
import pl.akmf.ksef.sdk.client.model.permission.search.PersonPermissionsQueryRequest;
import pl.akmf.ksef.sdk.client.model.permission.search.QueryEntityAuthorizationPermissionsResponse;
import pl.akmf.ksef.sdk.client.model.permission.search.QueryEntityPermissionsResponse;
import pl.akmf.ksef.sdk.client.model.permission.search.QueryEntityRolesResponse;
import pl.akmf.ksef.sdk.client.model.permission.search.QueryEuEntityPermissionsResponse;
import pl.akmf.ksef.sdk.client.model.permission.search.QueryPersonPermissionsResponse;
import pl.akmf.ksef.sdk.client.model.permission.search.QueryPersonalGrantRequest;
import pl.akmf.ksef.sdk.client.model.permission.search.QueryPersonalGrantResponse;
import pl.akmf.ksef.sdk.client.model.permission.search.QuerySubunitPermissionsResponse;
import pl.akmf.ksef.sdk.client.model.permission.search.SubordinateEntityRolesQueryRequest;
import pl.akmf.ksef.sdk.client.model.permission.search.SubordinateEntityRolesQueryResponse;
import pl.akmf.ksef.sdk.client.model.permission.search.SubunitPermissionsQueryRequest;
import pl.akmf.ksef.sdk.client.model.permission.subunit.SubunitPermissionsGrantRequest;
import pl.akmf.ksef.sdk.client.model.session.AuthenticationListResponse;
import pl.akmf.ksef.sdk.client.model.session.AuthenticationListResponseRev2;
import pl.akmf.ksef.sdk.client.model.session.EncryptionData;
import pl.akmf.ksef.sdk.client.model.session.FormCode;
import pl.akmf.ksef.sdk.client.model.session.SessionInvoiceStatusResponse;
import pl.akmf.ksef.sdk.client.model.session.SessionInvoicesResponse;
import pl.akmf.ksef.sdk.client.model.session.SessionStatusResponse;
import pl.akmf.ksef.sdk.client.model.session.SessionsQueryRequest;
import pl.akmf.ksef.sdk.client.model.session.SessionsQueryResponse;
import pl.akmf.ksef.sdk.client.model.session.batch.BatchFileInfo;
import pl.akmf.ksef.sdk.client.model.session.batch.BatchPartSendingInfo;
import pl.akmf.ksef.sdk.client.model.session.batch.BatchPartStreamSendingInfo;
import pl.akmf.ksef.sdk.client.model.session.batch.OpenBatchSessionRequest;
import pl.akmf.ksef.sdk.client.model.session.batch.OpenBatchSessionResponse;
import pl.akmf.ksef.sdk.client.model.session.batch.PackagePartSignatureInitResponseType;
import pl.akmf.ksef.sdk.client.model.session.online.OpenOnlineSessionRequest;
import pl.akmf.ksef.sdk.client.model.session.online.OpenOnlineSessionResponse;
import pl.akmf.ksef.sdk.client.model.session.online.SendInvoiceOnlineSessionRequest;
import pl.akmf.ksef.sdk.client.model.session.online.SendInvoiceResponse;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataAttachmentRemoveRequest;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataAttachmentRequest;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataContextIdentifier;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataPermissionRemoveRequest;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataPermissionRequest;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataPersonCreateRequest;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataPersonRemoveRequest;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataSubjectCreateRequest;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataSubjectRemoveRequest;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataUpdateCertificateRequest;
import pl.akmf.ksef.sdk.client.model.util.SortOrder;
import pl.akmf.ksef.sdk.client.peppol.PeppolProvidersListResponse;
import pl.akmf.ksef.sdk.system.headerobservation.ResponseHeaderCaptureHandler;

import java.util.List;
import java.util.Objects;

import static pl.akmf.ksef.sdk.client.Headers.X_SYSTEM_WARNING;

public interface KSeFClient {

    /**
     * Zwraca handler obserwacji nagłówków odpowiedzi. Nagłówki wybrane przez
     * {@link ResponseHeaderCaptureHandler#subscribe(String)} można odebrać zbiorczo przez
     * {@link ResponseHeaderCaptureHandler#getAndClear()}.
     *
     * @return Handler obserwacji nagłówków.
     */
    ResponseHeaderCaptureHandler getResponseHeaderCaptureHandler();

    /**
     * Registers a listener for one HTTP response header, independently of header capture.
     * Header names are case-insensitive. Registering the same pair twice has no additional effect.
     *
     * @param headerName Case-insensitive HTTP response header name.
     * @param listener Callback invoked when the response contains the specified header.
     * @throws IllegalArgumentException if headerName is not an HTTP field name
     * @throws UnsupportedOperationException if this client implementation does not support listeners
     */
    default void addResponseHeaderListener(String headerName, ResponseHeaderListener listener) {
        throw new UnsupportedOperationException("Response header listeners are not supported");
    }

    /**
     * Removes the listener for this header only. A notification already in progress may still reach it.
     *
     * @param headerName Case-insensitive HTTP response header name.
     * @param listener Previously registered callback for this header.
     * @throws UnsupportedOperationException if this client implementation does not support listeners
     */
    default void removeResponseHeaderListener(String headerName, ResponseHeaderListener listener) {
        throw new UnsupportedOperationException("Response header listeners are not supported");
    }

    /**
     * Registers a listener for responses containing X-System-Warning. Registration is independent
     * of header capture. Registering the same listener more than once has no additional effect.
     *
     * @param listener Callback that receives the values of the X-System-Warning header.
     * @throws UnsupportedOperationException if this client implementation does not support listeners
     */
    default void addSystemWarningListener(SystemWarningListener listener) {
        addResponseHeaderListener(X_SYSTEM_WARNING, listener);
    }

    /**
     * Removes a registered listener. A notification already in progress may still reach it.
     *
     * @param listener Previously registered system warning callback.
     * @throws UnsupportedOperationException if this client implementation does not support listeners
     */
    default void removeSystemWarningListener(SystemWarningListener listener) {
        removeResponseHeaderListener(X_SYSTEM_WARNING, listener);
    }

    /**
     * Aktualizuje datę ważności certyfikatu na środowisku testowym.
     *
     * @param serialNumber Numer seryjny certyfikatu.
     * @param request Nowa data ważności, nie późniejsza niż dotychczasowa.
     * @param accessToken Token dostępowy.
     * @throws ApiException jeśli API odrzuci żądanie
     */
    void updateCertificate(String serialNumber, TestDataUpdateCertificateRequest request, String accessToken) throws ApiException;

    /**
     * Otwarcie sesji wsadowej
     * Otwiera sesję do wysyłki wsadowej faktur.
     *
     * @param body       - OpenBatchSessionRequest - schemat wysyłanych faktur, informacje o paczce faktur oraz informacje o kluczu używanym do szyfrowania.
     * @param upoVersion - Opcjonalna wersja formatu UPO. Dostępne wartości: "upo-v4-3". Generuje nagłówek X-KSeF-Feature z odpowiednią wartością. Domyślnie: v4-2 (v4-3 od 05.01.2026).
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return OpenBatchSessionResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    @Deprecated
    OpenBatchSessionResponse openBatchSession(OpenBatchSessionRequest body, UpoVersion upoVersion, String accessToken) throws ApiException;

    /**
     * Otwiera sesję wsadową bez opcjonalnego nagłówka X-KSeF-Feature.
     *
     * @param body Kod formularza faktur, metadane paczki i dane szyfrowania sesji wsadowej.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     */
    OpenBatchSessionResponse openBatchSession(OpenBatchSessionRequest body, String accessToken) throws ApiException;

    /**
     * Otwiera sesję wsadową z opcjonalną funkcją API przekazywaną w X-KSeF-Feature.
     *
     * @param body Kod formularza faktur, metadane paczki i dane szyfrowania sesji wsadowej.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @param feature Opcjonalna wartość nagłówka {@code X-KSeF-Feature}.
     */
    OpenBatchSessionResponse openBatchSession(OpenBatchSessionRequest body, String accessToken, String feature) throws ApiException;

    /** Otwiera sesję z jednokrotnym ponowieniem po odrzuceniu klucza MF. */
    default OpenBatchSessionResponse openBatchSession(CryptographyService crypto, EncryptionData data,
            FormCode form, BatchFileInfo batch, boolean offlineMode, String accessToken) throws ApiException {
        return openBatchSession(crypto, data, form, batch, offlineMode, accessToken, null);
    }

    /** Zachowuje opcjonalny nagłówek X-KSeF-Feature przy ponowieniu. */
    default OpenBatchSessionResponse openBatchSession(CryptographyService crypto, EncryptionData data,
            FormCode form, BatchFileInfo batch, boolean offlineMode, String accessToken, String feature) throws ApiException {
        return SessionKeyRotation.execute(crypto, data, info ->
                openBatchSession(new OpenBatchSessionRequest(form, batch, info, offlineMode), accessToken, feature));
    }

    /**
     * Zamknięcie sesji wsadowej.
     * Zamyka sesję wsadową, rozpoczyna procesowanie paczki faktur i generowanie UPO dla prawidłowych faktur oraz zbiorczego UPO dla sesji.
     *
     * @param referenceNumber - Numer referencyjny sesji wsadowej.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    void closeBatchSession(String referenceNumber, String accessToken) throws ApiException;

    /**
     * Wysłanie części paczki faktur
     *
     * @param openBatchSessionResponse Odpowiedź z otwarcia sesji zawierająca adresy i nagłówki do wysłania poszczególnych części.
     * @param parts Zaszyfrowane części paczki z numerami odpowiadającymi instrukcjom wysyłki.
     * @throws ApiException jeśli wysłanie co najmniej jednej części paczki zakończy się błędem.
     */
    void sendBatchParts(OpenBatchSessionResponse openBatchSessionResponse, List<BatchPartSendingInfo> parts) throws ApiException;

    /**
     * Wysłanie części paczki faktur z wykorzystaniem strumienia.
     *
     * @param openBatchSessionResponse Odpowiedź z otwarcia sesji zawierająca adresy i nagłówki do wysłania poszczególnych części.
     * @param parts Strumienie zaszyfrowanych części paczki z numerami odpowiadającymi instrukcjom wysyłki.
     * @throws ApiException jeśli wysłanie co najmniej jednej części paczki zakończy się błędem.
     */
    void sendBatchPartsWithStream(OpenBatchSessionResponse openBatchSessionResponse, List<BatchPartStreamSendingInfo> parts) throws ApiException;

    /**
     * Otwarcie sesji interaktywnej
     * Inicjalizacja wysyłki interaktywnej faktur.
     *
     * @param body Kod formularza faktury i dane szyfrowania sesji interaktywnej.
     * @param upoVersion - Opcjonalna wersja formatu UPO. Dostępne wartości: "upo-v4-3". Generuje nagłówek X-KSeF-Feature z odpowiednią wartością. Domyślnie: v4-2 (v4-3 od 05.01.2026).
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return OpenOnlineSessionResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    @Deprecated
    OpenOnlineSessionResponse openOnlineSession(OpenOnlineSessionRequest body, UpoVersion upoVersion, String accessToken) throws ApiException;

    /**
     * Otwiera sesję interaktywną bez opcjonalnego nagłówka X-KSeF-Feature.
     *
     * @param body Kod formularza faktury i dane szyfrowania sesji interaktywnej.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     */
    OpenOnlineSessionResponse openOnlineSession(OpenOnlineSessionRequest body, String accessToken) throws ApiException;

    /**
     * Otwiera sesję interaktywną z opcjonalną funkcją API przekazywaną w X-KSeF-Feature.
     *
     * @param body Kod formularza faktury i dane szyfrowania sesji interaktywnej.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @param feature Opcjonalna wartość nagłówka {@code X-KSeF-Feature}.
     */
    OpenOnlineSessionResponse openOnlineSession(OpenOnlineSessionRequest body, String accessToken, String feature) throws ApiException;

    /** Otwiera sesję z jednokrotnym ponowieniem po odrzuceniu klucza MF. */
    default OpenOnlineSessionResponse openOnlineSession(CryptographyService crypto, EncryptionData data,
            FormCode form, String accessToken) throws ApiException {
        return openOnlineSession(crypto, data, form, accessToken, null);
    }

    /** Zachowuje opcjonalny nagłówek X-KSeF-Feature przy ponowieniu. */
    default OpenOnlineSessionResponse openOnlineSession(CryptographyService crypto, EncryptionData data,
            FormCode form, String accessToken, String feature) throws ApiException {
        return SessionKeyRotation.execute(crypto, data, info ->
                openOnlineSession(new OpenOnlineSessionRequest(form, info), accessToken, feature));
    }

    /**
     * Zamknięcie sesji interaktywnej
     * Zamyka sesję interaktywną i rozpoczyna generowanie zbiorczego UPO.
     *
     * @param referenceNumber - Numer referencyjny sesji
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    void closeOnlineSession(String referenceNumber, String accessToken) throws ApiException;

    /**
     * Wysłanie faktury
     * Przyjmuje zaszyfrowaną fakturę oraz jej metadane i rozpoczyna jej przetwarzanie.
     *
     * @param referenceNumber - Numer referencyjny sesji
     * @param body            - SendInvoiceRequest - Zaszyfrowana faktura wraz z metadanymi.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return SendInvoiceResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    SendInvoiceResponse onlineSessionSendInvoice(String referenceNumber, SendInvoiceOnlineSessionRequest body, String accessToken) throws ApiException;

    /**
     * Pobranie danych o limitach certyfikatów.
     * Zwraca informacje o limitach certyfikatów oraz informacje czy użytkownik może zawnioskować o certyfikat.
     *
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return CertificateLimitsResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    CertificateLimitsResponse getCertificateLimits(String accessToken) throws ApiException;

    /**
     * Zwraca dane wymagane do przygotowania wniosku certyfikacyjnego.
     *
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return CertificateEnrollmentsInfoResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    CertificateEnrollmentsInfoResponse getCertificateEnrollmentInfo(String accessToken) throws ApiException;

    /**
     * Pobiera dane do CSR dla wskazanego kontekstu, w tym atrybut OU używany przez generatory RSA i ECDSA.
     *
     * @param contextIdentifierType Typ kontekstu, do którego ma być ograniczony certyfikat.
     * @param contextIdentifierValue Pełna wartość identyfikatora wybranego kontekstu.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     */
    default CertificateEnrollmentsInfoResponse getCertificateEnrollmentInfo(CertificateContextIdentifierType contextIdentifierType,
                                                                           String contextIdentifierValue, String accessToken) throws ApiException {
        throw new UnsupportedOperationException("Context-restricted certificate enrollment is not supported");
    }

    /**
     * Przyjmuje wniosek certyfikacyjny i rozpoczyna jego przetwarzanie.
     *
     * @param body SendCertificateEnrollmentRequest
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return CertificateEnrollmentResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    CertificateEnrollmentResponse sendCertificateEnrollment(SendCertificateEnrollmentRequest body, String accessToken) throws ApiException;

    /**
     * Zwraca informacje o statusie wniosku certyfikacyjnego.
     *
     * @param referenceNumber - Numer refrencyjny wniosku certyfikacyjnego.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return CertificateEnrollmentStatusResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    CertificateEnrollmentStatusResponse getCertificateEnrollmentStatus(String referenceNumber, String accessToken) throws ApiException;

    /**
     * Zwraca certyfikaty o podanych numerach seryjnych w formacie DER zakodowanym w Base64.
     *
     * @param body CertificateListRequest
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return CertificateListResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    CertificateListResponse getCertificateList(CertificateListRequest body, String accessToken) throws ApiException;

    /**
     * Unieważnia certyfikat o podanym numerze seryjnym.
     *
     * @param body         CertificateRevokeRequest
     * @param serialNumber - Numer seryjny certyfikatu
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    void revokeCertificate(CertificateRevokeRequest body, String serialNumber, String accessToken) throws ApiException;

    /**
     * Zwraca listę certyfikatów spełniających podane kryteria wyszukiwania. W przypadku braku podania kryteriów wyszukiwania zwrócona zostanie nieprzefiltrowana lista.
     *
     * @param body       CertificateMetadataListRequest
     * @param pageSize   - Ilość elementów na stronie (domyślnie 10)
     * @param pageOffset - Index strony wyników (domyślnie 0)
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return CertificateMetadataListResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    CertificateMetadataListResponse getCertificateMetadataList(QueryCertificatesRequest body, int pageSize, int pageOffset, String accessToken) throws ApiException;

    /**
     * Inicjalizacja mechanizmu uwierzytelnienia i autoryzacji
     *
     * @return AuthenticationChallengeResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     */
    AuthenticationChallengeResponse getAuthChallenge() throws ApiException;

    /**
     * Rozpoczyna operację uwierzytelniania za pomocą dokumentu XML podpisanego podpisem elektroniczny XAdES.
     * Rozpoczyna proces uwierzytelnienia na podstawie podpisanego XML-a.
     *
     * @param signedXml              - Podpisany XML z żądaniem uwierzytelnienia.
     * @param verifyCertificateChain - Flaga określająca, czy sprawdzić łańcuch certyfikatów. (Domyślnie false)
     * @return AuthenticationInitResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     */
    SignatureResponse submitAuthTokenRequest(String signedXml, boolean verifyCertificateChain) throws ApiException;

    /**
     * Rozpoczyna operację uwierzytelniania za pomocą dokumentu XML podpisanego podpisem elektroniczny XAdES.
     * Rozpoczyna proces uwierzytelnienia na podstawie podpisanego XML-a.
     *
     * @param signedXml              - Podpisany XML z żądaniem uwierzytelnienia.
     * @param verifyCertificateChain - Flaga określająca, czy sprawdzić łańcuch certyfikatów. (Domyślnie false)
     * @param enforceXadesCompliance - Flaga umożliwiająca wcześniejsze włączenie nowych wymagań walidacji XAdES na środowiskach DEMO i PRD poprzez nagłówek `X-KSeF-Feature: enforce-xades-compliance`.
     * @return AuthenticationInitResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     */
    SignatureResponse submitAuthTokenRequest(String signedXml, boolean verifyCertificateChain, boolean enforceXadesCompliance) throws ApiException;

    /**
     * Rozpoczyna operację uwierzytelniania z wykorzystaniem wcześniej wygenerowanego tokena KSeF.
     *
     * @param body AuthKsefTokenRequest
     * @return AuthenticationInitResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     */
    SignatureResponse authenticateByKSeFToken(AuthKsefTokenRequest body) throws ApiException;

    /** Szyfruje token dla wyzwania KSeF i rozpoczyna uwierzytelnianie z obsługą rotacji klucza MF. */
    default SignatureResponse authenticateByKSeFToken(CryptographyService crypto, AuthenticationChallengeResponse challenge,
                                                      ContextIdentifier context, String token) throws ApiException {
        return authenticateByKSeFToken(crypto, challenge, context, token, null);
    }

    /**
     * Po odrzuceniu klucza (21470) pobiera certyfikaty i ponawia żądanie tylko raz,
     * szyfrując token dla tego samego wyzwania i zachowując politykę adresów IP.
     */
    default SignatureResponse authenticateByKSeFToken(CryptographyService crypto, AuthenticationChallengeResponse challenge,
                                                      ContextIdentifier context, String token,
                                                      AuthKsefTokenRequest.IpAddressPolicy ipAddressPolicy) throws ApiException {
        Objects.requireNonNull(crypto, "crypto");
        Objects.requireNonNull(context, "context");
        Objects.requireNonNull(token, "token");
        var value = Objects.requireNonNull(challenge.getChallenge(), "challenge");
        var timestamp = Objects.requireNonNull(challenge.getTimestamp(), "timestamp");
        for (int attempt = 0; ; attempt++) {
            var encrypted = crypto.encryptKsefTokenWithKeyId(token, timestamp, attempt > 0);
            var request = new AuthKsefTokenRequest(value, context, encrypted.getEncryptedToken(),
                    encrypted.getPublicKeyId(), ipAddressPolicy);
            try {
                return authenticateByKSeFToken(request);
            } catch (ApiException e) {
                if (attempt > 0 || !KsefErrors.isPublicKeyRejected(e)) {
                    throw e;
                }
            }
        }
    }

    /**
     * Sprawdza bieżący status operacji uwierzytelniania dla podanego tokena.
     *
     * @param referenceNumber - Numer referencyjny otrzymany w wyniku inicjalizacji uwierzytelnienia.
     * @param authenticationToken Token uwierzytelniający zwrócony przy rozpoczęciu operacji uwierzytelniania.
     * @return AuthStatus
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    AuthStatus getAuthStatus(String referenceNumber, String authenticationToken) throws ApiException;

    /** Zwraca pełny status uwierzytelnienia rev2, w tym oryginalny kod kategorii metody. */
    default AuthStatusRev2 getAuthStatusRev2(String referenceNumber, String authenticationToken) throws ApiException {
        throw new UnsupportedOperationException("Authentication status rev2 is not supported");
    }

    /**
     * Pobranie tokena dostępowego.
     * Zwraca accessToken i refreshToken
     *
     * @param authenticationToken Token uwierzytelniający zwrócony przy rozpoczęciu operacji uwierzytelniania.
     * @return AuthenticationOperationStatusResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    AuthOperationStatusResponse redeemToken(String authenticationToken) throws ApiException;

    /**
     * Odświeżanie tokenu dostępu
     * Zwraca odświezony access token
     *
     * @param refreshToken - Refresh token.
     * @return AuthenticationTokenRefreshResponse
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     * @throws ApiException - W przypadku podania accessToken zamiast refreshToken. (403 Forbidden)
     */
    AuthenticationTokenRefreshResponse refreshAccessToken(String refreshToken) throws ApiException;

    /**
     * Nadanie podmiotom uprawnień o charakterze upoważnień
     *
     * @param body GrantProxyEntityPermissionsRequest
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return PermissionsOperationResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    OperationResponse grantsPermissionsProxyEntity(GrantAuthorizationPermissionsRequest body, String accessToken) throws ApiException;

    /**
     * Nadanie uprawnień w sposób pośredni
     *
     * @param body GrantIndirectEntityPermissionsRequest
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return PermissionsOperationResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    OperationResponse grantsPermissionIndirectEntity(GrantIndirectEntityPermissionsRequest body, String accessToken) throws ApiException;

    /**
     * Pobranie statusu operacji - uprawnienia
     *
     * @param referenceNumber - Numer referencyjny operacji.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return PermissionStatusInfo
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    PermissionStatusInfo permissionOperationStatus(String referenceNumber, String accessToken) throws ApiException;

    /**
     * Pobranie listy uprawnień do pracy w KSeF nadanych osobom fizycznym lub podmiotom.
     *
     * @param request    PersonPermissionsQueryRequest
     * @param pageOffset - Index strony wyników (domyślnie 0)
     * @param pageSize   - Ilość elementów na stronie (domyślnie 10)
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return QueryPersonPermissionsResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    QueryPersonPermissionsResponse searchGrantedPersonPermissions(PersonPermissionsQueryRequest request, int pageOffset, int pageSize, String accessToken) throws ApiException;

    /**
     * Pobranie listy uprawnień administratora podmiotu podrzędnego.
     *
     * @param request    SubunitPermissionsQueryRequest
     * @param pageOffset - Index strony wyników (domyślnie 0)
     * @param pageSize   - Ilość elementów na stronie (domyślnie 10)
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return QuerySubunitPermissionsResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    QuerySubunitPermissionsResponse searchSubunitAdminPermissions(SubunitPermissionsQueryRequest request, int pageOffset, int pageSize, String accessToken) throws ApiException;

    /**
     * Zwraca listę uprawnień przysługujących uwierzytelnionemu podmiotowi.
     *
     * @param request    QueryPersonalGrantRequest
     * @param pageOffset - Index strony wyników (domyślnie 0)
     * @param pageSize   - Ilość elementów na stronie (domyślnie 10)
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return QueryPersonalGrantResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    QueryPersonalGrantResponse searchPersonalGrantPermission(QueryPersonalGrantRequest request, int pageOffset, int pageSize, String accessToken) throws ApiException;


    /**
     * Pobranie listy uprawnień administratora podmiotu podrzędnego.
     *
     * @param pageOffset - Index strony wyników (domyślnie 0)
     * @param pageSize   - Ilość elementów na stronie (domyślnie 10)
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return QueryEntityRolesResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    QueryEntityRolesResponse searchEntityInvoiceRoles(int pageOffset, int pageSize, String accessToken) throws ApiException;

    /**
     * Wyszukiwanie uprawnień do obsługi faktur w bieżącym kontekście.
     *
     * @param request EntityPermissionsQueryRequest
     * @param pageOffset Numer strony wyników, liczony od zera.
     * @param pageSize Liczba wyników na stronie.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return QueryEntityPermissionsResponse
     * @throws ApiException if fails to make API call
     */
    QueryEntityPermissionsResponse searchEntityInvoiceContext(EntityPermissionsQueryRequest request, int pageOffset, int pageSize, String accessToken) throws ApiException;

    /**
     * Pobranie listy uprawnień do obsługi faktur nadanych podmiotom.
     *
     * @param request    SubordinateEntityRolesQueryRequest
     * @param pageOffset - Index strony wyników (domyślnie 0)
     * @param pageSize   - Ilość elementów na stronie (domyślnie 10)
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return QuerySubordinateEntityRolesResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    SubordinateEntityRolesQueryResponse searchSubordinateEntityInvoiceRoles(SubordinateEntityRolesQueryRequest request, int pageOffset, int pageSize, String accessToken) throws ApiException;

    /**
     * Pobranie listy uprawnień o charakterze uprawnień nadanych podmiotom.
     *
     * @param request    EntityAuthorizationPermissionsQueryRequest
     * @param pageOffset - Index strony wyników (domyślnie 0)
     * @param pageSize   - Ilość elementów na stronie (domyślnie 10)
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return QueryEntityAuthorizationPermissionsResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    QueryEntityAuthorizationPermissionsResponse searchEntityAuthorizationGrants(EntityAuthorizationPermissionsQueryRequest request, int pageOffset, int pageSize, String accessToken) throws ApiException;

    /**
     * Pobranie listy uprawnień nadanych podmiotom unijnym.
     *
     * @param request    EuEntityPermissionsQueryRequest
     * @param pageOffset - Index strony wyników (domyślnie 0)
     * @param pageSize   - Ilość elementów na stronie (domyślnie 10)
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return QueryEuEntityPermissionsResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    QueryEuEntityPermissionsResponse searchGrantedEuEntityPermissions(EuEntityPermissionsQueryRequest request, int pageOffset, int pageSize, String accessToken) throws ApiException;

    /**
     * Nadanie uprawnień administratora podmiotu unijnego
     *
     * @param body GrantEUEntityPermissionsRequest
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return PermissionsOperationResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    OperationResponse grantsPermissionEUEntity(EuEntityPermissionsGrantRequest body, String accessToken) throws ApiException;

    /**
     * Nadanie uprawnień administratora podmiotu unijnego
     *
     * @param body GrantEUEntityRepresentativePermissionsRequest
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return PermissionsOperationResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    OperationResponse grantsPermissionEUEntityRepresentative(GrantEUEntityRepresentativePermissionsRequest body, String accessToken) throws ApiException;

    /**
     * Pobranie statusu sesji
     * Zwraca informacje o statusie sesji.
     *
     * @param referenceNumber - Numer referencyjny sesji
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return SessionStatusResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    SessionStatusResponse getSessionStatus(String referenceNumber, String accessToken) throws ApiException;

    /**
     * Pobranie statusu faktury z sesji
     * Zwraca fakturę przesłaną w sesji wraz ze statusem.
     *
     * @param referenceNumber        - Numer referencyjny sesji.
     * @param invoiceReferenceNumber - Numer referencyjny faktury.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return SessionInvoice
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    SessionInvoiceStatusResponse getSessionInvoiceStatus(String referenceNumber, String invoiceReferenceNumber, String accessToken) throws ApiException;

    /**
     * Pobranie UPO faktury z sesji na podstawie numeru referencyjnego faktury.
     * Zwraca UPO faktury przesłanego w sesji na podstawie jego numeru KSeF.
     *
     * @param referenceNumber        - Numer referencyjny sesji
     * @param invoiceReferenceNumber - Numer referencyjny faktury
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return UPO w formie XML
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    byte[] getSessionInvoiceUpoByReferenceNumber(String referenceNumber, String invoiceReferenceNumber, String accessToken) throws ApiException;

    /**
     * Pobranie UPO faktuy z sesji na podstawie numeru KSeF
     * Zwraca UPO faktuy przesłanej w sesji na podstawie jego numeru KSeF.
     *
     * @param referenceNumber - Numer referencyjny sesji
     * @param ksefNumber      - Numer KSeF faktuy
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return UPO w formie XML
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    byte[] getSessionInvoiceUpoByKsefNumber(String referenceNumber, String ksefNumber, String accessToken) throws ApiException;

    /**
     * Pobranie UPO dla sesji
     * Zwraca XML zawierający zbiorcze UPO dla sesji.
     *
     * @param referenceNumber    - Numer referencyjny sesji
     * @param upoReferenceNumber - Numer referencyjny UPO
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return Zbiorcze UPO w formie XML
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    byte[] getSessionUpo(String referenceNumber, String upoReferenceNumber, String accessToken) throws ApiException;

    /**
     * Pobranie statusów dokumentów sesji
     * Zwraca listę faktur przesłanych w sesji wraz z ich statusami, oraz informacje na temat ilości poprawnie i niepoprawnie przetworzonych faktur.
     *
     * @param referenceNumber   - Numer referencyjny sesji
     * @param continuationToken - token kontynuacji
     * @param pageSize          - Ilość elementów na stronie (domyślnie 10)
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return SessionInvoicesResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    SessionInvoicesResponse getSessionInvoices(String referenceNumber, String continuationToken, Integer pageSize, String accessToken) throws ApiException;

    /**
     * Pobranie niepoprawnie przetworzonych dokumentów sesji
     * Zwraca listę niepoprawnie przetworzonych dokumentów przesłanych w sesji wraz z ich statusami.
     *
     * @param referenceNumber   - Numer referencyjny sesji
     * @param continuationToken - token kontynuacji
     * @param pageSize          - Ilość elementów na stronie (domyślnie 10)
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return SessionInvoicesResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    SessionInvoicesResponse getSessionFailedInvoices(String referenceNumber, String continuationToken, Integer pageSize, String accessToken) throws ApiException;

    /**
     * Nadanie osobom fizycznym uprawnień do pracy w KSeF
     *
     * @param request GrantPersonPermissionsRequest
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return PermissionsOperationResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    OperationResponse grantsPermissionPerson(GrantPersonPermissionsRequest request, String accessToken) throws ApiException;

    /**
     * Pobranie faktury po numerze KSeF
     *
     * @param ksefReferenceNumber - Numer KSeF faktury
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return Faktura w formie XML.
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    byte[] getInvoice(String ksefReferenceNumber, String accessToken) throws ApiException;

    /**
     * Pobiera XML faktury wraz z datą nadania numeru KSeF, datą trwałego zapisu
     * i skrótem SHA-256, jeśli serwer udostępnił te metadane.
     *
     * @param ksefReferenceNumber numer KSeF faktury
     * @param accessToken token dostępowy
     * @return odpowiedź zawierająca oryginalne bajty XML i nagłówki zwrócone przez KSeF
     * @throws ApiException w przypadku błędu wywołania API
     * @throws UnsupportedOperationException jeśli implementacja klienta nie udostępnia nagłówków
     */
    default InvoiceDownloadResponse getInvoiceWithHeaders(String ksefReferenceNumber, String accessToken) throws ApiException {
        throw new UnsupportedOperationException("This client does not expose invoice response headers");
    }

    /**
     * Zwraca listę metadanych faktur spełniające podane kryteria wyszukiwania.
     *
     * @param pageOffset - Index strony wyników (domyślnie 0)
     * @param pageSize   - Ilość elementów na stronie (domyślnie 10)
     * @param sortOrder  - Kolejność sortowania wyników.
     * @param request    InvoicesQueryRequest - zestaw filtrów
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return QueryInvoicesReponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    QueryInvoiceMetadataResponse queryInvoiceMetadata(Integer pageOffset, Integer pageSize, SortOrder sortOrder, InvoiceQueryFilters request, String accessToken) throws ApiException;

    /**
     * Rozpoczyna asynchroniczny proces wyszukiwania faktur w systemie KSeF na podstawie przekazanych filtrów
     *
     * @param request InvoicesAsynqQueryRequest - zestaw filtrów i informacja o szyfrowaniu
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return InitAsyncInvoicesQueryResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    InitAsyncInvoicesQueryResponse initAsyncQueryInvoice(InvoiceExportRequest request, String accessToken) throws ApiException;

    /** Rozpoczyna eksport z obsługą rotacji klucza MF. Do odszyfrowania wyniku służy to samo data. */
    default InitAsyncInvoicesQueryResponse initAsyncQueryInvoice(CryptographyService crypto, EncryptionData data,
            InvoiceExportFilters filters, boolean onlyMetadata, String accessToken) throws ApiException {
        return SessionKeyRotation.execute(crypto, data, info ->
                initAsyncQueryInvoice(new InvoiceExportRequest(info, filters, onlyMetadata), accessToken));
    }

    /**
     * Pobiera status wcześniej zainicjalizowanego zapytania asynchronicznego na podstawie identyfikatora operacji.
     * Umożliwia śledzenie postępu przetwarzania zapytania oraz pobranie gotowych paczek z wynikami, jeśli są już dostępne.
     *
     * @param referenceNumber - Numer referencyjny operacji.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return AsyncInvoicesQueryStatus
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    InvoiceExportStatus checkStatusAsyncQueryInvoice(String referenceNumber, String accessToken) throws ApiException;

    /**
     * Nadanie podmiotom uprawnień do pracy w KSeF
     *
     * @param body GrantEntityPermissionsRequest
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return PermissionsOperationResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    OperationResponse grantsPermissionEntity(GrantEntityPermissionsRequest body, String accessToken) throws ApiException;

    // SUB ENTITY

    /**
     * Nadanie uprawnień administratora podmiotu podrzędnego
     *
     * @param body GrantSubUnitPermissionsRequest
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return PermissionsOperationResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    OperationResponse grantsPermissionSubUnit(SubunitPermissionsGrantRequest body, String accessToken) throws ApiException;

    /**
     * Rozpoczyna asynchroniczną operację odbierania uprawnienia o podanym identyfikatorze.
     *
     * @param permissionId - Id uprawnienia.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return PermissionsOperationResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    OperationResponse revokeCommonPermission(String permissionId, String accessToken) throws ApiException;

    /**
     * Rozpoczyna asynchroniczną operacje odbierania uprawnienia o podanym identyfikatorze.
     * Ta metoda służy do odbierania uprawnień o charakterze upoważnień.
     *
     * @param permissionId - Id uprawnienia.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return PermissionsOperationResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    OperationResponse revokeAuthorizationsPermission(String permissionId, String accessToken) throws ApiException;

    /**
     * Sprawdzenie czy obecny kontekst posiada zgodę na wystawianie faktur z załącznikiem.
     * Wymagane uprawnienia: CredentialsManage, CredentialsRead.
     *
     * @param accessToken - token sesyjny
     * @return PermissionAttachmentStatusResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    PermissionAttachmentStatusResponse checkPermissionAttachmentInvoiceStatus(String accessToken) throws ApiException;

    /**
     * Generuje nowy token KSeF.
     *
     * @param tokenRequest GenerateTokenRequest
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return GenerateTokenResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     * @deprecated Użyj {@link #generateKsefTokenRev2}. Koniec wsparcia endpointu: 30.09.2027.
     */
    @Deprecated
    GenerateTokenResponse generateKsefToken(KsefTokenRequest tokenRequest, String accessToken) throws ApiException;

    /**
     * Pobranie listy wygenerowanych tokenów.
     *
     * @param statuses          - Statusy
     * @param description Fragment opisu tokena do wyszukania (co najmniej 3 znaki).
     * @param authorIdentifier Fragment identyfikatora twórcy tokena do wyszukania (co najmniej 3 znaki).
     * @param authorIdentifierType Typ identyfikatora twórcy, w którym ma być wyszukany podany fragment.
     * @param continuationToken - Token do kontynuowania paginacji wyników
     * @param pageSize          - Ilość elementów na stronie (domyślnie 10)
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return QueryTokensResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     * @deprecated Użyj {@link #queryKsefTokensRev2}. Koniec wsparcia endpointu: 30.09.2027.
     */
    @Deprecated
    QueryTokensResponse queryKsefTokens(List<AuthenticationTokenStatus> statuses,
                                        String description,
                                        String authorIdentifier,
                                        AuthorTokenIdentifier.IdentifierType authorIdentifierType,
                                        String continuationToken,
                                        Integer pageSize,
                                        String accessToken) throws ApiException;

    /**
     * Pobranie statusu tokena
     *
     * @param referenceNumber - Numer referencyjny tokena.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return AuthenticationToken
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     * @deprecated Użyj {@link #getKsefTokenRev2}. Koniec wsparcia endpointu: 30.09.2027.
     */
    @Deprecated
    AuthenticationToken getKsefToken(String referenceNumber, String accessToken) throws ApiException;

    /**
     * Zwraca limit tokenów i liczbę tokenów, które można jeszcze wygenerować w bieżącym kontekście.
     *
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     */
    default TokenLimitsResponse getTokenLimits(String accessToken) throws ApiException {
        throw new UnsupportedOperationException("Token limits are not supported");
    }

    /**
     * Generuje token rev2. Daty są opcjonalne. Domyślnie token jest ważny przez 90 dni.
     * Wartość tokena jest zwracana tylko przy generowaniu.
     *
     * @param request Uprawnienia, opis i opcjonalny okres ważności nowego tokena.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     */
    default GenerateTokenResponse generateKsefTokenRev2(KsefTokenRequestRev2 request, String accessToken) throws ApiException {
        throw new UnsupportedOperationException("Token generation rev2 is not supported");
    }

    /**
     * Zwraca stronę metadanych tokenów rev2. Filtry, token kontynuacji i rozmiar strony są opcjonalne.
     *
     * @param filters Opcjonalne kryteria wyszukiwania tokenów, w tym statusy i daty ważności.
     * @param continuationToken Token z poprzedniej strony wyników lub {@code null} dla pierwszej strony.
     * @param pageSize Liczba wyników na stronie lub {@code null} dla domyślnej wartości 10.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     */
    default QueryTokensResponseRev2 queryKsefTokensRev2(QueryTokensFiltersRev2 filters, String continuationToken,
                                                        Integer pageSize, String accessToken) throws ApiException {
        throw new UnsupportedOperationException("Token listing rev2 is not supported");
    }

    /**
     * Pobiera metadane tokena wraz ze statusem, okresem ważności i ewentualną przyczyną błędu aktywacji.
     *
     * @param referenceNumber Numer referencyjny tokena KSeF.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     */
    default AuthenticationTokenRev2 getKsefTokenRev2(String referenceNumber, String accessToken) throws ApiException {
        throw new UnsupportedOperationException("Token status rev2 is not supported");
    }

    /**
     * Zatwierdza token w statusie AwaitingApproval w sesji uwierzytelnionej Węzłem Krajowym lub podpisem XAdES.
     * Jeżeli okres ważności jeszcze się nie rozpoczął, po zatwierdzeniu token ma status NotYetActive.
     *
     * @param referenceNumber Numer referencyjny tokena KSeF.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     */
    default void approveKsefToken(String referenceNumber, String accessToken) throws ApiException {
        throw new UnsupportedOperationException("Token approval is not supported");
    }

    /**
     * Symuluje upływ terminu zatwierdzenia tokena AwaitingApproval na środowisku testowym.
     *
     * @param referenceNumber Numer referencyjny tokena KSeF.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     */
    default void expireKsefTokenApproval(String referenceNumber, String accessToken) throws ApiException {
        throw new UnsupportedOperationException("Token approval expiry simulation is not supported");
    }

    /**
     * Unieważnienie tokena.
     *
     * @param referenceNumber - Numer referencyjny tokena.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    void revokeKsefToken(String referenceNumber, String accessToken) throws ApiException;

    /**
     * Zwraca informacje o kluczach publicznych używanych do szyfrowania danych przesyłanych do systemu KSeF.
     *
     * @return List of PublicKeyCertificate objects
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     */
    List<PublicKeyCertificate> retrievePublicKeyCertificate() throws ApiException;

    /**
     * Zwraca listę sesji spełniających podane kryteria wyszukiwania.
     *
     * @param request           SessionsQueryRequest
     * @param pageSize          - Ilość elementów na stronie (domyślnie 10)
     * @param continuationToken - Token do kontynuowania paginacji wyników
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return SessionsQueryResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    SessionsQueryResponse getSessions(SessionsQueryRequest request, Integer pageSize, String continuationToken, String accessToken) throws ApiException;

    /**
     * Pobranie listy aktywnych sesji uwierzytelnienia.
     *
     * @param pageSize          - Ilość elementów na stronie (domyślnie 10)
     * @param continuationToken - Token do kontynuowania paginacji wyników
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return ActiveSessionsResponse
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     * @deprecated Użyj {@link #getActiveSessionsRev2}. Koniec wsparcia endpointu: 15.06.2027.
     */
    @Deprecated
    AuthenticationListResponse getActiveSessions(Integer pageSize, String continuationToken, String accessToken) throws ApiException;

    /** Pobiera stronę aktywnych sesji z pełną informacją o metodzie uwierzytelnienia rev2. */
    default AuthenticationListResponseRev2 getActiveSessionsRev2(Integer pageSize, String continuationToken,
                                                                  String accessToken) throws ApiException {
        throw new UnsupportedOperationException("Active sessions rev2 are not supported");
    }

    /**
     * Unieważnia sesję powiązaną z tokenem użytym do wywołania tej operacji.
     * Unieważnienie sesji sprawia, że powiązany z nią refresh token przestaje działać i nie można już za jego pomocą uzyskać kolejnych access tokenów.
     * Aktywne access tokeny działają do czasu minięcia ich termin ważności.
     *
     * @param accessToken Token sesji przeznaczonej do unieważnienia, przekazywany w nagłówku {@code Authorization}.
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    void revokeCurrentSession(String accessToken) throws ApiException;

    /**
     * Unieważnia sesję o podanym numerze referencyjnym.
     * Unieważnienie sesji sprawia, że powiązany z nią refresh token przestaje działać i nie można już za jego pomocą uzyskać kolejnych access tokenów.
     * Aktywne access tokeny działają do czasu minięcia ich termin ważności.
     *
     * @param referenceNumber - Numer referencyjny sesji.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     * @throws ApiException - Brak autoryzacji. (401 Unauthorized)
     */
    void revokeSession(String referenceNumber, String accessToken) throws ApiException;

    /**
     * Zwraca listę dostawców usług Peppol zarejestrowanych w systemie.
     *
     * @param pageOffset - Index strony wyników (domyślnie 0)
     * @param pageSize   - Ilość elementów na stronie (domyślnie 10)
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     */
    PeppolProvidersListResponse getPeppolProvidersList(int pageOffset, int pageSize) throws ApiException;

    /**
     * Zwraca wartości aktualnie obowiązujących limitów dla bieżącego kontekstu.
     *
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return Limity sesji interaktywnych, sesji wsadowych i identyfikatorów zbiorczych w bieżącym kontekście.
     * @throws ApiException jeśli KSeF zwróci błąd podczas obsługi żądania.
     */
    GetContextLimitResponse getContextSessionLimit(String accessToken) throws ApiException;

    /**
     * Zwraca wartości aktualnie obowiązujących limitów dla bieżącego podmiotu.
     *
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return Limity certyfikatów i wniosków certyfikacyjnych dla bieżącego podmiotu.
     * @throws ApiException jeśli KSeF zwróci błąd podczas obsługi żądania.
     */
    GetSubjectLimitResponse getSubjectCertificateLimit(String accessToken) throws ApiException;

    /**
     * Zmienia wartości aktualnie obowiązujących limitów dla bieżącego kontekstu. Tylko na środowiskach testowych.
     *
     * @param changeContextLimitRequest Nowe limity sesji interaktywnych, sesji wsadowych lub identyfikatorów zbiorczych.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @throws ApiException jeśli KSeF zwróci błąd podczas obsługi żądania.
     */
    void changeContextLimitTest(ChangeContextLimitRequest changeContextLimitRequest, String accessToken) throws ApiException;

    /**
     * Ustawia w bieżącym kontekście wartości limitów api zgodne z profilem produkcyjnym. Dostępny tylko na środowisku TE.
     *
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @throws ApiException jeśli KSeF zwróci błąd podczas obsługi żądania.
     */
    void restoreProductionRateLimitsAsync(String accessToken) throws ApiException;

    /**
     * Blokuje możliwość uwierzytelniania dla bieżącego kontekstu. Tylko na środowiskach testowych.
     * Zablokowanie kontekstu testowego w środowisku DEMO.
     *
     * @param contextIdentifier Typ i wartość identyfikatora kontekstu, w którym należy zablokować uwierzytelnianie.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @throws ApiException jeśli KSeF zwróci błąd podczas obsługi żądania.
     */
    void blockContext(TestDataContextIdentifier contextIdentifier, String accessToken) throws ApiException;

    /**
     * Odblokowuje możliwość uwierzytelniania dla bieżącego kontekstu. Tylko na środowiskach testowych.
     * Odblokowanie kontekstu testowego w środowisku DEMO.
     *
     * @param contextIdentifier Typ i wartość identyfikatora kontekstu, w którym należy przywrócić uwierzytelnianie.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @throws ApiException jeśli KSeF zwróci błąd podczas obsługi żądania.
     */
    void unblockContext(TestDataContextIdentifier contextIdentifier, String accessToken) throws ApiException;

    /**
     * Zmienia wartości aktualnie obowiązujących limitów żądań przesyłanych do API dla bieżącego kontekstu.
     * Tylko na środowisku testowym.
     *
     * @param setRateLimitsRequest Limity liczby żądań dla poszczególnych grup operacji API.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @throws ApiException jeśli KSeF zwróci błąd podczas obsługi żądania.
     */
    void setRateLimits(SetRateLimitsRequest setRateLimitsRequest, String accessToken) throws ApiException;

    /**
     * Przywraca wartości aktualnie obowiązujących limitów żądań przesyłanych do API dla bieżącego kontekstu do wartości domyślnych.
     * Tylko na środowiskach testowych.
     *
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @throws ApiException jeśli KSeF zwróci błąd podczas obsługi żądania.
     */
    void restoreRateLimits(String accessToken) throws ApiException;

    /**
     * Zmienia wartości aktualnie obowiązujących limitów certyfikatów dla bieżącego podmiotu. Tylko na środowiskach testowych.
     *
     * @param changeSubjectCertificateLimitRequest Nowe limity wniosków i certyfikatów dla wskazanego typu identyfikatora podmiotu.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @throws ApiException jeśli KSeF zwróci błąd podczas obsługi żądania.
     */
    void changeSubjectLimitTest(ChangeSubjectCertificateLimitRequest changeSubjectCertificateLimitRequest, String accessToken) throws ApiException;

    /**
     * Przywraca wartości aktualnie obowiązujących limitów dla bieżącego kontekstu do wartości domyślnych. Tylko na środowiskach testowych.
     *
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @throws ApiException jeśli KSeF zwróci błąd podczas obsługi żądania.
     */
    void resetContextLimitTest(String accessToken) throws ApiException;

    /**
     * Przywraca wartości aktualnie obowiązujących limitów dla bieżącego kontekstu do wartości domyślnych. Tylko na środowiskach testowych.
     *
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @throws ApiException jeśli KSeF zwróci błąd podczas obsługi żądania.
     */
    void resetSubjectCertificateLimit(String accessToken) throws ApiException;

    /**
     * Tworzenie nowego podmiotu testowego. W przypadku grupy VAT i JST istnieje możliwość stworzenia jednostek podrzędnych. W wyniku takiego działania w systemie powstanie powiązanie między tymi podmiotami.
     * Metoda dostępna tylko na środowiskach testowych
     *
     * @param testDataSubjectCreateRequest NIP i typ tworzonego podmiotu testowego oraz dane jego jednostek podrzędnych.
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     */
    void createTestSubject(TestDataSubjectCreateRequest testDataSubjectCreateRequest) throws ApiException;

    /**
     * Usuwanie podmiotu testowego. W przypadku grupy VAT i JST usunięte zostaną również jednostki podrzędne.
     * Metoda dostępna tylko na środowiskach testowych
     *
     * @param testDataSubjectRemoveRequest NIP podmiotu testowego do usunięcia.
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     */
    void removeTestSubject(TestDataSubjectRemoveRequest testDataSubjectRemoveRequest) throws ApiException;

    /**
     * Tworzenie nowej osoby fizycznej, której system nadaje uprawnienia właścicielskie. Można również określić, czy osoba ta jest komornikiem – wówczas otrzyma odpowiednie uprawnienie egzekucyjne.
     * Metoda dostępna tylko na środowiskach testowych
     *
     * @param testDataPersonCreateRequest Dane tworzonej osoby testowej, w tym NIP i PESEL.
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     */
    void createTestPerson(TestDataPersonCreateRequest testDataPersonCreateRequest) throws ApiException;

    /**
     * Usuwanie testowej osoby fizycznej. System automatycznie odbierze jej wszystkie uprawnienia.
     * Metoda dostępna tylko na środowiskach testowych
     *
     * @param testDataPersonRemoveRequest NIP osoby testowej do usunięcia.
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     */
    void removeTestPerson(TestDataPersonRemoveRequest testDataPersonRemoveRequest) throws ApiException;

    /**
     * Nadawanie uprawnień testowemu podmiotowi lub osobie fizycznej, a także w ich kontekście.
     * Metoda dostępna tylko na środowiskach testowych
     *
     * @param testDataPermissionRequest Identyfikatory kontekstu i podmiotu uprawnionego oraz lista nadawanych uprawnień.
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     */
    void addTestPermission(TestDataPermissionRequest testDataPermissionRequest) throws ApiException;

    /**
     * Odbieranie uprawnień nadanych testowemu podmiotowi lub osobie fizycznej, a także w ich kontekście.
     * Metoda dostępna tylko na środowiskach testowych
     *
     * @param testDataPermissionRemoveRequest Identyfikatory kontekstu i podmiotu, któremu mają zostać odebrane uprawnienia.
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     */
    void removeTestPermission(TestDataPermissionRemoveRequest testDataPermissionRemoveRequest) throws ApiException;

    /**
     * Dodaje możliwość wysyłania faktur z załącznikiem przez wskazany podmiot
     * Metoda dostępna tylko na środowiskach testowych
     *
     * @param testDataAttachmentRequest NIP podmiotu, któremu ma zostać przyznana możliwość wysyłania faktur z załącznikiem.
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     */
    void addAttachmentPermissionTest(TestDataAttachmentRequest testDataAttachmentRequest) throws ApiException;

    /**
     * Odbiera możliwość wysyłania faktur z załącznikiem przez wskazany podmiot
     * Metoda dostępna tylko na środowiskach testowych
     *
     * @param testDataAttachmentRemoveRequest NIP podmiotu i planowana data zakończenia wysyłania faktur z załącznikiem.
     * @throws ApiException - Nieprawidłowe żądanie. (400 Bad request)
     */
    void removeAttachmentPermissionTest(TestDataAttachmentRemoveRequest testDataAttachmentRemoveRequest) throws ApiException;

    /**
     * Zwraca wartości aktualnie obowiązujących limitów ilości żądań przesyłanych do API.
     *
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     * @return GetRateLimitResponse
     */
    GetRateLimitResponse getRateLimit(String accessToken) throws ApiException;

    void singleBatchPartSendingProcess(BatchPartSendingInfo part,
                                       PackagePartSignatureInitResponseType responsePart,
                                       List<String> errors);

    void singleBatchPartSendingProcessByStream(BatchPartStreamSendingInfo part,
                                               PackagePartSignatureInitResponseType responsePart,
                                               List<String> errors);

    byte[] downloadPackagePart(InvoicePackagePart part);

    /**
     * Tworzy identyfikator wewnętrzny w bieżącym kontekście NIP.
     *
     * @param request Identyfikator wewnętrzny i nazwa tworzonej jednostki.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     */
    default void createInternalId(CreateInternalIdRequest request, String accessToken) throws ApiException {
        throw new UnsupportedOperationException("Internal ID creation is not supported");
    }

    /**
     * Zmienia nazwę jednostki wskazanej przez identyfikator wewnętrzny.
     *
     * @param internalId Identyfikator jednostki, której nazwę należy zmienić.
     * @param request Nowa nazwa jednostki.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     */
    default void updateInternalId(String internalId, UpdateInternalIdRequest request, String accessToken) throws ApiException {
        throw new UnsupportedOperationException("Internal ID update is not supported");
    }

    /**
     * Pobiera stronę identyfikatorów. Filtry i token kontynuacji są opcjonalne. Rozmiar strony wynosi od 10 do 100, domyślnie 10.
     *
     * @param request Opcjonalne filtry identyfikatora i nazwy jednostki.
     * @param continuationToken Token z poprzedniej strony wyników lub {@code null} dla pierwszej strony.
     * @param pageSize Liczba wyników na stronie (10–100) lub {@code null} dla domyślnej wartości 10.
     * @param accessToken Token dostępowy sesji KSeF przekazywany w nagłówku {@code Authorization}.
     */
    default QueryInternalIdsResponse queryInternalIds(QueryInternalIdsRequest request, String continuationToken,
                                                      Integer pageSize, String accessToken) throws ApiException {
        throw new UnsupportedOperationException("Internal ID listing is not supported");
    }

    /**
     * Generowanie identyfikatora zbiorczego
     * Generuje identyfikator zbiorczy dla przekazanej listy numerów KSeF faktur wystawionych przez tego samego sprzedawcę.
     *
     * @param generateCollectiveIdentifierRequest Lista faktur wchodząca w skład identyfikatora zbiorczego. Limit faktur wynosi 500.
     * @param accessToken                        Token dostępowy.
     * @return GenerateCollectiveIdentifierResponse
     * @throws ApiException if fails to make API call
     */
    GenerateCollectiveIdentifierResponse generateCollectiveIdentifier(GenerateCollectiveIdentifierRequest generateCollectiveIdentifierRequest, String accessToken) throws ApiException;

    /**
     * Pobranie listy faktur wchodzących w skład identyfikatora zbiorczego
     * Zwraca listę numerów KSeF faktur wchodzących w skład identyfikatora zbiorczego.
     *
     * @param request           Zapytanie o faktury identyfikatorów zbiorczych. (required)
     * @param continuationToken Token służący do pobrania kolejnej strony wyników. (optional)
     * @param pageSize          Rozmiar strony wyników. (optional, default to 10)
     * @param accessToken       Token dostępowy.
     * @return CollectiveIdentifierInvoicesQueryResponse
     * @throws ApiException if fails to make API call
     */
    CollectiveIdentifierInvoicesQueryResponse getCollectiveIdentifierInvoices(CollectiveIdentifierInvoicesQueryRequest request, String continuationToken, Integer pageSize, String accessToken) throws ApiException;

    /**
     * Pobranie listy identyfikatorów zbiorczych powiązanych z kontekstem.
     *
     * @param request Filtry zapytania. Daty dateCreatedFrom i dateCreatedTo są wymagane; maksymalny przedział to 100 dni.
     * @param continuationToken Token kolejnej strony wyników. (optional)
     * @param pageSize Rozmiar strony: od 10 do 200, domyślnie 10. (optional)
     * @param accessToken Token dostępowy.
     * @return CollectiveIdentifiersQueryResponse
     * @throws ApiException if fails to make API call
     */
    CollectiveIdentifiersQueryResponse getCollectiveIdentifiers(CollectiveIdentifiersQueryRequest request, String continuationToken, Integer pageSize, String accessToken) throws ApiException;

    /**
     * Pobranie listy identyfikatorów zbiorczych po numerze KSeF.
     *
     * @param ksefNumber Numer KSeF faktury. (required)
     * @param continuationToken Token kolejnej strony wyników. (optional)
     * @param pageSize Rozmiar strony: od 10 do 200, domyślnie 10. (optional)
     * @param accessToken Token dostępowy.
     * @return CollectiveIdentifiersByKsefNumberQueryResponse
     * @throws ApiException if fails to make API call
     */
    CollectiveIdentifiersByKsefNumberQueryResponse getCollectiveIdentifiersByKsefNumber(String ksefNumber, String continuationToken, Integer pageSize, String accessToken) throws ApiException;

}
