package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;

final class SoulHealerItem extends ResearchRelicItem {
    @Override
    AbilityStatTemplate createStatTemplate() {
        return stat("healing", 7, 9, 16);
    }
}
