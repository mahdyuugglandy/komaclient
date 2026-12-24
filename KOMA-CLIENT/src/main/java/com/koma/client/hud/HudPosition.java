package com.koma.client.hud;

public class HudPosition {
    public float x;
    public float y;
    public float scale;
    public float opacity;
    public int textColor;
    public int bgColor;
    public boolean drawBackground;
    public boolean drawBorder;
    public boolean drawShadow;
    public float fontSize;

    public HudPosition(float x, float y) {
        this.x = x;
        this.y = y;
        this.scale = 1.0F;
        this.opacity = 0.86F;
        this.textColor = 0xFFF8F5FF;
        this.bgColor = 0xFF100B19;
        this.drawBackground = true;
        this.drawBorder = true;
        this.drawShadow = true;
        this.fontSize = 1.0F;
    }

    public HudPosition copy() {
        HudPosition p = new HudPosition(this.x, this.y);
        p.scale = this.scale;
        p.opacity = this.opacity;
        p.textColor = this.textColor;
        p.bgColor = this.bgColor;
        p.drawBackground = this.drawBackground;
        p.drawBorder = this.drawBorder;
        p.drawShadow = this.drawShadow;
        p.fontSize = this.fontSize;
        return p;
    }

    public void copyFrom(HudPosition other) {
        if (other == null) {
            return;
        }
        this.x = other.x;
        this.y = other.y;
        this.scale = other.scale;
        this.opacity = other.opacity;
        this.textColor = other.textColor;
        this.bgColor = other.bgColor;
        this.drawBackground = other.drawBackground;
        this.drawBorder = other.drawBorder;
        this.drawShadow = other.drawShadow;
        this.fontSize = other.fontSize;
    }
}
