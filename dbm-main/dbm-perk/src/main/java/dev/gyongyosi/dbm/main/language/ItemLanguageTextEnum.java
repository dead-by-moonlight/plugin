package dev.gyongyosi.dbm.main.language;

import dev.gyongyosi.dbm.api.interfaces.language.LanguageRecord;

public enum ItemLanguageTextEnum implements LanguageRecord {
    //#region Toolbox
    TOOLBOX_DISPLAY_NAME("items.toolbox.displayName", "Toolbox"),
    TOOLBOX_DESCRIPTION("items.toolbox.description", "A set of tools that speed up Generator repair time."),
    ;

    private final String path;
    private final String defaultText;
    ItemLanguageTextEnum(String path, String defaultText) {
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
