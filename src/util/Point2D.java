package util;

public class Point2D {
    public static final Point2D X = new Point2D(1, 0);
    public static final Point2D Y = new Point2D(0, 1);
    public static final Point2D ONE = new Point2D(1, 1);

    public final int x;
    public final int y;

    public Point2D(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public Point2D add(Point2D o) {
        return new Point2D(x + o.x, y + o.y);
    }

    public Point2D sub(Point2D o) {
        return new Point2D(x - o.x, y - o.y);
    }

    public Point2D to(Point2D o) {
        return o.sub(this);
    }
}
