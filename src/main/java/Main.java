public static void main(String[] args) throws Exception {

    BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
    Path cwd = Paths.get(System.getProperty("user.dir")).toAbsolutePath().normalize();

    while (true) {

        System.out.print("$ ");
        System.out.flush();

        StringBuilder sb = new StringBuilder();

        int ch;
        while ((ch = reader.read()) != -1) {

            if (ch == '\n') break;

            if (ch == '\t') {
                String current = sb.toString();

                if ("ech".startsWith(current)) {
                    sb = new StringBuilder("echo ");
                } else if ("exi".startsWith(current)) {
                    sb = new StringBuilder("exit ");
                }

                System.out.print("\r$ " + sb);
                System.out.flush();
                continue;
            }

            sb.append((char) ch);
        }

        String input = sb.toString().trim();
        if (input.isEmpty()) continue;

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
