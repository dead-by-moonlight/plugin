package dev.gyongyosi.dbm.api.event;

public interface Modifiable extends Cancellable {

    void addOperation(MathOperationEnum operation, double number);

    double getBaseNumber();
}
