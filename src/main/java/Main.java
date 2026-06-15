import java.io.*;
import java.util.*;

public class Main {

    private static File findExecutable(String command) {
        String pathEnv = System.getenv("PATH");

        for (String dir : pathEnv.split(File.pathSeparator)) {
            File file = new File(dir, command);

            if (file.exists() && file.isFile() && file.canExecute()) {
                return file;
            }
        }

        return null;
    }

    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);

        while (true) {

            System.out.print("$ ");

            String input = scanner.nextLine();

            String[] tokens = input.split(" ");
            String command = tokens[0];

            
            if (command.equals("exit")) {
                break;
            }

            
            else if (command.equals("echo")) {
                System.out.println(
                    input.length() > 5 ? input.substring(5) : ""
                );
            }

            
            else if (command.equals("type")) {

                String target = tokens.length > 1 ? tokens[1] : "";

                if (target.equals("echo")
                        || target.equals("exit")
                        || target.equals("type")) {

                    System.out.println(target + " is a shell builtin");
                } else {

                    File executable = findExecutable(target);

                    if (executable != null) {
                        System.out.println(
                            target + " is " +
                            executable.getAbsolutePath()
                        );
                    } else {
                        System.out.println(target + ": not found");
                    }
                }
            }

            
            else {

                File executable = findExecutable(command);

                if (executable == null) {
                    System.out.println(command + ": command not found");
                    continue;
                }

                List<String> cmd = new ArrayList<>();
                cmd.add(executable.getAbsolutePath());

                for (int i = 1; i < tokens.length; i++) {
                    cmd.add(tokens[i]);
                }

                ProcessBuilder pb = new ProcessBuilder(cmd);
                Process process = pb.start();

                BufferedReader reader =
                        new BufferedReader(
                                new InputStreamReader(
                                        process.getInputStream()));

                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println(line);
                }

                process.waitFor();
            }
        }
    }
}
