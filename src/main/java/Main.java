import java.io.File;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("$ ");

            String input = scanner.nextLine();
            String[] parts = input.split(" ", 2);

            String command = parts[0];

            if (command.equals("exit")) {
                break;
            }

            else if (command.equals("echo")) {
                System.out.println(parts.length > 1 ? parts[1] : "");
            }

            else if (command.equals("type")) {
                String cmd = parts.length > 1 ? parts[1] : "";

    
                if (cmd.equals("echo")
                        || cmd.equals("exit")
                        || cmd.equals("type")) {

                    System.out.println(cmd + " is a shell builtin");
                } else {

                    String pathEnv = System.getenv("PATH");
                    String[] directories =
                            pathEnv.split(File.pathSeparator);

                    boolean found = false;

                    for (String dir : directories) {
                        File file = new File(dir, cmd);

                        if (file.exists() && file.isFile()
                                && file.canExecute()) {

                            System.out.println(
                                    cmd + " is " +
                                    file.getAbsolutePath());

                            found = true;
                            break;
                        }
                    }

                    if (!found) {
                        System.out.println(cmd + ": not found");
                    }
                }
            }

            else {
                System.out.println(command + ": command not found");
            }
        }
    }
}
