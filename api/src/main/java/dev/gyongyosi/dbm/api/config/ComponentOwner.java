package dev.gyongyosi.dbm.api.config;

import dev.gyongyosi.dbm.api.language.LanguageFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Logger;

public class ComponentOwner {

    private final Logger logger;
    private final List<ComponentConfig> configs = new ArrayList<>();
    private final List<LanguageFile> languageFileList;

    public ComponentOwner(Logger logger, List<LanguageFile> languageFileList, Map<String, Object> perksConfig, Map<String, Object> itemsConfig, Map<String, Object> gameComponentsConfig, Map<String, Object> worldObjectsConfig, Map<String, Object> statusEffectsConfig) {
        if (logger == null)
            throw new NullPointerException("Logger cannot be null");
        this.logger = logger;
        this.languageFileList = languageFileList;
        this.configs.addAll(new ConfigLoader<>(logger, PerkConfig.class, perksConfig).getConfigs());
        this.configs.addAll(new ConfigLoader<>(logger, ItemConfig.class, itemsConfig).getConfigs());
        this.configs.addAll(new ConfigLoader<>(logger, GameComponentConfig.class, gameComponentsConfig).getConfigs());
        this.configs.addAll(new ConfigLoader<>(logger, WorldObjectConfig.class, worldObjectsConfig).getConfigs());
        this.configs.addAll(new ConfigLoader<>(logger, StatusEffectConfig.class, statusEffectsConfig).getConfigs());
    }

    public Logger getLogger() {
        return logger;
    }

    public List<LanguageFile> getLanguageFileList() {
        return languageFileList;
    }

    @SuppressWarnings("unchecked")
    public <T extends ComponentConfig> List<T> getConfigsOfType(Class<T> clazz) {
        List<T> result = new ArrayList<>();
        for (ComponentConfig componentConfig : configs) {
            if (clazz.isAssignableFrom(componentConfig.getClass())) {
                result.add((T) componentConfig);
            }
        }
        return result;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ComponentOwner that)) return false;
        return Objects.equals(getLanguageFileList(), that.getLanguageFileList()) &&
                Objects.equals(configs, that.configs);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getLanguageFileList(), configs);
    }
}
