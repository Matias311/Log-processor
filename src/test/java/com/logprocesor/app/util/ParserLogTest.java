package com.logprocesor.app.util;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.logprocesor.app.model.LogStructure;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Test for the parser class")
public class ParserLogTest {

  @Test
  @DisplayName("Test for parsing a line with all the data")
  void parsingAline() {
    LogStructure log =
        new ParserLog()
            .parse("2026-03-28 10:15:23|INFO|AuthService|User login success|userId=101")
            .get();

    assertEquals("User login success", log.getMessage());
    assertEquals("{userId=101}", log.getExtraInformation().toString());
  }

  @Test
  @DisplayName("Test for parsing a line with extra information")
  void parsingLineWithExtraInformation() {
    LogStructure log =
        new ParserLog()
            .parse(
                "2026-03-28 12:14:20|info|paymentservice|payment retry success|userid=301"
                    + " amount=5000 qty=50")
            .get();

    assertEquals("payment retry success", log.getMessage());
    assertEquals("{amount=5000, qty=50, userid=301}", log.getExtraInformation().toString());
  }
}
