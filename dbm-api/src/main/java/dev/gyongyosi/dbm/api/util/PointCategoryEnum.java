package dev.gyongyosi.dbm.api.util;

public enum PointCategoryEnum {
    OBJECTIVES(1, DbmPlayerTypeEnum.SURVIVOR), SURVIVAL(2, DbmPlayerTypeEnum.SURVIVOR), ALTRUISM(3, DbmPlayerTypeEnum.SURVIVOR), BOLDNESS(4, DbmPlayerTypeEnum.SURVIVOR),
    BRUTALITY(1, DbmPlayerTypeEnum.KILLER), DEVIOUSNESS(2, DbmPlayerTypeEnum.KILLER), HUNTER(3, DbmPlayerTypeEnum.KILLER), SACRIFICE(4, DbmPlayerTypeEnum.KILLER);

    private final int position;
    private final DbmPlayerTypeEnum playerType;
    PointCategoryEnum(int position, DbmPlayerTypeEnum playerType) {
        this.position = position;
        this.playerType = playerType;
    }

    public int getPosition() {
        return position;
    }

    public DbmPlayerTypeEnum getPlayerType() {
        return playerType;
    }
}
