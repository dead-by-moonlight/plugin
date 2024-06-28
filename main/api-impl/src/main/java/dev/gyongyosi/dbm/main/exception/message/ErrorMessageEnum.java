package dev.gyongyosi.dbm.main.exception.message;

import dev.gyongyosi.dbm.api.message.Message;
import dev.gyongyosi.dbm.api.message.MessageBuilder;
import dev.gyongyosi.dbm.api.message.MessageColorEnum;
import dev.gyongyosi.dbm.api.message.MessageFormatEnum;

public enum ErrorMessageEnum {
    BUKKIT_SIDE_ERROR(new MessageBuilder().setMessage("There was an error while interacting with Bukkit. The details can be found in the server's logs.").setColor(MessageColorEnum.DARK_RED).setFormat(MessageFormatEnum.BOLD).toMessage()),

    ;

    final Message message;

    ErrorMessageEnum(Message message) {
        this.message = message;
    }

    public Message getMessage() {
        return message;
    }
}
