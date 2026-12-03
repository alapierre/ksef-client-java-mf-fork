package pl.akmf.ksef.sdk.client.model.certificate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CertificateContextIdentifier {
    private CertificateContextIdentifierType type;
    private String value;
}
