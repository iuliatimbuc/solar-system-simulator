package model;

import java.awt.Color;
import java.util.*;

public class SolarSystem {

    private static final double EARTH_MASS_KG = 5.972e24;
    private static final SolarSystem INSTANCE = new SolarSystem();

    private final List<Planet> planets;
    private final Rocket rocket;

    private SolarSystem() {
        List<Planet> list = new ArrayList<>();
        list.add(new Planet("Mercury", 4_900,earth(0.06),88, 0.39, new Color(168, 169, 173)));
        list.add(new Planet("Venus", 12_100, earth(0.82), 225,0.72,  new Color(232, 197, 109)));
        list.add(new Planet("Earth", 12_800, 6e24, 365,1.00,  new Color(74,  158, 255)));
        list.add(new Planet("Mars",5_800,  earth(0.11), 687, 1.52,  new Color(212, 103,  74)));
        list.add(new Planet("Jupiter", 142_800, earth(318),4_329,5.20,  new Color(200, 139,  58)));
        list.add(new Planet("Saturn", 120_000,earth(95),10_753,9.54,  new Color(228, 209, 145)));
        list.add(new Planet("Uranus", 52_400,earth(15), 30_660,19.18,  new Color(125, 232, 232)));
        list.add(new Planet("Neptune",48_400, earth(17), 60_148,30.06,  new Color(75,  112, 221)));
        list.add(new Planet("Pluto", 2_450, earth(0.002), 90_560,   39.60,  new Color(201, 185, 154)));
        this.planets = Collections.unmodifiableList(list);
        this.rocket  = new Rocket(4, 10.0);
    }

    public static SolarSystem getInstance() { return INSTANCE; }

    public List<Planet> getPlanets()          { return planets; }
    public Rocket getRocket()                 { return rocket; }
    public Planet getPlanet(int index)        { return planets.get(index); }
    public int getPlanetCount()               { return planets.size(); }
    public Planet findByName(String name) {
        return planets.stream()
                .filter(p -> p.getName().equalsIgnoreCase(name))
                .findFirst().orElse(null);
    }

    private static double earth(double mult) { return mult * EARTH_MASS_KG; }
}
