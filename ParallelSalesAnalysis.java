import java.util.*;
import java.util.concurrent.*;

public class ParallelSalesAnalysis {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== СИСТЕМА ПАРАЛЛЕЛЬНОГО АНАЛИЗА ПРОДАЖ ===");
        System.out.println("Доступно процессоров: " + Runtime.getRuntime().availableProcessors());

        String[] filenames;
        if (args.length > 0) {
            filenames = args;
        } else {
            filenames = new String[] {
                "sales_branch1.csv",
                "sales_branch2.csv",
                "sales_branch3.csv"
            };
            System.out.println("Используются файлы по умолчанию.");
        }

        long parallelTime = processParallel(filenames);

        System.out.println("\n=== РЕЗУЛЬТАТЫ ===");
        System.out.println("Параллельная обработка заняла: " + parallelTime + " мс");
    }

    public static long processParallel(String[] filenames) throws InterruptedException {
        long startTime = System.currentTimeMillis();

        List<FileProcessor> processors = new ArrayList<>();
        List<Thread> threads = new ArrayList<>();

        for (String f : filenames) {
            FileProcessor p = new FileProcessor(f);
            processors.add(p);
            Thread t = new Thread(p, "Processor-" + f);
            threads.add(t);
            t.start();
        }

        for (Thread t : threads) {
            t.join();
        }

        SalesStatistics master = new SalesStatistics();

        for (FileProcessor p : processors) {
            SalesStatistics s = new SalesStatistics();
            for (SalesRecord r : p.getResults()) {
                s.addRecord(r);
            }
            master.merge(s);
        }

        master.printReport();

        long endTime = System.currentTimeMillis();
        return endTime - startTime;
    }
}
