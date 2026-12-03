package pl.akmf.ksef.sdk.client.model.certificate;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
public class CertificateInfo {
    private String certificateSerialNumber;
    private String name;
    private CertificateType type;
    private String commonName;
    private CertificateListItemStatus status;
    private SubjectCertificateIdentifier subjectIdentifier;
    private CertificateContextIdentifier contextIdentifier;
    private OffsetDateTime validFrom;
    private OffsetDateTime validTo;
    private OffsetDateTime lastUseDate;
    private OffsetDateTime requestDate;
}
