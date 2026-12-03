import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class Day3 {

    public static record Point2D(int x, int y)
    {
        public Point2D add(Point2D p) {
            return new Point2D(x + p.x, y + p.y);
        }

        public Point2D sub(Point2D p) {
            return new Point2D(x - p.x, y - p.y);
        }

        public Point2D left() {
            return new Point2D(-y, x);
        } 

        public Point2D right() {
            return new Point2D(y, -x);
        }
    }


    public static class FlatArray2D<T> {
        private List<T> elements;
        private int width;
        private int height;

        public FlatArray2D(List<T> elements, int width, int height) {
            assert(elements != null);
            assert(width > 0);
            assert(height > 0);
            assert(elements.size() == width * height);
            this.elements = elements;
            this.width = width;
            this.height = height;
        }

        public int getWidth() {
            return width;
        }

        public int getHeight() {
            return height;
        }

        public boolean isOOB(Point2D coord) {
            return coord.x < 0 || coord.x >= width 
                || coord.y < 0 || coord.y >= height;
        }

        public T get(Point2D coord) {
            assert(coord.x >= 0 && coord.x < width);
            assert(coord.y >= 0 && coord.y < height);
            return elements.get(coord.x + coord.y * width);
        }

        public boolean match(T expected, Point2D coord) {
            if (isOOB(coord)) return false;
            return expected == get(coord);
        }

        @Override
        public String toString() {
            var output = new StringBuilder();

            for (int h = 0; h < height; h++) {
                for (int w = 0; w < width; w++) {
                    var coord = new Point2D(w, h);
                    output.append(get(coord));
                }
                output.append('\n');
            }

            return output.toString();
        }

        public static FlatArray2D<Character> ReadInputFile(Path path) {
            try {
                var lines = Files.readAllLines(path);
                var elements = new ArrayList<Character>(); 
                var width = lines.get(0).length();
                var height = lines.size();

                for (var line : lines) {
                    if (width != line.length()) throw new IOException("Inconsistent line length");
                    for (char c : line.toCharArray()) {
                        elements.add(c);
                    }
                }

                return new FlatArray2D<Character>(elements, width, height);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    public static int CountSquares(FlatArray2D<Character> matrix, char match) {
        /*
        * Given any square ABCD
        * A--B       A
        * |  |      /  \
        * D--C     D    B
        *           \  /
        *             C
        * 
        * For Each A searching from the Top Left towards Bottom and Right
        *   For Each B from (A.x + 1, A.y) to (width, height)
        *     If A, B, C and D matches this is a square
        */
        int total = 0;
        for (int ay = 0; ay < matrix.getHeight(); ay++) {
            for (int ax = 0; ax < matrix.getWidth(); ax++) {
                var a = new Point2D(ax, ay);

                if (!matrix.match(match, a)) continue;

                for (int by = ay; by < matrix.getHeight(); by++) {
                    for (int bx = ax + 1; bx < matrix.getWidth(); bx++) {
                        // Any <90° rotation Version (could accelerate it probably)
                        var b = new Point2D(bx, by);
                        if (!matrix.match(match, b)) continue;

                        var ab = b.sub(a);
                        var bc = ab.right();
                        var c = b.add(bc);
                        var d = a.add(bc);

                        if (!matrix.match(match, c)) continue;
                        if (!matrix.match(match, d)) continue;

                        // Axis Aligned Version
                        // var size = bx - ax;
                        // var b = new Point2D(ax + size, ay);
                        // var c = new Point2D(ax + size, ay + size);
                        // var d = new Point2D(ax, ay + size);
                        // if (!matrix.match(match, b)) continue;
                        // if (!matrix.match(match, c)) continue;
                        // if (!matrix.match(match, d)) continue;

                        total++;
                    }
                }
            }
        }

        return total;
    }

    public static void main(String[] args) {
        var input = FlatArray2D.ReadInputFile(Paths.get("inputs/3/input.txt"));
        System.out.println("Debug :");
        System.out.println(input);

        System.out.println(CountSquares(input, '#'));
    }

}
