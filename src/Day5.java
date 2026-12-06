import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class Day5 {
    public static interface Command {
        int execute(int value);
    }

    public static class AppendDigit implements Command {

        private int digit;

        public AppendDigit(int digit) {
            this.digit = digit;
        }

        @Override
        public int execute(int value) {
            return  value * 10 + digit;
        }
    }

    public static class ConvertToOct implements Command {

        @Override
        public int execute(int value) {
            var str = Integer.toOctalString(value);
            return Integer.parseInt(str);
        }
    }

    public static class MultiplyDigit implements Command {
        private int digit;

        public MultiplyDigit(int digit) {
            this.digit = digit;
        }

        @Override
        public int execute(int value) {
            return value * digit;
        }
    }
    
    public static class DivideDigit implements Command {
        private int digit;

        public DivideDigit(int digit) {
            this.digit = digit;
        }

        @Override
        public int execute(int value) {
            return value / digit;
        }        
    }

    public static class ReplaceAllDigits implements Command {
        private char from;
        private char to;
        
        public ReplaceAllDigits(char from, char to) {
            this.from = from;
            this.to = to;
        }

        @Override
        public int execute(int value) {
            var string = Integer.toString(value);
            string = string.replace(from, to);
            return Integer.parseInt(string);
        }
    }

    public static int EvaluateCommands(List<Command> commands) {
        int display = 0;
        for (Command command : commands) {
            display = command.execute(display);
        }
        return display;
    }

    public static void Explore(List<Command> commands, int display, int presses, Set<Integer> values) {
        if (presses == 0) {
            values.add(display);
        } else {
            for (Command c : commands) {
                var result = c.execute(display);
                Explore(commands, result <= 9999 ? result : display, presses - 1, values);
            }
        }
    }

    public static void main(String[] args) {
        //Debug Appends
        var append = new AppendDigit(6);
        assert(append.execute(0) == 6);
        assert(append.execute(1) == 16);
        assert(append.execute(999) == 9996);

        var multiply = new MultiplyDigit(11);
        assert(multiply.execute(0) == 0); 
        assert(multiply.execute(123) == 1353); 

        var divide = new DivideDigit(7);
        assert(divide.execute(118) == 16);
        assert(divide.execute(16) == 2);

        var replace = new ReplaceAllDigits('1', '8');
        assert(replace.execute(101) == 808);

        var octal = new ConvertToOct();
        assert(octal.execute(123) == 173);
        assert(octal.execute(173) == 255);

        var backspace = new DivideDigit(10);
        assert(backspace.execute(26) == 2);
        assert(backspace.execute(0) == 0);

        // Transcription of intput.txt done by hand since it's small
        List<Command> commands = new ArrayList<>();
        commands.add(new AppendDigit(6));
        commands.add(new ConvertToOct());
        commands.add(new MultiplyDigit(5));
        commands.add(new ReplaceAllDigits('0', '3'));
        commands.add(new ReplaceAllDigits('1', '9'));
        commands.add(new MultiplyDigit(9));
        commands.add(new DivideDigit(10)); // Equivalent to Backspace
        commands.add(new DivideDigit(2));
        commands.add(new AppendDigit(9));

        var displays = new HashSet<Integer>();
        displays.add(0);
        while (true) {
            var explorations = new HashSet<Integer>();
            for (var display : displays) {
                Explore(commands, display, 1, explorations);
            }
            if (!displays.addAll(explorations)) break;
        }

        var total = 0;
        for (Integer display : displays) {
            total += display;
        }

        System.out.println("Total = " + total);

    }
}
