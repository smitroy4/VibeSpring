package dev.vibespring.model;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Null-safe defensive copies for metadata record constructors.
 *
 * <p>Metadata is frequently deserialized from JSON or YAML where absent collection properties are
 * {@code null}. Records use these helpers so a missing section degrades to an empty collection
 * instead of a {@link NullPointerException}.</p>
 */
final class ModelCollections {

    private ModelCollections() {
    }

    /**
     * Returns an immutable copy of a list, or an empty list for null.
     *
     * @param values the values
     * @param <T>    the element type
     * @return the immutable copy
     */
    static <T> List<T> listOf(List<T> values) {
        return values == null ? List.of() : List.copyOf(values);
    }

    /**
     * Returns an immutable, ordered set, or an empty set for null.
     *
     * @param values the values
     * @param <T>    the element type
     * @return the immutable copy
     */
    static <T> Set<T> setOf(Collection<T> values) {
        if (values == null) {
            return Set.of();
        }
        return java.util.Collections.unmodifiableSet(new LinkedHashSet<>(values));
    }

    /**
     * Returns an immutable map copy, or an empty map for null.
     *
     * @param values the values
     * @param <K>    the key type
     * @param <V>    the value type
     * @return the immutable copy
     */
    static <K, V> Map<K, V> mapOf(Map<K, V> values) {
        return values == null ? Map.of() : Map.copyOf(values);
    }
}
