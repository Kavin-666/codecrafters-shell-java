import java.io.*;

public class Main {

    private static String complete(String input) {
        if (input.equals("ech")) return "echo ";
        if (input.equals("exi")) return "exit ";
        return input;
    }

    public static void main(String[] args) throws Exception {

        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));

        StringBuilder buffer = new StringBuilder();

        while (true) {

            System.out.print("$ ");
            System.out.flush();

            buffer.setLength(0);

            while (true) {

                int ch = reader.read();
                if (ch == -1 || ch == '\n') break;

                if (ch == '\t') {

                    buffer = new StringBuilder(complete(buffer.toString()));

                    System.out.print("\r$ " + buffer);
                    System.out.flush();
                    continue;
                }

                buffer.append((char) ch);
            }

            String input = buffer.toString().trim();

            if (input.equals("exit")) return;

            if (input.startsWith("echo ")) {
                System.out.println(input.substring(5));
            }
        }
    }
}
