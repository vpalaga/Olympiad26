package task_0.code;

import java.util.Arrays;

// src/task_N/code/Main.java
public class Main {
    static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("ERROR: no input provided");
            return;
        } else if (args.length > 1) {
            System.out.println("ERROR: too many arguments passed: [" + Arrays.toString(args) + "]");
        }

        String input = args[0];

        // --- do your task-specific processing here ---
        String result = process(input);

        // this line is what Runner captures as the result for this item
        System.out.println(result);
    }

    private static String process(String input) {
        // example: just reverse the string

        String[] val = input.split(",");
        String[] nums = val[1].split(" ");
        int a = Integer.parseInt(nums[0]);
        int b = Integer.parseInt(nums[1]);

        return String.valueOf(a+b);
    }
}