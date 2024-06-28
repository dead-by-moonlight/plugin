package dev.gyongyosi.dbm.api.event;

public enum MathOperationEnum {
    MULTIPLY(1),
    DIVIDE(2),
    ADD(3),
    SUBTRACT(4),

    ;

    private final int order;

    MathOperationEnum(int order) {
        this.order = order;
    }

    public int getOrder() {
        return order;
    }
}
