import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

private static final long TIMEOUT_SECONDS = 30;

void main(String[] args) {
    int taskIndex = -1;

    try {
        taskIndex = Integer.parseInt(args[0]);
    } catch (Exception e) {
        IO.println("Invalid task argument");
        System.exit(0);
    }

    IO.println("Runner task: " + taskIndex);

    String packageName = "task_" + taskIndex;
    String qualifiedMain = packageName + ".code.Main"; // e.g. task_2.Main

    Path taskPath = Path.of("src", packageName);

    Path codePath = taskPath.resolve(Path.of("code", "Main.java"));
    Path inputPath = taskPath.resolve(Path.of("input", "input.txt"));
    Path outputPath = taskPath.resolve(Path.of("output", "output.txt"));

    String[] taskInput = readInputFile(inputPath);

    // 1. Compile this task's Main.java once
    Path outDir = compile(codePath, taskPath, qualifiedMain);

    // 2. Run Main in parallel, once per input item
    String[] results = runParallel(outDir, qualifiedMain, taskInput);

    // 3. Write results
    try {
        Files.createDirectories(outputPath.getParent());
        Files.write(outputPath, String.join(System.lineSeparator(), results).getBytes());
    } catch (IOException e) {
        throw new UncheckedIOException(e);
    }

    IO.println("Results: " + Arrays.toString(results));
}

// ---------- Compilation ----------

private static Path compile(Path codePath, Path taskPath, String qualifiedMain) {
    Path outDir = taskPath.resolve(Path.of("code", "out")).toAbsolutePath();

    try {
        Files.createDirectories(outDir);
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new IllegalStateException("No system Java compiler found — run on a JDK, not a JRE.");
        }

        int result = compiler.run(null, null, null,
                "-d", outDir.toString(), codePath.toString());

        if (result != 0) {
            throw new RuntimeException("Compilation failed for " + codePath);
        }

        // class file path mirrors the package: out/task_N/Main.class
        String classRelPath = qualifiedMain.replace('.', '/') + ".class";
        Path expectedClass = outDir.resolve(classRelPath);
        if (!Files.exists(expectedClass)) {
            throw new RuntimeException(
                    "Compiled but " + classRelPath + " not found under " + outDir +
                            " — check the package declaration in " + codePath);
        }

        return outDir;
    } catch (IOException e) {
        throw new UncheckedIOException(e);
    }
}

// ---------- Parallel execution ----------

private static String[] runParallel(Path outDir, String qualifiedMain, String[] taskInput) {
    int threads = Math.min(taskInput.length, Runtime.getRuntime().availableProcessors());
    ExecutorService pool = Executors.newFixedThreadPool(Math.max(1, threads));

    List<Future<String>> futures = new ArrayList<>(taskInput.length);

    for (String item : taskInput) {
        futures.add(pool.submit(() -> runOne(outDir, qualifiedMain, item)));
    }

    String[] results = new String[taskInput.length];
    for (int i = 0; i < futures.size(); i++) {
        try {
            results[i] = futures.get(i).get();
        } catch (ExecutionException e) {
            results[i] = "ERROR: " + e.getCause().getMessage();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            results[i] = "ERROR: interrupted";
        }
    }

    pool.shutdown();
    return results;
}

private static String runOne(Path outDir, String qualifiedMain, String inputItem) throws IOException, InterruptedException {
    List<String> cmd = List.of("java", "-cp", outDir.toString(), qualifiedMain, inputItem);

    Process process = new ProcessBuilder(cmd)
            .redirectErrorStream(false)
            .start();

    boolean finished = process.waitFor(TIMEOUT_SECONDS, TimeUnit.SECONDS);
    if (!finished) {
        process.destroyForcibly();
        throw new RuntimeException("Timed out after " + TIMEOUT_SECONDS + "s for input: " + inputItem);
    }

    String stdout = new String(process.getInputStream().readAllBytes()).strip();
    String stderr = new String(process.getErrorStream().readAllBytes()).strip();

    if (process.exitValue() != 0) {
        throw new RuntimeException("Non-zero exit (" + process.exitValue() + ") for input '" + inputItem + "': " + stderr);
    }

    return stdout;
}

private static String[] readInputFile(Path path) {
    File myObj = new File(path.toAbsolutePath().toString());

    ArrayList<String> dataArray = new ArrayList<>();

    // try-with-resources: Scanner will be closed automatically
    try (Scanner myReader = new Scanner(myObj)) {
        while (myReader.hasNextLine()) {
            String data = myReader.nextLine();
            dataArray.add(data);
        }
    } catch (FileNotFoundException e) {
        IO.println("An error occurred.");
        //e.printStackTrace();
    }

    int jobs = Integer.parseInt(dataArray.removeFirst().strip());
    int linesPerJob = dataArray.size() / jobs;

    IO.println("lines per job: " + linesPerJob);

    String[] jobInputs = new String[jobs];

    for (int i = 0; i < jobs; i++) {
        int start = i * linesPerJob;
        int end = Math.min(start + linesPerJob, dataArray.size());
        jobInputs[i] = String.join(":", dataArray.subList(start, end)); // \n
    }

    return jobInputs;
}
