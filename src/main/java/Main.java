import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.reader.impl.completer.StringsCompleter;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        try {
            Terminal terminal = TerminalBuilder.builder()
                    .system(true)
                    .build();

            StringsCompleter completer = new StringsCompleter("echo", "exit");

            LineReader reader = LineReaderBuilder.builder()
                    .terminal(terminal)
                    .completer(completer)
                    .build();

            while (true) {
                String line;
                try {
                    line = reader.readLine("$ ");
                } catch (org.jline.reader.UserInterruptException e) {
                    continue;
                } catch (org.jline.reader.EndOfFileException e) {
                    break;
                }

                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }

                if (line.startsWith("exit")) {
                    break;
                } else if (line.startsWith("echo ")) {
                    System.out.println(line.substring(5));
                } else {
                    System.out.println(line + ": command not found");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
