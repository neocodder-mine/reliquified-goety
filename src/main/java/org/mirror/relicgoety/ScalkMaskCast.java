package org.mirror.relicgoety;


record ScalkMaskCast(long startedAt, int durationTicks, boolean released) {
    static final ScalkMaskCast EMPTY = new ScalkMaskCast(0, 0, false);
    static final int RELEASE_TICKS = 46;
}
