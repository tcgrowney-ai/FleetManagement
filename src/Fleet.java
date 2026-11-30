import java.io.Serializable;
import java.util.ArrayList;

/**
 * all the boats owned by the Coconut Grove Sailing Club
 *
 * @author Thomas Growney
 */

public class Fleet implements Serializable {

    /** index returned when a boat is not in the fleet */
    private static final int NOT_FOUND = -1;
    /** indent at the start of every line of the fleet report */
    private static final String REPORT_INDENT = "    ";
    /** width of the report columns before the totals lined up with each boat line */
    private static final int TOTAL_WIDTH = 49;

    /** list of the boats any number of them */
    private ArrayList<Boat> boats;

    /**
     * fleet constructor makes a fleet with no boats
     */
    public Fleet() {

        this.boats = new ArrayList<Boat>();
    } // end of Fleet constructor

    /**
     * add boat adds a boat to the end of the fleet
     *
     * @param newBoat boat to add
     */
    public void addBoat(Boat newBoat) {

        boats.add(newBoat);
    } // end of addBoat method

    /**
     * find boat index searches the fleet for a boat by name ignoring case and stops
     * at the first match
     *
     * @param name name of the boat to find
     * @return index of the boat in the list or NOT_FOUND if it is not in the fleet
     */
    private int findBoatIndex(String name) {

        int foundIndex;
        int index;

        // check each boats name until one matches or the list runs out
        foundIndex = NOT_FOUND;
        index = 0;
        while (foundIndex == NOT_FOUND && index < boats.size()) {
            if (boats.get(index).hasName(name)) {
                foundIndex = index;
            } // end of if statement
            index++;
        } // end of while loop

        return foundIndex;
    } // end of findBoatIndex method

    /**
     * find boat gets a boat by name ignoring case
     *
     * @param name name of the boat to find
     * @return boat with that name or null if it is not in the fleet
     */
    public Boat findBoat(String name) {

        int index;
        Boat foundBoat;

        // find where the boat is then get it
        index = findBoatIndex(name);
        if (index == NOT_FOUND) {
            foundBoat = null;
        } else {
            foundBoat = boats.get(index);
        } // end of else

        return foundBoat;
    } // end of findBoat method

    /**
     * remove boat removes a boat from the fleet by name ignoring case
     *
     * @param name name of the boat to remove
     * @return true if the boat was removed false if it was not found
     */
    public boolean removeBoat(String name) {

        int index;
        boolean removed;

        // find where the boat is
        index = findBoatIndex(name);

        // remove it if it was found
        if (index == NOT_FOUND) {
            removed = false;
        } else {
            boats.remove(index);
            removed = true;
        } // end of else

        return removed;
    } // end of removeBoat method

    /**
     * fleet report formats the whole fleet one line per boat and a total line
     *
     * @return fleet report
     */
    public String toString() {

        String report;
        double totalPaid;
        double totalSpent;
        int index;

        // heading
        report = "Fleet report:\n";
        totalPaid = 0.0;
        totalSpent = 0.0;

        // one line per boat adding up the totals in the same pass
        for (index = 0; index < boats.size(); index++) {
            report += REPORT_INDENT + boats.get(index).toString() + "\n";
            totalPaid += boats.get(index).getPurchasePrice();
            totalSpent += boats.get(index).getExpenses();
        } // end of for loop

        // total line
        report += String.format(REPORT_INDENT + "%-" + TOTAL_WIDTH
                + "s : Paid $%9.2f : Spent $%9.2f", "Total", totalPaid, totalSpent);

        return report;
    } // end of toString method

} // end of Fleet class
