package dev.gyongyosi.dbm.main.game.scoreboard;

public enum TeamTypeEnum {
    LOBBY("%L"),
    SURVIVOR("%S"),
    KILLER("%K")
    ;

    private final String tag;

    TeamTypeEnum(String tag) {
        this.tag = tag;
    }

    public String getTag() {
        return tag;
    }
}
