package dev.gyongyosi.dbm.api.game;

import dev.gyongyosi.dbm.api.location.BlockCoordinate;

public interface ExitGate {

    boolean getIsOpen();

    void setOpen(boolean isOpen);

    BlockCoordinate getLever();

    BlockCoordinate getBottomLeft();

    BlockCoordinate getTopRight();

}
