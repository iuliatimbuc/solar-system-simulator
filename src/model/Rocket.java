package model;


public class Rocket {
    private final int engineCount;
    private final double accelPerEngine;

    public Rocket(int engineCount, double accelPerEngine) {
        this.engineCount = engineCount;
        this.accelPerEngine = accelPerEngine;
    }

    public double getTotalAcceleration() { return engineCount * accelPerEngine; }
    public int getEngineCount()          { return engineCount; }
    public double getAccelPerEngine()    { return accelPerEngine; }
}