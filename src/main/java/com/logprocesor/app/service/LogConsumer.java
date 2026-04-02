package com.logprocesor.app.service;

import com.logprocesor.app.model.LogStructure;
import com.logprocesor.app.model.LoggerSummary;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Its a task to a test that try to create the {@link LoggerSummary} for the summmary of the
 * information.
 */
public class LogConsumer implements Callable<LoggerSummary> {
  private List<LogStructure> listLog;

  /**
   * Creates a LogConsumer, you need to pass a list of {@link LogStructure}.
   *
   * @param listLog is a list of LogStructure
   */
  public LogConsumer(List<LogStructure> listLog) {
    this.listLog = listLog;
  }

  @Override
  public LoggerSummary call() throws Exception {

    Map<String, Long> countService =
        listLog.stream()
            .map(LogStructure::getAction)
            .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));

    Long countFailPayments =
        listLog.stream()
            .map(LogStructure::getMessage)
            .filter(a -> a.equals("Payment failed"))
            .count();

    int totalEntries = listLog.size();

    List<String> listUsersWithSuspiciousActions =
        listLog.stream()
            .filter(
                l -> {
                  Map<String, String> extraInfo = l.getExtraInformation();
                  String level = l.getLevel();
                  // Check if extraInformation is not null, then check userId
                  if (extraInfo == null) {
                    return false;
                  }
                  String userId = extraInfo.get("userId");
                  // Proper precedence: (userId valid AND (ERROR or WARN))
                  return userId != null
                      && !userId.isEmpty()
                      && (level.contains("ERROR") || level.contains("WARN"));
                })
            .map(l -> l.getExtraInformation().get("userId"))
            // Filter out any null values before groupingBy (defensive)
            .filter(userId -> userId != null)
            .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()))
            .entrySet()
            .stream()
            .filter(v -> v.getValue() > 3) // more than three warn or error is a suspicious user
            .map(Map.Entry::getKey)
            .toList();

    return LoggerSummary.of(
        countService, countFailPayments, totalEntries, listUsersWithSuspiciousActions);
  }
}
