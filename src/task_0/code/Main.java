package task_0.code;

// src/task_N/code/Main.java
public class Main {

    public static final int LINES_P_JOB = 2;

    public static String solve(String arg) {

        String[] input = arg.split(",");

        // --- do your task-specific processing here ---
        // this line is what Runner captures as the result for this item
        return process(input);
    }

    private static String process(String[] input) {
        // example: just reverse the string
        //int n = Integer.parseInt(input[0]);
        long sum = 0;

        String[] nums = input[1].split(" ");
        for (String num : nums) {
            sum += Integer.parseInt(num);
        }

        return String.valueOf(sum);
    }
}