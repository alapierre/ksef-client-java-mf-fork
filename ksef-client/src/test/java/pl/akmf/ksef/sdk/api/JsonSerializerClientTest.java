package pl.akmf.ksef.sdk.api;

import io.alapierre.ksef.json.JsonSerializationException;
import io.alapierre.ksef.json.JsonSerializer;
import io.alapierre.ksef.json.JsonType;
import io.alapierre.ksef.json.jackson.JacksonJsonSerializer;
import io.alapierre.ksef.json.gson.GsonJsonSerializer;
import org.bouncycastle.asn1.x500.style.BCStyle;
import org.bouncycastle.pkcs.PKCS10CertificationRequest;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.Test;
import pl.akmf.ksef.sdk.api.builders.certificate.CertificateMetadataListRequestBuilder;
import pl.akmf.ksef.sdk.api.services.DefaultCryptographyService;
import pl.akmf.ksef.sdk.client.Headers;
import pl.akmf.ksef.sdk.client.interfaces.KSeFClient;
import pl.akmf.ksef.sdk.client.interfaces.ResponseHeaderListener;
import pl.akmf.ksef.sdk.client.interfaces.SystemWarningListener;
import pl.akmf.ksef.sdk.client.model.*;
import pl.akmf.ksef.sdk.client.model.auth.AuthenticationTokenRev2;
import pl.akmf.ksef.sdk.client.model.auth.AuthenticationTokenStatus;
import pl.akmf.ksef.sdk.client.model.auth.AuthorTokenIdentifier;
import pl.akmf.ksef.sdk.client.model.auth.KsefTokenRequestRev2;
import pl.akmf.ksef.sdk.client.model.auth.QueryTokensFiltersRev2;
import pl.akmf.ksef.sdk.client.model.auth.TokenPermissionType;
import pl.akmf.ksef.sdk.client.model.certificate.CertificateContextIdentifierType;
import pl.akmf.ksef.sdk.client.model.certificate.publickey.PublicKeyCertificate;
import pl.akmf.ksef.sdk.client.model.internalid.CreateInternalIdRequest;
import pl.akmf.ksef.sdk.client.model.internalid.QueryInternalIdsRequest;
import pl.akmf.ksef.sdk.client.model.internalid.UpdateInternalIdRequest;
import pl.akmf.ksef.sdk.client.model.exceptions.BadRequestApiException;
import pl.akmf.ksef.sdk.client.model.exceptions.GoneApiException;
import pl.akmf.ksef.sdk.client.model.exceptions.TooManyRequestsApiException;
import pl.akmf.ksef.sdk.client.model.lighthouse.KsefMessagesResponse;
import pl.akmf.ksef.sdk.client.model.lighthouse.KsefStatusResponse;
import pl.akmf.ksef.sdk.client.model.permission.euentity.EuEntityPermissionType;
import pl.akmf.ksef.sdk.client.model.permission.search.EuEntityPermissionsQueryPermissionType;
import pl.akmf.ksef.sdk.client.model.testdata.TestDataUpdateCertificateRequest;
import pl.akmf.ksef.sdk.system.SystemKSeFSDKException;
import pl.akmf.ksef.sdk.system.headerobservation.ResponseHeaderObservationOptions;
import pl.akmf.ksef.sdk.system.headerobservation.ResponseHeaderObservationProperties;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSession;
import java.lang.reflect.Type;
import java.net.Authenticator;
import java.net.CookieHandler;
import java.net.ProxySelector;
import java.net.URI;
import java.net.http.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.Flow;
import java.util.stream.Stream;

import static org.junit.Assert.*;

@RunWith(Parameterized.class)
public class JsonSerializerClientTest {
    @Parameterized.Parameters(name = "{0}")
    public static Object[][] serializers() {
        return new Object[][]{{"jackson", new JacksonJsonSerializer()}, {"gson", new GsonJsonSerializer()}};
    }

    private final JsonSerializer serializer;

    public JsonSerializerClientTest(String name, JsonSerializer serializer) {
        assertEquals(name, serializer.name());
        this.serializer = serializer;
    }

    static final KsefApiProperties PROPERTIES = new KsefApiProperties() {
        public String getBaseUri() { return "https://example.invalid/v2"; }
        public String getSuffixUri() { return ""; }
        public String getQrUri() { return ""; }
        public Duration getRequestTimeout() { return Duration.ofSeconds(5); }
        public Map<String, String> getDefaultHeaders() { return Map.of(); }
    };

    @Test
    public void pagesActiveSessionsRev2AndOmitsAbsentPageSizeOnBothEndpoints() throws Exception {
        var http = new StubHttpClient(200, """
                {"continuationToken":"next","items":[{"referenceNumber":"ref","isCurrent":true,
                "startDate":"2027-01-01T10:00:00Z","status":{"code":200,"description":"ok"},
                "authenticationMethodInfo":{"code":"new","displayName":"Example",
                "category":{"code":"FutureValue","rawCode":"NewCategory","displayName":"New"}}}]}
                """);
        KSeFClient client = new DefaultKsefClient(http, PROPERTIES, serializer);
        var page = client.getActiveSessionsRev2(null, null, "access");
        assertAuthenticatedRequest(http.lastRequest, "GET", "/v2/auth/sessions/rev2");
        assertNull(http.lastRequest.uri().getRawQuery());
        assertTrue(http.lastRequest.headers().firstValue(Headers.CONTINUATION_TOKEN).isEmpty());
        var item = page.getItems().getFirst();
        assertEquals("ref", item.getReferenceNumber());
        assertEquals(Boolean.TRUE, item.getIsCurrent());
        assertEquals(200, item.getStatus().getCode().intValue());
        assertEquals("NewCategory", item.getAuthenticationMethodInfo().getCategory().getRawCode());
        http.body = "{\"items\":[]}";
        assertTrue(client.getActiveSessionsRev2(20, page.getContinuationToken(), "access").getItems().isEmpty());
        assertEquals("pageSize=20", http.lastRequest.uri().getRawQuery());
        assertEquals("next", http.lastRequest.headers().firstValue(Headers.CONTINUATION_TOKEN).orElseThrow());

        client.getActiveSessions(null, null, "access");
        assertAuthenticatedRequest(http.lastRequest, "GET", "/v2/auth/sessions");
        assertNull(http.lastRequest.uri().getRawQuery());
    }

    @Test
    public void readsOptionalContextTokenLimitAndEuEntityPermissions() throws Exception {
        var http = new StubHttpClient(200, "{\"tokens\":{\"maxTokens\":42}}");
        var client = new DefaultKsefClient(http, PROPERTIES, serializer);
        assertEquals(42, client.getContextSessionLimit("access").getTokens().getMaxTokens());
        assertAuthenticatedRequest(http.lastRequest, "GET", "/v2/limits/context");
        http.body = "{}";
        assertNull(client.getContextSessionLimit("access").getTokens());
        String permission = "\"CollectiveIdentifierManage\"";
        assertEquals(permission, serializer.toJson(EuEntityPermissionType.COLLECTIVE_IDENTIFIER_MANAGE));
        assertEquals(EuEntityPermissionsQueryPermissionType.COLLECTIVE_IDENTIFIER_MANAGE,
                serializer.fromJson(permission, EuEntityPermissionsQueryPermissionType.class));
    }

    @Test
    public void observesSunsetAndDeprecationWithConfiguredLimit() throws Exception {
        var http = new StubHttpClient(200, "{}");
        var options = new ResponseHeaderObservationOptions(true, Set.of(Headers.DEPRECATION, Headers.SUNSET));
        options.setMaxCapturedEntries(1);
        var client = new DefaultKsefClient(http, PROPERTIES, new ResponseHeaderObservationProperties() {
            public ResponseHeaderObservationOptions getResponseHeaderObservationOptions() {
                return options;
            }
        }, serializer);
        http.additionalHeaders = Map.of("Deprecation", List.of("@123"));
        client.getTokenLimits("access");
        http.additionalHeaders = Map.of("Sunset", List.of("Tue, 15 Jun 2027 00:00:00 GMT"));
        client.getTokenLimits("access");
        var buffer = client.getResponseHeaderCaptureHandler();
        assertEquals(1, buffer.size());
        assertEquals(1, buffer.getEvictedCount());
        assertEquals(Map.of("sunset", List.of("Tue, 15 Jun 2027 00:00:00 GMT")),
                buffer.getAndClear().values().iterator().next());
        assertEquals(0, buffer.size());
        assertEquals(1, buffer.getEvictedCount());
    }

    @Test
    public void readsTokenLimitsInCurrentContext() throws Exception {
        var http = new StubHttpClient(200, "{\"remaining\":88,\"limit\":100}");
        KSeFClient client = new DefaultKsefClient(http, PROPERTIES, serializer);
        var limits = client.getTokenLimits("access");
        assertAuthenticatedRequest(http.lastRequest, "GET", "/v2/tokens/limits");
        assertEquals(88, limits.getRemaining());
        assertEquals(100, limits.getLimit());
    }

    @Test
    public void createsAndRenamesInternalId() throws Exception {
        var http = new StubHttpClient(204, "");
        KSeFClient client = new DefaultKsefClient(http, PROPERTIES, serializer);
        String id = "1251292101-11110";
        client.createInternalId(new CreateInternalIdRequest(id, "Oddział"), "access");
        assertAuthenticatedRequest(http.lastRequest, "POST", "/v2/internal-ids");
        assertEquals(Map.of("id", id, "name", "Oddział"), serializer.fromJson(requestBody(http.lastRequest), Map.class));

        client.updateInternalId(id, new UpdateInternalIdRequest("Łódź"), "access");
        assertAuthenticatedRequest(http.lastRequest, "POST", "/v2/internal-ids/" + id);
        assertEquals(Map.of("name", "Łódź"), serializer.fromJson(requestBody(http.lastRequest), Map.class));
    }

    @Test
    public void pagesInternalIdsWithOptionalFilters() throws Exception {
        var http = new StubHttpClient(200, """
                {"internalIds":[{"id":"1251292101-11110","name":"Łódź","dateCreated":"2026-12-01T10:00:00Z"}],
                 "continuationToken":"next"}
                """);
        KSeFClient client = new DefaultKsefClient(http, PROPERTIES, serializer);
        var filters = new QueryInternalIdsRequest("1251292101-11110", "Łódź");
        var first = client.queryInternalIds(filters, null, null, "access");
        assertAuthenticatedRequest(http.lastRequest, "POST", "/v2/internal-ids/query");
        assertEquals(Map.of("id", filters.getId(), "name", filters.getName()), serializer.fromJson(requestBody(http.lastRequest), Map.class));
        assertNull(http.lastRequest.uri().getRawQuery());
        assertTrue(http.lastRequest.headers().firstValue("x-continuation-token").isEmpty());
        var item = first.getInternalIds().getFirst();
        assertEquals(filters.getId(), item.getId());
        assertEquals(filters.getName(), item.getName());
        assertEquals(OffsetDateTime.parse("2026-12-01T10:00:00Z"), item.getDateCreated());

        http.body = "{\"internalIds\":[],\"continuationToken\":\"\"}";
        var last = client.queryInternalIds(filters, first.getContinuationToken(), 20, "access");
        assertEquals("pageSize=20", http.lastRequest.uri().getRawQuery());
        assertEquals("next", http.lastRequest.headers().firstValue("x-continuation-token").orElseThrow());
        assertTrue(last.getInternalIds().isEmpty());
        assertEquals("", last.getContinuationToken());
        assertTrue(client.queryInternalIds(null, null, null, "access").getInternalIds().isEmpty());
    }

    @Test
    public void carriesEnrollmentContextIntoRsaAndEcCertificateRequests() throws Exception {
        var http = new StubHttpClient(200, "[]");
        KSeFClient client = new DefaultKsefClient(http, PROPERTIES, serializer);
        var crypto = new DefaultCryptographyService(client);
        var identifiers = Map.of(CertificateContextIdentifierType.Nip, "5265877635",
                CertificateContextIdentifierType.InternalId, "1251292101-11110",
                CertificateContextIdentifierType.PeppolId, "PPL123456");
        for (var entry : identifiers.entrySet()) {
            String ou = entry.getKey().name().toLowerCase(Locale.ROOT) + "-" + entry.getValue();
            http.body = serializer.toJson(Map.of("commonName", "Jan", "countryName", "PL", "organizationalUnitName", ou));
            var info = client.getCertificateEnrollmentInfo(entry.getKey(), entry.getValue(), "access");
            assertAuthenticatedRequest(http.lastRequest, "GET", "/v2/certificates/enrollments/data");
            assertEquals(Set.of("contextIdentifierType=" + entry.getKey(), "contextIdentifierValue=" + entry.getValue()),
                    Set.of(http.lastRequest.uri().getRawQuery().split("&")));
            for (var csr : List.of(crypto.generateCsrWithRsa(info), crypto.generateCsrWithEcdsa(info))) {
                var subject = new PKCS10CertificationRequest(csr.csr()).getSubject();
                var units = subject.getRDNs(BCStyle.OU);
                assertEquals(1, units.length);
                assertFalse(units[0].isMultiValued());
                assertEquals(ou, units[0].getFirst().getValue().toString());
                assertEquals("Jan", subject.getRDNs(BCStyle.CN)[0].getFirst().getValue().toString());
            }
        }

        http.body = "{\"commonName\":\"Jan\",\"countryName\":\"PL\"}";
        var unrestricted = client.getCertificateEnrollmentInfo("access");
        assertNull(http.lastRequest.uri().getRawQuery());
        assertEquals(0, new PKCS10CertificationRequest(crypto.generateCsrWithEcdsa(unrestricted).csr())
                .getSubject().getRDNs(BCStyle.OU).length);
        assertThrows(SystemKSeFSDKException.class, () -> client.getCertificateEnrollmentInfo(
                CertificateContextIdentifierType.Nip, "5265877635", "access"));
        http.body = """
                {"commonName":"Jan","countryName":"PL","organizationalUnitName":"internalid-1251292101-11110"}
                """;
        assertThrows(SystemKSeFSDKException.class, () -> client.getCertificateEnrollmentInfo(
                CertificateContextIdentifierType.Nip, "5265877635", "access"));
    }

    @Test
    public void filtersAndReadsCertificateContext() throws Exception {
        var http = new StubHttpClient(200, """
                {"certificates":[{"contextIdentifier":{"type":"InternalId","value":"1251292101-11110"}},{}],"hasMore":false}
                """);
        KSeFClient client = new DefaultKsefClient(http, PROPERTIES, serializer);
        var filters = new CertificateMetadataListRequestBuilder()
                .withContextIdentifier(CertificateContextIdentifierType.InternalId, "1251292101-").build();
        var certificates = client.getCertificateMetadataList(filters, 10, 0, "access").getCertificates();
        var body = serializer.fromJson(requestBody(http.lastRequest), Map.class);
        assertEquals("InternalId", body.get("contextIdentifierType"));
        assertEquals("1251292101-", body.get("contextIdentifierValue"));
        assertEquals(CertificateContextIdentifierType.InternalId, certificates.getFirst().getContextIdentifier().getType());
        assertEquals("1251292101-11110", certificates.getFirst().getContextIdentifier().getValue());
        assertNull(certificates.get(1).getContextIdentifier());
    }

    @Test
    public void generatesTokenRev2WithValidityPeriod() throws Exception {
        var http = new StubHttpClient(202, """
                {"referenceNumber":"ref-1","token":"generated-token"}
                """);
        KSeFClient client = new DefaultKsefClient(http, PROPERTIES, serializer);
        var from = OffsetDateTime.parse("2026-11-28T12:00:00+01:00");
        var request = new KsefTokenRequestRev2(List.of(TokenPermissionType.INVOICE_READ), "Test token", from, from.plusDays(5));
        var generated = client.generateKsefTokenRev2(request, "access");

        assertEquals("ref-1", generated.getReferenceNumber());
        assertEquals("generated-token", generated.getToken());
        assertAuthenticatedRequest(http.lastRequest, "POST", "/v2/tokens/rev2");
        assertEquals("application/json", http.lastRequest.headers().firstValue("Content-Type").orElseThrow());
        var body = serializer.fromJson(requestBody(http.lastRequest), Map.class);
        assertEquals(List.of("InvoiceRead"), body.get("permissions"));
        assertEquals("Test token", body.get("description"));
        assertEquals("2026-11-28T12:00:00+01:00", body.get("validFrom"));
        assertEquals("2026-12-03T12:00:00+01:00", body.get("validTo"));
    }

    @Test
    public void readsTokenMetadataAndFiltersRev2() throws Exception {
        String metadata = """
                {"referenceNumber":"ref-1","description":"Test token","dateCreated":"2026-11-28T10:00:00Z",
                 "authorIdentifier":{"type":{"code":"Fingerprint","rawCode":"Fingerprint","displayName":"Fingerprint"},"value":"abc"},
                 "contextIdentifier":{"type":{"code":"InternalId","rawCode":"InternalId","displayName":"ID"},"value":"id-1"},
                 "requestedPermissions":[{"code":"FutureValue","rawCode":"NewPermission","displayName":"Nowe uprawnienie"}],
                 "validFrom":"2026-11-28T12:00:00+01:00","validTo":"2026-12-03T12:00:00+01:00",
                 "status":{"code":"Failed","rawCode":"Failed","displayName":"Błąd"},
                 "failure":{"code":"ActivationError","description":"Błąd aktywacji","details":["detail"]}}
                """;
        var http = new StubHttpClient(200, "{\"continuationToken\":\"next\",\"tokens\":[" + metadata + "]}");
        KSeFClient client = new DefaultKsefClient(http, PROPERTIES, serializer);
        var filters = new QueryTokensFiltersRev2();
        filters.setStatuses(List.of(QueryTokensFiltersRev2.Status.AwaitingApproval, QueryTokensFiltersRev2.Status.ApprovalExpired));
        filters.setDescription("Łódź & A");
        filters.setAuthorIdentifier("abc");
        filters.setAuthorIdentifierType(AuthorTokenIdentifier.IdentifierType.FINGERPRINT);
        filters.setValidFrom(OffsetDateTime.parse("2026-11-28T12:00:00+01:00"));
        filters.setValidTo(filters.getValidFrom().plusDays(5));

        var page = client.queryKsefTokensRev2(filters, "cursor", 20, "access");
        assertEquals("next", page.getContinuationToken());
        assertEquals(AuthenticationTokenRev2.Status.Failed, page.getTokens().getFirst().getStatus().getCode());
        assertAuthenticatedRequest(http.lastRequest, "GET", "/v2/tokens/rev2");
        assertEquals(Set.of("status=AwaitingApproval", "status=ApprovalExpired", "description=%C5%81%C3%B3d%C5%BA+%26+A",
                        "authorIdentifier=abc", "authorIdentifierType=Fingerprint", "pageSize=20",
                        "validFrom=2026-11-28T12%3A00%3A00%2B01%3A00", "validTo=2026-12-03T12%3A00%3A00%2B01%3A00"),
                Set.of(http.lastRequest.uri().getRawQuery().split("&")));
        assertEquals("cursor", http.lastRequest.headers().firstValue("x-continuation-token").orElseThrow());

        http.body = metadata;
        var token = client.getKsefTokenRev2("ref-1", "access");
        assertAuthenticatedRequest(http.lastRequest, "GET", "/v2/tokens/rev2/ref-1");
        assertEquals("ref-1", token.getReferenceNumber());
        assertEquals(AuthenticationTokenRev2.AuthorType.Fingerprint, token.getAuthorIdentifier().getType().getCode());
        assertEquals(AuthenticationTokenRev2.ContextType.InternalId, token.getContextIdentifier().getType().getCode());
        var permission = token.getRequestedPermissions().getFirst();
        assertEquals(AuthenticationTokenRev2.Permission.FutureValue, permission.getCode());
        assertEquals("NewPermission", permission.getRawCode());
        assertEquals("Nowe uprawnienie", permission.getDisplayName());
        assertEquals(filters.getValidFrom(), token.getValidFrom());
        assertEquals(filters.getValidTo(), token.getValidTo());
        assertNull(token.getLastUseDate());
        assertEquals("ActivationError", token.getFailure().getCode());
        assertEquals(List.of("detail"), token.getFailure().getDetails());
    }

    @Test
    public void queriesWithoutFiltersAndPreservesLegacyStatusParameters() throws Exception {
        var http = new StubHttpClient(200, "{\"tokens\":[]}");
        KSeFClient client = new DefaultKsefClient(http, PROPERTIES, serializer);
        assertTrue(client.queryKsefTokensRev2(null, null, null, "access").getTokens().isEmpty());
        assertNull(http.lastRequest.uri().getRawQuery());
        assertTrue(http.lastRequest.headers().firstValue("x-continuation-token").isEmpty());

        client.queryKsefTokens(List.of(AuthenticationTokenStatus.ACTIVE, AuthenticationTokenStatus.PENDING),
                null, null, null, null, null, "access");
        assertAuthenticatedRequest(http.lastRequest, "GET", "/v2/tokens");
        assertEquals("status=Active&status=Pending", http.lastRequest.uri().getRawQuery());
    }

    @Test
    public void approvesAndSimulatesApprovalExpiryWithBodylessPosts() throws Exception {
        var http = new StubHttpClient(204, "");
        KSeFClient client = new DefaultKsefClient(http, PROPERTIES, serializer);
        client.approveKsefToken("ref-1", "access");
        assertAuthenticatedRequest(http.lastRequest, "POST", "/v2/tokens/ref-1/approve");
        assertEquals(0, requestBody(http.lastRequest).length);

        client.expireKsefTokenApproval("ref-2", "access");
        assertAuthenticatedRequest(http.lastRequest, "POST", "/v2/testdata/tokens/ref-2/expire-approval");
        assertEquals(0, requestBody(http.lastRequest).length);
        http.status = 400;
        http.contentType = "application/problem+json";
        http.body = "{\"title\":\"Approval expired\",\"status\":400}";
        assertThrows(BadRequestApiException.class, () -> client.approveKsefToken("ref-2", "access"));
    }

    private static void assertAuthenticatedRequest(HttpRequest request, String method, String path) {
        assertEquals(method, request.method());
        assertEquals(path, request.uri().getPath());
        assertEquals("Bearer access", request.headers().firstValue("Authorization").orElseThrow());
    }

    @Test
    public void usesSelectedAdapterForHttpRequestsAndTypedResponses() throws Exception {
        StubHttpClient http = new StubHttpClient(204, "");
        var client = new DefaultKsefClient(http, PROPERTIES, serializer);
        var date = java.time.OffsetDateTime.parse("2026-11-08T12:00:00+02:00");
        client.updateCertificate("cert-1", new TestDataUpdateCertificateRequest(date), "access");
        assertEquals("{\"validTo\":\"2026-11-08T12:00:00+02:00\"}", new String(requestBody(http.lastRequest), StandardCharsets.UTF_8));
        http.status = 200;
        http.body = "[{\"publicKeyId\":\"key-1\",\"validFrom\":\"2026-11-08T12:00:00+02:00\"}]";
        var certificate = client.retrievePublicKeyCertificate().getFirst();
        assertEquals("key-1", certificate.getPublicKeyId());
        assertEquals(date, certificate.getValidFrom());

        var lighthouse = new DefaultLighthouseKsefClient(serializer, http, "https://example.invalid", Duration.ofSeconds(5), Map.of());
        http.body = "{\"status\":\"AVAILABLE\",\"messages\":[]}";
        assertEquals("AVAILABLE", lighthouse.getStatus().getStatus());
        http.body = "[{\"id\":\"message-1\",\"start\":\"2026-11-08T12:00:00+02:00\"}]";
        var message = lighthouse.getMessages().getFirst();
        assertEquals("message-1", message.getId());
        assertEquals(date, message.getStart());
    }

    @Test
    public void passesRequestAndGenericResponseThroughSuppliedSerializer() throws Exception {
        StubHttpClient http = new StubHttpClient(204, "");
        StubSerializer serializer = new StubSerializer();
        var client = new DefaultKsefClient(http, PROPERTIES, serializer);
        var request = new TestDataUpdateCertificateRequest();
        client.updateCertificate("cert-1", request, "access");
        assertSame(request, serializer.encodedValue);
        assertArrayEquals(serializer.encodedBytes, requestBody(http.lastRequest));
        assertTrue(serializer.decodedTypes.isEmpty()); // No JSON parsing for a 204 response.

        http.status = 200;
        http.body = "response bytes";
        var certificates = List.of(new PublicKeyCertificate());
        serializer.decodedValue = certificates;
        assertSame(certificates, client.retrievePublicKeyCertificate());
        assertEquals(new JsonType<List<PublicKeyCertificate>>() { }.getType(), serializer.decodedTypes.getFirst());
        assertArrayEquals(http.body.getBytes(StandardCharsets.UTF_8), serializer.decodedBytes);
    }

    @Test
    public void lighthouseUsesSuppliedSerializerForSuccessAndErrors() throws Exception {
        StubHttpClient http = new StubHttpClient(200, "response bytes");
        StubSerializer serializer = new StubSerializer();
        var client = new DefaultLighthouseKsefClient(serializer, http, "https://example.invalid",
                Duration.ofSeconds(5), Map.of());
        serializer.decodedValue = new KsefStatusResponse();
        assertSame(serializer.decodedValue, client.getStatus());
        serializer.decodedValue = new KsefMessagesResponse();
        assertSame(serializer.decodedValue, client.getMessages());
        http.status = 500;
        serializer.decodedValue = new ExceptionResponse();
        var error = assertThrows(KsefApiException.class, client::getStatus);
        assertSame(serializer.decodedValue, error.getExceptionResponse());
        assertEquals(List.of(KsefStatusResponse.class, KsefMessagesResponse.class, ExceptionResponse.class),
                serializer.decodedTypes);
    }

    @Test
    public void preservesRawXmlBodyAndHeaderObservation() throws Exception {
        StubHttpClient http = new StubHttpClient(202, "{}");
        StubSerializer serializer = new StubSerializer();
        var observation = new ResponseHeaderObservationProperties() {
            public ResponseHeaderObservationOptions getResponseHeaderObservationOptions() {
                return new ResponseHeaderObservationOptions(true, Set.of("X-System-Warning"));
            }
        };
        var client = new DefaultKsefClient(http, PROPERTIES, observation, serializer);
        String xml = "<AuthTokenRequest>żółć</AuthTokenRequest>";
        client.submitAuthTokenRequest(xml, false);
        assertArrayEquals(xml.getBytes(StandardCharsets.UTF_8), requestBody(http.lastRequest));
        assertNull(serializer.encodedValue);
        assertEquals(1, client.getResponseHeaderCaptureHandler().getCaptured().size());
    }

    @Test
    public void selectsAndRemovesResponseHeadersIndependently() throws Exception {
        var http = new StubHttpClient(200, "<Faktura/>");
        http.additionalHeaders = Map.of("X-Trace-Id", List.of("first", "second"));
        KSeFClient client = new DefaultKsefClient(http, PROPERTIES, serializer);
        var received = new HashMap<String, List<String>>();
        ResponseHeaderListener listener = (method, path, name, values) -> {
            assertEquals("GET", method);
            assertEquals("/v2/invoices/ksef/invoice-1", path);
            received.computeIfAbsent(name, ignored -> new ArrayList<>()).addAll(values);
        };
        client.addResponseHeaderListener("X-TRACE-ID", listener);
        client.addResponseHeaderListener("x-trace-id", listener);
        client.addResponseHeaderListener("Retry-After", listener);
        client.addResponseHeaderListener("X-Missing", listener);
        client.getInvoice("invoice-1", "access");
        assertEquals(Map.of("x-trace-id", List.of("first", "second"), "retry-after", List.of("7")), received);

        client.removeResponseHeaderListener("X-Trace-Id", listener);
        received.clear();
        client.getInvoice("invoice-1", "access");
        assertEquals(Map.of("retry-after", List.of("7")), received);
        assertTrue(client.getResponseHeaderCaptureHandler().getCaptured().isEmpty());
    }

    @Test
    public void deliversWarningValuesOncePerResponseWithoutBuffering() throws Exception {
        var http = new StubHttpClient(200, "<Faktura/>");
        var values = List.of("[A]: first | [B]: second", "[C]: third");
        http.systemWarnings = values;
        KSeFClient client = new DefaultKsefClient(http, PROPERTIES, serializer);
        var deliveries = new ArrayList<List<String>>();
        SystemWarningListener listener = (method, path, warnings) -> {
            assertEquals("GET", method);
            assertEquals("/v2/invoices/ksef/invoice-1", path);
            deliveries.add(warnings);
        };
        client.addSystemWarningListener(listener);
        client.addSystemWarningListener(listener);
        client.getInvoice("invoice-1", "access");
        http.systemWarnings = List.of();
        client.getInvoice("invoice-1", "access");
        client.removeSystemWarningListener(listener);
        http.systemWarnings = values;
        client.getInvoice("invoice-1", "access");
        assertEquals(List.of(values), deliveries);
        assertTrue(client.getResponseHeaderCaptureHandler().getCaptured().isEmpty());
    }

    @Test
    public void failingWarningListenerPreservesApiErrorAndOtherListeners() {
        var http = new StubHttpClient(400, "{\"title\":\"Bad Request\",\"status\":400}");
        http.contentType = "application/problem+json";
        KSeFClient client = new DefaultKsefClient(http, PROPERTIES, serializer);
        client.addSystemWarningListener((method, path, values) -> { throw new IllegalStateException("listener failed"); });
        var received = new ArrayList<String>();
        client.addSystemWarningListener((method, path, values) -> received.addAll(values));
        assertThrows(BadRequestApiException.class, () -> client.getInvoice("invoice-1", "access"));
        assertEquals(List.of("warning"), received);
    }

    @Test
    public void deliversWarningsInTheCallingThreadsOfASharedClient() throws Exception {
        var http = new StubHttpClient(200, "<Faktura/>");
        KSeFClient client = new DefaultKsefClient(http, PROPERTIES, serializer);
        ThreadLocal<String> observedPath = new ThreadLocal<>();
        client.addSystemWarningListener((method, path, values) -> observedPath.set(path));
        try (var executor = Executors.newFixedThreadPool(2)) {
            var calls = Stream.of("first", "second").map(invoice -> executor.submit(() -> {
                client.getInvoice(invoice, "access");
                return observedPath.get();
            })).toList();
            assertEquals("/v2/invoices/ksef/first", calls.getFirst().get());
            assertEquals("/v2/invoices/ksef/second", calls.getLast().get());
        }
    }

    @Test
    public void downloadsInvoiceWithHeadersFromTheSameResponse() throws Exception {
        String xml = "<Faktura>Łódź</Faktura>";
        StubHttpClient http = new StubHttpClient(200, xml);
        http.contentType = "application/xml";
        String acquisitionDate = "2026-11-24T15:30:42+01:00";
        String storageDate = "2026-11-24T15:30:43+01:00";
        String hash = Base64.getEncoder().encodeToString(java.security.MessageDigest.getInstance("SHA-256")
                .digest(xml.getBytes(StandardCharsets.UTF_8)));
        http.additionalHeaders = Map.of("X-Ms-Meta-Acquisition-Date", List.of(acquisitionDate),
                "x-ms-meta-permanent-storage-date", List.of(storageDate), "x-ms-meta-hash", List.of(hash));
        KSeFClient client = new DefaultKsefClient(http, PROPERTIES, serializer);

        var response = client.getInvoiceWithHeaders("invoice-1", "access");
        assertEquals("GET", http.lastRequest.method());
        assertEquals("/v2/invoices/ksef/invoice-1", http.lastRequest.uri().getPath());
        assertEquals("Bearer access", http.lastRequest.headers().firstValue("Authorization").orElseThrow());
        assertEquals(200, response.getStatusCode());
        assertArrayEquals(xml.getBytes(StandardCharsets.UTF_8), response.getXml());
        assertEquals(Optional.of(acquisitionDate), response.getAcquisitionDate());
        assertEquals(Optional.of(storageDate), response.getPermanentStorageDate());
        assertEquals(Optional.of(hash), response.getSha256Base64());
        assertEquals(List.of("warning"), response.getHeaders().allValues("X-System-Warning"));

        http.additionalHeaders = Map.of();
        var withoutMetadata = client.getInvoiceWithHeaders("invoice-2", "access");
        assertTrue(withoutMetadata.getAcquisitionDate().isEmpty());
        assertTrue(withoutMetadata.getPermanentStorageDate().isEmpty());
        assertTrue(withoutMetadata.getSha256Base64().isEmpty());
        assertArrayEquals(xml.getBytes(StandardCharsets.UTF_8), withoutMetadata.getXml());
        assertArrayEquals(xml.getBytes(StandardCharsets.UTF_8), client.getInvoice("invoice-2", "access"));
    }

    @Test
    public void invoiceDownloadPropagatesApiErrorsWithAndWithoutHeaders() {
        var http = new StubHttpClient(400, "{\"title\":\"Bad Request\",\"status\":400,\"detail\":\"Unknown invoice\"}");
        http.contentType = "application/problem+json";
        KSeFClient client = new DefaultKsefClient(http, PROPERTIES, serializer);
        assertThrows(BadRequestApiException.class, () -> client.getInvoiceWithHeaders("invoice-1", "access"));
        assertThrows(BadRequestApiException.class, () -> client.getInvoice("invoice-1", "access"));
    }

    @Test
    public void propagatesNeutralSerializationFailures() {
        StubHttpClient http = new StubHttpClient(200, "{}");
        StubSerializer serializer = new StubSerializer();
        serializer.failure = new JsonSerializationException("test failure");
        var client = new DefaultKsefClient(http, PROPERTIES, serializer);
        var writeError = assertThrows(SystemKSeFSDKException.class,
                () -> client.updateCertificate("cert-1", new TestDataUpdateCertificateRequest(), "access"));
        assertSame(serializer.failure, writeError.getCause());
        assertNull(http.lastRequest);
        var readError = assertThrows(KsefApiException.class, client::retrievePublicKeyCertificate);
        assertSame(serializer.failure, readError.getCause());

        http.status = 400;
        var apiError = assertThrows(KsefApiException.class, client::retrievePublicKeyCertificate);
        assertEquals(400, apiError.getCode());
        assertEquals("GET", apiError.getMethod());
        assertNotNull(apiError.getResponseHeaders());
        assertEquals(List.of(new JsonType<List<PublicKeyCertificate>>() { }.getType(),
                pl.akmf.ksef.sdk.client.model.exceptions.BadRequestProblemDetails.class,
                ExceptionResponse.class), serializer.decodedTypes);
    }

    @Test
    public void readsProblemDetailsThroughAdapterForAllSupportedStatuses() {
        Map<Integer, Class<? extends ApiException>> cases = Map.of(
                400, BadRequestApiException.class, 401, UnauthorizedApiException.class,
                403, ForbiddenApiException.class, 410, GoneApiException.class, 429, TooManyRequestsApiException.class);
        cases.forEach((status, expectedType) -> {
            try (var http = new StubHttpClient(status,
                    "{\"title\":\"API error\",\"status\":" + status + ",\"detail\":\"details\"}")) {
                http.contentType = "application/problem+json";
                var error = assertThrows(expectedType,
                        () -> new DefaultKsefClient(http, PROPERTIES, serializer).retrievePublicKeyCertificate());
                assertEquals((int) status, error.getCode());
            }
        });
    }

    @Test
    public void fallsBackToLegacyErrorsAndHonorsRetryAfter() {
        for (int status : new int[]{400, 401, 403, 410, 429}) {
            try (var http = new StubHttpClient(status, status == 429
                    ? "{\"status\":{\"code\":429,\"description\":\"Slow down\"}}"
                    : "{\"exception\":{\"serviceCode\":\"legacy\"}}")) {
                var error = assertThrows(KsefApiException.class,
                        () -> new DefaultKsefClient(http, PROPERTIES, serializer).retrievePublicKeyCertificate());
                assertEquals(status, error.getCode());
                if (status == 429) {
                    assertEquals(Integer.valueOf(7), error.getExceptionResponse().getStatus().getRetryAfterSeconds());
                    assertEquals(Duration.ofSeconds(7), error.getExceptionResponse().getStatus().getRecommendedDelay());
                } else {
                    assertEquals("legacy", error.getExceptionResponse().getException().getServiceCode());
                }
            }
        }
    }

    @Test
    public void preservesHttpErrorForEmptyNullAndMalformedErrorBodies() {
        for (int status : new int[]{400, 401, 403, 410, 429}) {
            for (String body : Arrays.asList(null, "", "null", "{", "[]", "{}")) {
                var error = assertThrows(KsefApiException.class,
                        () -> new DefaultKsefClient(new StubHttpClient(status, body), PROPERTIES,
                                serializer).retrievePublicKeyCertificate());
                assertEquals(status, error.getCode());
                assertEquals("GET", error.getMethod());
            }
        }
    }

    @Test
    public void lighthousePreservesHttpMetadataWhenErrorBodyCannotBeDecoded() {
        for (String body : Arrays.asList(null, "", "null", "{", "[]")) {
            var client = new DefaultLighthouseKsefClient(serializer,
                    new StubHttpClient(503, body), "https://example.invalid", Duration.ofSeconds(5), Map.of());
            var error = assertThrows(KsefApiException.class, client::getStatus);
            assertEquals(503, error.getCode());
            assertEquals("GET", error.getMethod());
            assertEquals("7", error.getResponseHeaders().firstValue("Retry-After").orElseThrow());
        }
    }

    @Test
    public void onlyMissingBodyAndJsonNullRepresentAbsentSuccessfulData() throws Exception {
        for (String body : Arrays.asList(null, "null")) {
            assertNull(new DefaultKsefClient(new StubHttpClient(200, body), PROPERTIES,
                    serializer).retrievePublicKeyCertificate());
        }
        var error = assertThrows(KsefApiException.class,
                () -> new DefaultKsefClient(new StubHttpClient(200, ""), PROPERTIES,
                        serializer).retrievePublicKeyCertificate());
        assertTrue(error.getCause() instanceof JsonSerializationException);
    }

    static byte[] requestBody(HttpRequest request) {
        var subscriber = HttpResponse.BodySubscribers.ofByteArray();
        request.bodyPublisher().orElseThrow().subscribe(new Flow.Subscriber<>() {
            public void onSubscribe(Flow.Subscription subscription) { subscriber.onSubscribe(subscription); }
            public void onNext(ByteBuffer buffer) { subscriber.onNext(List.of(buffer)); }
            public void onError(Throwable error) { subscriber.onError(error); }
            public void onComplete() { subscriber.onComplete(); }
        });
        return subscriber.getBody().toCompletableFuture().join();
    }

    /** Deliberately has no JSON-library implementation or dependencies. */
    private static final class StubSerializer implements JsonSerializer {
        private final byte[] encodedBytes = "{\"custom\":true}".getBytes(StandardCharsets.UTF_8);
        private final List<Type> decodedTypes = new ArrayList<>();
        private Object encodedValue;
        private Object decodedValue;
        private byte[] decodedBytes;
        private JsonSerializationException failure;

        public byte[] toJsonBytes(Object value) throws JsonSerializationException {
            if (failure != null) { throw failure; }
            encodedValue = value;
            return encodedBytes;
        }

        @SuppressWarnings("unchecked")
        public <T> T fromJson(byte[] json, JsonType<T> type) throws JsonSerializationException {
            decodedTypes.add(type.getType());
            decodedBytes = json;
            if (failure != null) { throw failure; }
            return (T) decodedValue;
        }

        public String name() { return "stub"; }
    }

    static class StubHttpClient extends HttpClient {
        int status;
        String body;
        String contentType = "application/json";
        private List<String> systemWarnings = List.of("warning");
        private Map<String, List<String>> additionalHeaders = Map.of();
        private HttpRequest lastRequest;

        StubHttpClient(int status, String body) {
            this.status = status;
            this.body = body;
        }

        public <T> HttpResponse<T> send(HttpRequest request, HttpResponse.BodyHandler<T> handler) {
            lastRequest = request;
            var headerMap = new HashMap<>(additionalHeaders);
            headerMap.put("Content-Type", List.of(contentType));
            headerMap.put("Retry-After", List.of("7"));
            if (!systemWarnings.isEmpty()) {
                headerMap.put("x-system-warning", systemWarnings);
            }
            var headers = HttpHeaders.of(headerMap, (k, v) -> true);
            var subscriber = handler.apply(new HttpResponse.ResponseInfo() {
                public int statusCode() { return status; }
                public HttpHeaders headers() { return headers; }
                public Version version() { return Version.HTTP_1_1; }
            });
            subscriber.onSubscribe(new Flow.Subscription() {
                public void request(long n) { }
                public void cancel() { }
            });
            if (body != null) { subscriber.onNext(List.of(ByteBuffer.wrap(body.getBytes(StandardCharsets.UTF_8)))); }
            subscriber.onComplete();
            T data = body == null ? null : subscriber.getBody().toCompletableFuture().join();
            return new HttpResponse<>() {
                public int statusCode() { return status; }
                public HttpRequest request() { return request; }
                public Optional<HttpResponse<T>> previousResponse() { return Optional.empty(); }
                public HttpHeaders headers() { return headers; }
                public T body() { return data; }
                public Optional<SSLSession> sslSession() { return Optional.empty(); }
                public URI uri() { return request.uri(); }
                public Version version() { return Version.HTTP_1_1; }
            };
        }

        public <T> CompletableFuture<HttpResponse<T>> sendAsync(HttpRequest r, HttpResponse.BodyHandler<T> h) { throw new UnsupportedOperationException(); }
        public <T> CompletableFuture<HttpResponse<T>> sendAsync(HttpRequest r, HttpResponse.BodyHandler<T> h, HttpResponse.PushPromiseHandler<T> p) { throw new UnsupportedOperationException(); }
        public Optional<CookieHandler> cookieHandler() { return Optional.empty(); }
        public Optional<Duration> connectTimeout() { return Optional.empty(); }
        public Redirect followRedirects() { return Redirect.NEVER; }
        public Optional<ProxySelector> proxy() { return Optional.empty(); }
        public SSLContext sslContext() { throw new UnsupportedOperationException(); }
        public SSLParameters sslParameters() { return new SSLParameters(); }
        public Optional<Authenticator> authenticator() { return Optional.empty(); }
        public Version version() { return Version.HTTP_1_1; }
        public Optional<Executor> executor() { return Optional.empty(); }
    }
}
