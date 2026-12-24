package com.koma.client.core;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Setting {

    public enum Type {
        BOOLEAN,
        NUMBER,
        MODE,
        COLOR,
        STRING
    }

    private final String key;
    private final String name;
    private final String description;
    private final Type type;

    private boolean boolValue;
    private double numberValue;
    private double minValue;
    private double maxValue;
    private double stepValue;
    private String modeValue;
    private List<String> modes = Collections.emptyList();
    private int colorValue;
    private String stringValue;

    private Setting(String key, String name, String description, Type type) {
        this.key = key;
        this.name = name;
        this.description = description;
        this.type = type;
    }

    public static Setting bool(String key, String name, String description, boolean defaultValue) {
        Setting s = new Setting(key, name, description, Type.BOOLEAN);
        s.boolValue = defaultValue;
        return s;
    }

    public static Setting number(String key, String name, String description, double defaultValue, double min, double max, double step) {
        Setting s = new Setting(key, name, description, Type.NUMBER);
        s.minValue = min;
        s.maxValue = max;
        s.stepValue = step;
        s.setNumber(defaultValue);
        return s;
    }

    public static Setting mode(String key, String name, String description, String defaultValue, String... options) {
        Setting s = new Setting(key, name, description, Type.MODE);
        s.modes = Arrays.asList(options);
        s.modeValue = defaultValue;
        return s;
    }

    public static Setting color(String key, String name, String description, int defaultArgb) {
        Setting s = new Setting(key, name, description, Type.COLOR);
        s.colorValue = defaultArgb;
        return s;
    }

    public static Setting string(String key, String name, String description, String defaultValue) {
        Setting s = new Setting(key, name, description, Type.STRING);
        s.stringValue = defaultValue != null ? defaultValue : "";
        return s;
    }

    public String getKey() {
        return key;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Type getType() {
        return type;
    }

    public boolean getBool() {
        return boolValue;
    }

    public void setBool(boolean value) {
        this.boolValue = value;
    }

    public double getNumber() {
        return numberValue;
    }

    public void setNumber(double value) {
        double clamped = Math.max(minValue, Math.min(maxValue, value));
        if (stepValue > 0) {
            clamped = Math.round(clamped / stepValue) * stepValue;
        }
        this.numberValue = clamped;
    }

    public double getMin() {
        return minValue;
    }

    public double getMax() {
        return maxValue;
    }

    public double getStep() {
        return stepValue;
    }

    public String getMode() {
        return modeValue;
    }

    public List<String> getModes() {
        return modes;
    }

    public void setMode(String mode) {
        if (modes.contains(mode)) {
            this.modeValue = mode;
        }
    }

    public void cycleMode() {
        if (modes.isEmpty()) {
            return;
        }
        int idx = modes.indexOf(modeValue);
        modeValue = modes.get((idx + 1) % modes.size());
    }

    public int getColor() {
        return colorValue;
    }

    public void setColor(int argb) {
        this.colorValue = argb;
    }

    public String getString() {
        return stringValue;
    }

    public void setString(String value) {
        this.stringValue = value != null ? value : "";
    }
}
