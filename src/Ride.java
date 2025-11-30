import java.util.LinkedList;
import java.util.Queue;
import java.util.Collections;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.List;
// New imports: Required for file handling, date formatting, and exception handling
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Ride class - Implements RideInterface to manage amusement ride operations in a theme park
 * Encapsulates ride properties, FIFO waiting queue, unique ride history, and end-to-end operational logic
 * Supports core functionalities:
 * - Queue management (add/remove/print visitors in FIFO order)
 * - Ride history tracking (add unique visitors, check duplicates, print/sort history)
 * - Complete ride cycle execution (precondition checks, visitor boarding, ride simulation, history update)
 * - Ride history export (exports structured history to CSV-formatted text file with auto-generated filename)
 */
public class Ride implements RideInterface {
    // Immutable fields (final modifier: reference cannot be reassigned after initialization)
    private final String rideName;          // Unique name of the ride (e.g., "Speed Demon", "Velocity X")
    private final int maxCapacity;          // Maximum number of visitors per ride cycle (≥1, validated on init)
    private final Queue<Visitor> waitingLine;  // FIFO queue for visitors waiting to ride (LinkedList for efficient FIFO ops)
    private final LinkedList<Visitor> rideHistory; // Stores unique visitors who have ridden (explicit Visitor generic type)

    // Mutable fields (no final modifier: values can be updated during runtime)
    private Employee operator;              // Assigned ride operator (can be reassigned if needed)
    private int numOfCycles;                // Total number of completed ride cycles (auto-increments after each cycle)

    /**
     * Parameterized constructor to initialize all ride properties
     * Validates max capacity to ensure it's at least 1 (defaults to 2 if invalid)
     * Initializes collection objects (queue/history) to avoid null pointer exceptions
     * @param rideName Unique name of the ride
     * @param maxCapacity Maximum visitors per cycle (falls back to 2 if value is less than 1)
     * @param operator Employee assigned to operate the ride (can be null initially)
     */
    public Ride(String rideName, int maxCapacity, Employee operator) {
        this.rideName = rideName;
        // Input validation: Enforce minimum capacity of 1 to ensure operational feasibility
        this.maxCapacity = (maxCapacity >= 1) ? maxCapacity : 2;
        this.operator = operator;
        // Initialize waiting queue (LinkedList optimized for FIFO add/remove operations at both ends)
        this.waitingLine = new LinkedList<>();
        // Initialize ride history (LinkedList supports efficient sorting, iteration, and element addition)
        this.rideHistory = new LinkedList<>();
        this.numOfCycles = 0; // Start with zero completed cycles
    }

    // ------------------- Fixed Sorting Method (Generic Type Matching) -------------------

    /**
     * Sorts the ride history using custom rules defined in the VisitorComparator class
     * Handles empty history case with user-friendly error feedback to avoid unnecessary operations
     * Explicitly specifies Comparator<Visitor> to resolve generic type mismatch issues
     * Ensures type safety and compatibility with the rideHistory collection
     */
    public void sortRideHistory() {
        if (rideHistory.isEmpty()) {
            System.out.println("Error: Cannot sort empty ride history for " + rideName);
            return;
        }
        // Use Collections.sort() with explicit Visitor generic type casting for type safety
        Collections.sort(rideHistory, (Comparator<Visitor>) new VisitorComparator());
        System.out.println("Success: Ride history for " + rideName + " sorted");
    }

    // ------------------- New: exportRideHistory() Method -------------------
    /**
     * Exports the ride history to a CSV-formatted text file for persistent storage and analysis
     * Auto-generates filename with ride name and current date to ensure uniqueness and readability
     * Handles edge cases (empty history, file I/O errors) with user-friendly feedback
     * File format: Comma-Separated Values (CSV) - compatible with spreadsheet tools (Excel, Google Sheets)
     * Filename structure: [SanitizedRideName]_RideHistory_YYYY-MM-DD.txt
     * @return boolean: true if export is successful; false if export fails (empty history or I/O error)
     */
    public boolean exportRideHistory() {
        System.out.println("\n=== Exporting Ride History for " + rideName + " ===");

        // 1. Validate precondition: Prevent export of empty ride history
        if (rideHistory.isEmpty()) {
            System.out.println("Error: Cannot export empty ride history!");
            return false;
        }

        // 2. Generate unique, sanitized filename (avoids invalid characters and duplicates)
        LocalDate today = LocalDate.now(); // Get current system date (no time component)
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd"); // Define date format (ISO standard)
        String dateStr = today.format(dateFormat); // Convert date to string for filename
        // Sanitize ride name: Replace spaces with underscores to avoid file path issues
        String safeRideName = rideName.replaceAll(" ", "_");
        // Construct final filename with ride name, history label, and current date
        String fileName = safeRideName + "_RideHistory_" + dateStr + ".txt";

        // 3. Write ride history to file using try-with-resources (auto-closes BufferedWriter)
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            // 3.1 Write CSV header (defines column names for clarity)
            writer.write("Name,Age,ContactNumber,TicketId,VisitDate");
            writer.newLine(); // Move to next line after header

            // 3.2 Iterate through ride history and write each visitor as a CSV row
            for (Visitor visitor : rideHistory) {
                // Construct CSV row: Join visitor attributes with commas (handle non-string types)
                String csvRow = String.join(",",
                        visitor.getName(), // Visitor's full name (string)
                        String.valueOf(visitor.getAge()), // Age (converted from int to string)
                        visitor.getContactNumber(), // Contact number (string)
                        visitor.getTicketId(), // Unique ticket ID (string)
                        visitor.getVisitDate() // Visit date (string, format: YYYY-MM-DD)
                );
                writer.write(csvRow);
                writer.newLine(); // Move to next line for next visitor
            }

            // 3.3 Confirm successful export and display file location
            System.out.println("Success! Ride history exported to: " + fileName);
            // Print absolute file path (user.dir = current working directory of the project)
            System.out.println("File path: " + System.getProperty("user.dir") + "/" + fileName);
            return true;

        } catch (IOException e) {
            // 4. Handle file I/O exceptions (e.g., permission denied, file in use, invalid path)
            System.out.println("Error exporting ride history: " + e.getMessage());
            return false;
        }
    }

    // ------------------- Part4A: Ride History Management Methods -------------------

    /**
     * Adds a unique visitor to the ride history (prevents duplicate entries via ticket ID)
     * Skips null visitors to maintain data integrity and provides console feedback
     * @param visitor Visitor to add to history (must have a unique ticket ID to be added)
     */
    @Override
    public void addVisitorToHistory(Visitor visitor) {
        // Add visitor only if they are not null and not already in history (duplicate check via ticket ID)
        if (visitor != null && !checkVisitorFromHistory(visitor)) {
            rideHistory.add(visitor);
            System.out.println("Added " + visitor.getName() + " to history");
        } else if (visitor != null) {
            // Notify user if attempt to add a duplicate visitor is made
            System.out.println(visitor.getName() + " is already in history");
        }
    }

    /**
     * Checks if a visitor exists in the ride history using ticket ID as the unique identifier
     * Safely handles null cases for input visitor, stored visitors, and their ticket IDs
     * Prevents NullPointerException and ensures reliable duplicate detection
     * @param visitor Visitor to verify against the ride history
     * @return boolean: true if visitor exists in history (matching ticket ID), false otherwise
     */
    @Override
    public boolean checkVisitorFromHistory(Visitor visitor) {
        if (visitor == null) return false; // Immediately return false for null input to avoid errors
        // Traverse ride history and check for matching ticket ID (null-safe checks for stored data)
        for (Visitor v : rideHistory) {
            if (v != null && v.getTicketId() != null
                    && v.getTicketId().equals(visitor.getTicketId())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Prints the ride history in a structured, human-readable format
     * Displays comprehensive details for each visitor (Person and Visitor-specific attributes)
     * Shows a user-friendly message if the history is empty
     */
    @Override
    public void printRideHistory() {
        System.out.println("\nRide History for " + rideName + ":");
        if (rideHistory.isEmpty()) {
            System.out.println("  No visitors in history");
            return;
        }
        int index = 1;
        for (Visitor v : rideHistory) {
            if (v != null) {
                // Print comprehensive details: Person attributes (inherited) + Visitor-specific attributes
                System.out.println(index + ". Person [Name: " + v.getName()
                        + ", Age: " + v.getAge()
                        + ", Contact: " + v.getContactNumber()
                        + "] | Visitor [Ticket ID: " + v.getTicketId()
                        + ", Visit Date: " + v.getVisitDate() + "]");
                index++;
            }
        }
    }

    /**
     * Returns the total number of unique visitors in the ride history
     * @return int: Total count of unique visitors recorded in the ride history
     */
    @Override
    public int numberOfVisitors() {
        return rideHistory.size();
    }

    // ------------------- Part3: Queue Management Methods -------------------

    /**
     * Adds a visitor to the waiting queue in FIFO (First-In-First-Out) order
     * Skips null visitors to maintain queue integrity and avoid runtime errors
     * @param visitor Visitor to add to the waiting queue
     */
    @Override
    public void addVisitorToQueue(Visitor visitor) {
        if (visitor != null) {
            waitingLine.add(visitor);
        }
    }

    /**
     * Removes and returns the first visitor from the waiting queue (FIFO order)
     * Uses poll() to safely handle empty queues (returns null instead of throwing NoSuchElementException)
     */
    @Override
    public void removeVisitorFromQueue() {
        if (!waitingLine.isEmpty()) {
            waitingLine.poll(); // Safely remove head of queue; no action if queue is empty
        }
    }

    /**
     * Prints the current waiting queue in a structured, human-readable format
     * Displays queue size and comprehensive details for each waiting visitor
     * Shows a user-friendly message if the queue is empty
     */
    @Override
    public void printQueue() {
        System.out.println("\nQueue for " + rideName + " (size: " + waitingLine.size() + "):");
        if (waitingLine.isEmpty()) {
            System.out.println("  No visitors in queue");
            return;
        }
        int index = 1;
        for (Visitor v : waitingLine) {
            // Print comprehensive details: Person attributes (inherited) + Visitor-specific attributes
            System.out.println(index + ". Person [Name: " + v.getName()
                    + ", Age: " + v.getAge()
                    + ", Contact: " + v.getContactNumber()
                    + "] | Visitor [Ticket ID: " + v.getTicketId()
                    + ", Visit Date: " + v.getVisitDate() + "]");
            index++;
        }
    }

    // ------------------- Enhanced runOneCycle() Method -------------------

    /**
     * Executes a complete ride cycle with precondition checks, visitor boarding, and post-cycle updates
     * Follows the assignment's requirements for end-to-end ride operation:
     * 1. Validate critical preconditions (operator assigned + visitors in queue)
     * 2. Board visitors up to the ride's maximum capacity (FIFO order)
     * 3. Simulate ride operation with operator information
     * 4. Add boarded visitors to ride history (reuses existing duplicate prevention logic)
     * 5. Update cycle count and print cycle summary
     */
    @Override
    public void runOneCycle() {
        System.out.println("\n=== Starting One Cycle of " + rideName + " ===");

        // 1. Validate preconditions: Ride cannot run without an operator or waiting visitors
        if (this.operator == null) {
            System.out.println("Error: Cannot run " + rideName + " - No operator assigned!");
            return;
        }
        if (waitingLine.isEmpty()) {
            System.out.println("Error: Cannot run " + rideName + " - No visitors in queue!");
            return;
        }

        // 2. Calculate number of visitors to board (up to max capacity or remaining queue size)
        int availableSlots = this.maxCapacity;
        int visitorsToBoard = Math.min(availableSlots, waitingLine.size());
        List<Visitor> boardedVisitors = new ArrayList<>(); // Temporarily store visitors for this cycle

        // 3. Board visitors from queue (FIFO order) and add to temporary list
        for (int i = 0; i < visitorsToBoard; i++) {
            Visitor visitor = waitingLine.poll(); // Remove and retrieve the front visitor from queue
            boardedVisitors.add(visitor);
            System.out.println("Boarded: " + visitor.getName() + " (Ticket ID: " + visitor.getTicketId() + ")");
        }

        // 4. Simulate ride operation (provide user feedback about ongoing ride)
        System.out.println("\n" + rideName + " is running! Enjoy the ride, visitors!");
        System.out.println("Operator: " + operator.getName() + " (Specialization: " + operator.getRideSpecialization() + ")");

        // 5. Post-ride: Add boarded visitors to history (reuse addVisitorToHistory for duplicate prevention)
        for (Visitor v : boardedVisitors) {
            addVisitorToHistory(v); // Leverage existing logic to avoid code duplication
        }
        this.numOfCycles++; // Increment total completed cycles after successful ride

        // 6. Print cycle completion summary for transparency
        System.out.println("\n=== Cycle " + numOfCycles + " Completed For " + rideName + " ===");
        System.out.println("Total visitors boarded this cycle: " + visitorsToBoard);
        System.out.println("Total cycles run: " + numOfCycles);
        System.out.println("Remaining visitors in queue: " + waitingLine.size());
    }

    // ------------------- New: Getter Method for Cycle Count -------------------

    /**
     * Returns the total number of completed ride cycles
     * Provides access to the numOfCycles field for test validation and reporting
     * @return int: Total number of successfully completed ride cycles
     */
    public int getNumOfCycles() {
        return this.numOfCycles;
    }
}