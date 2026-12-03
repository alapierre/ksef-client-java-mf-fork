package pl.akmf.ksef.sdk.client.model.certificate;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@NoArgsConstructor
@Setter
public class QueryCertificatesRequest {
    private String certificateSerialNumber;
    private String name;
    private CertificateType type;
    private CertificateListItemStatus status;
    private OffsetDateTime expiresAfter;
    private CertificateContextIdentifierType contextIdentifierType;
    private String contextIdentifierValue;

    public QueryCertificatesRequest(String certificateSerialNumber,
                                    String name,
                                    CertificateType type,
                                    CertificateListItemStatus status,
                                    OffsetDateTime expiresAfter) {
        this.certificateSerialNumber = certificateSerialNumber;
        this.name = name;
        this.type = type;
        this.status = status;
        this.expiresAfter = expiresAfter;
    }
}
