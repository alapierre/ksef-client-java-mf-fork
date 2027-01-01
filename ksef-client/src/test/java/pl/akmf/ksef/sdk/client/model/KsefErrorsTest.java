package pl.akmf.ksef.sdk.client.model;

import org.junit.Test;
import pl.akmf.ksef.sdk.client.ExceptionDetails;
import pl.akmf.ksef.sdk.client.model.exceptions.BadRequestApiError;
import pl.akmf.ksef.sdk.client.model.exceptions.BadRequestApiException;
import pl.akmf.ksef.sdk.client.model.exceptions.BadRequestProblemDetails;
import pl.akmf.ksef.sdk.system.SystemKSeFSDKException;

import java.util.List;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class KsefErrorsTest {
    private static KsefApiException legacy(int status, int code) {
        var exception = new ExceptionObject();
        exception.setExceptionDetailList(List.of(new ExceptionDetails(code, "error", List.of())));
        return new KsefApiException(status, "legacy", null, new ExceptionResponse(exception));
    }

    private static BadRequestApiException problem(int code) {
        var details = new BadRequestProblemDetails();
        details.setErrors(List.of(new BadRequestApiError(code, "error", List.of())));
        return new BadRequestApiException(400, "problem", details);
    }

    @Test
    public void findsLegacyCodeInsideAsyncAndSdkWrappers() {
        Throwable error = new CompletionException(new SystemKSeFSDKException("operation", legacy(400, 21470)));
        assertTrue(KsefErrors.hasCode(error, 21470));
        assertTrue(KsefErrors.isPublicKeyRejected(error));
        assertFalse(KsefErrors.hasCode(error, 400));
    }

    @Test
    public void existingApiExceptionOverloadsFollowWrappedProblemDetails() {
        ApiException error = new KsefApiException(new ExecutionException(problem(21470)));
        assertTrue(KsefErrors.hasCode(error, 21470));
        assertTrue(KsefErrors.isPublicKeyRejected(error));
    }

    @Test
    public void checksBothOuterAndInnerApiErrors() {
        var outer = problem(21111);
        outer.initCause(new RuntimeException(legacy(400, 21470)));
        assertTrue(KsefErrors.hasCode(outer, 21111));
        assertTrue(KsefErrors.hasCode(outer, 21470));
        assertTrue(KsefErrors.isPublicKeyRejected(outer));
    }

    @Test
    public void doesNotCombineHttpStatusAndBusinessCodeFromDifferentErrors() {
        var outer = problem(21111);
        outer.initCause(legacy(503, 21470));
        assertTrue(KsefErrors.hasCode(outer, 21470));
        assertFalse(KsefErrors.isPublicKeyRejected(outer));
    }

    @Test
    public void ignoresNullMessagesAndSuppressedExceptions() {
        assertFalse(KsefErrors.hasCode(null, 21470));
        assertFalse(KsefErrors.isPublicKeyRejected((Throwable) null));
        var error = new RuntimeException("HTTP 400: 21470");
        error.addSuppressed(problem(21470));
        assertFalse(KsefErrors.hasCode(error, 21470));
        assertFalse(KsefErrors.isPublicKeyRejected(error));
    }

    @Test(timeout = 2000)
    public void stopsAtCauseCycleAndStillFindsCodesInsideIt() {
        var outer = new Exception("wrapper");
        var inner = legacy(400, 21111);
        outer.initCause(inner);
        inner.initCause(outer);
        assertTrue(KsefErrors.hasCode(outer, 21111));
        assertFalse(KsefErrors.hasCode(outer, 21470));
        assertFalse(KsefErrors.isPublicKeyRejected(outer));
    }
}
