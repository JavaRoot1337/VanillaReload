package ru.javaroot.vanillareload.platform;

public final class DirectionMath {

    private static final String[] ARROWS = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};

    private DirectionMath() {
    }

    public static String arrow(float playerYaw, double fromX, double fromZ, double toX, double toZ) {
        double dx = toX - fromX;
        double dz = toZ - fromZ;
        if (dx * dx + dz * dz < 1.0) {
            return "●";
        }
        double targetAngle = Math.toDegrees(Math.atan2(-dx, dz));
        double diff = normalizeAngle(targetAngle - playerYaw);
        int index = (int) Math.round(diff / 45.0) & 7;
        return ARROWS[index];
    }

    public static int distance(double x1, double y1, double z1, double x2, double y2, double z2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double dz = z2 - z1;
        return (int) Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz));
    }

    public static int horizontalDistance(double x1, double z1, double x2, double z2) {
        double dx = x2 - x1;
        double dz = z2 - z1;
        return (int) Math.round(Math.sqrt(dx * dx + dz * dz));
    }

    public static String compassCardinal(double fromX, double fromZ, double toX, double toZ) {
        double dx = toX - fromX;
        double dz = toZ - fromZ;
        double angle = normalizeAngle(Math.toDegrees(Math.atan2(-dx, dz)));
        if (angle < 22.5 || angle >= 337.5) {
            return "юг";
        }
        if (angle < 67.5) {
            return "юго-запад";
        }
        if (angle < 112.5) {
            return "запад";
        }
        if (angle < 157.5) {
            return "северо-запад";
        }
        if (angle < 202.5) {
            return "север";
        }
        if (angle < 247.5) {
            return "северо-восток";
        }
        if (angle < 292.5) {
            return "восток";
        }
        return "юго-восток";
    }

    private static double normalizeAngle(double angle) {
        double result = angle % 360.0;
        if (result < 0.0) {
            result += 360.0;
        }
        return result;
    }
}
