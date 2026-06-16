import java.io.*;

public class Main {

    private static String complete(String s) {
        if (s.equals("ech")) return "echo ";
        if (s.equals("exi")) return "exit ";
        return s;
    }

    public static void main(String[] args) throws Exception {

        BufferedReader reader =
                new BufferedReader(new InputStreamReader(System.in));

        StringBuilder buf = new StringBuilder();

        while (true) {

            System.out.print("$ ");
            System.out.flush();

            buf.setLength(0);

            while (true) {

                int c = reader.read();
                if (c == -1 || c == '\n') break;

                if (c == '\t') {

                    buf = new StringBuilder(complete(buf.toString()));

                    System.out.print("\r$ " + buf);
                    System.out.flush();
                    continue;
                }

                buf.append((char) c);
            }

            String input = buf.toString().trim();

            if (input.equals("exit")) return;

            if (input.startsWith("echo ")) {
                System.out.println(input.substring(5));
            }
        }
    }
}
