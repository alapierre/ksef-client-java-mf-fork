package pl.akmf.ksef.sdk.client.model;

import pl.akmf.ksef.sdk.client.model.exceptions.BadRequestApiException;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.function.Predicate;

/** Kody biznesowe KSeF w odpowiedziach Problem Details i w starszym formacie exception. */
public final class KsefErrors {
    public static final int PUBLIC_KEY_REJECTED = 21470;

    private KsefErrors() {}

    public static boolean hasCode(ApiException error, int code) {
        return hasCode((Throwable) error, code);
    }

    /** Sprawdza kod biznesowy w podanym wyjątku i jego kolejnych przyczynach. */
    public static boolean hasCode(Throwable error, int code) {
        return anyApiException(error, api -> containsCode(api, code));
    }

    public static boolean isPublicKeyRejected(ApiException error) {
        return isPublicKeyRejected((Throwable) error);
    }

    /** Status HTTP 400 i kod 21470 muszą pochodzić z tego samego wyjątku API. */
    public static boolean isPublicKeyRejected(Throwable error) {
        return anyApiException(error, api -> api.getCode() == 400 && containsCode(api, PUBLIC_KEY_REJECTED));
    }

    private static boolean anyApiException(Throwable error, Predicate<ApiException> matches) {
        var seen = Collections.newSetFromMap(new IdentityHashMap<Throwable, Boolean>());
        for (Throwable cause = error; cause != null && seen.add(cause); cause = cause.getCause()) {
            if (cause instanceof ApiException api && matches.test(api)) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsCode(ApiException error, int code) {
        if (error instanceof BadRequestApiException badRequest) {
            var problem = badRequest.getBadRequestProblemDetails();
            return problem != null && problem.getErrors() != null
                    && problem.getErrors().stream().anyMatch(e -> e != null && e.getCode() == code);
        }
        var response = error.getExceptionResponse();
        if (response == null || response.getException() == null) {
            return false;
        }
        var details = response.getException().getExceptionDetailList();
        return details != null && details.stream().anyMatch(e -> e != null && e.getExceptionCode() == code);
    }
}
