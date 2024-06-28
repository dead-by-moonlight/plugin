package dev.gyongyosi.dbm.api.message;

public class Message {
    private final String text;
    private final MessageColorEnum color;
    private final MessageFormatEnum format;

    Message(String text, MessageColorEnum color, MessageFormatEnum format) {
        this.text = text;
        this.color = color;
        this.format = format;
    }

    public String getText() {
        return text;
    }

    public MessageColorEnum getColor() {
        return color;
    }

    public MessageFormatEnum getFormat() {
        return format;
    }
}
