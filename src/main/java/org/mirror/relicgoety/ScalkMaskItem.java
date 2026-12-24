package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.items.relics.base.data.leveling.StatData;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.AbilityData;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.LootData;

final class ScalkMaskItem extends ResearchRelicItem {
    static final String DAMAGE = "damage";
    static final String RANGE = "range";
    static final String PREPARATION = "preparation";
    static final String COOLDOWN = "cooldown";
    static final String SOUL_COST = "soul_cost";
    static final String FOURFOLD = "fourfold";

    @Override
    LootData loot() {
        return LootData.builder().entry("minecraft:chests/ancient_city", 0.15F).build();
    }

    @Override
    StatData createStatTemplate() {
        return stat(DAMAGE, 4, 5, 10);
    }

    @Override
    AbilityData.AbilityDataBuilder primaryAbility() {
        return super.primaryAbility()
                .stat(stat(RANGE, 8, 9, 15))
                .stat(stat(PREPARATION, 6, 5, 3))
                .stat(stat(COOLDOWN, 6, 5, 2))
                .stat(stat(SOUL_COST, 32, 28, 16));
    }
}
