package dev.gyongyosi.dbm.api.config;

import dev.gyongyosi.dbm.api.interfaces.language.LanguageFile;
import dev.gyongyosi.dbm.api.util.ConfigLoader;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Logger;

public class ComponentOwner {

    private final Logger logger;
    private final List<PerkConfig> perkConfigList;
    private final List<ItemConfig> itemConfigList;
    private final List<GameComponentConfig> gameComponentConfigList;
    private final List<WorldObjectConfig> worldObjectConfigList;
    private final List<LanguageFile> languageFileList;

    public ComponentOwner(Logger logger, List<LanguageFile> languageFileList, Map<String, Object> perksConfig, Map<String, Object> itemsConfig, Map<String, Object> gameComponentsConfig, Map<String, Object> worldObjectsConfig) {
        if (logger == null)
            throw new NullPointerException("Logger cannot be null");
        this.logger = logger;
        this.languageFileList = languageFileList;
        perkConfigList = new ArrayList<>(new ConfigLoader<>(logger, PerkConfig.class, perksConfig).getConfigs());
        itemConfigList = new ArrayList<>(new ConfigLoader<>(logger, ItemConfig.class, itemsConfig).getConfigs());
        gameComponentConfigList = new ArrayList<>(new ConfigLoader<>(logger, GameComponentConfig.class, gameComponentsConfig).getConfigs());
        worldObjectConfigList = new ArrayList<>(new ConfigLoader<>(logger, WorldObjectConfig.class, worldObjectsConfig).getConfigs());
    }

    public List<PerkConfig> getPerkConfigList() {
        return perkConfigList;
    }

    public List<ItemConfig> getItemConfigList() {
        return itemConfigList;
    }

    public List<GameComponentConfig> getGameComponentConfigList() {
        return gameComponentConfigList;
    }

    public List<WorldObjectConfig> getWorldObjectConfigList() {
        return worldObjectConfigList;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ComponentOwner that)) return false;
        return Objects.equals(getLanguageFileList(), that.getLanguageFileList()) &&
                Objects.equals(getPerkConfigList(), that.getPerkConfigList()) &&
                Objects.equals(getItemConfigList(), that.getItemConfigList()) &&
                Objects.equals(getGameComponentConfigList(), that.getGameComponentConfigList()) &&
                Objects.equals(getWorldObjectConfigList(), that.getWorldObjectConfigList());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getLanguageFileList(), getPerkConfigList(), getItemConfigList(), getGameComponentConfigList(), getWorldObjectConfigList());
    }

    public Logger getLogger() {
        return logger;
    }

    public List<LanguageFile> getLanguageFileList() {
        return languageFileList;
    }
}
