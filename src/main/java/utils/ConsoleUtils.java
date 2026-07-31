package utils;

import java.io.OutputStream;
import java.io.PrintStream;

public class ConsoleUtils {

    private static final PrintStream CONSOLE = System.out;

    public static void executerBatchStep(BatchStep step, int numero, int total) {

        System.out.println(
            "[" + numero + "/" + total + "] "
            + step.getNom()
            + "..."
        );

        PrintStream silence = new PrintStream(OutputStream.nullOutputStream());

        System.setOut(silence);

        try {

            step.getAction().run();

        } finally {

            System.setOut(CONSOLE);

            silence.close();

        }

        System.out.println(
            "[" + numero + "/" + total + "] "
            + step.getNom()
            + " terminé."
        );

        System.out.println();
    }
}