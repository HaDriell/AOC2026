package util;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class Matrix2D<T> {
    public T[] elements;
    public int width;
    public int height;

    @SuppressWarnings("unchecked")
    public Matrix2D(int width, int height) {
        this.width = width;
        this.height = height;
        this.elements = (T[]) new Object[width * height];
    }

    public int index2D(int x, int y) {
        assert(!isOOB(x, y));
        return x + y * width;
    }

    public Optional<Point2D> findAny(Predicate<T> predicate) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                var current = elements[index2D(x, y)];
                if (predicate.test(current)) {
                    return Optional.of(new Point2D(x, y));
                }
            }
        }
        return Optional.empty();
    }

    public List<Point2D> findAll(Predicate<T> predicate) {
        var result = new ArrayList<Point2D>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                var current = elements[index2D(x, y)];
                if (predicate.test(current)) {
                    result.add(new Point2D(x, y));
                }
            }
        }
        return result;
    }

    public T get(Point2D p) {
        return get(p.x, p.y);
    }

    public T get(int x, int y) {
        return elements[index2D(x, y)];
    }

    public void set(Point2D p, T value) {
        set(p.x, p.y, value);
    }

    public void set(int x, int y, T value) {
        elements[index2D(x, y)] = value;
    }

    public boolean isOOB(Point2D p) {
        return isOOB(p.x, p.y);
    }

    public boolean isOOB(int x, int y) {
        return x < 0 || x >= width || y < 0 || y >= height;
    }
}