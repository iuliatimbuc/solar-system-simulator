package model;

public class JourneyResult {
    public final Planet from;
    public final Planet to;
    public final double cruiseVelocityMs;
    public final double burnTimeSec;
    public final double burnDistanceM;
    public final double cruiseDistanceM;
    public final double cruiseTimeSec;
    public final double totalTimeSec;
    public final double distanceCenterToCenter;

    public JourneyResult(Planet from, Planet to,
                         double cruiseVelocityMs,
                         double burnTimeSec, double burnDistanceM,
                         double cruiseDistanceM, double cruiseTimeSec,
                         double totalTimeSec, double distanceCenterToCenter) {
        this.from = from;
        this.to = to;
        this.cruiseVelocityMs = cruiseVelocityMs;
        this.burnTimeSec = burnTimeSec;
        this.burnDistanceM = burnDistanceM;
        this.cruiseDistanceM = cruiseDistanceM;
        this.cruiseTimeSec = cruiseTimeSec;
        this.totalTimeSec = totalTimeSec;
        this.distanceCenterToCenter = distanceCenterToCenter;
    }
}