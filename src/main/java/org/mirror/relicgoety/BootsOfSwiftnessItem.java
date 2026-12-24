package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.items.relics.base.data.leveling.StatData;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.AbilitiesData;

final class BootsOfSwiftnessItem extends ResearchRelicItem {
    static final String SKY_WALK = "slow_falling"; // Preserve the existing research key.
    static final String DURATION = "duration";
    static final String SPEED = "speed";

    @Override
    int primaryLimit() {
        return 20;
    }

    @Override
    StatData createStatTemplate() {
        return stat(SPEED, 16, 24, 50);
    }

    @Override
    AbilitiesData.AbilitiesDataBuilder abilities() {
        return super.abilities().ability(upgradeableAbility(SKY_WALK, 15)
                .requiredLevel(5)
                .stat(stat(DURATION, 6, 10, 30, 15))
                .build());
    }
}
