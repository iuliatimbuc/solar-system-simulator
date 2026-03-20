package model;

public class Planet {
    private final String name;
    private final double diameterKm;
    private final double massKg;
    private final double periodDays;
    private final double orbitAU;
    private final java.awt.Color color;

    public Planet(String name, double diameterKm, double massKg,
                  double periodDays, double orbitAU, java.awt.Color color) {
        this.name = name;
        this.diameterKm = diameterKm;
        this.massKg = massKg;
        this.periodDays = periodDays;
        this.orbitAU = orbitAU;
        this.color = color;
    }

    public String getName()          { return name; }
    public double getDiameterKm()    { return diameterKm; }
    public double getMassKg()        { return massKg; }
    public double getPeriodDays()    { return periodDays; }
    public double getOrbitAU()       { return orbitAU; }
    public java.awt.Color getColor() { return color; }
    public double getRadiusM()       { return (diameterKm / 2.0) * 1000.0; }

    @Override
    public String toString() { return name; }
}