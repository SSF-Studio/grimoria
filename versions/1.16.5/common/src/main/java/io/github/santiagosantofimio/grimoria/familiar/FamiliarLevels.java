package io.github.santiagosantofimio.grimoria.familiar;

public final class FamiliarLevels {

    public static final int MAX_LEVEL = 3;
    public static final FamiliarLevels DEFAULT = new FamiliarLevels(40, 150);

    private final int secondLevelPoints;
    private final int thirdLevelPoints;

    public FamiliarLevels(int secondLevelPoints, int thirdLevelPoints) {
        this.secondLevelPoints = secondLevelPoints;
        this.thirdLevelPoints = thirdLevelPoints;
    }

    public int secondLevelPoints() {
        return secondLevelPoints;
    }

    public int thirdLevelPoints() {
        return thirdLevelPoints;
    }

    public int levelFor(int points) {
        if (points >= thirdLevelPoints) {
            return 3;
        }
        return points >= secondLevelPoints ? 2 : 1;
    }

    public int pointsFor(int level) {
        if (level >= MAX_LEVEL) {
            return thirdLevelPoints;
        }
        return level == 2 ? secondLevelPoints : 0;
    }

    public double progress(int points) {
        int level = levelFor(points);
        if (level >= MAX_LEVEL) {
            return 1.0;
        }
        int floor = pointsFor(level);
        int next = pointsFor(level + 1);
        return next <= floor ? 1.0 : (points - floor) / (double) (next - floor);
    }

    public static int secondsLeft(long until, long now) {
        return (int) Math.max(0L, (until - now + 19L) / 20L);
    }
}
