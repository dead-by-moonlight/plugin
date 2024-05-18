package dev.gyongyosi.dbm.api.util;

public enum MessageFormatEnum {
    NONE("r"),
    MAGIC("k"),
    BOLD("l"),
    STRIKETHROUGH("m"),
    UNDERLINE("n"),
    ITALIC("o"),
    ;

    private final String code;

    MessageFormatEnum(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
