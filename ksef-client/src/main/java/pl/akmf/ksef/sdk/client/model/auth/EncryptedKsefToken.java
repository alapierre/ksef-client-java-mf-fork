package pl.akmf.ksef.sdk.client.model.auth;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** Zaszyfrowany token i identyfikator użytego klucza, oba w formacie Base64 dla żądania KSeF. */
@Getter
@RequiredArgsConstructor
public final class EncryptedKsefToken {
    private final String encryptedToken;
    private final String publicKeyId;
}
