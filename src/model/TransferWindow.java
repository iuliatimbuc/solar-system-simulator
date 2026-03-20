package model;

public class TransferWindow {
    public final double windowDay;
    public final double waitDays;
    public final double separationAU;
    public final JourneyResult journey;
    public final double[] planetAngles;

    public TransferWindow(double windowDay, double waitDays,
                          double separationAU, JourneyResult journey,
                          double[] planetAngles) {
        this.windowDay = windowDay;
        this.waitDays = waitDays;
        this.separationAU = separationAU;
        this.journey = journey;
        this.planetAngles = planetAngles;
    }
}