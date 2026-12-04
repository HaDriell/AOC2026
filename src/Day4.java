import java.nio.file.Files;
import java.nio.file.Paths;

public class Day4 {

    public static boolean canPrint(String barcode, int instructions) {
        for (var offset = 0; offset < instructions; offset++) {
            char expected = '?';
            for (var index = offset; index < barcode.length(); index += instructions) {
                char actual = barcode.charAt(index);

                if (expected == '?')    expected = actual; // try to get something else than a wildcard
                else if (actual == '?') continue; // actual wildcards alway matches
                else if (expected != actual) return false; // mistmatch (and neither are wildcards)
            }
        }

        return true;
    }

    public static int getMinimumInstructionsToPrint(String barcode) {
        for (int instructions = 1; instructions < barcode.length(); instructions++) {
            if (canPrint(barcode, instructions)) return instructions;
        }
        return barcode.length();
    }

    public static void debugBarcode(String barcode) {
        System.out.println(String.format("Instructions for '%s' : %d", barcode, getMinimumInstructionsToPrint(barcode)));
    }

    public static void main(String[] args) {
        debugBarcode("rgbrgbrgbr");
        debugBarcode("?rv");
        debugBarcode("o??v???y");
        debugBarcode("??bg?v??");
        debugBarcode("??b?????");
        debugBarcode("???");
        try {
            int total = 0;
            var concat = new StringBuilder();
            for (var line : Files.readAllLines(Paths.get("inputs/4/input.txt"))) {
                concat.append(line);
                total += getMinimumInstructionsToPrint(line);
            }

            System.out.println("Total Instructions : " + total);
            System.out.println("Total Instructions Concat : " + getMinimumInstructionsToPrint(concat.toString()));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
