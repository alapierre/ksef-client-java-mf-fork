package io.alapierre.ksef.batch;

import io.alapierre.ksef.batch.model.BatchResult;
import pl.akmf.ksef.sdk.client.model.session.EncryptionData;

import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;

/** Associates AES material with the original result without retaining abandoned batches. */
final class PendingBatchKeys {
    private final ReferenceQueue<BatchResult> abandoned = new ReferenceQueue<>();
    private final Map<BatchReference, EncryptionData> keys = new HashMap<>();

    synchronized void put(BatchResult batch, EncryptionData data) {
        discardAbandoned();
        keys.put(new BatchReference(batch, abandoned), data);
    }

    synchronized EncryptionData get(BatchResult batch) {
        discardAbandoned();
        return keys.get(new BatchReference(batch, null));
    }

    synchronized void remove(BatchResult batch) {
        discardAbandoned();
        keys.remove(new BatchReference(batch, null));
    }

    private void discardAbandoned() {
        while (abandoned.poll() instanceof BatchReference ref) {
            keys.remove(ref);
        }
    }

    // BatchResult.hashCode() includes mutable lists. Only the identity of the result is stable.
    private static final class BatchReference extends WeakReference<BatchResult> {
        private final int hash;

        BatchReference(BatchResult batch, ReferenceQueue<BatchResult> queue) {
            super(batch, queue);
            hash = System.identityHashCode(batch);
        }

        @Override
        public int hashCode() {
            return hash;
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            BatchResult batch = get();
            return batch != null && other instanceof BatchReference ref && ref.refersTo(batch);
        }
    }
}
