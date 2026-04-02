package com.logprocesor.app;

import com.logprocesor.app.model.LogStructure;
import com.logprocesor.app.model.LoggerSummary;
import com.logprocesor.app.service.LogConsumer;
import com.logprocesor.app.service.LogProducer;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Starting point of the app. */
public class App {
  /** Starting point of the app. */
  public static void main(String[] args) {

    File dir = new File("logs");

    if (dir.exists() && dir.isDirectory()) {
      File[] files = dir.listFiles((directory, name) -> name.toLowerCase().endsWith(".log"));
      ExecutorService executor = Executors.newFixedThreadPool(4);
      List<Future<LoggerSummary>> futures = new ArrayList<>();

      for (File logFile : files) {
        List<LogStructure> list = new LogProducer(logFile.getAbsolutePath()).readLogger();
        LogConsumer task = new LogConsumer(list);
        futures.add(executor.submit(task));
      }

      for (Future<LoggerSummary> future : futures) {
        try {
          LoggerSummary sumamary = future.get();
          System.out.println(sumamary);
        } catch (Exception e) {
          e.printStackTrace();
        }
      }
      executor.shutdown();
    }
  }
}
