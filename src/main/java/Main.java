import java.util.Scanner;

public class Main {

    private static String completeTab(String input) {
        if (input.equals("ech")) {
            return "echo ";
        }
        if (input.equals("exi")) {
            return "exit ";
        }
        return input;
    }

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("$ ");

            String input = scanner.nextLine();

            // Handle TAB completion (simulated as \t in input)
            if (input.contains("\t")) {
                input = input.replace("\t", "");
                input = completeTab(input);
                System.out.println(input);
            }

            // split command
            String cmd = input.trim();

            if (cmd.equals("exit")) {
                break;
            }

            if (cmd.startsWith("echo")) {
                System.out.println(cmd.substring(5));
            }
        }
    }
}
