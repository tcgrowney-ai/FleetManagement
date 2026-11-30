import java.io.Serializable;

/**
 * one boat owned by the club with its purchase price and the money spent maintaining it
 *
 * @author Thomas Growney
 */

public class Boat implements Serializable {

    /** allowance for rounding so a spend of exactly the money left is not refused */
    private static final double ROUNDING_ALLOWANCE = 0.005;

    /** type of boat (EX: sailing or power) */
    private BoatType type;
    /** name of the boat */
    private String name;
    /** year of manufacture */
    private int year;
    /** make and model of the boat */
    private String makeModel;
    /** length in feet up to 100' */
    private int length;
    /** purchase price less than a million dollars */
    private double purchasePrice;
    /** total spent maintaining the boat */
    private double expenses;

    /**
     * boat constructor makes a boat with nothing spent on it yet
     *
     * @param type          type of boat (EX: sailing or power)
     * @param name          name of the boat
     * @param year          year of manufacture
     * @param makeModel     make and model of the boat
     * @param length        length in feet
     * @param purchasePrice purchase price of the boat
     */
    public Boat(BoatType type, String name, int year, String makeModel, int length,
                double purchasePrice) {

        this.type = type;
        this.name = name;
        this.year = year;
        this.makeModel = makeModel;
        this.length = length;
        this.purchasePrice = purchasePrice;
        this.expenses = 0.0;
    } // end of Boat constructor

    /**
     * CSV boat makes a boat from one line of CSV data (EX: SAILING,Finesse,1974,Tartan,34,9200.50)
     *
     * @param csvLine line of comma separated boat data
     * @return new boat made from the data
     */
    public static Boat fromCSV(String csvLine) {

        String[] fields;

        // split the line at the commas
        fields = csvLine.split(",");

        // convert each field and make the boat
        return new Boat(BoatType.valueOf(fields[0]), fields[1], Integer.parseInt(fields[2]),
                fields[3], Integer.parseInt(fields[4]), Double.parseDouble(fields[5]));
    } // end of fromCSV method

    /**
     * purchase price gets what the club paid for the boat
     *
     * @return purchase price of the boat
     */
    public double getPurchasePrice() {

        return purchasePrice;
    } // end of getPurchasePrice method

    /**
     * expenses gets the total spent maintaining the boat
     *
     * @return total spent on the boat
     */
    public double getExpenses() {

        return expenses;
    } // end of getExpenses method

    /**
     * remaining budget gets how much more can be spent under the Commodores policy
     *
     * @return purchase price minus expenses
     */
    public double getRemainingBudget() {

        return purchasePrice - expenses;
    } // end of getRemainingBudget method

    /**
     * name check checks if the boat has a name ignoring case
     *
     * @param otherName name to check against
     * @return true if the names match false otherwise
     */
    public boolean hasName(String otherName) {

        return name.equalsIgnoreCase(otherName);
    } // end of hasName method

    /**
     * spend spends money on the boat if the total spent stays within the purchase price
     *
     * @param amount amount to spend
     * @return true if the expense was authorized false otherwise
     */
    public boolean spend(double amount) {

        boolean authorized;

        // authorize only if the new total is not more than the purchase price
        if (expenses + amount <= purchasePrice + ROUNDING_ALLOWANCE) {
            expenses += amount;
            authorized = true;
        } else {
            authorized = false;
        } // end of else

        return authorized;
    } // end of spend method

    /**
     * boat report line formats the boat as one line of the fleet report
     *
     * @return formatted line with type name year make length price and expenses
     */
    public String toString() {

        return String.format("%-8s%-20s %4d %-11s%3d' : Paid $%9.2f : Spent $%9.2f", type, name,
                year, makeModel, length, purchasePrice, expenses);
    } // end of toString method

} // end of Boat class
