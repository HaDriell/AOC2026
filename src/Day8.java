public class Day8 {

    private static final String Seed = "cdnbhrvq";
    private static final int StartPosition =  + 1290; // position = offset + 1
    private static final int Length = 16;

    public static String getPassword(String seed, int offset, int length) {
        var capacity = offset + length;
        var buffer = new StringBuffer(capacity);
        buffer.append(seed);
        for (int n = 0; buffer.length() < offset + length; n++) {
            var extra = new StringBuffer(buffer.substring(n, n + n + 1));
            extra.reverse();
            buffer.append(extra);
        }

        return buffer.substring(offset, offset + length);
    }

    public static String getPasswordUpdated(String seed, int offset, int length) {
        final var OffsetUpdate = 100_000_000_000_000L;

        var sb = new StringBuffer(length);
        for (long c = 0; c < length; c++) {
            sb.append(getCharAt(seed, OffsetUpdate + offset + c));
        }
        return sb.toString();
    }

    public static long getAccumulatedGeneratedCharacterCount(long step) {
        return step * (step + 1) / 2; // n + n-1 + ... + 1
    }

    public static long getStepStartingOffset(String seed, long step) {
        if (step == 0) return 0; // step 0 is the seed itself
        var previouslyGeneratedCharacters = getAccumulatedGeneratedCharacterCount(step - 1);
        return seed.length() + previouslyGeneratedCharacters;
    }

    public static long getStepOf(String seed, long offset) {
        for (var step = 0L;; step++) {
            var start = getStepStartingOffset(seed, step);
            var end = start + step;
            if (offset < end) return step;
        }
    }

    public static long getCharacterOffset(String seed, long offset, long step) {
        var first = getStepStartingOffset(seed, step);
        var last = first + step - 1;
        return last - offset;
    }

    public static long getSeedOffset(String seed, long offset) {
        while (offset >= seed.length()) {
            var step = getStepOf(seed, offset);
            var localOffset = getCharacterOffset(seed, offset, step);
            offset = step + localOffset - 1; // offset is Nth Step + Cth character, cannot explain the -1 though
        }

        return offset;
    }

    public static char getCharAt(String seed, long offset) {
        while (offset >= seed.length()) {
            offset = getSeedOffset(seed, offset);
        }
        
        return seed.charAt((int) offset);
    }

    public static void debugSeedOffset(String seed, long offset) {
        var step = getStepOf(seed, offset);
        var parentOffset = getSeedOffset(seed, offset);
        System.out.println(String.format("Offset %d from Step %d has SeedOffset %d", offset, step, parentOffset));
    }

    public static void debugPasswordGet(String seed, long offset, int length) {
        var sb = new StringBuffer(length);
        for (var c = 0; c < length; c++) {
            sb.append(getCharAt(seed, offset + c));
        }
        System.out.println(String.format("String at %d = %s", offset, sb.toString()));
    }

    public static void main(String[] args) {
        System.out.println(getPassword(Seed, StartPosition - 1, Length));
        System.out.println(getPasswordUpdated(Seed, StartPosition - 1, Length));
    }
}
