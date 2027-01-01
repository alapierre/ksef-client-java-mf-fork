package io.alapierre.ksef.batch;

import io.alapierre.ksef.batch.model.BatchPartInfo;
import io.alapierre.ksef.batch.model.BatchResult;
import io.alapierre.ksef.batch.model.InvoiceHash;
import io.alapierre.ksef.batch.model.InvoiceItem;
import org.junit.Test;
import pl.akmf.ksef.sdk.client.model.session.EncryptionData;
import pl.akmf.ksef.sdk.client.model.session.EncryptionInfo;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.zip.ZipInputStream;

import static org.junit.Assert.*;

public class BatchHelperTest {
    @Test
    public void pendingKeysBelongOnlyToTheOriginalResultAndCanBeRemovedAfterMutation() {
        var keys = new PendingBatchKeys();
        var parts = new ArrayList<BatchPartInfo>();
        var iv = new byte[16];
        var original = new BatchResult(null, 10, "hash", parts, List.of(), iv, "encrypted");
        var copy = new BatchResult(null, 10, "hash", parts, List.of(), iv, "encrypted");
        assertEquals(original, copy);
        var data = new EncryptionData(new byte[32], iv, "encrypted", new EncryptionInfo());
        keys.put(original, data);
        assertNull(keys.get(copy));
        parts.add(new BatchPartInfo(1, null, 16, "part"));
        assertSame(data, keys.get(original));
        keys.remove(original);
        parts.clear();
        assertNull(keys.get(original));
    }

    @Test
    public void zipPreservesInvoiceNamesContentsAndHashOrder() throws Exception {
        byte[] first = "<invoice>Zażółć gęślą jaźń</invoice>".getBytes(StandardCharsets.UTF_8);
        byte[] second = "<invoice>2</invoice>".getBytes(StandardCharsets.UTF_8);
        String firstHash = hash(first);
        String secondHash = hash(second);
        InvoiceSource source = () -> List.of(
                new InvoiceItem("1", "first.xml", first, firstHash),
                new InvoiceItem("2", "second.xml", second, secondHash)).iterator();

        // ZIP creation must not need either an API client or a cryptography service.
        var result = new BatchHelper(null, null).createZipWithHashes(source);
        try {
            assertEquals(List.of(new InvoiceHash("first.xml", firstHash),
                    new InvoiceHash("second.xml", secondHash)), result.hashes());
            try (var zip = new ZipInputStream(Files.newInputStream(result.file().toPath()))) {
                var firstEntry = zip.getNextEntry();
                assertNotNull(firstEntry);
                assertEquals("first.xml", firstEntry.getName());
                assertArrayEquals(first, zip.readAllBytes());
                var secondEntry = zip.getNextEntry();
                assertNotNull(secondEntry);
                assertEquals("second.xml", secondEntry.getName());
                assertArrayEquals(second, zip.readAllBytes());
                assertNull(zip.getNextEntry());
            }
        } finally {
            Files.deleteIfExists(result.file().toPath());
        }
    }

    private static String hash(byte[] content) throws Exception {
        return Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256").digest(content));
    }
}
