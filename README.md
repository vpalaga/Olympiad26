## My work on the Informatics Olympiad 26 ## 

 --- 

> Made for IntelliJ26
> 
My language of choice is Java (openjdk-26) for its speed and parallel scaling.


The `Runner` will run the selected task package with each input String from `input/input.txt` in **parallel** 
and gathers the task results,
that will be written to the `out/output.txt` folder.

>`Runner` expects args: TaskNumber, (-t)
``` javascript
src/
 ├── Runner.java
 └── task_0/
      ├── input/
      │    └── input.txt
      ├── out/
      │    └── output.txt
      ├── test/
      │    ├── test_in.txt
      │    └── test_out.txt
      └── code/
           └── Main.java

```

### Main parallel function example in `task_0/code`

``` java
package task_0.code;

// src/task_N/code/Main.java
public class Main {

    public static final int LINES_P_JOB = 2;

    public static String solve(String arg) {

        String[] input = arg.split(",");

        return process(input);
    }

    private static String process(String[] input) {
        // example: just reverse the string
        long sum = 0;

        String[] nums = input[1].split(" ");
        for (String num : nums) {
            sum += Integer.parseInt(num);
        }

        return String.valueOf(sum);
    }
}
```

### Parallel running
``` java
ExecutorService pool = Executors.newFixedThreadPool(Math.max(1, threads));

List<Future<String>> futures = new ArrayList<>(taskInput.length);

for (String item: taskInput) {
    futures.add(pool.submit(() -> runOne(item)));
}
```

on t0 avg time abt 24ms for 100: sum {0,1000}*{0,1000}