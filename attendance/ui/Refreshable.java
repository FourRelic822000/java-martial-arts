package sdams.attendance.ui; // declares the package (folder) this file belongs to

/** A screen that can reload its data from the text files. */
public interface Refreshable { // interface: a contract of methods that implementing classes must provide
    void refresh(); // abstract method (no body); each screen defines its own refresh (polymorphism)
} // end of interface
