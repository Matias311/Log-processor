package com.logprocesor.app.model;

import com.logprocesor.app.util.ChecksData;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Map;

/**
 * Represent the information of a logger, with all the data that it needs. {@code 2026-03-28
 * 10:15:23 INFO UserService - User login successful userId=101 }
 */
public class LogStructure {

  private final DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
  private LocalDateTime formattedDate;
  private String level;
  private String message;
  private String action;
  private Map<String, String> extraInformation;

  private LogStructure(
      String dateIn,
      String level,
      String action,
      String message,
      Map<String, String> extraInformation) {
    ChecksData.verifyString(dateIn, "The date must have a value but was: " + dateIn);
    ChecksData.verifyString(level, "The level must have a value but was: " + level);
    ChecksData.verifyString(message, "The message must have a value but was: " + message);
    ChecksData.verifyString(action, "The action must have a value but was: " + action);

    try {
      this.formattedDate = LocalDateTime.parse(dateIn, format);
      this.level = LoggerLevel.valueOf(level.toUpperCase()).toString();
      this.message = message;
      this.action = action;
      this.extraInformation = extraInformation.isEmpty() ? null : extraInformation;
    } catch (DateTimeParseException e) {
      System.out.println(
          "Error: The date of the file: "
              + dateIn
              + " has not valid format, must follow: YYYY-MM-DD HH:MM:SS\n"
              + e.getMessage());
    } catch (IllegalArgumentException e) {
      System.out.println(
          "The level: "
              + level
              + " is invalid. Should be\n"
              + "1. FATAL\n"
              + "2. ERROR\n"
              + "3. WARN\n"
              + "4. INFO\n"
              + " 5. DEBUG\n"
              + " 6. TRACE");
    }
  }

  /**
   * Static factory to create a logstructure.
   *
   * @param dateIn is the date that comes of the file
   * @param level is the level of the log that comes of the file
   * @param action is the action that comes of the log
   * @param message is the message that comes of the log
   * @param extraInformation is the extra information that have the file log
   * @return return the logstructure model with all the information, is inmutable (doesnt have
   *     setters)
   * @throws DateTimeParseException if the date of the log isnt equals to YYYY-MM-DD HH:MM:SS
   * @throws IllegalArgumentException when dateIn, level, message is empty / null and when the level
   *     is invalid
   */
  public static LogStructure of(
      String dateIn,
      String level,
      String action,
      String message,
      Map<String, String> extraInformation) {
    return new LogStructure(dateIn, level, action, message, extraInformation);
  }

  public DateTimeFormatter getFormat() {
    return format;
  }

  public LocalDateTime getFormattedDate() {
    return formattedDate;
  }

  public String getLevel() {
    return level;
  }

  public String getMessage() {
    return message;
  }

  public String getAction() {
    return action;
  }

  public Map<String, String> getExtraInformation() {
    return extraInformation;
  }

  @Override
  public String toString() {
    return "LogStructure [format="
        + format
        + ", formattedDate="
        + formattedDate
        + ", level="
        + level
        + ", message="
        + message
        + ", action="
        + action
        + ", extra information="
        + extraInformation
        + "]";
  }

  @Override
  public int hashCode() {
    final int prime = 31;
    int result = 1;
    result = prime * result + ((level == null) ? 0 : level.hashCode());
    result = prime * result + ((message == null) ? 0 : message.hashCode());
    return result;
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) {
      return true;
    }
    if (obj == null) {
      return false;
    }
    if (getClass() != obj.getClass()) {
      return false;
    }
    LogStructure other = (LogStructure) obj;
    if (level == null) {
      if (other.level != null) {
        return false;
      }
    } else if (!level.equals(other.level)) {
      return false;
    }
    if (message == null) {
      if (other.message != null) {
        return false;
      }
    } else if (!message.equals(other.message)) {
      return false;
    }
    return true;
  }
}
