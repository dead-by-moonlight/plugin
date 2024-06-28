package dev.gyongyosi.dbm.api.config;

import dev.gyongyosi.dbm.api.game.ComponentCore;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.api.reflect.ComponentTypeEnum;

import java.util.Map;
import java.util.Objects;

public abstract class ComponentConfig implements Comparable<ComponentConfig> {

    protected final Map<String, Object> configMap;
    private final String configName;
    private final String classPath;
    private Boolean isLoaded = null;

    protected ComponentConfig(String configName, Map<String, Object> configMap) {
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
        return LanguageManager.substituteToString(LanguageManager.getString(configName + ".description", "Description was not provided."), configMap);
    }

    public final boolean isEnabled() {
        if (Boolean.FALSE.equals(isLoaded))
            return false;
        Boolean value = (Boolean) configMap.get("enabled");
        if (value == null) {
            return true;
        }
        return value;
    }

    public final Object get(String path) {
        return configMap.get(path);
    }

    public abstract Class<? extends ComponentCore> getCoreType();
    public abstract ComponentTypeEnum getComponentType();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ComponentConfig that)) return false;
        return getConfigName().equals(that.getConfigName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getConfigName());
    }

    @Override
    public int compareTo(ComponentConfig that) {
        return getDisplayName().compareTo(that.getDisplayName());
    }
}
