package dev.gyongyosi.dbm.main.language;

import dev.gyongyosi.dbm.api.interfaces.language.LanguageRecord;

public enum PerkLanguageTextEnum implements LanguageRecord {

    ENDURING_DISPLAY_NAME("perks.enduring.displayName", "Enduring"),
    ENDURING_DESCRIPTION("perks.enduring.description", """
            §fYou are resilient to pain.
                        
            §fYou reduce the duration of
            §fPallet Stuns by §e50%§f.
                        
            §fEnduring has no effect while
            §fcarrying a Survivor.
                        
            '"He stops at nothing."'"""),

    STREETWISE_DISPLAY_NAME("perks.streetwise.displayName", "Streetwise"),
    STREETWISE_DESCRIPTION("perks.streetwise.description", """
            §fLong nights out taught you to
            §fdo a lot with what you've got.
            
            §fReduces Item Consumption rate by
            §e{percentage*100}% §ffor you and Allies within a
            §frange of §e{range} blocks§f.
            
            §o"You're doing it wrong!
            §oLet me show you how it's done."
            §o- Nea Karlsson"""),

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
