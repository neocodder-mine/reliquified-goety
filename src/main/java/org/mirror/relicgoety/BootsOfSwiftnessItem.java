package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.api.relics.abilities.AbilitiesTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;

final class BootsOfSwiftnessItem extends ResearchRelicItem {
    static final String SKY_WALK = "slow_falling"; // Preserve the existing research key.
    static final String DURATION = "duration";
    static final String SPEED = "speed";

    @Override
    AbilityStatTemplate createStatTemplate() {
        return stat(SPEED, 16, 24, 50);
    }

    @Override
    AbilitiesTemplate.AbilitiesTemplateBuilder abilities() {
        return super.abilities().ability(upgradeableAbility(SKY_WALK)
                .levelWeight(0)
                .requiredLevel(5)
                .stat(stat(DURATION, 6, 10, 30))
                .build());
    }
}
