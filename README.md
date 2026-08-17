## My work on the Informatics Olympiad 26 ## 

My language of choice is Java (openjdk-26) for its speed and parallel scaling.


The `Runner.java` will compile and run the selected task package with each input String in parallel and will wait for the task results,
that will be written to the `out` folder.

``` bash
src/
 ├── Runner.java
 └── task_0/
      ├── input/
      │    └── input.txt
      ├── out/
      │    └── output.txt
      └── code/
           ├── Main.java
           └── task_0.code.out.task_0.code
                └── Main.class
```