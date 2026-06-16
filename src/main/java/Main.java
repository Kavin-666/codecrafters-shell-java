import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class Main {
    private static final List<String> BUILTINS = List.of("echo", "exit", "pwd", "type");

    public static void main(String[] args) throws Exception {
        // Core REPL loop
        while (true) {
            System.out.print("$ ");
            System.out.flush();

            String commandLine = readRawInput();
            if (commandLine == null || commandLine.trim().isEmpty()) {
                continue;
            }

            // Execute commands
            if (commandLine.equals("exit 0")) {
                System.exit(0);
            } else if (commandLine.startsWith("echo ")) {
                System.out.println(commandLine.substring(5));
            } else {
                // Handle or pass down other shell logic
                System.out.println(commandLine + ": command not found");
            }
        }
    }

    private static String readRawInput() throws IOException, InterruptedException {
        StringBuilder inputBuffer = new StringBuilder();
        InputStream in = System.in;

        // Set terminal to raw mode so Java reads individual keystrokes instantly
        setTerminalMode("-g").waitFor(); // Save original configuration if needed
        setTerminalMode("raw -echo").waitFor();

        try {
            while (true) {
                int ch = in.read();
                if (ch == -1 || ch == 4) { // EOF or Ctrl+D
                    return null;
                }
                if (ch == 10 || ch == 13) { // Enter Key (\n or \r)
                    System.out.print("\r\n");
                    break;
                }
                if (ch == 127 || ch == 8) { // Backspace handling
                    if (inputBuffer.length() > 0) {
                        inputBuffer.deleteCharAt(inputBuffer.length() - 1);
                        System.out.print("\b \b"); // Wipe last character visually
                        System.out.flush();
                    }
                    continue;
                }
                if (ch == 9) { // Tab Key Intercepted!
                    handleTabCompletion(inputBuffer);
                    continue;
                }

                // Normal printable character echo and append
                inputBuffer.append((char) ch);
                System.out.print((char) ch);
                System.out.flush();
            }
        } finally {
            // CRITICAL: Always restore terminal cooking settings before loop ends
            setTerminalMode("sane").waitFor();
        }

        return inputBuffer.toString();
    }

    private static void handleTabCompletion(StringBuilder inputBuffer) {
        String currentText = inputBuffer.toString();
        List<String> matches = new ArrayList<>();

        for (String builtin : BUILTINS) {
            if (builtin.startsWith(currentText)) {
                matches.add(builtin);
            }
        }

        // Execute autocompletion matching criteria
        if (matches.size() == 1) {
            String matchedCommand = matches.get(0);
            // Deduce remaining text string to append
            String completion = matchedCommand.substring(currentText.length()) + " ";
            
            inputBuffer.append(completion);
            System.out.print(completion);
            System.out.flush();
        } else if (matches.size() > 1) {
            // Optional handling for later multiple-match stages: Play terminal bell
            System.out.print("\u0007");
            System.out.flush();
        } else {
            // No matches: Play terminal bell sound
            System.out.print("\u0007");
            System.out.flush();
        }
    }

    private static Process setTerminalMode(String args) throws IOException {
        return new ProcessBuilder("sh", "-c", "stty " + args + " < /dev/tty").inheritIO().start();
    }
}

