## My work on the Informatics Olympiad 26 ## 

My language of choice is Java (openjdk-26) for its speed and parallel scaling.


The `Runner` will compile and run the selected task package with each input String from `input/input.txt` in **parallel** 
and will wait for the task results,
that will be written to the `out/output.txt` folder.

>`Runner` expects the task number as an argument (can be set in *edit configuration [IntelliJ IDEA]*)
``` text
src/
 ├── Runner.java
 └── task_0/
      ├── input/
      │    └── input.txt
      ├── out/
      │    └── output.txt
      └── code/
           ├── Main.java
           └── out.task_0.code/
                └── Main.class
```

### Main parallel function in `task_N/code`

The main class / function that gets compiled and run should follow these inputs and outputs. 

> Make also sure to not use the `System.out.println()` except the main function output stream

```java
package task_0.code;

import java.util.Arrays;

// src/task_N/code/Main.java
public class Main {
    static void main(String[] args) {
        // args validation
        if (args.length == 0) {
            System.out.println("ERROR: no input provided");
            return;
        } else if (args.length > 1) {
            System.out.println("ERROR: too many arguments passed: [" + Arrays.toString(args) + "]");
        }
        
        // string input (new lines split by ",")
        String[] input = args[0].split(",");

        // --- do your task-specific processing here ---
        String result = process(input);

        // this line is what Runner captures as the result for this item
        System.out.println(result);
    }

    private static String process(String[] input) {
        // example: just add two numbers

        String[] nums = input[1].split(" ");
        int a = Integer.parseInt(nums[0]);
        int b = Integer.parseInt(nums[1]);

        return String.valueOf(a+b);
    }
}
```