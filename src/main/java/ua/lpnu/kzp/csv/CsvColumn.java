package ua.lpnu.kzp.csv;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Declares the CSV header associated with an exportable field.
 *
 * <p>The annotation is retained at runtime because the universal exporter reads it through
 * reflection.</p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface CsvColumn {
    /**
     * Returns the header written for the annotated field.
     *
     * @return CSV column header
     */
    String value();
}
