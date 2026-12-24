package com.koma.client.hud;

public interface HudElement {
    String getHudId();

    boolean isHudElement();

    HudPosition getPosition();

    int getWidth();

    int getHeight();

    void renderHud(float partialTicks, boolean preview);
}
