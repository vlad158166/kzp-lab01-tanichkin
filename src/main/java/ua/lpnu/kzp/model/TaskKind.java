package ua.lpnu.kzp.model;

/**
 * Fixed category of a variant-22 project task.
 *
 * <p>The enum prevents a task category from being represented by arbitrary text. Its label is
 * intended for a future Ukrainian-language presentation, while the enum constant remains the
 * programmatic identifier.</p>
 */
public enum TaskKind {
    /** A task whose result is a development change. */
    DEVELOPMENT("розробка"),

    /** A task whose result is verification or testing. */
    TESTING("тестування");

    private final String label;

    TaskKind(String label) {
        this.label = label;
    }

    /**
     * Returns the Ukrainian label intended for a user-facing presentation.
     *
     * @return stable label of this fixed task category
     */
    public String getLabel() {
        return label;
    }
}
