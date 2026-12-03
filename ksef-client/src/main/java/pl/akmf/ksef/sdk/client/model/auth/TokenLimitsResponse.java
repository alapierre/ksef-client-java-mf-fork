package pl.akmf.ksef.sdk.client.model.auth;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TokenLimitsResponse {
    private int remaining;
    private int limit;
}
