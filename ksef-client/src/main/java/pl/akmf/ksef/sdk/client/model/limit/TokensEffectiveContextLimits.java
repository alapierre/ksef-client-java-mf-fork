package pl.akmf.ksef.sdk.client.model.limit;

import lombok.Getter;
import lombok.Setter;

/** Maksymalna liczba tokenów wliczanych do limitu w bieżącym kontekście. */
@Getter
@Setter
public class TokensEffectiveContextLimits {
    private int maxTokens;
}
