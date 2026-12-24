package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.items.relics.base.data.leveling.StatData;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.AbilityData;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.AbilitiesData;

final class GhosteCloackItem extends ResearchRelicItem {
    static final String REDUCTION = "reduction";
    static final String HIT_INTERVAL = "hit_interval";
    static final String BREATH = "ghost_breath";
    static final String SOUL_MENDING = "soul_mending";
    static final String ARMOR_MENDING = "armor_mending";

    @Override
    int primaryLimit() {
        return 20;
    }

    @Override
    StatData createStatTemplate() {
        return stat(REDUCTION, 10, 15, 50);
    }

    @Override
    AbilityData.AbilityDataBuilder primaryAbility() {
        return super.primaryAbility().stat(stat(HIT_INTERVAL, 15, 12, 5));
    }

    @Override
    AbilitiesData.AbilitiesDataBuilder abilities() {
        return super.abilities().ability(upgradeableAbility(BREATH, 25)
                .requiredLevel(5)
                .stat(stat("duration", 3, 4, 20, 25))
                .build())
                .ability(upgradeableAbility(SOUL_MENDING, 25)
                        .requiredLevel(5)
                        .stat(stat("durability", 15, 20, 50, 25))
                        .stat(stat("cooldown", 120, 110, 90, 25))
                        .stat(stat("hunger", 90, 80, 45, 25))
                        .build());
    }
}
