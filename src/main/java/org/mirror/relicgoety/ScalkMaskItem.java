package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.api.relics.RelicTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.research.ResearchTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.LootEntry;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.LootTemplate;

final class ScalkMaskItem extends ResearchRelicItem {
    static final String ECHOLOCATION = "echolocation";
    static final String PIERCING_SOUND = "piercing_sound";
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
                .rankModifier(1, ECHOLOCATION)
                .rankModifier(3, PIERCING_SOUND)
                .rankModifier(5, FOURFOLD)
                .research(ResearchTemplate.builder()
                        .star(0, 20, 4).star(1, 20, 23).star(2, 17, 5).star(3, 17, 22)
                        .star(4, 15, 6).star(5, 15, 21).star(6, 12, 7).star(7, 12, 21)
                        .star(8, 10, 8).star(9, 10, 20).star(10, 8, 10).star(11, 8, 18)
                        .star(12, 5, 11).star(13, 5, 17).star(14, 3, 13).star(15, 3, 15)
                        .link(14, 15).link(12, 13).link(10, 11).link(8, 9).link(6, 7).link(4, 5)
                        .link(2, 3).link(0, 1)
                        .build());
    }
}
