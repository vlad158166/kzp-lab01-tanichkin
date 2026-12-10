package ua.lpnu.kzp.storage;

/**
 * Reports a storage, CSV-format, or reflective-access operation that cannot be completed.
 *
 * <p>The optional cause preserves the original technical exception for diagnostics while the
 * message explains the failed operation in domain terms.</p>
 */
public class DataStorageException extends Exception {
    private static final long serialVersionUID = 1L;

    /**
     * Creates an exception with a domain-level explanation.
     *
     * @param message explanation of the failed operation
     */
    public DataStorageException(String message) {
        super(message);
    }

    /**
     * Creates an exception that preserves the technical root cause.
     *
     * @param message explanation of the failed operation
     * @param cause original exception that caused the failure
     */
    public DataStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
