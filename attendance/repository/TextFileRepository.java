package sdams.attendance.repository; // this class belongs to the repository package

import java.io.IOException; // checked exception thrown by file operations
import java.io.UncheckedIOException; // unchecked wrapper so callers need not catch IOException
import java.nio.charset.StandardCharsets; // constants for character encodings such as UTF-8
import java.nio.file.Files; // static helpers for reading/writing files
import java.nio.file.Path; // represents a file location
import java.util.ArrayList; // resizable list implementation
import java.util.List; // List interface (abstraction: code against the interface)

import sdams.attendance.model.BaseEntity; // parent class of all entities (inheritance)
import sdams.attendance.util.AppConfig; // holds shared settings such as the data folder

/**
 * Generic text-file storage (abstraction + inheritance + polymorphism).
 * Each subclass only says how to turn one line into an entity.
 */
public abstract class TextFileRepository<T extends BaseEntity> { // abstract generic class; T must extend BaseEntity (generics)
    private final Path file; // private + final: encapsulated, set once in the constructor
    private final int expectedFields; // number of '|' separated fields each line must have

    protected TextFileRepository(String fileName, int expectedFields) { // protected constructor: only subclasses call it
        this.file = AppConfig.DATA_DIR.resolve(fileName); // build full path of the data file
        this.expectedFields = expectedFields; // 'this' separates the field from the parameter
    } // end of constructor

    /** Builds an entity from the already-split fields of one line. */
    protected abstract T parse(String[] parts); // abstract method: subclasses must implement it (polymorphism)

    public boolean fileExists() { // public method exposing a safe check
        return Files.exists(file); // true if the data file is on disk
    } // end of method

    public List<T> findAll() { // reads every entity; returns generic List of T
        List<T> items = new ArrayList<>(); // empty list to collect results (diamond infers T)
        if (!Files.exists(file)) { // no file yet means no data
            return items; // return the empty list
        } // end of if
        try { // start of risky file reading
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) { // loop over each text line
                if (line.trim().isEmpty() || line.startsWith("#")) { // skip blank lines and comment lines
                    continue; // jump to the next line
                } // end of if
                String[] parts = line.split("\\|", -1); // split on the pipe character, keep empty fields
                if (parts.length != expectedFields) { // wrong number of fields means bad line
                    System.err.println("Skipping malformed line in " + file + ": " + line); // report the problem
                    continue; // skip this line
                } // end of if
                try { // inner try: one bad line must not stop the loop
                    items.add(parse(parts)); // call subclass parse(); runtime type decides behaviour (polymorphism)
                } catch (RuntimeException ex) { // e.g. bad number or date format
                    System.err.println("Skipping unreadable line in " + file + ": " + line); // report the problem
                } // end of inner try-catch
            } // end of for loop
        } catch (IOException ex) { // file could not be read
            throw new UncheckedIOException("Cannot read " + file, ex); // rethrow as an unchecked exception
        } // end of outer try-catch
        return items; // give back all parsed entities
    } // end of method

    public void saveAll(List<T> items) { // writes all entities to the file
        try { // start of risky file writing
            Files.createDirectories(file.getParent()); // make the data folder if missing
            List<String> lines = new ArrayList<>(); // text lines to be written
            for (T item : items) { // loop over every entity
                lines.add(item.toLine()); // each entity converts itself to a line (polymorphism)
            } // end of for loop
            Files.write(file, lines, StandardCharsets.UTF_8); // write all lines as UTF-8
        } catch (IOException ex) { // writing failed
            throw new UncheckedIOException("Cannot write " + file, ex); // rethrow as an unchecked exception
        } // end of try-catch
    } // end of method
} // end of class
