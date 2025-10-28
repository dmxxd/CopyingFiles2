import java.nio.file.*;
import java.util.concurrent.*;
import java.io.IOException;

public class Main {
    // Метод для копирования файла
    public static void copyTextFile(String srcPath, String dstPath) throws IOException {
        Path source = Paths.get(srcPath);
        Path destination = Paths.get(dstPath);
        Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
    }

    public static void main(String[] args) {
        // Исходные и целевые файлы для копирования
        String src1 = "file1.txt";
        String dst1 = "copy_file1.txt";
        String src2 = "file2.txt";
        String dst2 = "copy_file2.txt";

        // Последовательное копирование
        long startSeq = System.nanoTime();
        try {
            copyTextFile(src1, dst1);
            copyTextFile(src2, dst2);
        } catch (IOException ex) {
            ex.printStackTrace();
            return;
        }
        long endSeq = System.nanoTime();

        // Расчёт и вывод времени выполнения
        double timeSeq = (endSeq - startSeq) / 1_000_000_000.0;
        System.out.printf("Последовательное копирование: %.3f сек.%n", timeSeq);

        // Параллельное копирование
        ExecutorService executor = Executors.newFixedThreadPool(2);

        Callable<Void> task1 = () -> {
            try {
                copyTextFile(src1, "par_" + dst1);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
            return null;
        };

        Callable<Void> task2 = () -> {
            try {
                copyTextFile(src2, "par_" + dst2);
            } catch (IOException ex) {
                ex.printStackTrace();
            }
            return null;
        };

        // Измерение времени параллельного выполнения
        long startPar = System.nanoTime();

        try {
            Future<Void> future1 = executor.submit(task1);
            Future<Void> future2 = executor.submit(task2);

            // Ожидание завершения обеих задач
            future1.get();
            future2.get();
        } catch (InterruptedException | ExecutionException ex) {
            ex.printStackTrace();
        } finally {
            executor.shutdown();
        }

        long endPar = System.nanoTime();

        double timePar = (endPar - startPar) / 1_000_000_000.0;
        System.out.printf("Параллельное копирование: %.3f сек.%n", timePar);
    }
}