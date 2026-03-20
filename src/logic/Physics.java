package logic;

import model.JourneyResult;
import model.Planet;
import model.Rocket;

import java.awt.geom.Point2D;
import java.util.List;

public final class Physics {

    public static final double G     = 6.67e-11;
    public static final double AU_KM = 149_597_870.7;
    public static final double AU_M  = AU_KM * 1_000.0;

    private Physics() {}

    // Stage 1
    public static double escapeVelocity(Planet p) {
        return Math.sqrt(2.0 * G * p.getMassKg() / p.getRadiusM());
    }

    // Stage 2
    public static double timeToVelocity(double velocityMs, double accelMs2) {
        return velocityMs / accelMs2;
    }

    public static double distanceDuringBurn(double accelMs2, double timeSec) {
        return 0.5 * accelMs2 * timeSec * timeSec;
    }

    // Stage 3
    public static JourneyResult computeJourney(Planet from, Planet to, Rocket rocket, double separationAU) {
        double vFrom = escapeVelocity(from);
        double vTo = escapeVelocity(to);
        double cruiseVel = Math.max(vFrom, vTo);
        double accel = rocket.getTotalAcceleration();

        double burnTime = timeToVelocity(cruiseVel, accel);
        double burnDist = distanceDuringBurn(accel, burnTime);

        double distM = separationAU * AU_M;
        double cruiseDist = distM - burnDist - burnDist - from.getRadiusM() - to.getRadiusM();
        if (cruiseDist < 0) return null;

        double cruiseTime = cruiseDist / cruiseVel;
        double totalTime = burnTime + cruiseTime + burnTime;

        return new JourneyResult(from, to, cruiseVel,
                burnTime, burnDist, cruiseDist, cruiseTime, totalTime, distM);
    }

    public static double closestApproachAU(Planet a, Planet b) {
        return Math.abs(a.getOrbitAU() - b.getOrbitAU());
    }

    // Stage 4
    public static double planetAngleDeg(Planet p, double day) {
        double angle = (day / p.getPeriodDays()) * 360.0 % 360.0;
        return angle < 0 ? angle + 360.0 : angle;
    }

    public static Point2D.Double planetPosition(Planet p, double day) {
        double rad = Math.toRadians(planetAngleDeg(p, day));
        return new Point2D.Double(p.getOrbitAU() * Math.cos(rad),
                p.getOrbitAU() * Math.sin(rad));
    }

    public static double distance(Point2D.Double a, Point2D.Double b) {
        double dx = a.x - b.x, dy = a.y - b.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    public static double pointToSegmentDistance(Point2D.Double pt,
                                                Point2D.Double a,
                                                Point2D.Double b) {
        double dx = b.x - a.x, dy = b.y - a.y;
        double len2 = dx * dx + dy * dy;
        if (len2 < 1e-20) return distance(pt, a);
        double t = Math.max(0, Math.min(1,
                ((pt.x - a.x) * dx + (pt.y - a.y) * dy) / len2));
        double ex = pt.x - (a.x + t * dx), ey = pt.y - (a.y + t * dy);
        return Math.sqrt(ex * ex + ey * ey);
    }

    public static double blockingRadiusAU(Planet p) {
        return Math.max(0.001, (p.getDiameterKm() / 2.0) / AU_KM);
    }

    public static boolean isPathClear(List<Planet> allPlanets,
                                      Planet fromPlanet, Planet toPlanet,
                                      double day,
                                      Point2D.Double posFrom,
                                      Point2D.Double posTo) {
        for (Planet p : allPlanets) {
            if (p == fromPlanet || p == toPlanet) continue;
            double d = pointToSegmentDistance(planetPosition(p, day), posFrom, posTo);
            if (d < blockingRadiusAU(p)) return false;
        }
        return true;
    }
}
