import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class Day2 {

    public static class Track {
        private final String track;
        private Map<String, Integer> distances;

        public Track(String track) {
            this.track = track;
            this.distances = new HashMap<>();
            cacheDistances();
        }

        private void cacheDistances() {
            for (int origin = 0; origin < track.length(); origin++) {
                for (int destination = 0; destination < track.length(); destination++) {
                    char[] path = { track.charAt(origin), track.charAt(destination) };

                    int distance = destination - origin;
                    if (distance <= 0) distance += track.length();

                    distances.put(new String(path), distance);
                }
            }
        }

        public int travel(String waypoints) {
            int distance = 0;
            char current = track.charAt(0);

            for (char next : waypoints.toCharArray()) {
                String path = new String(new char[] {current, next});
                distance += distances.get(path);
                current = next;
            }

            return distance;
        }
    }

    public static Map<Character, Integer> CountCharacters(String input) {
        var characters = new HashMap<Character, Integer>();

        for (char c : input.toCharArray()) {
            characters.compute(c, (k, v) -> v == null ? 1 : v + 1);
        }

        System.out.println("Characters Map");
        characters.entrySet().forEach((e) -> System.out.format("%s : %d\n", e.getKey(), e.getValue()));

        return characters;
    }

    public static String SortWaypointsForLongTransitions(String trackWaypoints) {
        var waypoints = new StringBuilder();

        waypoints.append(trackWaypoints.substring(1));
        waypoints.reverse();

        return trackWaypoints.substring(0, 1) + waypoints.toString();
    }

    public static String CreateOptimalPath(String trackWaypoints, String input) {
        var map = CountCharacters(input);
        var sortedWaypoints = SortWaypointsForLongTransitions(trackWaypoints);

        //Build Perfect Path
        var path = new StringBuilder();
        for (char c : sortedWaypoints.toCharArray()) {
            if (!map.containsKey(c)) continue;
            var count = map.get(c);
            path.repeat(c, count);
        }

        return path.toString();
    }


    public static void main(String[] args) {
        String trackWaypoints = "roygbv";
        var track = new Track(trackWaypoints);

        System.out.println(track.travel("roygbv"));
        System.out.println(track.travel("vbgyor"));
        System.out.println(track.travel("vvvvvv"));

        try {
            String input = Files.readString(Paths.get("inputs/2/input.txt"));
            System.out.println("Robot travels : " + track.travel(CreateOptimalPath(trackWaypoints, input)));

        } catch (Exception e) {
            System.err.println("Wrong input path");
            e.printStackTrace();
        }
    }
}
