import java.io.*;
import java.util.*;

public class Main {

    private static List<String> parseCommand(String input) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        for (char c : input.toCharArray()) {
            if (Character.isWhitespace(c)) {
                if (current.length() > 0) {
                    tokens.add(current.toString());
                    current.setLength(0);
                }
            } else {
                current.append(c);
            }
        }

        if (current.length() > 0) tokens.add(current.toString());
        return tokens;
    }

    public static void main(String[] args) throws Exception {

        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

        while (true) {

            System.out.print("$ ");
            System.out.flush();

            String input = reader.readLine();
            if (input == null) break;

            if (input.contains("\t")) {
                if (input.startsWith("ech")) {
                    System.out.println("$ echo ");
                } else if (input.startsWith("exi")) {
                    System.out.println("$ exit ");
                } else {
                    System.out.println("$ " + input);
                }
                continue;
            }

            List<String> tokens = parseCommand(input);
            if (tokens.isEmpty()) continue;

            String cmd = tokens.get(0);

            if (cmd.equals("exit")) break;

            else if (cmd.equals("echo")) {
                if (tokens.size() > 1) {
                    System.out.println(String.join(" ", tokens.subList(1, tokens.size())));
                } else {
                    System.out.println();
                }
            }
        }
    }
}
