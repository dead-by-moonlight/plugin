package dev.gyongyosi.dbm.main.language;

import dev.gyongyosi.dbm.api.interfaces.language.LanguageRecord;

public enum PerkLanguageTextEnum implements LanguageRecord {

    ;

    private final String path;
    private final String defaultText;
    PerkLanguageTextEnum(String path, String defaultText) {
        this.path = path;
        this.defaultText = defaultText;
    }

    @Override
    public final String getPath() {
        return path;
    }

    @Override
    public final String getDefaultText() {
        return defaultText;
    }


    @Override
    public String toString() {
        return getPath() + " - " + getDefaultText();
    }
}
