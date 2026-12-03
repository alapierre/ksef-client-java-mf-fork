package pl.akmf.ksef.sdk.client.model.internalid;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class QueryInternalIdsResponse {
    private List<InternalId> internalIds;
    private String continuationToken;
}
