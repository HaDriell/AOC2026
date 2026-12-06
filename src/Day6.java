import java.io.IOException;
import java.lang.classfile.ClassFile.Option;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class Day6 {

    public static List<List<Integer>> ResolvePathsForCorner(Map<Integer, Set<Integer>> map, int corner) {
        var connections = map.get(corner);

        var result = new ArrayList<List<Integer>>();

        for (int direction : connections) {
            var path = new ArrayList<Integer>();
            path.add(corner);
            path.add(direction);

            for (;;) {
                var current = path.getLast();

                // Check if Current is a Corner (path is done)
                if (map.get(current).size() == 2) break;

                // Find the side or corner connected to current but not in the path
                for (Integer next : map.get(current)) {
                    if (path.contains(next)) continue;
                    if (map.get(next).size() == 4) continue;
                    path.add(next);
                    break;
                }
            }

            result.add(path);
        }

        return result;
    }

    public static record Point2D(int x, int y) {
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
    public static record ABCD(List<Integer> ab, List<Integer> bc, List<Integer> cd, List<Integer> da) { }

    public static ABCD ResolveABCDPaths(Map<Integer, Set<Integer>> map) {
        // A is the first corner found
        var a = map.entrySet().stream()
            .filter(e -> e.getValue().size() == 2)
            .map(e -> e.getKey())
            .findAny()
            .orElseThrow();
        
        var ab_and_ad = ResolvePathsForCorner(map, a);
        // first path is assumed to be AB
        var ab = ab_and_ad.get(0);
        // deduce BC from B paths
        var bc = ResolvePathsForCorner(map, ab.getLast()).stream()
            .filter(path -> path.getLast() != a)
            .findAny()
            .orElseThrow();
        // second path is assumed to be AD
        var da = ab_and_ad.get(1).reversed();
        // deduce CD from D paths
        var cd = ResolvePathsForCorner(map, da.getFirst()).stream()
            .filter(path -> path.getLast() != a)
            .findAny()
            .orElseThrow()
            .reversed();

        return new ABCD(ab, bc, cd, da);
    }

    public static class Matrix2D {
        public int[] elements;
        public int width;
        public int height;

        public Matrix2D(int width, int height, int defaultValue) {
            assert(elements.length == width * height);
            this.width = width;
            this.height = height;
            this.elements = new int[width * height];
        }

        public int getIndex(int x, int y) {
            return x + y * width;
        }

        public Optional<Point2D> find(int value) {
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    if (get(x, y) == value) return Optional.of(new Point2D(x, y));
                }
            }
            return Optional.empty();
        }

        public int get(int x, int y) {
            return elements[getIndex(x, y)];
        }

        public void set(int x, int y, int value) {
            elements[getIndex(x, y)] = value;
        }

        public boolean isOOB(Point2D p) {
            return isOOB(p.x, p.y);
        }

        public boolean isOOB(int x, int y) {
            return x < 0 || x >= width || y < 0 || y >= height;
        }

        public void flipH() {
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    //find flatarray indices
                    var left = getIndex(x, y);
                    var right = getIndex(width - 1 - x, y);

                    // skip same index
                    if (left == right) continue;

                    // swap values in elements
                    var tmp = elements[left];
                    elements[left] = elements[right];
                    elements[right] = tmp;
                }
            }
        }

        public void flipV() {
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    //find flatarray indices
                    var top = getIndex(x, y);
                    var bottom = getIndex(x, height - 1 - y);

                    // skip same index
                    if (top == bottom) continue;

                    // swap values in elements
                    var tmp = elements[top];
                    elements[top] = elements[bottom];
                    elements[bottom] = tmp;
                }
            }
        }

        public void rotate() {
            assert(width == height);

            for (int i = 0; i < width; i++) {
                var iInv = width - 1 - i;
                for (int j = i; j < width - 1 - i; j++) {
                    var jInv = width - 1 - j;

                    var a = getIndex(i, j);
                    var b = getIndex(jInv, i);
                    var c = getIndex(iInv, jInv);
                    var d = getIndex(j, iInv);

                    int tmp = elements[a];
                    elements[a] = elements[b];
                    elements[b] = elements[c];
                    elements[c] = elements[d];
                    elements[d] = tmp;
                }
            }
        }

        @Override
        public String toString() {
            var output = new StringBuilder();

            for (int y = 0; y < height; y++) {
                if (y > 0) {
                    for (int x = 0; x < width; x++) {
                        if (x > 0) output.append("  ");
                        output.append("|");
                    }
                    output.append("\n");
                }

                for (int x = 0; x < width; x++) {
                    if (x > 0) output.append("--");
                    output.append(String.format("%1d", get(x, y)));
                }
                output.append("\n");
            }

            return output.toString();
        }
    }

    public static Matrix2D ConvertToMatrix(Map<Integer, Set<Integer>> map) {
        final var Unknown = Integer.MAX_VALUE;
        var abcd = ResolveABCDPaths(map);
        var width = abcd.ab.size();
        var height = abcd.bc.size();

        var matrix = new Matrix2D(width, height, Unknown);
        var ab = abcd.ab;
        for (int x = 0; x < matrix.width; x++) {
            matrix.set(x, 0, ab.get(x));
        }

        var ad = abcd.da.reversed();
        for (int y = 0; y < matrix.height; y++) {
            matrix.set(0, y, ad.get(y));
        }

        for (int y = 1; y < matrix.height; y++) {
            for (int x = 1; x < matrix.width; x++) {
                var left = matrix.get(x - 1, y);
                var top = matrix.get(x, y - 1);
                var ignored = matrix.get(x - 1, y - 1);
                var leftConnections = map.get(left);
                var topConnections = map.get(top);
                var resolved = leftConnections.stream()
                    .filter(topConnections::contains)
                    .filter(light -> light != ignored)
                    .findAny()
                    .orElseThrow();
                matrix.set(x, y, resolved);
            }
        }


        return matrix;
    }

    public static Map<Integer, Set<Integer>> ReadInput(String input) {
        var lights = new HashMap<Integer, Set<Integer>>();

        for (String line : input.split("\n")) {
                var data = line.trim().split("-");
                if (data.length != 2) continue;

                var lightId = Integer.parseInt(data[0]);
                var otherIds = new HashSet<Integer>();
                for (String connectedId : data[1].split(",")) {
                    otherIds.add(Integer.parseInt(connectedId));
                };
                
                // Create or Get and append all discovered connections
                var lightConnections = lights.getOrDefault(lightId, new HashSet<>());
                lightConnections.addAll(otherIds);
                lights.put(lightId, lightConnections);

                // Connection are bidirectional
                for (Integer otherId : otherIds) {
                    var otherConnections = lights.getOrDefault(otherId, new HashSet<>());
                    otherConnections.add(lightId);
                    lights.put(otherId, otherConnections);
                };
        };

        return lights;
    }

    public static boolean isCorrect(Matrix2D matrix) {
        final var one = new Point2D(47, 30);
        final var two = new Point2D(29, 59);
        final var three = new Point2D(56,35);

        // Locate 1
        var first = matrix.find(1).orElseThrow();

        // Check 2
        var second = first.add(one.to(two));
        if (matrix.isOOB(second) || matrix.get(second.x, second.y) != 2) return false;

        // Check 3
        var third = first.add(one.to(three));
        if (matrix.isOOB(third) || matrix.get(third.x, third.y) != 3) return false; 

        return true;
    }

    public static Matrix2D getCorrectedMatrix(Matrix2D matrix) {

        // Check all rotations
        for (int r = 0; r < 4; r++) {
            if (isCorrect(matrix)) return matrix;
            matrix.rotate();
        }
        
        // FlipH
        matrix.flipH();

        // Check all rotations
        for (int r = 0; r <= 4; r++) {
            if (isCorrect(matrix)) return matrix;
            matrix.rotate();
        }

        throw new RuntimeException("Abort missions");
    }

    public static Map<Integer, Set<Integer>> ReadInputFromFile(String file) {
        try {
            var content = Files.readString(Paths.get(file));
            return ReadInput(content);
        } catch(IOException e) {
            return null;
        }
    }

    // Note to any code reviewer, this was a messy day for me, they didn't mention shifting and I hand wrote most of the matrix2D code
    // I know this is horrible code designs but I'm too lazy to make it look remotely nice for the generalization of the problem.

    public static void main(String[] args) {
        var map = ReadInputFromFile("inputs/6/input.txt");
        //map = ReadInput("7-8\r\n6-9,8\r\n1-4,6\r\n5-7,6,2\r\n9-2,4\r\n3-1\r\n8-3");
        var matrix = ConvertToMatrix(map);
        var mx = (matrix.width / 2);
        var my = (matrix.height / 2);
        var middle = matrix.get(mx, my);
        System.out.println(String.format("matrix(%d, %d) = %d", mx, my, middle));

        matrix = getCorrectedMatrix(matrix);
        
        final var one = new Point2D(47, 30);

        var localOne = matrix.find(1).orElseThrow();
        var localToWorldShift = localOne.to(one);

        var coords = matrix.find(2026).orElseThrow().add(localToWorldShift);
        System.out.println(coords);
    }
}
