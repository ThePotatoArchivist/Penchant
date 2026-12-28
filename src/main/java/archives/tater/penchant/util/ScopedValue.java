package archives.tater.penchant.util;

import java.util.function.Supplier;

public sealed interface ScopedValue<T> permits ScopedValueImpl {
    static <T> ScopedValue<T> newInstance() {
        return new ScopedValueImpl<>();
    }

    <R> R callWhere(T value, Supplier<R> op);
    boolean isBound();
    T get();
    T orElse(T defaultValue);

    static <T> Scope<T> where(ScopedValue<T> scopedValue, T value) {
        return new Scope<>(scopedValue, value);
    }

    final class Scope<T> {
        private final ScopedValue<T> scopedValue;
        private final T value;

        public Scope(ScopedValue<T> scopedValue, T value) {
            this.scopedValue = scopedValue;
            this.value = value;
        }

        public <R> R call(Supplier<R> op) {
            return scopedValue.callWhere(value, op);
        }

        public void run(Runnable runnable) {
            scopedValue.callWhere(value, () -> {
                runnable.run();
                return null;
            });
        }
    }
}
