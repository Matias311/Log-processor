package com.logprocesor.app.service;

import com.logprocesor.app.model.LogStructure;
import com.logprocesor.app.util.ParserLog;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

public class LogProducer {

  private String pathName;

  /**
   * Creates a log producer that read the file.
   *
   * @param pathName is the path of the file
   */
  public LogProducer(String pathName) {
    this.pathName = pathName;
  }

  /**
   * Create a list of LogStructure.
   *
   * @return List of logStructure
   */
  public List<LogStructure> readLogger() {
    try {
      return Files.lines(Path.of(pathName))
          .map(ParserLog::parse)
          .filter(Optional::isPresent)
          .map(Optional::get)
          .toList();
    } catch (Exception e) {
      System.out.println("Error reading the file " + e);
      return List.of();
    }
  }
}
