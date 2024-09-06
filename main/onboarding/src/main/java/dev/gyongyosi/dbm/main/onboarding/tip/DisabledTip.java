package dev.gyongyosi.dbm.main.onboarding.tip;

import dev.gyongyosi.dbm.api.game.player.DbmPlayer;

class DisabledTip implements Tip{

    DisabledTip() {}

    @Override
    public void sendTip(DbmPlayer player) {

    }
}
