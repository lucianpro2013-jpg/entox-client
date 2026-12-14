package dev.enyx.client.module;

/** One configurable value: a toggle, a slider or a mode list. */
public final class Setting {
    public enum Type { BOOL, NUMBER, MODE }

    public final String name;
    public final Type type;
    public final double min, max, step;
    public final String[] modes;
    private double value;

    private Setting(String name, Type type, double value, double min, double max, double step, String[] modes) {
        this.name = name; this.type = type; this.value = value;
        this.min = min; this.max = max; this.step = step; this.modes = modes;
    }

    public static Setting bool(String name, boolean def) {
        return new Setting(name, Type.BOOL, def ? 1 : 0, 0, 1, 1, null);
    }
    public static Setting number(String name, double def, double min, double max, double step) {
        return new Setting(name, Type.NUMBER, def, min, max, step, null);
    }
    public static Setting mode(String name, String... modes) {
        return new Setting(name, Type.MODE, 0, 0, modes.length - 1, 1, modes);
    }

    public boolean on() { return value != 0; }
    public double num() { return value; }
    public int integer() { return (int) Math.round(value); }
    public String mode() { return modes[integer()]; }
    public double raw() { return value; }

    public void set(double v) {
        if (Double.isNaN(v)) return;
        double snapped = min + Math.round((v - min) / step) * step;
        value = Math.max(min, Math.min(max, snapped));
    }
    public void cycle() { value = type == Type.BOOL ? 1 - value : (integer() + 1) % modes.length; }

    public String display() {
        return switch (type) {
            case BOOL -> on() ? "On" : "Off";
            case MODE -> mode();
            case NUMBER -> step >= 1 ? String.valueOf(integer()) : String.format(java.util.Locale.ROOT, "%.2f", value);
        };
    }
}
