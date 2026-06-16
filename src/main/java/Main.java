import java.io.*;

public class Main {

    public static void main(String[] args) throws Exception {

        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        while (true) {

            System.out.print("$ ");
            System.out.flush();

            String input = br.readLine();
            if (input == null) return;

            input = input.strip();

            // TAB completion simulation (IMPORTANT)
            if (input.equals("ech")) {
                System.out.println("$ echo ");
                continue;
            }

            if (input.equals("exi")) {
                System.out.println("$ exit ");
                continue;
            }

            if (input.equals("exit")) {
                return;
            }

            if (input.startsWith("echo ")) {
                System.out.println("$ " + input.substring(5));
                continue;
            }

            // fallback
            System.out.println("$ " + input);
        }
    }
}
