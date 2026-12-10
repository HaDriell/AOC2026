import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

import util.Matrix2D;
import util.Point2D;

public class Day10 {

    public static enum Tile {
        Obstacle,
        Path
    }

    public static record ZoneData(List<Point2D> robots, List<Point2D> shelters, Matrix2D<Tile> terrain) {}

    public static ZoneData parseZoneData(List<String> lines) {
        var robots = new ArrayList<Point2D>();
        var shelters = new ArrayList<Point2D>();
        var width = lines.get(0).length();
        var height = lines.size();
        var terrain = new Matrix2D<Tile>(width, height);
        for (int y = 0; y < terrain.height; y++) {
            var zoneLine = lines.get(y);
            for (int x = 0; x < terrain.width; x++) {
                char data = zoneLine.charAt(x);
                switch (data) {
                    case '#':
                        terrain.set(x, y, Tile.Obstacle);                                
                        break;
                    case '.':
                        terrain.set(x, y, Tile.Path);
                        break;
                    case '@':
                        terrain.set(x, y ,Tile.Path);
                        robots.add(new Point2D(x, y));
                    case 'S':
                        terrain.set(x, y, Tile.Path);
                        shelters.add(new Point2D(x, y));
                }
            }
        }
        return new ZoneData(robots, shelters, terrain);
    }

    public static List<ZoneData> parseInput(String path) {
        try {
            var result = new ArrayList<ZoneData>();

            var zoneLines = new ArrayList<String>();
            for (var line : Files.readAllLines(Paths.get(path))) {
                
                if (!line.isEmpty()) {
                    zoneLines.add(line);
                }

                while (!line.isEmpty()) {
                    zoneLines.add(line);
                }

                if (zoneLines.isEmpty()) break;

            }

            return result;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    } 



    public static void main(String[] args) {
        var zones = parseInput("inputs/10/input.txt");
        System.out.println(zones.size());
    }

}
