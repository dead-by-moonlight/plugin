package dev.gyongyosi.dbm.main.onboarding.tip;

import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.main.language.OnboardingLanguageTextEnum;

import java.util.concurrent.ThreadLocalRandom;

class EnabledTip implements Tip{
    private final String tip;

    EnabledTip() {
        var tips = LanguageManager.getInstance().getString(OnboardingLanguageTextEnum.ONBOARDING_TIP_TIPS).split("\n");
        var rand = ThreadLocalRandom.current().nextInt(0, tips.length);
        this.tip = tips[rand];
    }

    @Override
    public void sendTip(DbmPlayer player) {
        player.sendMessage(LanguageManager.getInstance().getString(OnboardingLanguageTextEnum.ONBOARDING_TIP_PREFIX) + " : " + tip);
    }
}
