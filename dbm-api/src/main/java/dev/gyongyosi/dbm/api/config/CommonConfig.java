package dev.gyongyosi.dbm.api.config;

import dev.gyongyosi.dbm.api.language.LanguageManager;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public abstract class CommonConfig {

    protected final Map<String, Object> configMap;
    private final String configName;
    private final String classPath;
    private Boolean isLoaded = null;

    protected CommonConfig(String configName, Map<String, Object> configMap) {
        this.configMap = Objects.requireNonNull(configMap);
        this.configName = Objects.requireNonNull(configName);
        this.classPath = Objects.requireNonNull(configMap.get("classpath").toString());
    }

    public final String getConfigName() {
        return configName;
    }

    public final String getClassPath() {
        return classPath;
    }

    public final String getDisplayName() {
        return LanguageManager.getString(configName + ".displayName", "Unnamed Component");
    }

    public final String getDescription() {
        return LanguageManager.substitutetoString(LanguageManager.getString(configName + ".description", "Description was not provided."), configMap);
    }

    public final boolean isEnabled() {
        Boolean value = (Boolean) configMap.get("enabled");
        if (value == null) {
            return true;
        }
        return value;
    }

    public final Object get(String path) {
        return configMap.get(path);
    }

    public boolean isLoaded() {
        if (isLoaded == null) {
            isLoaded = getClassSet().stream()
                    .map(Class::getName)
                    .anyMatch(classPath::equalsIgnoreCase);
        }
        return isLoaded;
    }

    protected abstract List<Class<?>> getClassSet();

    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CommonConfig that)) return false;
        return getConfigName().equals(that.getConfigName());
    }

    public int hashCode() {
        return Objects.hash(getConfigName());
    }
}
