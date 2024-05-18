package dev.gyongyosi.dbm.api.interfaces.game;

import dev.gyongyosi.dbm.api.util.BlockCoordinate;

public interface ExitGate {

    boolean getIsOpen();

    void setOpen(boolean isOpen);

    BlockCoordinate getLever();

    BlockCoordinate getBottomLeft();

    BlockCoordinate getTopRight();

}
