package pl.akmf.ksef.sdk.client.model.internalid;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
public class InternalId {
    private String id;
    private String name;
    private OffsetDateTime dateCreated;
}
