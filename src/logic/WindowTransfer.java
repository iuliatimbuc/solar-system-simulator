package logic;

import model.Planet;
import model.Rocket;
import model.TransferWindow;
import model.JourneyResult;

import java.awt.geom.Point2D;
import java.util.List;

public final class WindowTransfer{

    public static final double START_DAY  = 100.0 * 365.25;
    public static final double MAX_SEARCH = 10.0  * 365.25;

    private WindowTransfer() {}

    // Stage 5 — frozen solar system
    public static TransferWindow findFrozen(Planet from, Planet to,
                                            Rocket rocket,
                                            List<Planet> allPlanets) {
        double bestDist = Double.MAX_VALUE;
        double bestDay  = -1;

        for (double day = START_DAY; day <= START_DAY + MAX_SEARCH; day += 1.0) {
            Point2D.Double posFrom = Physics.planetPosition(from, day);
            Point2D.Double posTo   = Physics.planetPosition(to,   day);
            double d = Physics.distance(posFrom, posTo);

            if (d < bestDist && Physics.isPathClear(allPlanets, from, to, day, posFrom, posTo)) {
                bestDist = d;
                bestDay  = day;
            }
            if (bestDay >= 0 && d > bestDist * 1.5 && day > bestDay + 10) break;
        }

        return bestDay < 0 ? null : buildWindow(from, to, rocket, allPlanets, bestDay, bestDist);
    }

    // Stage 6 — dynamic solar system
    public static TransferWindow findDynamic(Planet from, Planet to, Rocket rocket, List<Planet> allPlanets) {
        double bestDist = Double.MAX_VALUE;
        double bestDay  = -1;

        for (double day = START_DAY; day <= START_DAY + MAX_SEARCH; day += 5.0) {
            Point2D.Double posFrom = Physics.planetPosition(from, day);
            Point2D.Double posTo   = Physics.planetPosition(to,   day);
            double d = Physics.distance(posFrom, posTo);

            if (d < bestDist && isDynamicClear(from, to, rocket, allPlanets, day, posFrom, posTo)) {
                bestDist = d;
                bestDay  = day;
            }
            if (bestDay >= 0 && d > bestDist * 1.5 && day > bestDay + 30) break;
        }

        return bestDay < 0 ? null : buildWindow(from, to, rocket, allPlanets, bestDay, bestDist);
    }

    private static boolean isDynamicClear(Planet from, Planet to, Rocket rocket, List<Planet> allPlanets, double startDay, Point2D.Double posFrom, Point2D.Double posTo) {
        JourneyResult j = Physics.computeJourney(from, to, rocket,
                Physics.distance(posFrom, posTo));
        if (j == null) return false;

        double totalDays = j.totalTimeSec / 86_400.0;
        int samples = 60;

        for (int s = 0; s <= samples; s++) {
            double frac = (double) s / samples;
            double snapDay = startDay + frac * totalDays;
            double rx = posFrom.x + frac * (posTo.x - posFrom.x);
            double ry = posFrom.y + frac * (posTo.y - posFrom.y);
            Point2D.Double rocketPos = new Point2D.Double(rx, ry);

            for (Planet p : allPlanets) {
                if (p == from || p == to) continue;
                if (Physics.distance(rocketPos, Physics.planetPosition(p, snapDay))
                        < Physics.blockingRadiusAU(p)) return false;
            }
        }
        return true;
    }

    private static TransferWindow buildWindow(Planet from, Planet to, Rocket rocket, List<Planet> allPlanets, double day, double separationAU) {
        JourneyResult journey = Physics.computeJourney(from, to, rocket, separationAU);
        double[] angles = new double[allPlanets.size()];
        for (int i = 0; i < allPlanets.size(); i++)
            angles[i] = Physics.planetAngleDeg(allPlanets.get(i), day);
        return new TransferWindow(day, day - START_DAY, separationAU, journey, angles);
    }
}