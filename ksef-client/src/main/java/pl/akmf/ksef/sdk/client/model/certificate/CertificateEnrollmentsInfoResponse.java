package pl.akmf.ksef.sdk.client.model.certificate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CertificateEnrollmentsInfoResponse {
    private String givenName;
    private String surname;
    private String commonName;
    private String serialNumber;
    private String countryName;
    private String uniqueIdentifier;
    private String organizationName;
    private String organizationIdentifier;
    private String organizationalUnitName;
}
