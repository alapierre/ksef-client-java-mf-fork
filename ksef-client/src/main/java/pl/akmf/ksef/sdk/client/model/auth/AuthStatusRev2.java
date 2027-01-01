package pl.akmf.ksef.sdk.client.model.auth;

import lombok.Getter;
import lombok.Setter;
import pl.akmf.ksef.sdk.client.model.StatusInfo;
import pl.akmf.ksef.sdk.client.model.session.AuthenticationMethod;
import pl.akmf.ksef.sdk.client.model.session.AuthenticationMethodInfo;
import pl.akmf.ksef.sdk.client.model.session.AuthenticationMethodInfo.AuthenticationMethodInfoCategory;

import java.time.OffsetDateTime;

/** Status operacji uwierzytelniania zwracany przez GET /auth/rev2/{referenceNumber}. */
@Getter
@Setter
public class AuthStatusRev2 {
    private OffsetDateTime startDate;
    private MethodInfo authenticationMethodInfo;
    private StatusInfo status;
    private Boolean isTokenRedeemed;
    private OffsetDateTime lastTokenRefreshDate;
    private OffsetDateTime refreshTokenValidUntil;

    @Getter
    @Setter
    public static class MethodInfo {
        private AuthenticationTokenRev2.Code<Category> category;
        private String code;
        private String displayName;
    }

    public enum Category {
        XadesSignature, NationalNode, Token, FutureValue
    }

    /** Zachowuje dotychczasowy model statusu dla klientów korzystających z getAuthStatus. */
    public AuthStatus toAuthStatus() {
        var result = new AuthStatus();
        result.setStartDate(startDate);
        result.setStatus(status);
        result.setIsTokenRedeemed(isTokenRedeemed);
        result.setLastTokenRefreshDate(lastTokenRefreshDate);
        result.setRefreshTokenValidUntil(refreshTokenValidUntil);
        if (authenticationMethodInfo != null) {
            var info = authenticationMethodInfo;
            var category = info.category == null ? null : info.category.getCode();
            var legacyCategory = switch (category) {
                case Token -> AuthenticationMethodInfoCategory.TOKEN;
                case XadesSignature -> AuthenticationMethodInfoCategory.XADES_SIGNATURE;
                case NationalNode -> AuthenticationMethodInfoCategory.NATIONAL_NODE;
                case FutureValue -> AuthenticationMethodInfoCategory.OTHER;
                case null -> AuthenticationMethodInfoCategory.OTHER;
            };
            result.setAuthenticationMethodInfo(new AuthenticationMethodInfo(legacyCategory, info.code, info.displayName));
            if (category == Category.Token) {
                result.setAuthenticationMethod(AuthenticationMethod.TOKEN);
            } else if (category == Category.XadesSignature) {
                result.setAuthenticationMethod(switch (info.code) {
                    case "xades.qualified-seal" -> AuthenticationMethod.QUALIFIEDSEAL;
                    case "xades.qualified-signature" -> AuthenticationMethod.QUALIFIEDSIGNATURE;
                    case "xades.internal-certificate" -> AuthenticationMethod.INTERNALCERTIFICATE;
                    case "xades.trusted-profile" -> AuthenticationMethod.TRUSTEDPROFILE;
                    case "xades.personal-signature" -> AuthenticationMethod.PERSONALSIGNATURE;
                    case "xades.peppol-signature" -> AuthenticationMethod.PEPPOL_SIGNATURE;
                    case null, default -> null;
                });
            }
        }
        return result;
    }
}
