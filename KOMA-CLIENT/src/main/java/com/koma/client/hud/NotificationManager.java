package com.koma.client.hud;

import com.koma.client.core.KomaConstants;
import com.koma.client.render.RenderUtils;
import com.koma.client.utils.MathUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class NotificationManager {

    public enum Type {
        ENABLE(0xFFA855F7),
        DISABLE(0xFF9990AA),
        INFO(0xFF8B5CF6),
        PROFILE(0xFFC084FC),
        ERROR(0xFFEF4444);

        public final int color;

        Type(int color) {
            this.color = color;
        }
    }

    public static class Toast {
        public final String title;
        public final String message;
        public final Type type;
        public final long createdAt;
        public final long durationMs;

        public Toast(String title, String message, Type type, long durationMs) {
            this.title = title;
            this.message = message;
            this.type = type;
            this.createdAt = System.currentTimeMillis();
            this.durationMs = durationMs;
        }
    }

    private final List<Toast> activeToasts = new ArrayList<Toast>();
    private boolean enabled = true;
    private long defaultDurationMs = 2800L;

    public void push(String title, String message, Type type) {
        if (!enabled) {
            return;
        }
        synchronized (activeToasts) {
            if (activeToasts.size() >= 4) {
                activeToasts.remove(0);
            }
            activeToasts.add(new Toast(title, message, type, defaultDurationMs));
        }
    }

    public void render() {
        if (!enabled) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        ScaledResolution sr = new ScaledResolution(mc);
        int screenWidth = sr.getScaledWidth();
        int screenHeight = sr.getScaledHeight();
        long now = System.currentTimeMillis();

        synchronized (activeToasts) {
            Iterator<Toast> it = activeToasts.iterator();
            int offset = 0;
            while (it.hasNext()) {
                Toast t = it.next();
                long elapsed = now - t.createdAt;
                if (elapsed >= t.durationMs) {
                    it.remove();
                    continue;
                }

                float slideIn = MathUtils.clamp((float) elapsed / 220.0F, 0.0F, 1.0F);
                float fadeOut = elapsed > t.durationMs - 300L
                        ? MathUtils.clamp((float) (t.durationMs - elapsed) / 300.0F, 0.0F, 1.0F)
                        : 1.0F;
                float alpha = slideIn * fadeOut;

                int textWidth = Math.max(RenderUtils.getStringWidth(t.title), RenderUtils.getStringWidth(t.message));
                float width = Math.max(132.0F, textWidth + 24.0F);
                float height = 30.0F;
                float targetX = screenWidth - width - 10.0F;
                float x = targetX + (1.0F - slideIn) * (width + 16.0F);
                float y = screenHeight - height - 10.0F - offset * (height + 6.0F);

                RenderUtils.drawRoundedRect(x, y, width, height, 4.0F, MathUtils.applyAlpha(KomaConstants.COLOR_SECONDARY, 0.92F * alpha));
                RenderUtils.drawRoundedOutline(x, y, width, height, 4.0F, 1.0F, MathUtils.applyAlpha(t.type.color, 0.65F * alpha));
                RenderUtils.drawRect(x + 2, y + 4, x + 4, y + height - 4, MathUtils.applyAlpha(t.type.color, alpha));

                RenderUtils.drawString(t.title, x + 10.0F, y + 6.0F, MathUtils.applyAlpha(KomaConstants.COLOR_WHITE, alpha), true);
                RenderUtils.drawString(t.message, x + 10.0F, y + 17.0F, MathUtils.applyAlpha(KomaConstants.COLOR_MUTED, alpha), false);

                float remaining = 1.0F - ((float) elapsed / (float) t.durationMs);
                RenderUtils.drawRect(x + 4, y + height - 2, x + 4 + (width - 8) * remaining, y + height - 1, MathUtils.applyAlpha(t.type.color, 0.85F * alpha));
                offset++;
            }
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public long getDefaultDurationMs() {
        return defaultDurationMs;
    }

    public void setDefaultDurationMs(long durationMs) {
        this.defaultDurationMs = Math.max(1000L, Math.min(8000L, durationMs));
    }
}
