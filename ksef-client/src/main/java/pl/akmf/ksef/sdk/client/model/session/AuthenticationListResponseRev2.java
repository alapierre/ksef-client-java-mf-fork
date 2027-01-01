package pl.akmf.ksef.sdk.client.model.session;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class AuthenticationListResponseRev2 {
    private String continuationToken;
    private List<AuthenticationListItemRev2> items = new ArrayList<>();
}
