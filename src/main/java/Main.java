import java.util.*;

public class Main {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Your shell keeps running
        while (true) {
            if (!sc.hasNextLine()) break;

            String line = sc.nextLine();
            List<String> tokens = parse(line);

            // Simulate shell behavior:
            // first token is command (echo/cat/etc.)
            if (tokens.size() == 0) continue;

            String command = tokens.get(0);

            if (command.equals("echo")) {
                for (int i = 1; i < tokens.size(); i++) {
                    System.out.print(tokens.get(i));
                    if (i < tokens.size() - 1) System.out.print(" ");
                }
                System.out.println();
            }

            else if (command.equals("cat")) {
                for (int i = 1; i < tokens.size(); i++) {
                    System.out.print(tokens.get(i));
                    if (i < tokens.size() - 1) System.out.print(" ");
                }
                System.out.println();
            }

            else {
                System.out.println("Unknown command");
            }
        }

        sc.close();
    }

    // Core parser for double quotes + concatenation rules
    public static List<String> parse(String line) {
        List<String> args = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        boolean inDoubleQuote = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') {
                // toggle quote mode, DO NOT add quote itself
                inDoubleQuote = !inDoubleQuote;
            }

            else if ((c == ' ' || c == '\t') && !inDoubleQuote) {
                // argument separator
                if (current.length() > 0) {
                    args.add(current.toString());
                    current.setLength(0);
                }
            }

            else {
                // normal character OR inside quotes
                current.append(c);
            }
        }

        // last argument
        if (current.length() > 0) {
            args.add(current.toString());
        }

        return args;
    }
}
