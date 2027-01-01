package pl.akmf.ksef.sdk.client.model.limit;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GetContextLimitResponse {
    private TokensEffectiveContextLimits tokens;
    private OnlineSessionLimit onlineSession;
    private BatchSessionLimit batchSession;
    private CollectiveIdentifierSessionLimits collectiveIdentifier;

    public GetContextLimitResponse() {
    }

    public GetContextLimitResponse(OnlineSessionLimit onlineSession, BatchSessionLimit batchSession) {
        this.onlineSession = onlineSession;
        this.batchSession = batchSession;
    }

    public GetContextLimitResponse(OnlineSessionLimit onlineSession, BatchSessionLimit batchSession, CollectiveIdentifierSessionLimits collectiveIdentifier) {
        this.onlineSession = onlineSession;
        this.batchSession = batchSession;
        this.collectiveIdentifier = collectiveIdentifier;
    }
}
