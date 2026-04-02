package com.logprocesor.app.model;

import java.util.List;
import java.util.Map;

/**
 * Pepresent the information that is show. count = count all the different level of log (how many
 * there are) Structure:
 *
 * <ul>
 *   <li>countService = count how many time is use a service
 *   <li>countFailPayments and countSuccessPayments
 *   <li>list of users with suspicious actions (the id of the user)
 *   <li>Total entries
 * </ul>
 */
public class LoggerSummary {
  private Map<String, Long> countService;
  private Long countFailPayments;
  private int totalEntries;
  private List<String> listUsersWithSuspiciousActions;

  private LoggerSummary(
      Map<String, Long> countService,
      Long countFailPayments,
      int totalEntries,
      List<String> listUsersWithSuspiciousActions) {
    this.countService = countService;
    this.countFailPayments = countFailPayments;
    this.totalEntries = totalEntries;
    this.listUsersWithSuspiciousActions =
        listUsersWithSuspiciousActions.size() == 0 ? null : listUsersWithSuspiciousActions;
  }

  /**
   * Creates a logger sumarry.
   *
   * @param countService is the service with the total use
   * @param countFailPayments total of fail payments
   * @param totalEntries total of the logs
   * @param listUsersWithSuspiciousActions List of suspicious users that have more than 3 fails
   * @return a summary with that information
   */
  public static LoggerSummary of(
      Map<String, Long> countService,
      Long countFailPayments,
      int totalEntries,
      List<String> listUsersWithSuspiciousActions) {
    return new LoggerSummary(
        countService, countFailPayments, totalEntries, listUsersWithSuspiciousActions);
  }

  @Override
  public String toString() {
    return "LoggerSummary [countService="
                + countService
                + ", countFailPayments="
                + countFailPayments
                + ", totalEntries="
                + totalEntries
                + ", listUsersWithSuspiciousActions="
                + listUsersWithSuspiciousActions
            == null
        ? "There are no suspicious users"
        : listUsersWithSuspiciousActions + "]";
  }

  public Map<String, Long> getCountService() {
    return countService;
  }

  public Long getCountFailPayments() {
    return countFailPayments;
  }

  public int getTotalEntries() {
    return totalEntries;
  }

  public List<String> getListUsersWithSuspiciousActions() {
    return listUsersWithSuspiciousActions;
  }
}
