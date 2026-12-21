package de.baule.maven.convexhull;

import javax.vecmath.Point2d;

import org.eclipse.jdt.annotation.NonNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <p><a href="https://en.wikipedia.org/wiki/Graham_scan">Graham Scan (Wikipedia)</a></p>
 *
 * <p><a href="https://www.geeksforgeeks.org/convex-hull-set-2-graham-scan/">Graham Scan (geeksforgeeks)</a></p>
 */
public class ConvexHullImplGrahamScan implements ConvexHull {

    /**
     * Creates a new Graham scan convex hull implementation.
     */
    public ConvexHullImplGrahamScan() {
    }

    @Override
    @NonNull
    public List<Point2d> generateConvexHull(final @NonNull Set<Point2d> points) {

        Set<Point2d> filteredPoints = Util.requireFiniteCoordinates(points);

        final Point2d firstHullPoint = Util.computeLowestLeftmost(filteredPoints);
        if (firstHullPoint == null) {
            return new ArrayList<>();
        }

        // the convex hull is built starting with the lowest-leftmost point
        // and continues counter-clockwise
        final List<Point2d> convexHull = new ArrayList<>();
        convexHull.add(firstHullPoint);

        final List<Point2d> sortedPolygonPoints = this.removeFirstAndSort(filteredPoints, firstHullPoint);

        for (final Point2d point : sortedPolygonPoints) {
            while (convexHull.size() > 1 && Util.orientation(
                    convexHull.get(convexHull.size() - 2),
                    convexHull.get(convexHull.size() - 1),
                    point) >= 0) {
                // if the last two points on the stack together with the current point are not oriented
                // counterclockwise, the middle one (last in the list) has to be eliminated
                convexHull.remove(convexHull.size() - 1);
            }
            convexHull.add(point);
        }

        return convexHull;
    }

    /**
     * remove p0 from set of points and sort the remaining points with respect
     * to p0 counter-clockwise
     *
     * @param points set of points
     * @param p0     point to remove
     * @return remaining list of points
     */
    private List<Point2d> removeFirstAndSort(@NonNull final Set<Point2d> points, @NonNull final Point2d p0) {

        final Comparator<Point2d> comparator = (p1, p2) -> {
            final int orientation = Util.orientation(p0, p1, p2);
            if (orientation != 0) {
                return orientation;
            }
            // Sort collinear points by distance so that the farthest point is processed last.
            return Double.compare(p0.distance(p1), p0.distance(p2));
        };

        // create list from points, ignoring p0, sort remaining points counter-clockwise around p0
        return points.stream()
                .filter(item -> !item.equals(p0))
                .sorted(comparator)
                .collect(Collectors.toList());
    }
}
