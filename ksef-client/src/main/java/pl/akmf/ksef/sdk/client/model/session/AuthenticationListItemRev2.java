package pl.akmf.ksef.sdk.client.model.session;

import lombok.Getter;
import lombok.Setter;
import pl.akmf.ksef.sdk.client.model.auth.AuthStatusRev2;

/** Status uwierzytelnienia rozszerzony o identyfikator sesji i oznaczenie bieżącej sesji. */
@Getter
@Setter
public class AuthenticationListItemRev2 extends AuthStatusRev2 {
    private String referenceNumber;
    private Boolean isCurrent;
}
