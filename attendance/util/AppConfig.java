package sdams.attendance.util; // declares the package for utility classes

import java.nio.file.Path; // imports the type representing a file-system path
import java.nio.file.Paths; // imports the helper that creates Path objects
import java.time.format.DateTimeFormatter; // imports the date/time formatting class
import java.time.format.ResolverStyle; // imports the option controlling how strictly dates are checked

/** Central place for file locations and date/time formats used by the module. */
public final class AppConfig { // 'final' class: cannot be extended (no inheritance)
    /** Folder that holds all text-file "tables". */
    public static final Path DATA_DIR = Paths.get("data"); // shared constant: the "data" folder path

    public static final DateTimeFormatter DATE_FMT = // constant formatter for dates (declaration continues)
            DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT); // yyyy-MM-dd, strict check
    public static final DateTimeFormatter TIME_FMT = // constant formatter for times (declaration continues)
            DateTimeFormatter.ofPattern("HH:mm").withResolverStyle(ResolverStyle.STRICT); // 24-hour HH:mm, strict check
    public static final DateTimeFormatter DATETIME_FMT = // constant formatter for date+time (declaration continues)
            DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss").withResolverStyle(ResolverStyle.STRICT); // full timestamp, strict

    private AppConfig() { // private constructor: encapsulation, stops anyone creating objects
    } // end of constructor
} // end of class
