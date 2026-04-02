package com.logprocesor.app.util;

import com.logprocesor.app.model.LogStructure;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Class to parser log files. Formmat of the files {@code "2026-03-28
 * 12:14:20|info|paymentservice|payment retry success|userid=301 amount=5000 qty=5"}.
 */
public class ParserLog {

  /**
   * Method that parse a line with this structure {@code "2026-03-28
   * 12:14:20|info|paymentservice|payment retry success|userid=301 amount=5000 qty=5"}.
   *
   * @param line is the line from the file with the correct format
   * @return a {@link LogStructure} or a {@link Optional} empty if can't parse the line
   */
  public static Optional<LogStructure> parse(String line) {
    try {
      String[] split = line.split("\\|", 5);

      if (split.length != 5) {
        return Optional.empty();
      }

      // Parse the extras with this format key=value
      Map<String, String> extraParse =
          List.of(split[4].split(" ")).stream()
              .map(l -> l.split("="))
              .filter(p -> p.length == 2)
              .collect(Collectors.toMap(t -> t[0], t -> t[1]));

      return Optional.of(
          LogStructure.of(
              split[0].trim(), split[1].trim(), split[2].trim(), split[3].trim(), extraParse));
    } catch (Exception e) {
      System.out.println(e);
      return Optional.empty();
    }
  }
}
