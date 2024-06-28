package dev.gyongyosi.dbm.api.message;

public class MessageBuilder {

    private String message = "";
    private MessageColorEnum color = MessageColorEnum.WHITE;
    private MessageFormatEnum format = MessageFormatEnum.NONE;

    public Message toMessage() {
        return new Message(message, color, format);
    }

    public MessageBuilder setMessage(String message) {
        this.message = message;
        return this;
    }

    public MessageBuilder setColor(MessageColorEnum color) {
        this.color = color;
        return this;
    }

    public MessageBuilder setFormat(MessageFormatEnum format) {
        this.format = format;
        return this;
    }
}
