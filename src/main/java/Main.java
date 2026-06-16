import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        try {
            String[] commands = {"echo ", "exit "};
            StringBuilder inputBuffer = new StringBuilder();
            System.out.print("$ ");
            System.out.flush();

            InputStream in = System.in;

            while (true) {
                int rawCode = in.read();
                if (rawCode == -1) {
                    break;
                }

                char ch = (char) rawCode;

                if (ch == '\t') {
                    String currentInput = inputBuffer.toString();
                    List<String> matches = new ArrayList<>();
                    
                    for (String cmd : commands) {
                        if (cmd.startsWith(currentInput)) {
                            matches.add(cmd);
                        }
                    }

                    if (matches.size() == 1) {
                        String matchedCmd = matches.get(0);
                        String completion = matchedCmd.substring(currentInput.length());
                        System.out.print(completion);
                        System.out.flush();
                        inputBuffer.append(completion);
                    } else if (matches.size() > 1) {
                        System.out.print((char) 7);
                        System.out.flush();
                    }
                } else if (ch == '\n' || ch == '\r') {
                    System.out.print("\n");
                    String line = inputBuffer.toString().trim();
                    inputBuffer.setLength(0);

                    if (line.isEmpty()) {
                        System.out.print("$ ");
                        System.out.flush();
                        continue;
                    }

                    if (line.equals("exit")) {
                        System.exit(0);
                    } else if (line.startsWith("echo")) {
                        String arg = line.length() > 4 ? line.substring(5) : "";
                        System.out.println(arg);
                    } else {
                        System.out.println(line + ": command not found");
                    }

                    System.out.print("$ ");
                    System.out.flush();
                } else if (rawCode == 127 || rawCode == 8) {
                    if (inputBuffer.length() > 0) {
                        inputBuffer.deleteCharAt(inputBuffer.length() - 1);
                        System.out.print("\b \b");
                        System.out.flush();
                    }
                } else {
                    inputBuffer.append(ch);
                    System.out.print(ch);
                    System.out.flush();
                }
            }
        } catch (IOException e) {
            System.exit(1);
        }
    }
}
