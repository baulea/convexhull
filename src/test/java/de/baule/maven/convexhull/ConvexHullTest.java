package de.baule.maven.convexhull;

import javax.vecmath.Point2d;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConvexHullTest {

    private static Stream<ConvexHull> implementations() {
        return Stream.of(new ConvexHullImplJarvisMarch(), new ConvexHullImplGrahamScan());
    }

    private static void assertRejectsNonFinitePoint(final ConvexHull convexHull, final double x, final double y) {
        final Set<Point2d> points = new HashSet<>();
        points.add(new Point2d(x, y));

        assertThrows(IllegalArgumentException.class, () -> convexHull.generateConvexHull(points));
    }

    @ParameterizedTest
    @MethodSource("implementations")
    void rejectsNaNAsXCoordinate(final ConvexHull convexHull) {
        assertRejectsNonFinitePoint(convexHull, Double.NaN, 0);
    }

    @ParameterizedTest
    @MethodSource("implementations")
    void rejectsNaNAsYCoordinate(final ConvexHull convexHull) {
        assertRejectsNonFinitePoint(convexHull, 0, Double.NaN);
    }

    @ParameterizedTest
    @MethodSource("implementations")
    void rejectsPositiveInfinity(final ConvexHull convexHull) {
        assertRejectsNonFinitePoint(convexHull, Double.POSITIVE_INFINITY, 0);
    }

    @ParameterizedTest
    @MethodSource("implementations")
    void rejectsNegativeInfinity(final ConvexHull convexHull) {
        assertRejectsNonFinitePoint(convexHull, 0, Double.NEGATIVE_INFINITY);
    }

    @ParameterizedTest
    @MethodSource("implementations")
    void rejectsNonFinitePointInMixedSet(final ConvexHull convexHull) {
        final Set<Point2d> points = new HashSet<>();
        points.add(new Point2d(0, 0));
        points.add(new Point2d(1, 1));
        points.add(new Point2d(Double.NaN, 2));

        assertThrows(IllegalArgumentException.class,
                () -> convexHull.generateConvexHull(points));
    }

    @ParameterizedTest
    @MethodSource("implementations")
    void testConvexHullZeroPoints(final ConvexHull convexHull) {
        final Set<Point2d> points = new HashSet<>();
        assertEquals(List.of(), convexHull.generateConvexHull(points));
    }

    @ParameterizedTest
    @MethodSource("implementations")
    void testConvexHullOnePoint(final ConvexHull convexHull) {
        final Point2d p1 = new Point2d(2, -4);

        final Set<Point2d> points = new HashSet<>();
        points.add(p1);

        assertEquals(List.of(p1), convexHull.generateConvexHull(points));
    }

    static Stream<Arguments> twoPointCases() {
        final Point2d p1 = new Point2d(2, -4);
        final Point2d p2 = new Point2d(-4, -3);

        return Stream.of(
                Arguments.of(new ConvexHullImplJarvisMarch(), List.of(p2, p1)),
                Arguments.of(new ConvexHullImplGrahamScan(), List.of(p1, p2))
        );
    }

    @ParameterizedTest
    @MethodSource("twoPointCases")
    void testConvexHullTwoPoints(final ConvexHull convexHull, final List<Point2d> expectedConvexHull) {
        final Point2d p1 = new Point2d(2, -4);
        final Point2d p2 = new Point2d(-4, -3);

        final Set<Point2d> points = new HashSet<>();
        points.add(p1);
        points.add(p2);

        assertEquals(expectedConvexHull, convexHull.generateConvexHull(points));
    }

    @ParameterizedTest
    @MethodSource("implementations")
    void testConvexHullTwoEqualPoints(final ConvexHull convexHull) {
        final Point2d p1 = new Point2d(2, -4);
        final Point2d p2 = new Point2d(2, -4);

        final Set<Point2d> points = new HashSet<>();
        points.add(p1);
        points.add(p2);

        assertEquals(List.of(p1), convexHull.generateConvexHull(points));
    }

    static Stream<Arguments> generalHullCases() {
        return Stream.of(
                Arguments.of(new ConvexHullImplJarvisMarch(), List.of(
                        new Point2d(-8, -8),
                        new Point2d(-5, -9),
                        new Point2d(3, -7),
                        new Point2d(8, 3),
                        new Point2d(1, 9),
                        new Point2d(-6, 6)
                )),
                Arguments.of(new ConvexHullImplGrahamScan(), List.of(
                        new Point2d(-5, -9),
                        new Point2d(3, -7),
                        new Point2d(8, 3),
                        new Point2d(1, 9),
                        new Point2d(-6, 6),
                        new Point2d(-8, -8)
                ))
        );
    }

    @ParameterizedTest
    @MethodSource("generalHullCases")
    void testConvexHull(final ConvexHull convexHull, final List<Point2d> expectedConvexHull) {
        final Set<Point2d> points = new HashSet<>();
        points.add(new Point2d(2, -4));
        points.add(new Point2d(-4, -3));
        points.add(new Point2d(8, 3));
        points.add(null);
        points.add(new Point2d(5, -3));
        points.add(new Point2d(2, 2));
        points.add(new Point2d(-6, 6));
        points.add(new Point2d(-8, -8));
        points.add(new Point2d(-5, -9));
        points.add(null);
        points.add(new Point2d(5, 5));
        points.add(new Point2d(3, -7));
        points.add(new Point2d(-6, -2));
        points.add(new Point2d(1, 9));

        assertEquals(expectedConvexHull, convexHull.generateConvexHull(points));
    }

    @ParameterizedTest
    @MethodSource("implementations")
    void testConvexHullCollinear(final ConvexHull convexHull) {
        final Point2d p1 = new Point2d(0, 0);
        final Point2d p2 = new Point2d(1, 0);
        final Point2d p3 = new Point2d(2, 0);
        final Point2d p4 = new Point2d(3, 0);

        final Set<Point2d> points = new HashSet<>();
        points.add(p1);
        points.add(p2);
        points.add(p3);
        points.add(p4);

        assertEquals(List.of(p1, p4), convexHull.generateConvexHull(points));
    }

    @ParameterizedTest
    @MethodSource("implementations")
    void testConvexHullWithCollinearBoundaryPoint(final ConvexHull convexHull) {
        final Point2d p1 = new Point2d(0, 0);
        final Point2d p2 = new Point2d(1, 0);
        final Point2d p3 = new Point2d(2, 0);
        final Point2d p4 = new Point2d(2, 2);
        final Point2d p5 = new Point2d(0, 2);

        final Set<Point2d> points = new HashSet<>();
        points.add(p1);
        points.add(p2);
        points.add(p3);
        points.add(p4);
        points.add(p5);

        assertEquals(List.of(p1, p3, p4, p5), convexHull.generateConvexHull(points));
    }
}
