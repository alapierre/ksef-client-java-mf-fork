package io.alapierre.ksef.json;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Objects;

/**
 * Captures a JSON target type without exposing a parser-specific type token.
 * Use {@code new JsonType<List<MyDto>>() {}} for generic types or
 * {@link #of(Class)} for a class. The anonymous subclass must directly extend
 * {@code JsonType} with a concrete type, not an unresolved type variable.
 *
 * @param <T> deserialized value type
 */
public abstract class JsonType<T> {
    private final Type type;

    /**
     * Captures the type argument declared by the direct subclass.
     *
     * @throws IllegalArgumentException if the subclass omits the type argument or uses an unresolved type
     */
    protected JsonType() {
        Type superclass = getClass().getGenericSuperclass();
        if (!(superclass instanceof ParameterizedType parameterized)
                || parameterized.getRawType() != JsonType.class) {
            throw new IllegalArgumentException("JsonType must directly specify a type parameter");
        }
        this.type = parameterized.getActualTypeArguments()[0];
        requireConcreteType(type);
    }

    private JsonType(Class<T> type) {
        this.type = Objects.requireNonNull(type, "type");
    }

    /**
     * Creates a JSON target type for a class.
     *
     * @param <T> deserialized value type
     * @param type target class
     * @return a type token for that class
     */
    public static <T> JsonType<T> of(Class<T> type) {
        return new JsonType<T>(type) { };
    }

    /**
     * Returns the type to pass to the JSON parser.
     *
     * @return the captured type, including any generic arguments
     */
    public final Type getType() {
        return type;
    }

    private static void requireConcreteType(Type type) {
        if (type instanceof Class<?>) {
            return;
        }
        if (type instanceof ParameterizedType parameterized) {
            if (parameterized.getOwnerType() != null) {
                requireConcreteType(parameterized.getOwnerType());
            }
            for (Type argument : parameterized.getActualTypeArguments()) {
                requireConcreteType(argument);
            }
            return;
        }
        if (type instanceof java.lang.reflect.GenericArrayType array) {
            requireConcreteType(array.getGenericComponentType());
            return;
        }
        throw new IllegalArgumentException("JsonType requires concrete types, without type variables or wildcards");
    }
}
