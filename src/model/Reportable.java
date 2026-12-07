package model;

// Marks objects that can provide report text.
// Classes implement this interface for readable report lines.
public interface Reportable {
    // Returns a readable line describing this object.
    String toReportLine();
}
