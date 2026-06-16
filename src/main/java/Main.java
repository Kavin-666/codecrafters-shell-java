import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Main {

    private static String findExecutable(String command) {
        String pathEnv = System.getenv("PATH");

        if (pathEnv == null) {
            return null;
        }

        for (String dir : pathEnv.split(File.pathSeparator)) {
            Path path = Paths.get(dir, command);

            if (Files.exists(path)
                    && Files.isRegularFile(path)
                    && Files.isExecutable(path)) {
                return path.toString();
            }
        }

        return null;
    }

    private static List<String> parseCommand(String input) {

        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        boolean inSingleQuotes = false;

        for (int i = 0; i < input.length(); i++) {

            char c = input.charAt(i);

            if (c == '\'') {
                inSingleQuotes = !inSingleQuotes;
            } else if (Character.isWhitespace(c) && !inSingleQuotes) {

                if (current.length() > 0) {
                    tokens.add(current.toString());
                    current.setLength(0);
                }

            } else {
                current.append(c);
            }
        }

        if (current.length() > 0) {
            tokens.add(current.toString());
        }

        return tokens;
    }

    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);

        Path currentDirectory = Paths.get(
                System.getProperty("user.dir"))
                .toAbsolutePath()
                .normalize();

        while (true) {

            System.out.print("$ ");

            String input = scanner.nextLine();

            if (input.isEmpty()) {
                continue;
            }

            List<String> tokens = parseCommand(input);

            String command = tokens.get(0);

            // exit
            if (command.equals("exit")) {
                break;
            }

            // echo
            else if (command.equals("echo")) {

                if (tokens.size() > 1) {
                    System.out.println(
                            String.join(" ",
                                    tokens.subList(1, tokens.size())));
                } else {
                    System.out.println();
                }
            }

            // pwd
            else if (command.equals("pwd")) {
                System.out.println(currentDirectory);
            }

            // cd
            else if (command.equals("cd")) {

                if (tokens.size() < 2) {
                    continue;
                }

                String target = tokens.get(1);
                Path newPath;

                if (target.equals("~")) {

                    String home = System.getenv("HOME");
                    newPath = Paths.get(home);

                } else if (Paths.get(target).isAbsolute()) {

                    newPath = Paths.get(target);

                } else {

                    newPath = currentDirectory.resolve(target);
                }

                newPath = newPath.normalize();

                if (Files.exists(newPath)
                        && Files.isDirectory(newPath)) {

                    currentDirectory =
                            newPath.toAbsolutePath().normalize();

                } else {

                    System.out.println(
                            "cd: " + target
                                    + ": No such file or directory");
                }
            }

            // type
            else if (command.equals("type")) {

                if (tokens.size() < 2) {
                    continue;
                }

                String target = tokens.get(1);

                if (target.equals("echo")
                        || target.equals("exit")
                        || target.equals("type")
                        || target.equals("pwd")
                        || target.equals("cd")) {

                    System.out.println(
                            target + " is a shell builtin");

                } else {

                    String executable =
                            findExecutable(target);

                    if (executable != null) {
                        System.out.println(
                                target + " is " + executable);
                    } else {
                        System.out.println(
                                target + ": not found");
                    }
                }
            }

            // external commands
            else {

                String executable =
                        findExecutable(command);

                if (executable == null) {
                    System.out.println(
                            command + ": command not found");
                    continue;
                }

                List<String> commandArgs =
                        new ArrayList<>(tokens);

                ProcessBuilder pb =
                        new ProcessBuilder(commandArgs);

                pb.directory(currentDirectory.toFile());
                pb.redirectErrorStream(true);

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
