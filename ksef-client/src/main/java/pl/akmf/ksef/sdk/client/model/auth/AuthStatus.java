package pl.akmf.ksef.sdk.client.model.auth;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import pl.akmf.ksef.sdk.client.model.StatusInfo;
import pl.akmf.ksef.sdk.client.model.session.AuthenticationMethod;
import pl.akmf.ksef.sdk.client.model.session.AuthenticationMethodInfo;

import java.time.OffsetDateTime;

@Getter
@Setter
public class AuthStatus {
    private OffsetDateTime startDate;

    /** @deprecated API rev2 udostępnia authenticationMethodInfo. Wsparcie dawnego endpointu do 15.06.2027. */
    @Deprecated
    @Setter(AccessLevel.NONE) // Lombok would propagate @Deprecated to the existing non-deprecated setter.
    private AuthenticationMethod authenticationMethod;

    private AuthenticationMethodInfo authenticationMethodInfo;

    private StatusInfo status;

    private Boolean isTokenRedeemed;

    private OffsetDateTime lastTokenRefreshDate;

    private OffsetDateTime refreshTokenValidUntil;

    /** @deprecated Użyj {@link #getAuthenticationMethodInfo()}. */
    @Deprecated
    public AuthenticationMethod getAuthenticationMethod() {
        return authenticationMethod;
    }

    public void setAuthenticationMethod(AuthenticationMethod authenticationMethod) {
        this.authenticationMethod = authenticationMethod;
    }
}
