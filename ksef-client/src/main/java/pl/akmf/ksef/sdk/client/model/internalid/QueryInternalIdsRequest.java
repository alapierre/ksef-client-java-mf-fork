package pl.akmf.ksef.sdk.client.model.internalid;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class QueryInternalIdsRequest {
    private String id;
    private String name;
}
