package dev.gyongyosi.dbm.api.util.menu;

public enum MenuSizeEnum {
    ROW(9),
    CHEST(27),
    DOUBLE_CHEST(54)

    ;

    private final int size;

    MenuSizeEnum(int size) {
        this.size = size;
    }

    public int getSize() {
        return size;
    }
}
