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
                        .star(0, 3, 16).star(1, 8, 11).star(2, 10, 16).star(3, 8, 21)
                        .star(4, 12, 7).star(5, 16, 16).star(6, 12, 25).star(7, 16, 4)
                        .star(8, 20, 10).star(9, 20, 22).star(10, 16, 28).star(11, 20, 16)
                        .link(0, 2).link(1, 2).link(2, 3).link(4, 5).link(5, 6).link(7, 8)
                        .link(9, 10).link(2, 5).link(8, 11).link(11, 9).link(5, 11)
                        .build());
    }
}
