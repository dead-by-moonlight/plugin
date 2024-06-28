package dev.gyongyosi.dbm.api.game.player;

public enum PointCategoryEnum {
    OBJECTIVES(0, DbmPlayerTypeEnum.SURVIVOR), SURVIVAL(1, DbmPlayerTypeEnum.SURVIVOR), ALTRUISM(2, DbmPlayerTypeEnum.SURVIVOR), BOLDNESS(3, DbmPlayerTypeEnum.SURVIVOR),
    BRUTALITY(0, DbmPlayerTypeEnum.KILLER), DEVIOUSNESS(1, DbmPlayerTypeEnum.KILLER), HUNTER(2, DbmPlayerTypeEnum.KILLER), SACRIFICE(3, DbmPlayerTypeEnum.KILLER);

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
