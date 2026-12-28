package archives.tater.penchant.util;

import java.util.NoSuchElementException;
import java.util.function.Supplier;

// Is a record so that it can be constant folded
// Is package private so `current` can't be modified
// Thanks to tweh/twfh/cputnam_a11y for tips on implementation
record ScopedValueImpl<T>(ThreadLocal<T> current) implements ScopedValue<T> {
    public ScopedValueImpl() {
        this(new ThreadLocal<>());
    }

    @Override
    public <R> R callWhere(T value, Supplier<R> op) {
        var outer = current.get();
        current.set(value);
        try {
            return op.get();
        } finally {
            if (outer == null)
                current.remove();
            else
                current.set(outer);
        }
    }

    @Override
    public boolean isBound() {
        return current.get() != null;
    }

    @Override
    public T get() {
        if (!isBound())
            throw new NoSuchElementException("ScopedValue not bound");
        return current.get();
    }

    @Override
    public T orElse(T defaultValue) {
        return isBound() ? current.get() : defaultValue;
    }
}
