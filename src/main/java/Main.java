import java.io.*;
import java.nio.file.*;
import java.util.*;

public class Main {

    private static String findExecutable(String command) {
        String pathEnv = System.getenv("PATH");
        if (pathEnv == null) return null;

        for (String dir : pathEnv.split(File.pathSeparator)) {
            Path path = Paths.get(dir, command);
            if (Files.exists(path) && Files.isRegularFile(path) && Files.isExecutable(path)) {
                return path.toString();
            }
        }
        return null;
    }

    private static String autocomplete(String input) {
        if ("ech".equals(input)) return "echo ";
        if ("exi".equals(input)) return "exit ";
        return input;
    }

    private static List<String> parseCommand(String input) {

        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        boolean inSingle = false;
        boolean inDouble = false;

        for (int i = 0; i < input.length(); i++) {

            char c = input.charAt(i);

            if (inDouble) {
                if (c == '"') {
                    inDouble = false;
                    continue;
                }
                current.append(c);
                continue;
            }

            if (inSingle) {
                if (c == '\'') {
                    inSingle = false;
                    continue;
                }
                current.append(c);
                continue;
            }

            if (c == '\'') { inSingle = true; continue; }
            if (c == '"') { inDouble = true; continue; }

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

        Scanner scanner = new Scanner(System.in);

        Path cwd = Paths.get(System.getProperty("user.dir")).toAbsolutePath().normalize();

        while (true) {

            System.out.print("$ ");

            String input = scanner.nextLine();

            if (input.equals("ech")) {
                input = "echo ";
            } else if (input.equals("exi")) {
                input = "exit ";
            }

            List<String> tokens = parseCommand(input);
            if (tokens.isEmpty()) continue;

            String command = tokens.get(0);

            if (command.equals("exit")) break;

            else if (command.equals("echo")) {
                if (tokens.size() > 1) {
                    System.out.println(String.join(" ", tokens.subList(1, tokens.size())));
                } else {
                    System.out.println();
                }
            }

            else if (command.equals("pwd")) {
                System.out.println(cwd);
            }

            else if (command.equals("cd")) {

                if (tokens.size() < 2) continue;

                String target = tokens.get(1);
                Path newPath;

                if (target.equals("~")) {
                    newPath = Paths.get(System.getenv("HOME"));
                } else if (Paths.get(target).isAbsolute()) {
                    newPath = Paths.get(target);
                } else {
                    newPath = cwd.resolve(target);
                }

                newPath = newPath.normalize();

                if (Files.exists(newPath) && Files.isDirectory(newPath)) {
                    cwd = newPath;
                } else {
                    System.out.println("cd: " + target + ": No such file or directory");
                }
            }

            else if (command.equals("type")) {

                if (tokens.size() < 2) continue;

                String target = tokens.get(1);

                if (target.equals("echo") || target.equals("exit") || target.equals("type")
                        || target.equals("pwd") || target.equals("cd")) {
                    System.out.println(target + " is a shell builtin");
                } else {
                    String exe = findExecutable(target);
                    if (exe != null) {
                        System.out.println(target + " is " + exe);
                    } else {
                        System.out.println(target + ": not found");
                    }
                }
            }

            else {

                String exe = findExecutable(command);

                if (exe == null) {
                    System.out.println(command + ": command not found");
                    continue;
                }

                ProcessBuilder pb = new ProcessBuilder(tokens);
                pb.directory(cwd.toFile());

                Process p = pb.start();

                BufferedReader out = new BufferedReader(new InputStreamReader(p.getInputStream()));
                BufferedReader err = new BufferedReader(new InputStreamReader(p.getErrorStream()));

                String line;

                while ((line = out.readLine()) != null) {
                    System.out.println(line);
                }

                while ((line = err.readLine()) != null) {
                    System.err.println(line);
                }

                p.waitFor();
            }
        }
    }
}
