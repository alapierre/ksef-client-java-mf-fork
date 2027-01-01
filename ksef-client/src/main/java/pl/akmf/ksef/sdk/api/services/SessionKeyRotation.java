package pl.akmf.ksef.sdk.api.services;

import pl.akmf.ksef.sdk.client.interfaces.CryptographyService;
import pl.akmf.ksef.sdk.client.model.ApiException;
import pl.akmf.ksef.sdk.client.model.KsefErrors;
import pl.akmf.ksef.sdk.client.model.session.EncryptionData;
import pl.akmf.ksef.sdk.client.model.session.EncryptionInfo;

import java.util.Objects;

/** Obsługa rotacji klucza MF przy otwieraniu sesji i inicjowaniu eksportu. */
public final class SessionKeyRotation {
    private SessionKeyRotation() {}

    @FunctionalInterface
    public interface Operation<T> {
        T start(EncryptionInfo encryption) throws ApiException;
    }

    /** Ponawia tylko inicjalizację odrzuconą z kodem 21470, zachowując klucz AES i IV. */
    public static <T> T execute(CryptographyService crypto, EncryptionData data, Operation<T> operation) throws ApiException {
        Objects.requireNonNull(crypto, "crypto");
        try {
            return operation.start(data.encryptionInfo());
        } catch (ApiException error) {
            if (!KsefErrors.isPublicKeyRejected(error)) {
                throw error;
            }
            return operation.start(crypto.refreshEncryptionInfo(data));
        }
    }
}
