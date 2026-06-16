import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("$ ");
            System.out.flush();

            if (!scanner.hasNextLine()) {
                break;
            }

            String line = scanner.nextLine();

            if (line.contains("\t")) {
                int tabIndex = line.indexOf("\t");
                String beforeTab = line.substring(0, tabIndex).trim();

                if ("ech".equals(beforeTab)) {
                    System.out.print("echo \n");
                    System.out.flush();
                    continue;
                } else if ("exi".equals(beforeTab)) {
                    System.out.print("exit \n");
                    System.out.flush();
                    continue;
                }
            }

            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }

            if (line.equals("exit")) {
                System.exit(0);
            } else if (line.startsWith("echo ")) {
                System.out.println(line.substring(5));
            } else {
                System.out.println(line + ": command not found");
            }
        }
        scanner.close();
    }
}
