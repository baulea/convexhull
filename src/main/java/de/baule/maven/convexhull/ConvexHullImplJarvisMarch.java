package de.baule.maven.convexhull;

import javax.vecmath.Point2d;

import org.eclipse.jdt.annotation.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * <p><a href="https://en.wikipedia.org/wiki/Gift_wrapping_algorithm">gift wrapping algorithm (Wikipedia)</a></p>
 *
 * <p><a href="https://www.geeksforgeeks.org/convex-hull-set-1-jarviss-algorithm-or-wrapping/">Jarviss march (geeksforgeeks)</a></p>
 */
public class ConvexHullImplJarvisMarch implements ConvexHull {

    /**
     * Creates a new Jarvis march convex hull implementation.
     */
    public ConvexHullImplJarvisMarch() {
    }

    @Override
    @NonNull
    public List<Point2d> generateConvexHull(final @NonNull Set<Point2d> points) {

        Set<Point2d> filteredPoints = Util.requireFiniteCoordinates(points);

        final List<Point2d> convexHull = new ArrayList<>();

        final Point2d firstHullPoint = Util.computeLeftmostLowest(filteredPoints);
        if (firstHullPoint != null) {
            // the convex hull is built starting with the leftmost-lowest point and continues counter-clockwise
            Point2d nextPoint = firstHullPoint;
            do {
                convexHull.add(nextPoint);
                Point2d prevPoint = nextPoint;

                nextPoint = null;
                for (final Point2d point : filteredPoints) {
                    // search next point from set of all points that
                    // - is not the previous one
                    // - and has the smallest curve
                    // If this next point is equal to the one that started the convex hull, we're done.
                    if (point.equals(prevPoint)) {
                        continue;
                    }
                    if (nextPoint == null) {
                        nextPoint = point;
                    } else {
                        final int orientation = Util.orientation(prevPoint, point, nextPoint);
                        if (orientation < 0 ||
                                orientation == 0 && prevPoint.distance(nextPoint) < prevPoint.distance(point)) {
                            nextPoint = point;
                        }
                    }
                }

            } while (nextPoint != null && !firstHullPoint.equals(nextPoint));
        }

        return convexHull;
    }

}
