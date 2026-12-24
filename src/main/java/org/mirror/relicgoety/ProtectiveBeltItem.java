package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.items.relics.base.data.leveling.StatData;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.AbilityData;

final class ProtectiveBeltItem extends ResearchRelicItem {
    static final String SHIELDS = "shields";
    static final String COOLDOWN = "cooldown";
    static final String SOUL_FRAGMENTS = "soul_fragments";
    static final String REINFORCED = "reinforced";
    static final String LAST_STAND = "last_stand";

    @Override
    StatData createStatTemplate() {
        return stat(SHIELDS, 3, 3, 8);
    }

    @Override
    AbilityData.AbilityDataBuilder primaryAbility() {
        return super.primaryAbility().stat(stat(COOLDOWN, 120, 120, 90));
    }
}
