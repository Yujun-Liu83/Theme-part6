import java.util.Comparator;

/**
 * Custom Comparator class for sorting Visitor objects
 * Implements Comparator<Visitor> to ensure type safety and avoid generic mismatch issues
 * Sorting Rule: Sorts Visitor objects in ascending alphabetical order by their full name
 * (A→Z, case-insensitive for standard String comparison in Java)
 */
public class VisitorComparator implements Comparator<Visitor> {

    /**
     * Compares two Visitor objects based on the predefined sorting rule (name ascending)
     * Includes null safety handling to prevent NullPointerException during comparison
     * @param v1 The first Visitor to compare
     * @param v2 The second Visitor to compare
     * @return int: Negative integer if v1's name comes before v2's; Positive integer if v1's name comes after v2's;
     *             0 if names are equal OR either/both Visitors are null (null-safe fallback)
     */
    @Override
    public int compare(Visitor v1, Visitor v2) {
        // Null safety check: Return 0 if either or both visitors are null (treat nulls as equal)
        if (v1 == null || v2 == null) {
            return 0;
        }

        // Sort by visitor's full name in ascending alphabetical order
        // Uses String.compareTo() which follows Unicode order (case-sensitive by default, e.g., "Alice" < "bob")
        // For case-insensitive sorting, replace with: v1.getName().compareToIgnoreCase(v2.getName())
        return v1.getName().compareTo(v2.getName());
    }
}