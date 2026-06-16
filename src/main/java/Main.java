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

    private static List<String> parseCommand(String input) {

        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        boolean inSingle = false;
        boolean inDouble = false;

        for (int i = 0; i < input.length(); i++) {

            char c = input.charAt(i);

            if (inDouble) {

                if (c == '\\' && i + 1 < input.length()) {
                    char next = input.charAt(i + 1);

                    if (next == '"' || next == '\\') {
                        current.append(next);
                        i++;
                        continue;
                    }
                }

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

            if (c == '\'') {
                inSingle = true;
                continue;
            }

            if (c == '"') {
                inDouble = true;
                continue;
            }

            if (c == '\\' && i + 1 < input.length()) {
                current.append(input.charAt(i + 1));
                i++;
                continue;
            }

            if (Character.isWhitespace(c)) {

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

    private static String findRedirect(List<String> tokens) {

        for (int i = 0; i < tokens.size(); i++) {
            if (tokens.get(i).equals(">") || tokens.get(i).equals("1>")) {
                return tokens.get(i + 1);
            }
        }

        return null;
    }

    private static List<String> stripRedirect(List<String> tokens) {

        List<String> res = new ArrayList<>();

        for (int i = 0; i < tokens.size(); i++) {
            if (tokens.get(i).equals(">") || tokens.get(i).equals("1>")) {
                i++;
                continue;
            }
            res.add(tokens.get(i));
        }

        return res;
    }

    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);

        Path currentDirectory = Paths.get(System.getProperty("user.dir"))
                .toAbsolutePath()
                .normalize();

        while (true) {

            System.out.print("$ ");

            String input = scanner.nextLine();
            if (input.isEmpty()) continue;

            List<String> tokens = parseCommand(input);

            if (tokens.isEmpty()) continue;

            String redirectFile = findRedirect(tokens);
            List<String> cleanTokens = stripRedirect(tokens);

            String command = cleanTokens.get(0);

            if (command.equals("exit")) {
                break;
            }

            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            PrintStream originalOut = System.out;
            PrintStream fileOut = null;

            try {

                if (redirectFile != null) {
                    fileOut = new PrintStream(new FileOutputStream(redirectFile));
                    System.setOut(fileOut);
                }

                if (command.equals("echo")) {

                    if (cleanTokens.size() > 1) {
                        System.out.println(String.join(" ", cleanTokens.subList(1, cleanTokens.size())));
                    } else {
                        System.out.println();
                    }
                }

                else if (command.equals("pwd")) {
                    System.out.println(currentDirectory);
                }

                else if (command.equals("cd")) {

                    if (cleanTokens.size() < 2) continue;

                    String target = cleanTokens.get(1);
                    Path newPath;

                    if (target.equals("~")) {
                        newPath = Paths.get(System.getenv("HOME"));
                    } else if (Paths.get(target).isAbsolute()) {
                        newPath = Paths.get(target);
                    } else {
                        newPath = currentDirectory.resolve(target);
                    }

                    newPath = newPath.normalize();

                    if (Files.exists(newPath) && Files.isDirectory(newPath)) {
                        currentDirectory = newPath;
                    } else {
                        System.setOut(originalOut);
                        System.out.println("cd: " + target + ": No such file or directory");
                        if (fileOut != null) fileOut.close();
                        continue;
                    }
                }

                else if (command.equals("type")) {

                    if (cleanTokens.size() < 2) continue;

                    String target = cleanTokens.get(1);

                    if (target.equals("echo")
                            || target.equals("exit")
                            || target.equals("type")
                            || target.equals("pwd")
                            || target.equals("cd")) {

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
                        System.setOut(originalOut);
                        System.out.println(command + ": command not found");
                        if (fileOut != null) fileOut.close();
                        continue;
                    }

                    ProcessBuilder pb = new ProcessBuilder(cleanTokens);
                    pb.directory(currentDirectory.toFile());
                    pb.redirectErrorStream(false);

                    Process process = pb.start();

                    BufferedReader br = new BufferedReader(
                            new InputStreamReader(process.getInputStream()));

                    String line;
                    while ((line = br.readLine()) != null) {
                        System.out.println(line);
                    }

                    BufferedReader err = new BufferedReader(
                            new InputStreamReader(process.getErrorStream()));

                    while ((line = err.readLine()) != null) {
                        originalOut.println(line);
                    }

                    process.waitFor();
                }

            } finally {

                System.setOut(originalOut);
                if (fileOut != null) fileOut.close();
            }
        }
    }
}
