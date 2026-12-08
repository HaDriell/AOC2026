import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.awt.Color;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

public class Day7 {

    public static record Point2D(int x, int y) {
        public Point2D add(Point2D o) {
            return new Point2D(x + o.x, y + o.y);
        }

        public Point2D sub(Point2D o) {
            return new Point2D(x - o.x, y - o.y);
        }

        public Point2D between() {
            return new Point2D(x / 2, y / 2);
        }

        public Point2D to(Point2D o) {
            return o.sub(this);
        }
    }

    public static record Constraint2D(Map<Integer, Double> coefficients, int x, int y) {}

    public static record AtStatement(String name, Point2D location) {}
    public static record FromStatement(String child, String parent, Point2D delta) {}
    public static record BetweenStatement(String left, String center, String right) {}

    public static class InstructionParser {
        public final List<AtStatement> ats = new ArrayList<>();
        public final List<FromStatement> froms = new ArrayList<>();
        public final List<BetweenStatement> betweens = new ArrayList<>();

        public Point2D parsePoint2D(String data) {
            var xyExpression = data.split(",");
            var x = Integer.parseInt(xyExpression[0].trim());
            var y = Integer.parseInt(xyExpression[1].trim());
            return new Point2D(x, y);
        }

        public boolean parseAt(String line) {
            if (!line.contains("at")) return false;
            var isExpression = line.split("is");
            var name = isExpression[0].trim();

            var pointExpression = isExpression[1].trim().substring("at".length());
            var point = parsePoint2D(pointExpression);
            ats.add(new AtStatement(name, point));
            return true;
        }
        
        public boolean parseFrom(String line) {
            if (!line.contains("from")) return false;
            var isExpression = line.split("is");
            var child = isExpression[0].trim();
            var fromExpression = isExpression[1].split("from");
            var delta = parsePoint2D(fromExpression[0]);
            var parent = fromExpression[1].trim();

            froms.add(new FromStatement(child, parent, delta));
            return true;
        }

        public boolean parseBetween(String line) {
            if (!line.contains("between")) return false;
            var isExpression = line.split("is");
            var center = isExpression[0].trim();
            var betweenExpression = isExpression[1].trim().substring("between".length()).split("and");
            var left = betweenExpression[0].trim();
            var right = betweenExpression[1].trim();
            betweens.add(new BetweenStatement(left, center, right));
            return true;
        }

        public boolean parseInstruction(String line) {
            if (parseAt(line)) return true;
            if (parseFrom(line)) return true;
            if (parseBetween(line)) return true;
            return false;
        }

        public boolean parse(List<String> lines) {
            ats.clear();
            froms.clear();
            betweens.clear();

            for (String line : lines) {
                if (!parseInstruction(line)) {
                    return false;
                }
            }

            return true;
        }
    }

    public static class OldInstructionParser {
        private Map<String, Point2D> map = new HashMap<>();

        public Point2D parsePoint2D(String pointData) {
            var coords = pointData.split(",");
            var x = Integer.parseInt(coords[0].trim());
            var y = Integer.parseInt(coords[1].trim());
            return new Point2D(x, y);
        }

        public boolean parseAt(String locationName, String locationData) {
            if (!locationData.contains("at")) return false;

            var pointData = locationData.substring("at".length());
            var point = parsePoint2D(pointData);

            map.put(locationName, point);
            return true;
        }

        public boolean parseFrom(String childName, String locationData) {
            if (!locationData.contains("from")) return false;

            var split = locationData.split("from");
            var delta = parsePoint2D(split[0]);
            var parentName = split[1].trim();
            var parent = map.get(parentName);
            var child = map.get(childName);

            // Cannot resolve either side
            if (parent == null && child == null) {
                return false;
            }

            // Resolve Left
            if (parent != null && child == null) {
                map.put(childName, parent.add(delta));
                return true;
            }

            // Resolve Right
            if (parent == null && child != null) {
                map.put(parentName, child.sub(delta));
                return true;
            }

            return false;
        }

        public boolean parseBetween(String locationName, String locationData) {
            if (!locationData.contains("between")) return false;

            var split = locationData.trim().substring("between".length()).split("and");
            var first = split[0].trim();
            var second = split[1].trim();

            var firstLocation = map.get(first);
            var secondLocation = map.get(second);
            var betweenLocation = map.get(locationName);

            if (betweenLocation == null && firstLocation != null && secondLocation != null) {
                map.put(locationName, firstLocation.add(secondLocation).between());
                return true;
            }

            if (betweenLocation != null && firstLocation != null && secondLocation == null) {
                var ftb = firstLocation.to(betweenLocation);
                map.put(second, firstLocation.add(ftb).add(ftb));
                return true;
            }

            if (betweenLocation != null && firstLocation == null && secondLocation != null) {
                var ftb = secondLocation.to(betweenLocation);
                map.put(first, secondLocation.add(ftb).add(ftb));
                return true;
            }
            
            return false;
        }

        public boolean parseInstruction(String instruction) {
            var split = instruction.split("is");
            var locationName = split[0].trim();
            var locationData = split[1].trim();

            if (parseAt(locationName, locationData)
            ||  parseFrom(locationName, locationData)
            ||  parseBetween(locationName, locationData)) {
                return true;
            }

            return false;
        }

        public boolean parse(List<String> instructions) {
            var queue = new ArrayList<>(instructions); // defensive copy

            while (!queue.isEmpty()) {
                var processed = new ArrayList<>();
                for (var instruction : queue) {
                    if (parseInstruction(instruction)) {
                        processed.add(instruction);
                    }
                }
                System.out.println(String.format("Processed : %d Instructions", processed.size()));
                queue.removeAll(processed);
                if (processed.isEmpty()) break;
            }

            return map.containsKey("SHOVEL");
        }


        public void debugLocation(String locationName) {
            var location = map.get(locationName);
            if (location == null) {
                System.out.println(String.format("%s is not located...", locationName));
            } else {
                System.out.println(String.format("%s is at %d,%d", locationName, location.x, location.y));
            }
        }

        public void debugImage(int width, int height, String file) throws IOException {
            var image = new BufferedImage(width, height, BufferedImage.TYPE_4BYTE_ABGR);

            Point2D min = new Point2D(Integer.MAX_VALUE, Integer.MAX_VALUE);
            Point2D max = new Point2D(Integer.MIN_VALUE, Integer.MIN_VALUE);
            for (var p : map.values()) {
                var minx = Math.min(min.x, p.x);
                var miny = Math.min(min.y, p.y);
                min = new Point2D(minx, miny);

                var maxx = Math.max(max.x, p.x);
                var maxy = Math.max(max.y, p.y);
                max = new Point2D(maxx, maxy);
            }

            Point2D imageExtents = min.to(max);
            System.out.println("Extent : " + imageExtents);
            System.out.println("Min : " + min);
            System.out.println("Max : " + max);

            var g = image.createGraphics();
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, width, height);
            g.setColor(Color.WHITE);
            g.scale(width / (double) imageExtents.x, height / (double) imageExtents.y);
            g.translate(-min.x, -min.y);
            for (var p : map.values()) {
                var radius = 4;
                g.translate(p.x, p.y);
                g.fillOval(-radius, -radius, radius * 2, radius * 2);
                g.translate(-p.x, -p.y);
            }
            g.dispose();

            ImageIO.write(image, "png", new File(file));
        }
    }


    public static class LocationSolver {
        private final Map<String, Integer> pointIndex = new HashMap<>();
        private final List<Constraint2D> constraints = new ArrayList<>();


        private int getIndex(String name) {
            return pointIndex.computeIfAbsent(name, k -> pointIndex.size());
        }

        public void addAtConstraint(String name, Point2D p) {
            constraints.add(new Constraint2D(Map.of(getIndex(name), 1.0), p.x, p.y));
        }

        public void addOffsetConstraint(String nameA, String nameB, Point2D delta) {
            int indexA = getIndex(nameA);
            int indexB = getIndex(nameB);
            assert(indexA != indexB);
            constraints.add(new Constraint2D(Map.of(indexA, 1.0, indexB, -1.0), delta.x, delta.y));
        }

        public void addBetweenConstraint(String nameA, String nameB, String nameC) {
            int indexA = getIndex(nameA);
            int indexB = getIndex(nameB);
            int indexC = getIndex(nameC);
            assert(indexA != indexB && indexA != indexC && indexB != indexC);
            // Pa = (Pb + Pc) / 2 <=> 2*Pa - Pb - Pc = 0
            constraints.add(new Constraint2D(Map.of(indexA, 1.0, indexB, -0.5, indexC, -0.5), 0, 0));
        }
        
        public Map<String, Point2D> solve() {
            final var Epsilon = 1e-9;
            int n = pointIndex.size();
            int m = constraints.size();
            int cols = n + 2;

            double[][] matrix = new double[m][cols];
            for (int r = 0; r < m; r++) {
                Constraint2D c = constraints.get(r);
                for (var entry : c.coefficients.entrySet()) {
                    matrix[r][entry.getKey()] = entry.getValue();
                }
                matrix[r][n]     = c.x;
                matrix[r][n + 1] = c.y;
            }

            int pivotRow = 0;
            int[] colToPivotRow = new int[n];
            Arrays.fill(colToPivotRow, -1);

            for (int col = 0; col < n && pivotRow < m; col++) {
                int maxRow = pivotRow;
                for (int r = pivotRow + 1; r < m; r++) {
                    if (Math.abs(matrix[r][col]) > Math.abs(matrix[maxRow][col])) {
                        maxRow = r;
                    }
                }

                if (Math.abs(matrix[maxRow][col]) < Epsilon) continue;

                double[] tmp = matrix[pivotRow];
                matrix[pivotRow] = matrix[maxRow];
                matrix[maxRow] = tmp;

                double pivotVal =  matrix[pivotRow][col];
                for (int c = col; c < cols; c++) {
                    matrix[pivotRow][c] /= pivotVal;
                }

                for (int r = 0;  r < m; r++) {
                    double factor = matrix[r][col];
                    if (r != pivotRow && Math.abs(factor) > Epsilon) {
                        for (int c = col; c < cols; c++) {
                            matrix[r][c] -= factor * matrix[pivotRow][c];
                        }
                    }
                }

                colToPivotRow[col] = pivotRow;
                pivotRow++;
            }

            for  (int r = pivotRow; r < m; r++) {
                if (Math.abs(matrix[r][n]) > Epsilon || Math.abs(matrix[r][n + 1]) > Epsilon) {
                    throw new IllegalStateException("Contradictory coordinate constraints detected.");
                }
            }

            Map<String, Point2D> results = new HashMap<>();
            for (var entry : pointIndex.entrySet()) {
                String name = entry.getKey();
                int col = entry.getValue();
                int r = colToPivotRow[col];
                
                if (r == -1) {
                    results.put(name, null);
                    continue;
                }

                boolean hasFreeVar = false;
                for (int c = col + 1; c < n; c++) {
                    if (Math.abs(matrix[r][c]) > Epsilon) {
                        hasFreeVar = true;
                        break;
                    }
                }

                results.put(name, hasFreeVar ? null : new Point2D((int) Math.round(matrix[r][n]), (int) Math.round(matrix[r][n + 1])));
            }

            return results;
        }
    }

    public static void main(String[] args) {
        var parser = new InstructionParser();

        try {
            var lines = Files.readAllLines(Paths.get("inputs/7/input.txt"));
            if (parser.parse(lines)) {
                var solver = new LocationSolver();

                parser.ats.forEach(c -> solver.addAtConstraint(c.name, c.location));
                parser.froms.forEach(c -> solver.addOffsetConstraint(c.child, c.parent, c.delta));
                parser.betweens.forEach(c -> solver.addBetweenConstraint(c.left, c.center, c.right));

                var solution = solver.solve().get("X");
                System.out.println(String.format("%d,%d", solution.x, solution.y));
            }
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }


    }
}
