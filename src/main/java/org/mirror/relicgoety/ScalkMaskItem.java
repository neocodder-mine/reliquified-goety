package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.api.relics.RelicTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.LootEntry;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.LootTemplate;

final class ScalkMaskItem extends ResearchRelicItem {
    static final String DAMAGE = "damage";
    static final String RANGE = "range";
    static final String PREPARATION = "preparation";
    static final String COOLDOWN = "cooldown";
    static final String SOUL_COST = "soul_cost";
    static final String FOURFOLD = "fourfold";

    @Override
    public RelicTemplate constructDefaultRelicTemplate() {
        return super.constructDefaultRelicTemplate().toBuilder()
                .loot(LootTemplate.builder()
                        .entry(LootEntry.builder()
                                .dimension(".*")
                                .biome(".*")
                                .table("minecraft:chests/ancient_city")
                                .weight(300)
                                .build())
                        .build())
                .build();
    }

    @Override
    AbilityStatTemplate createStatTemplate() {
        return stat(DAMAGE, 4, 5, 10);
    }

    @Override
    AbilityTemplate.AbilityTemplateBuilder primaryAbility() {
        return super.primaryAbility()
                .stat(stat(RANGE, 8, 9, 15))
                .stat(stat(PREPARATION, 6, 5, 3))
                .stat(stat(COOLDOWN, 6, 5, 2))
                .stat(stat(SOUL_COST, 32, 28, 16))
                .rankModifier(5, FOURFOLD);
    }
}
