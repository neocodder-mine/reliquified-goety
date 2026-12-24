package org.mirror.relicgoety;

import it.hurts.sskirillss.relics.items.relics.base.data.leveling.StatData;

final class SoulHealerItem extends ResearchRelicItem {

    @Override
    StatData createStatTemplate() {
        return stat("healing", 7, 9, 16);
    }
}
