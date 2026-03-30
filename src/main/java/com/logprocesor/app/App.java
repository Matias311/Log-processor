package com.logprocesor.app;

import java.io.File;

/** Starting point of the app. */
public class App {
  /** Starting point of the app. */
  public static void main(String[] args) {

    File dir = new File("logs");

    if (dir.exists() && dir.isDirectory()) {
      File[] files = dir.listFiles((directory, name) -> name.toLowerCase().endsWith(".log"));
    }
  }
}
