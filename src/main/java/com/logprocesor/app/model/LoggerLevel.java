package com.logprocesor.app.model;

/**
 * Enumeration with the types of logger level. Those are: 1. FATAL 2. ERROR 3. WARN 4. INFO 5. DEBUG
 * 6. TRACE In order from the most dangerous to low level of danger.
 */
public enum LoggerLevel {
  FATAL,
  ERROR,
  WARN,
  INFO,
  DEBUG,
  TRACE
}
