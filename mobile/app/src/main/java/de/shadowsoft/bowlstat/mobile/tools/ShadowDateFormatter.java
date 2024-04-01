package de.shadowsoft.bowlstat.mobile.tools;

import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;

public class ShadowDateFormatter {

    public static DateTimeFormatter format() {
        return DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT);
    }
}
