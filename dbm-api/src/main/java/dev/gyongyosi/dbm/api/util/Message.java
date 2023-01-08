package dev.gyongyosi.dbm.api.util;

public class Message {
    private final String message;
    private final MessageColorEnum color;
    private final MessageFormatEnum format;

    Message(String message, MessageColorEnum color, MessageFormatEnum format) {
        this.message = message;
        this.color = color;
        this.format = format;
    }

    public String getMessage() {
        return message;
    }

    public MessageColorEnum getColor() {
        return color;
    }

    public MessageFormatEnum getFormat() {
        return format;
    }
}
