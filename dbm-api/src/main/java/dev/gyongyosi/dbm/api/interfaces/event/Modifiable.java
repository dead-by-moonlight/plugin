package dev.gyongyosi.dbm.api.interfaces.event;

import dev.gyongyosi.dbm.api.util.MathOperationEnum;

public interface Modifiable extends Cancellable {

    void addOperation(MathOperationEnum operation, double number);

    double getBaseNumber();
}
