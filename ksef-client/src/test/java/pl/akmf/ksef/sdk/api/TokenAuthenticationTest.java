package pl.akmf.ksef.sdk.api;

import io.alapierre.ksef.batch.BatchHelper;
import io.alapierre.ksef.batch.model.BatchConfig;
import io.alapierre.ksef.batch.model.InvoiceItem;
import io.alapierre.ksef.json.JsonSerializer;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import pl.akmf.ksef.sdk.api.builders.certificate.CertificateBuilders;
import pl.akmf.ksef.sdk.api.services.DefaultCertificateService;
import pl.akmf.ksef.sdk.api.services.DefaultCryptographyService;
import pl.akmf.ksef.sdk.client.interfaces.KSeFClient;
import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.KsefApiException;
import pl.akmf.ksef.sdk.client.model.KsefErrors;
import pl.akmf.ksef.sdk.client.model.auth.AuthKsefTokenRequest;
import pl.akmf.ksef.sdk.client.model.auth.AuthenticationChallengeResponse;
import pl.akmf.ksef.sdk.client.model.auth.ContextIdentifier;
import pl.akmf.ksef.sdk.client.model.certificate.SelfSignedCertificate;
import pl.akmf.ksef.sdk.client.model.exceptions.BadRequestApiException;
import pl.akmf.ksef.sdk.client.model.exceptions.TooManyRequestsApiException;
import pl.akmf.ksef.sdk.client.model.session.AuthenticationMethod;
import pl.akmf.ksef.sdk.client.model.session.AuthenticationMethodInfo.AuthenticationMethodInfoCategory;
import pl.akmf.ksef.sdk.client.model.invoice.InvoiceExportFilters;
import pl.akmf.ksef.sdk.client.model.invoice.InvoiceExportRequest;
import pl.akmf.ksef.sdk.client.model.session.EncryptionData;
import pl.akmf.ksef.sdk.client.model.session.EncryptionInfo;
import pl.akmf.ksef.sdk.client.model.session.FormCode;
import pl.akmf.ksef.sdk.client.model.session.SchemaVersion;
import pl.akmf.ksef.sdk.client.model.session.SessionValue;
import pl.akmf.ksef.sdk.client.model.session.SystemCode;
import pl.akmf.ksef.sdk.client.model.session.batch.BatchFileInfo;
import pl.akmf.ksef.sdk.client.model.session.batch.BatchPartSendingInfo;
import pl.akmf.ksef.sdk.client.model.session.batch.OpenBatchSessionRequest;
import pl.akmf.ksef.sdk.client.model.session.batch.PackagePartSignatureInitResponseType;
import pl.akmf.ksef.sdk.client.model.session.online.OpenOnlineSessionRequest;
import pl.akmf.ksef.sdk.system.SystemKSeFSDKException;

import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.spec.MGF1ParameterSpec;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.Executors;

import static org.junit.Assert.*;
import static pl.akmf.ksef.sdk.api.JsonSerializerClientTest.PROPERTIES;
import static pl.akmf.ksef.sdk.api.JsonSerializerClientTest.requestBody;

@RunWith(Parameterized.class)
public class TokenAuthenticationTest {
    private static final String CERTS = "/v2/security/public-key-certificates";
    private static final String ONLINE = "/v2/sessions/online";
    private static final String BATCH = "/v2/sessions/batch";
    private static final String EXPORT = "/v2/invoices/exports";
    private static final FormCode FORM = new FormCode(SystemCode.FA_3, SchemaVersion.VERSION_1_0E, SessionValue.FA);
    private static final String AUTH = "/v2/auth/ksef-token";
    private static final String ACCEPTED = """
            {"referenceNumber":"ref","authenticationToken":{"token":"auth-token","validUntil":"2027-01-01T10:00:00Z"}}
            """;
    private static final String REJECTED = """
            {"exception":{"exceptionDetailList":[{"exceptionCode":21470,"exceptionDescription":"key rejected"}]}}
            """;
    private static final String PROBLEM = """
            {"title":"Bad request","status":400,"errors":[{"code":21470,"description":"key rejected"}]}
            """;
    private static final AuthenticationChallengeResponse CHALLENGE =
            new AuthenticationChallengeResponse("challenge", Instant.ofEpochMilli(1782907200123L));
    private static final ContextIdentifier CONTEXT = new ContextIdentifier(ContextIdentifier.IdentifierType.NIP, "1111111111");
    private static final SelfSignedCertificate OLD = generateCertificate();
    private static final SelfSignedCertificate NEW = generateCertificate();

    private static SelfSignedCertificate generateCertificate() {
        var name = new CertificateBuilders().buildForOrganization("Test", "1111111111", "MF", "PL");
        return new DefaultCertificateService().generateSelfSignedCertificateRsa(name);
    }

    @Parameterized.Parameters(name = "{0}")
    public static Object[][] serializers() {
        return JsonSerializerClientTest.serializers();
    }

    private final JsonSerializer json;
    private final ScriptedHttpClient http = new ScriptedHttpClient();
    private final KSeFClient client;
    private final OffsetDateTime now = OffsetDateTime.now();

    public TokenAuthenticationTest(String name, JsonSerializer json) {
        assertEquals(name, json.name());
        this.json = json;
        client = new DefaultKsefClient(http, PROPERTIES, json);
    }

    private String certificate(SelfSignedCertificate key, String id, OffsetDateTime from, OffsetDateTime to) throws Exception {
        return """
                {"certificate":"%s","validFrom":"%s","validTo":"%s","usage":["KsefTokenEncryption"]%s}
                """.formatted(Base64.getEncoder().encodeToString(key.certificate().getEncoded()), from, to,
                id == null ? "" : ",\"publicKeyId\":\"" + id + "\"");
    }

    private void certificates(SelfSignedCertificate key, String id) throws Exception {
        http.expect(CERTS, 200, "[" + certificate(key, id, now.minusDays(1), now.plusDays(1)) + "]");
    }

    private DefaultCryptographyService initialKeys() throws Exception {
        certificates(OLD, "b2xk");
        return new DefaultCryptographyService(client);
    }

    @Test
    public void parsesPkcs8PrivateKeysWithTheRequestedAlgorithm() throws Exception {
        var crypto = initialKeys();
        var rsa = OLD.getPrivateKey().getEncoded();
        var ec = KeyPairGenerator.getInstance("EC").generateKeyPair().getPrivate().getEncoded();
        assertArrayEquals(rsa, crypto.parseRsaPrivateKeyFromPem(rsa).getEncoded());
        assertArrayEquals(ec, crypto.parseEcdsaPrivateKeyFromPem(ec).getEncoded());
        assertThrows(SystemKSeFSDKException.class, () -> crypto.parseRsaPrivateKeyFromPem(ec));
        assertThrows(SystemKSeFSDKException.class, () -> crypto.parseEcdsaPrivateKeyFromPem(rsa));
    }

    @Test
    public void reencryptsOnlyOnceForSameChallengeAndPreservesIpPolicy() throws Exception {
        var crypto = initialKeys();
        http.expect(AUTH, 400, REJECTED);
        certificates(NEW, "bmV3");
        http.expect(AUTH, 202, ACCEPTED);
        var policy = new AuthKsefTokenRequest.IpAddressPolicy(AuthKsefTokenRequest.IpChangePolicyEnum.REJECT, null);
        var result = client.authenticateByKSeFToken(crypto, CHALLENGE, CONTEXT, "token", policy);
        assertEquals("ref", result.getReferenceNumber());
        assertEquals("auth-token", result.getAuthenticationToken().getToken());
        assertEquals(2, http.posts.size());
        for (int i = 0; i < 2; i++) {
            var request = json.fromJson(requestBody(http.posts.get(i)), AuthKsefTokenRequest.class);
            assertEquals("challenge", request.getChallenge());
            assertEquals(CONTEXT.getValue(), request.getContextIdentifier().getValue());
            assertEquals(policy.getOnClientIpChange(), request.getIpAddressPolicy().getOnClientIpChange());
            assertEquals(i == 0 ? "b2xk" : "bmV3", request.getPublicKeyId());
            assertPayload(i == 0 ? OLD : NEW, request.getEncryptedToken());
        }
        assertEquals("bmV3", crypto.getKsefToken().getPublicKeyId());
    }

    private static void assertPayload(SelfSignedCertificate key, String ciphertext) throws Exception {
        assertEquals("token|1782907200123", new String(decrypt(key, ciphertext), StandardCharsets.UTF_8));
    }

    private static byte[] decrypt(SelfSignedCertificate key, String ciphertext) throws Exception {
        var cipher = Cipher.getInstance("RSA/ECB/OAEPPadding");
        cipher.init(Cipher.DECRYPT_MODE, key.getPrivateKey(),
                new OAEPParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT));
        return cipher.doFinal(Base64.getDecoder().decode(ciphertext));
    }

    @Test
    public void derivesMissingIdFromSubjectPublicKeyInfoAndAcceptsFirstAttempt() throws Exception {
        certificates(OLD, null);
        var crypto = new DefaultCryptographyService(client);
        http.expect(AUTH, 202, ACCEPTED);
        client.authenticateByKSeFToken(crypto, CHALLENGE, CONTEXT, "token");
        var request = json.fromJson(requestBody(http.posts.getFirst()), AuthKsefTokenRequest.class);
        var expected = MessageDigest.getInstance("SHA-256").digest(OLD.keyPair().getPublic().getEncoded());
        assertEquals(Base64.getEncoder().encodeToString(expected), request.getPublicKeyId());
        assertPayload(OLD, request.getEncryptedToken());
    }

    @Test
    public void stopsAfterSecondRejectionAndReturnsRetryError() throws Exception {
        var crypto = initialKeys();
        http.expect(AUTH, 400, PROBLEM);
        certificates(NEW, "bmV3");
        http.expect(AUTH, 400, REJECTED);
        var failure = assertThrows(KsefApiException.class,
                () -> client.authenticateByKSeFToken(crypto, CHALLENGE, CONTEXT, "token"));
        assertTrue(KsefErrors.isPublicKeyRejected(failure));
        assertFalse(KsefErrors.hasCode(failure, 400));
        assertEquals(21470, failure.getExceptionResponse().getException().getExceptionDetailList().getFirst().getExceptionCode());
        assertEquals(2, http.posts.size());
    }

    @Test
    public void retainsRetryAfterWhenTheSecondAttemptIsRateLimited() throws Exception {
        var crypto = initialKeys();
        http.expect(AUTH, 400, REJECTED);
        certificates(NEW, "bmV3");
        http.expect(AUTH, 429, """
                {"title":"Too many requests","status":429}
                """);
        var failure = assertThrows(TooManyRequestsApiException.class,
                () -> client.authenticateByKSeFToken(crypto, CHALLENGE, CONTEXT, "token"));
        assertEquals(429, failure.getCode());
        assertEquals("7", failure.getResponseHeaders().firstValue("Retry-After").orElseThrow());
        assertEquals(2, http.posts.size());
    }

    @Test
    public void refreshLoadsBothUsagesAndKeepsSessionKeySeparate() throws Exception {
        var crypto = initialKeys();
        var token = certificate(NEW, "new", now.minusHours(1), now.plusDays(1));
        var session = certificate(OLD, "session", now.minusHours(2), now.plusDays(1))
                .replace("KsefTokenEncryption", "SymmetricKeyEncryption");
        http.expect(CERTS, 200, "[" + token + "," + session + "]");
        var data = crypto.getEncryptionData();
        assertEquals("session", data.encryptionInfo().getPublicKeyId());
        assertArrayEquals(data.cipherKey(), decrypt(OLD, data.encryptedCipherKey()));
        var encrypted = crypto.encryptKsefTokenWithKeyId("token", CHALLENGE.getTimestamp());
        assertEquals("new", encrypted.getPublicKeyId());
        assertPayload(NEW, encrypted.getEncryptedToken());
    }

    @Test
    public void propagatesRefreshFailureWithoutPostingAgain() throws Exception {
        var crypto = initialKeys();
        http.expect(AUTH, 400, REJECTED);
        http.expect(CERTS, 503, "{}");
        var failure = assertThrows(ApiException.class,
                () -> client.authenticateByKSeFToken(crypto, CHALLENGE, CONTEXT, "token"));
        assertEquals(503, failure.getCode());
        assertTrue(failure.getUrl().endsWith(CERTS));
        assertEquals(1, http.posts.size());
    }

    @Test
    public void doesNotRetryOtherErrorsOrPreEncryptedRequests() throws Exception {
        var crypto = initialKeys();
        http.expect(AUTH, 400, PROBLEM.replace("21470", "21111"));
        var failure = assertThrows(BadRequestApiException.class,
                () -> client.authenticateByKSeFToken(crypto, CHALLENGE, CONTEXT, "token"));
        assertTrue(KsefErrors.hasCode(failure, 21111));
        assertFalse(KsefErrors.isPublicKeyRejected(failure));
        assertEquals(21111, failure.getBadRequestProblemDetails().getErrors().getFirst().getCode());
        http.expect(AUTH, 400, REJECTED);
        var request = new AuthKsefTokenRequest("challenge", CONTEXT, "encrypted", null);
        assertThrows(KsefApiException.class, () -> client.authenticateByKSeFToken(request));
        assertEquals(2, http.posts.size());
    }

    @Test
    public void concurrentCallersRefreshExpiringCertificateOnceAndChooseNewestValidKey() throws Exception {
        var old = certificate(OLD, "old", now.minusDays(2), now.plusSeconds(60));
        http.expect(CERTS, 200, "[" + old + "]");
        var crypto = new DefaultCryptographyService(client);
        http.expect(CERTS, 200, "[" + String.join(",",
                certificate(NEW, "new", now.minusHours(1), now.plusDays(1)), old,
                certificate(OLD, "future", now.plusHours(1), now.plusDays(2)),
                certificate(OLD, "expired", now.minusMinutes(10), now.minusMinutes(5))) + "]");
        try (var executor = Executors.newFixedThreadPool(4)) {
            var tasks = java.util.stream.IntStream.range(0, 8)
                    .mapToObj(i -> executor.submit(() -> crypto.encryptKsefTokenWithKeyId("token", CHALLENGE.getTimestamp())))
                    .toList();
            for (var task : tasks) {
                var encrypted = task.get();
                assertEquals("new", encrypted.getPublicKeyId());
                assertPayload(NEW, encrypted.getEncryptedToken());
            }
        }
        assertTrue(http.responses.isEmpty());
    }

    @Test
    public void missingReplacementKeyStopsRetry() throws Exception {
        var crypto = initialKeys();
        http.expect(AUTH, 400, REJECTED);
        http.expect(CERTS, 200, "[]");
        assertThrows(SystemKSeFSDKException.class,
                () -> client.authenticateByKSeFToken(crypto, CHALLENGE, CONTEXT, "token"));
        assertEquals(1, http.posts.size());
    }

    @Test
    public void pollsRev2ForTokenAndXadesAndRetainsUnknownCategory() throws Exception {
        String body = """
                {"startDate":"2027-01-01T09:00:00Z","authenticationMethodInfo":{
                 "category":{"code":"%s","rawCode":"%s","displayName":"Category"},"code":"%s","displayName":"Method"},
                 "status":{"code":%d,"description":"status"},"isTokenRedeemed":false,
                 "refreshTokenValidUntil":"2027-01-02T09:00:00Z","lastTokenRefreshDate":"2027-01-01T09:10:00Z"}
                """;
        String path = "/v2/auth/rev2/ref";
        http.expect(path, 200, body.formatted("Token", "Token", "token", 100));
        var pending = client.getAuthStatus("ref", "auth-token");
        assertEquals(AuthenticationMethod.TOKEN, pending.getAuthenticationMethod());
        assertEquals(100, pending.getStatus().getCode().intValue());
        http.expect(path, 200, body.formatted("XadesSignature", "XadesSignature", "xades.qualified-seal", 200));
        var done = client.getAuthStatus("ref", "auth-token");
        assertEquals(AuthenticationMethod.QUALIFIEDSEAL, done.getAuthenticationMethod());
        assertEquals(AuthenticationMethodInfoCategory.XADES_SIGNATURE, done.getAuthenticationMethodInfo().getCategory());
        assertEquals(200, done.getStatus().getCode().intValue());
        assertEquals(Boolean.FALSE, done.getIsTokenRedeemed());
        assertEquals(OffsetDateTime.parse("2027-01-02T09:00:00Z"), done.getRefreshTokenValidUntil());
        http.expect(path, 200, body.formatted("FutureValue", "FutureMethod", "new", 450));
        var future = client.getAuthStatusRev2("ref", "auth-token");
        assertEquals("FutureMethod", future.getAuthenticationMethodInfo().getCategory().getRawCode());
        assertEquals(AuthenticationMethodInfoCategory.OTHER, future.toAuthStatus().getAuthenticationMethodInfo().getCategory());
        assertEquals(450, future.getStatus().getCode().intValue());
    }

    private void sessionCertificate(SelfSignedCertificate key, String id) throws Exception {
        var cert = certificate(key, id, now.minusHours(1), now.plusDays(1))
                .replace("KsefTokenEncryption", "SymmetricKeyEncryption");
        http.expect(CERTS, 200, "[" + cert + "]");
    }

    private DefaultCryptographyService expectRotation(String path) throws Exception {
        sessionCertificate(OLD, "old");
        var crypto = new DefaultCryptographyService(client);
        http.expect(path, 400, PROBLEM);
        sessionCertificate(NEW, "new");
        http.expect(path, 201, """
                {"referenceNumber":"ref","partUploadRequests":[{"ordinalNumber":1}]}
                """);
        return crypto;
    }

    private void checkRotation(EncryptionData data, EncryptionInfo before, EncryptionInfo after) throws Exception {
        assertEquals(2, http.posts.size());
        assertEquals("old", before.getPublicKeyId());
        assertEquals("new", after.getPublicKeyId());
        assertEquals(data.encryptedCipherKey(), before.getEncryptedSymmetricKey());
        assertEquals(Base64.getEncoder().encodeToString(data.cipherIv()), before.getInitializationVector());
        assertEquals(before.getInitializationVector(), after.getInitializationVector());
        assertArrayEquals(data.cipherKey(), decrypt(OLD, before.getEncryptedSymmetricKey()));
        assertArrayEquals(data.cipherKey(), decrypt(NEW, after.getEncryptedSymmetricKey()));
        assertEquals("old", data.encryptionInfo().getPublicKeyId());
        assertTrue(http.responses.isEmpty());
    }

    @Test
    public void onlineRetryPreservesFormAndFeature() throws Exception {
        var crypto = expectRotation(ONLINE);
        var data = crypto.getEncryptionData();
        var result = client.openOnlineSession(crypto, data, FORM, "access", "feature");
        assertEquals("ref", result.getReferenceNumber());
        var first = json.fromJson(requestBody(http.posts.getFirst()), OpenOnlineSessionRequest.class);
        var retry = json.fromJson(requestBody(http.posts.getLast()), OpenOnlineSessionRequest.class);
        checkRotation(data, first.getEncryption(), retry.getEncryption());
        assertEquals(FORM.getSystemCode(), retry.getFormCode().getSystemCode());
        for (var post : http.posts) {
            assertEquals("feature", post.headers().firstValue("X-KSeF-Feature").orElseThrow());
        }
    }

    @Test
    public void batchRetryPreservesFileAndOfflineFlag() throws Exception {
        var crypto = expectRotation(BATCH);
        var data = crypto.getEncryptionData();
        var batch = new BatchFileInfo(100, "hash", List.of());
        client.openBatchSession(crypto, data, FORM, batch, true, "access", "feature");
        var first = json.fromJson(requestBody(http.posts.getFirst()), OpenBatchSessionRequest.class);
        var retry = json.fromJson(requestBody(http.posts.getLast()), OpenBatchSessionRequest.class);
        checkRotation(data, first.getEncryption(), retry.getEncryption());
        assertEquals("hash", retry.getBatchFile().getFileHash());
        assertTrue(retry.isOfflineMode());
        assertEquals("feature", http.posts.getLast().headers().firstValue("X-KSeF-Feature").orElseThrow());
    }

    @Test
    public void exportRetryPreservesFiltersAndMetadataFlag() throws Exception {
        var crypto = expectRotation(EXPORT);
        var data = crypto.getEncryptionData();
        var filters = new InvoiceExportFilters();
        filters.setInvoiceNumber("FV/1");
        client.initAsyncQueryInvoice(crypto, data, filters, true, "access");
        var first = json.fromJson(requestBody(http.posts.getFirst()), InvoiceExportRequest.class);
        var retry = json.fromJson(requestBody(http.posts.getLast()), InvoiceExportRequest.class);
        checkRotation(data, first.getEncryption(), retry.getEncryption());
        assertTrue(retry.isOnlyMetadata());
        assertEquals("FV/1", retry.getFilters().getInvoiceNumber());
    }

    @Test
    public void batchHelperReusesPreparedCiphertextAndUploadsOnlyOnce() throws Exception {
        checkPreparedBatchRotation(false);
    }

    @Test
    public void changingInvoiceHashesDoesNotLoseThePreparedBatchKey() throws Exception {
        checkPreparedBatchRotation(true);
    }

    private void checkPreparedBatchRotation(boolean clearInvoiceHashes) throws Exception {
        var crypto = expectRotation(BATCH);
        var uploads = new ArrayList<byte[]>();
        var uploadingClient = new DefaultKsefClient(http, PROPERTIES, json) {
            @Override
            public void singleBatchPartSendingProcess(BatchPartSendingInfo part,
                    PackagePartSignatureInitResponseType instruction, List<String> errors) {
                uploads.add(part.getData());
            }
        };
        var helper = new BatchHelper(crypto, uploadingClient);
        var directory = Files.createTempDirectory("batch-rotation-");
        var invoice = new InvoiceItem("id", "invoice.xml", "<invoice/>".getBytes(StandardCharsets.UTF_8), "hash");
        var result = helper.prepareBatch(() -> List.of(invoice).iterator(), new BatchConfig(directory, 4096, true));
        try {
            byte[] prepared = Files.readAllBytes(result.parts().getFirst().cipherPath());
            if (clearInvoiceHashes) {
                assertFalse(result.invoiceHashes().isEmpty());
                result.invoiceHashes().clear();
            }
            helper.sendBatch(result, "access", FORM);
            assertEquals(1, uploads.size());
            assertArrayEquals(prepared, uploads.getFirst());
            var first = json.fromJson(requestBody(http.posts.getFirst()), OpenBatchSessionRequest.class);
            var retry = json.fromJson(requestBody(http.posts.getLast()), OpenBatchSessionRequest.class);
            var aes = decrypt(OLD, result.encryptedCipherKey());
            checkRotation(new EncryptionData(aes, result.iv(), result.encryptedCipherKey(), first.getEncryption()),
                    first.getEncryption(), retry.getEncryption());
            byte[] zip = crypto.decryptBytesWithAes256(prepared, aes, result.iv());
            assertEquals(result.zipHash(), crypto.getMetaData(zip).getHashSHA());
            assertEquals(result.zipHash(), retry.getBatchFile().getFileHash());
        } finally {
            helper.removeEncryptedParts(result);
            Files.deleteIfExists(directory);
        }
    }

    @Test
    public void sessionRetriesOnlyOnceAndOnlyForExplicitKeyRejection() throws Exception {
        sessionCertificate(OLD, null);
        var crypto = new DefaultCryptographyService(client);
        var data = crypto.getEncryptionData();
        var digest = MessageDigest.getInstance("SHA-256").digest(OLD.keyPair().getPublic().getEncoded());
        assertEquals(Base64.getEncoder().encodeToString(digest), data.encryptionInfo().getPublicKeyId());
        http.expect(ONLINE, 503, REJECTED);
        var serverError = assertThrows(ApiException.class, () -> client.openOnlineSession(crypto, data, FORM, "access"));
        assertFalse(KsefErrors.isPublicKeyRejected(serverError));
        http.expect(ONLINE, 400, REJECTED);
        sessionCertificate(NEW, "new");
        http.expect(ONLINE, 400, PROBLEM);
        var failure = assertThrows(BadRequestApiException.class, () -> client.openOnlineSession(crypto, data, FORM, "access"));
        assertTrue(KsefErrors.isPublicKeyRejected(failure));
        assertEquals(3, http.posts.size());
    }

    @Test
    public void failedSessionRefreshDoesNotRetryOrMaskTheFailure() throws Exception {
        sessionCertificate(OLD, "old");
        var crypto = new DefaultCryptographyService(client);
        var data = crypto.getEncryptionData();
        http.expect(EXPORT, 400, REJECTED);
        http.expect(CERTS, 429, """
                {"title":"Too many requests","status":429}
                """);
        var failure = assertThrows(TooManyRequestsApiException.class,
                () -> client.initAsyncQueryInvoice(crypto, data, new InvoiceExportFilters(), false, "access"));
        assertEquals("7", failure.getResponseHeaders().firstValue("Retry-After").orElseThrow());
        assertEquals(1, http.posts.size());
    }

    private static class ScriptedHttpClient extends JsonSerializerClientTest.StubHttpClient {
        private record Response(String path, int status, String body) {}
        private final ArrayDeque<Response> responses = new ArrayDeque<>();
        private final List<HttpRequest> posts = new ArrayList<>();

        ScriptedHttpClient() {
            super(200, "");
        }

        void expect(String path, int status, String body) {
            responses.add(new Response(path, status, body));
        }

        @Override
        public synchronized <T> HttpResponse<T> send(HttpRequest request, HttpResponse.BodyHandler<T> handler) {
            var next = responses.poll();
            assertNotNull("Unexpected request " + request.uri(), next);
            assertEquals(next.path, request.uri().getPath());
            boolean post = List.of(AUTH, ONLINE, BATCH, EXPORT).contains(next.path);
            assertEquals(post ? "POST" : "GET", request.method());
            if (post) {
                posts.add(request);
                if (!AUTH.equals(next.path)) {
                    assertEquals("Bearer access", request.headers().firstValue("Authorization").orElseThrow());
                }
            } else if (!CERTS.equals(next.path)) {
                assertEquals("Bearer auth-token", request.headers().firstValue("Authorization").orElseThrow());
            }
            status = next.status;
            body = next.body;
            contentType = body.contains("\"title\"") ? "application/problem+json" : "application/json";
            return super.send(request, handler);
        }
    }
}
