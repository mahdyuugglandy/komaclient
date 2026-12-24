package com.koma.client.render;

import com.koma.client.core.KomaConstants;
import com.koma.client.utils.MathUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

public final class RenderUtils {

    private RenderUtils() {
    }

    public static void drawRect(float left, float top, float right, float bottom, int color) {
        if (left > right) {
            float t = left;
            left = right;
            right = t;
        }
        if (top > bottom) {
            float t = top;
            top = bottom;
            bottom = t;
        }

        float a = (float) (color >> 24 & 255) / 255.0F;
        float r = (float) (color >> 16 & 255) / 255.0F;
        float g = (float) (color >> 8 & 255) / 255.0F;
        float b = (float) (color & 255) / 255.0F;

        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer wr = tessellator.getWorldRenderer();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GlStateManager.color(r, g, b, a);
        wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        wr.pos(left, bottom, 0.0D).endVertex();
        wr.pos(right, bottom, 0.0D).endVertex();
        wr.pos(right, top, 0.0D).endVertex();
        wr.pos(left, top, 0.0D).endVertex();
        tessellator.draw();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    public static void drawGradientRect(float left, float top, float right, float bottom, int startColor, int endColor, boolean horizontal) {
        float sa = (float) (startColor >> 24 & 255) / 255.0F;
        float sr = (float) (startColor >> 16 & 255) / 255.0F;
        float sg = (float) (startColor >> 8 & 255) / 255.0F;
        float sb = (float) (startColor & 255) / 255.0F;

        float ea = (float) (endColor >> 24 & 255) / 255.0F;
        float er = (float) (endColor >> 16 & 255) / 255.0F;
        float eg = (float) (endColor >> 8 & 255) / 255.0F;
        float eb = (float) (endColor & 255) / 255.0F;

        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.disableAlpha();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GlStateManager.shadeModel(GL11.GL_SMOOTH);

        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer wr = tessellator.getWorldRenderer();
        wr.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        if (horizontal) {
            wr.pos(right, top, 0.0D).color(er, eg, eb, ea).endVertex();
            wr.pos(left, top, 0.0D).color(sr, sg, sb, sa).endVertex();
            wr.pos(left, bottom, 0.0D).color(sr, sg, sb, sa).endVertex();
            wr.pos(right, bottom, 0.0D).color(er, eg, eb, ea).endVertex();
        } else {
            wr.pos(right, top, 0.0D).color(sr, sg, sb, sa).endVertex();
            wr.pos(left, top, 0.0D).color(sr, sg, sb, sa).endVertex();
            wr.pos(left, bottom, 0.0D).color(er, eg, eb, ea).endVertex();
            wr.pos(right, bottom, 0.0D).color(er, eg, eb, ea).endVertex();
        }
        tessellator.draw();

        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.disableBlend();
        GlStateManager.enableAlpha();
        GlStateManager.enableTexture2D();
    }

    public static void drawRoundedRect(float x, float y, float width, float height, float radius, int color) {
        if (width <= 0 || height <= 0) {
            return;
        }
        float r = Math.min(radius, Math.min(width, height) * 0.5F);
        float a = (float) (color >> 24 & 255) / 255.0F;
        float red = (float) (color >> 16 & 255) / 255.0F;
        float g = (float) (color >> 8 & 255) / 255.0F;
        float b = (float) (color & 255) / 255.0F;

        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GL11.glColor4f(red, g, b, a);
        GL11.glBegin(GL11.GL_POLYGON);
        int segments = 8;
        drawCornerVertices(x + width - r, y + r, r, -90, 0, segments);
        drawCornerVertices(x + width - r, y + height - r, r, 0, 90, segments);
        drawCornerVertices(x + r, y + height - r, r, 90, 180, segments);
        drawCornerVertices(x + r, y + r, r, 180, 270, segments);
        GL11.glEnd();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    public static void drawRoundedOutline(float x, float y, float width, float height, float radius, float lineWidth, int color) {
        float r = Math.min(radius, Math.min(width, height) * 0.5F);
        float a = (float) (color >> 24 & 255) / 255.0F;
        float red = (float) (color >> 16 & 255) / 255.0F;
        float g = (float) (color >> 8 & 255) / 255.0F;
        float b = (float) (color & 255) / 255.0F;

        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GL11.glLineWidth(lineWidth);
        GL11.glColor4f(red, g, b, a);
        GL11.glBegin(GL11.GL_LINE_LOOP);
        int segments = 8;
        drawCornerVertices(x + width - r, y + r, r, -90, 0, segments);
        drawCornerVertices(x + width - r, y + height - r, r, 0, 90, segments);
        drawCornerVertices(x + r, y + height - r, r, 90, 180, segments);
        drawCornerVertices(x + r, y + r, r, 180, 270, segments);
        GL11.glEnd();
        GL11.glLineWidth(1.0F);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    private static void drawCornerVertices(float cx, float cy, float radius, int startDeg, int endDeg, int segments) {
        for (int i = 0; i <= segments; i++) {
            double angle = Math.toRadians(startDeg + (endDeg - startDeg) * ((double) i / segments));
            GL11.glVertex2d(cx + Math.cos(angle) * radius, cy + Math.sin(angle) * radius);
        }
    }

    public static void drawHudCard(float x, float y, float width, float height, int bgColor, float opacity, boolean drawBg, boolean drawBorder, int accentBorder) {
        if (drawBg) {
            int filled = MathUtils.applyAlpha(bgColor, opacity);
            drawRoundedRect(x, y, width, height, 4.0F, filled);
        }
        if (drawBorder) {
            drawRoundedOutline(x, y, width, height, 4.0F, 1.0F, accentBorder);
        }
    }

    public static void drawPurpleGlow(float x, float y, float width, float height, float radius, int color) {
        for (int i = 3; i >= 1; i--) {
            float spread = i * 1.8F;
            int glowColor = MathUtils.applyAlpha(color, 0.06F * (4 - i));
            drawRoundedRect(x - spread, y - spread, width + spread * 2.0F, height + spread * 2.0F, radius + spread, glowColor);
        }
    }

    public static void drawCircle(float cx, float cy, float radius, int color, boolean filled) {
        float a = (float) (color >> 24 & 255) / 255.0F;
        float r = (float) (color >> 16 & 255) / 255.0F;
        float g = (float) (color >> 8 & 255) / 255.0F;
        float b = (float) (color & 255) / 255.0F;

        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GL11.glColor4f(r, g, b, a);
        GL11.glBegin(filled ? GL11.GL_TRIANGLE_FAN : GL11.GL_LINE_LOOP);
        if (filled) {
            GL11.glVertex2f(cx, cy);
        }
        for (int i = 0; i <= 24; i++) {
            double ang = (Math.PI * 2.0D * i) / 24.0D;
            GL11.glVertex2d(cx + Math.cos(ang) * radius, cy + Math.sin(ang) * radius);
        }
        GL11.glEnd();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
    }

    public static void drawKomaLogo(float x, float y, float size, int primaryColor, int secondaryColor) {
        float s = size / 32.0F;
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, 0.0F);
        GlStateManager.scale(s, s, 1.0F);
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);

        // Geometric left pillar
        drawRect(3, 3, 9, 29, primaryColor);
        // Upper diagonal blade
        drawQuad(11, 15, 22, 3, 29, 3, 16, 17, secondaryColor);
        // Lower diagonal blade
        drawQuad(12, 15, 17, 15, 29, 29, 21, 29, primaryColor);
        // Luminous core facet
        drawQuad(12, 15, 15, 13, 17, 15, 14, 17, KomaConstants.COLOR_WHITE);

        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }

    private static void drawQuad(float x1, float y1, float x2, float y2, float x3, float y3, float x4, float y4, int color) {
        float a = (float) (color >> 24 & 255) / 255.0F;
        float r = (float) (color >> 16 & 255) / 255.0F;
        float g = (float) (color >> 8 & 255) / 255.0F;
        float b = (float) (color & 255) / 255.0F;
        GL11.glColor4f(r, g, b, a);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex2f(x1, y1);
        GL11.glVertex2f(x2, y2);
        GL11.glVertex2f(x3, y3);
        GL11.glVertex2f(x4, y4);
        GL11.glEnd();
    }

    public static void enableScissor(int x, int y, int width, int height) {
        Minecraft mc = Minecraft.getMinecraft();
        ScaledResolution sr = new ScaledResolution(mc);
        int factor = sr.getScaleFactor();
        int sx = x * factor;
        int sy = mc.displayHeight - (y + height) * factor;
        int sw = Math.max(0, width * factor);
        int sh = Math.max(0, height * factor);
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(sx, sy, sw, sh);
    }

    public static void disableScissor() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    public static void drawString(String text, float x, float y, int color, boolean shadow) {
        Minecraft.getMinecraft().fontRendererObj.drawString(text, x, y, color, shadow);
    }

    public static int getStringWidth(String text) {
        return Minecraft.getMinecraft().fontRendererObj.getStringWidth(text);
    }

    public static boolean isHovered(int mouseX, int mouseY, float x, float y, float width, float height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }
}
