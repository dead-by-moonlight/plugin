package dev.gyongyosi.dbm.main.onboarding.advisor.advice;

import dev.gyongyosi.dbm.api.game.player.DbmPlayer;
import dev.gyongyosi.dbm.api.language.LanguageManager;
import dev.gyongyosi.dbm.main.language.OnboardingLanguageTextEnum;

public class MissedSkillCheckAdvice extends AbstractAdvice {
    public MissedSkillCheckAdvice(DbmPlayer player) {
        super(3, player);
    }

    @Override
    protected void advise() {
        player.sendMessage(LanguageManager.getInstance().getString(OnboardingLanguageTextEnum.ONBOARDING_ADVISOR_PREFIX) + " : " + LanguageManager.getInstance().getString(OnboardingLanguageTextEnum.ONBOARDING_ADVISOR_MISSEDSKILLCHECK));
    }
}
