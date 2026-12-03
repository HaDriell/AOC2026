import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class Day1 {

    public static List<Long> ReadIDsSorted(String path) {
        try (var stream = Files.lines(Paths.get(path))) {
            var idMap = stream
                .map(Long::parseLong)
                .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
            
            var sortedIds = idMap.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .collect(Collectors.toList())
                .reversed();
            
            return sortedIds;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static Long MultiplyElements(List<Long> list) {
        return list.stream()
            .reduce((t, u) -> t * u)
            .orElseThrow();
    }

    public static void main(String[] args) throws IOException {
        var sortedIds = Day1.ReadIDsSorted("inputs/1/input.txt");
        
        var mostCommonIDs = sortedIds.subList(0, 3);
        System.out.println("Stage 1 = " + MultiplyElements(mostCommonIDs));

        var size = sortedIds.size();
        var leastCommonIDs = sortedIds.subList(size - 3, size);
        System.out.println("Stage 2 = " + MultiplyElements(leastCommonIDs));
    }

}
