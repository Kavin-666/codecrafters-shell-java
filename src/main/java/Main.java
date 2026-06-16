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

        if (current.length() > 0) tokens.add(current.toString());

        return tokens;
    }

    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);
        Path cwd = Paths.get(System.getProperty("user.dir")).toAbsolutePath().normalize();

        while (true) {

            System.out.print("$ ");

            String input = scanner.nextLine();
            if (input.isEmpty()) continue;

            List<String> tokens = parseCommand(input);
            if (tokens.isEmpty()) continue;

            String command = tokens.get(0);
            if (command.equals("exit")) break;

            String outFile = null;
            String errFile = null;
            boolean appendOut = false;
            boolean appendErr = false;

            List<String> clean = new ArrayList<>();

            for (int i = 0; i < tokens.size(); i++) {

                String t = tokens.get(i);

                if (t.equals(">") || t.equals("1>")) {
                    outFile = tokens.get(i + 1);
                    appendOut = false;
                    i++;
                    continue;
                }

                if (t.equals(">>") || t.equals("1>>")) {
                    outFile = tokens.get(i + 1);
                    appendOut = true;
                    i++;
                    continue;
                }

                if (t.equals("2>")) {
                    errFile = tokens.get(i + 1);
                    appendErr = false;
                    i++;
                    continue;
                }

                if (t.equals("2>>")) {
                    errFile = tokens.get(i + 1);
                    appendErr = true;
                    i++;
                    continue;
                }

                clean.add(t);
            }

            PrintStream originalOut = System.out;
            PrintStream originalErr = System.err;

            PrintStream fileOut = null;
            PrintStream fileErr = null;

            try {

                if (outFile != null) {
                    fileOut = new PrintStream(new FileOutputStream(outFile, appendOut));
                    System.setOut(fileOut);
                }

                if (errFile != null) {
                    fileErr = new PrintStream(new FileOutputStream(errFile, appendErr));
                    System.setErr(fileErr);
                }

                command = clean.get(0);

                if (command.equals("echo")) {

                    if (clean.size() > 1) {
                        System.out.println(String.join(" ", clean.subList(1, clean.size())));
                    } else {
                        System.out.println();
                    }
                }

                else if (command.equals("pwd")) {
                    System.out.println(cwd);
                }

                else if (command.equals("cd")) {

                    String target = clean.get(1);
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
                        System.setOut(originalOut);
                        System.out.println("cd: " + target + ": No such file or directory");
                    }
                }

                else if (command.equals("type")) {

                    String target = clean.get(1);

                    if (target.equals("echo") || target.equals("exit")
                            || target.equals("type") || target.equals("pwd") || target.equals("cd")) {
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
                        System.setErr(originalErr);
                        System.err.println(command + ": command not found");
                        continue;
                    }

                    ProcessBuilder pb = new ProcessBuilder(clean);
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

            } finally {

                System.setOut(originalOut);
                System.setErr(originalErr);

                if (fileOut != null) fileOut.close();
                if (fileErr != null) fileErr.close();
            }
        }
    }
}

