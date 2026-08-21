import task_0.code.Main;

private static String runOne(String inputItem){
    return Main.solve(inputItem);
}

void main(String[] args) {
    long programStart = System.currentTimeMillis();

    int taskIndex = -1;
    boolean readTestInput = false;

    try {
        taskIndex = Integer.parseInt(args[0]);
        // validate input
        if (taskIndex < 0) {
            throw new RuntimeException("invalid task index provided: " + taskIndex);
        }
    } catch (Exception e) {
        IO.println("Invalid task argument");
        System.exit(0);
    }

    // test mode
    try {
        if (Objects.equals(args[1], "-t")) {
            readTestInput = true;
        }
    } catch (Exception _) { }


    IO.println("Running task: " + taskIndex);

    String packageName = "task_" + taskIndex;

    Path taskPath = Path.of("src", packageName);

    Path inputPath;
    Path outputPath;

    if (!readTestInput) {
        inputPath = taskPath.resolve(Path.of("input", "input.txt"));
        outputPath = taskPath.resolve(Path.of("output", "output.txt"));
    } else {
        inputPath = taskPath.resolve(Path.of("test", "test_in.txt"));
        outputPath = taskPath.resolve(Path.of("test", "test_out.txt"));

    }

    // read task input
    String[] taskInput = readInputFile(inputPath, readTestInput);

    long start = System.currentTimeMillis();
    // 2. Run Main in parallel, once per input item
    String[] results = runParallel(taskInput);

    long finish = System.currentTimeMillis();
    System.out.println(CYAN + "\nfinished calculating in {" + (finish - start) + "ms} \n" + RESET);

    // only write to out when on real input
    if (!readTestInput) {
        // 3. Write results
        try {
            Files.createDirectories(outputPath.getParent());
            Files.write(outputPath, String.join(System.lineSeparator(), results).getBytes());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    } else {
        checkTestResult(results, outputPath);
    }

    // timer end
    long programFinish = System.currentTimeMillis();
    System.out.println(CYAN + "finished program in {" + (programFinish - programStart)+ "ms}" + RESET);
}

// ---------- Parallel execution ----------

private static String[] runParallel(String[] taskInput) {
    int availableProcessors = Runtime.getRuntime().availableProcessors();
    int threads = Math.min(taskInput.length, availableProcessors);

    // set up counter
    System.out.println("running on " + threads + " threads (out of " + availableProcessors + ")");

    ExecutorService pool = Executors.newFixedThreadPool(Math.max(1, threads));

    List<Future<String>> futures = new ArrayList<>(taskInput.length);

    for (String item: taskInput) {
        futures.add(pool.submit(() -> runOne(item)));
    }

    String[] results = new String[taskInput.length];
    for (int i = 0; i < futures.size(); i++) {
        try {
            results[i] = futures.get(i).get(120, TimeUnit.SECONDS);
        } catch (ExecutionException e) {
            results[i] = "ERROR: " + e.getCause().getMessage();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            results[i] = "ERROR: interrupted";
        } catch (TimeoutException e) {
            throw new RuntimeException(e);
        }
    }

    pool.shutdown();
    return results;
}

// ----- read Input into a String Array -----

private static String[] readInputFile(Path path, boolean testingMode) {
    ArrayList<String> dataArray = readLinesOfFile(path);

    // only remove and look for jobs.lenght if the testing mode is not enabled
    int jobs = testingMode ? dataArray.size() / Main.LINES_P_JOB: Integer.parseInt(dataArray.removeFirst().strip());
    // if testingMode, use the Task's lines p job
    int linesPerJob = testingMode ? Main.LINES_P_JOB: dataArray.size() / jobs;

    IO.println("lines per job: " + linesPerJob);

    String[] jobInputs = new String[jobs];

    for (int i = 0; i < jobs; i++) {
        int start = i * linesPerJob;
        int end = Math.min(start + linesPerJob, dataArray.size());
        jobInputs[i] = String.join(",", dataArray.subList(start, end)); // \n
    }

    return jobInputs;
}

private static void checkTestResult(String[] testResults, Path testCompareFilePath){
    // assuming one result pro job
    ArrayList<String> correctResultsArray = readLinesOfFile(testCompareFilePath);

    ArrayList<Integer> failedTestIndex = new ArrayList<>();

    System.out.println("Testing...");
    // check one on one
    for (int i = 0; i<testResults.length; i++){
        if (! Objects.equals(testResults[i], correctResultsArray.get(i))){
            System.out.println(RED + "ERR: Test " + i + "\n" +
                    "   {" + testResults[i] + "} ≠ {" + correctResultsArray.get(i) + "}" + RESET);
            failedTestIndex.add(i);
        }
    }
    if (failedTestIndex.isEmpty()){
        System.out.println(BOLD_GREEN + "=".repeat(20) + "\n" +
                "ALL TESTS PASSED\n" +
                "=".repeat(20) + RESET);
    }
}

private static ArrayList<String> readLinesOfFile(Path path){
    File myObj = new File(path.toAbsolutePath().toString());

    ArrayList<String> dataArray = new ArrayList<>();

    // try-with-resources: Scanner will be closed automatically
    try (Scanner myReader = new Scanner(myObj)) {
        while (myReader.hasNextLine()) {
            String data = myReader.nextLine().strip();
            dataArray.add(data);
        }
    } catch (FileNotFoundException e) {
        IO.println("An error occurred.");
        //e.printStackTrace();
    }
    return dataArray;
}


// ANSI color codes
public static final String RESET = "\u001B[0m";
public static final String RED = "\u001B[31m";
public static final String BOLD_GREEN = "\u001B[1;32m";
//public static final String YELLOW = "\u001B[33m";
//public static final String BLUE = "\u001B[34m";
//public static final String PURPLE = "\u001B[35m";
public static final String CYAN = "\u001B[36m";
