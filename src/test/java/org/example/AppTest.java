package org.example;

import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Unit test for simple App.
 */
public class AppTest
        extends TestCase {
    /**
     * Create the test case
     *
     * @param testName name of the test case
     */
    public AppTest(String testName) {
        super(testName);
    }

    /**
     * @return the suite of tests being tested
     */
    public static Test suite() {
        return new TestSuite(AppTest.class);
    }

    /**
     * Rigourous Test :-)
     */
    public void testApp() {
        //Given
        try (ExecutorService executorService = Executors.newFixedThreadPool(2)) {
            //When
            List<Runnable> tasks = List.of(
                    new ParentWork(1, executorService),
                    new ParentWork(2, executorService)
            );

            //Then
            processAsyncAndGetResult(tasks, executorService);
        }
    }

    private static void processAsyncAndGetResult(List<Runnable> tasks, ExecutorService executorService) {
        List<Future<?>> futureList = new ArrayList<>();
        for (Runnable childTask : tasks) {
            futureList.add(executorService.submit(childTask));
        }
        for (Future<?> future : futureList) {
            try {
                future.get();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    static class ParentWork implements Runnable {
        private final int numberOfWork;
        private final ExecutorService executorService;

        ParentWork(int numberOfWork, ExecutorService executorService) {
            this.numberOfWork = numberOfWork;
            this.executorService = executorService;
        }

        @Override
        public void run() {
            System.out.println("Hello from parent thread %s".formatted(numberOfWork));
            List<Runnable> tasks = List.of(
                    new ChildWork(1, numberOfWork),
                    new ChildWork(2, numberOfWork)
            );
            processAsyncAndGetResult(tasks, executorService);
        }
    }

    static class ChildWork implements Runnable {
        private final int numberOfWork;
        private final int parentNumberOfWork;

        ChildWork(int numberOfWork, int parentNumberOfWork) {
            this.numberOfWork = numberOfWork;
            this.parentNumberOfWork = parentNumberOfWork;
        }

        @Override
        public void run() {
            System.out.println("Hello from child thread %s (parent thread: %s)".formatted(numberOfWork, parentNumberOfWork));
        }
    }
}
