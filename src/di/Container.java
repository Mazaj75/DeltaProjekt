package di;

import java.util.HashMap;
import java.util.Map;

public class Container {

    private static final String DEFAULT_NAME = "";

    private final Map<String, Object> services = new HashMap<>();

    public <T> void register(Class<T> type, T instance) {
        register(type, DEFAULT_NAME, instance);
    }

    public <T> void register(Class<T> type, String name, T instance) {
        services.put(key(type, name), instance);
    }

    public <T> T get(Class<T> type) {
        return get(type, DEFAULT_NAME);
    }

    public <T> T get(Class<T> type, String name) {
        Object service = services.get(key(type, name));

        if (service == null) {
            throw new IllegalArgumentException("Služba není registrována: " + type.getName()
                    + (name.isEmpty() ? "" : " [" + name + "]"));
        }

        return type.cast(service);
    }

    private String key(Class<?> type, String name) {
        return type.getName() + "#" + name;
    }
}
