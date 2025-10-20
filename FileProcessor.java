import java.io.*;
import java.util.*;

public class FileProcessor implements Runnable {
    private String filename;
    private List<SalesRecord> results;
    private volatile boolean completed;
    private volatile String errorMessage;

    public FileProcessor(String filename) {
        this.filename = filename;
        this.results = new ArrayList<>();
        this.completed = false;
        this.errorMessage = null;
    }

    @Override
    public void run() {
        String threadName = Thread.currentThread().getName();
        System.out.println("[" + threadName + "] Начинаю обработку файла: " + filename);
        long startTime = System.currentTimeMillis();

        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line = reader.readLine(); // пропустить заголовок
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length != 5) {
                    errorMessage = "Неверный формат строки в файле " + filename + ": " + line;
                    continue;
                }

                try {
                    int productId = Integer.parseInt(parts[0].trim());
                    String productName = parts[1].trim();
                    int quantity = Integer.parseInt(parts[2].trim());
                    double price = Double.parseDouble(parts[3].trim());
                    String date = parts[4].trim();

                    SalesRecord rec = new SalesRecord(productId, productName, quantity, price, date);
                    results.add(rec);
                } catch (NumberFormatException ex) {
                    errorMessage = "Ошибка формата данных в файле " + filename + ": " + ex.getMessage();
                }
            }
        } catch (IOException e) {
            errorMessage = "Ошибка чтения файла: " + e.getMessage();
        } finally {
            completed = true;
            long endTime = System.currentTimeMillis();
            System.out.println("[" + threadName + "] Закончил обработку " + filename +
                    ". Записей: " + results.size() + " за " + (endTime - startTime) + " мс");
            if (errorMessage != null) {
                System.out.println("[" + threadName + "] Предупреждение/ошибка: " + errorMessage);
            }
        }
    }

    public List<SalesRecord> getResults() { return results; }
    public boolean isCompleted() { return completed; }
    public String getErrorMessage() { return errorMessage; }
    public String getFilename() { return filename; }
}
