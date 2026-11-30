import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Scanner;

/**
 * tracks the boats owned by the Coconut Grove Sailing Club and the money spent on them
 * under the Commodores policy that no more may be spent on a boat than it cost to buy
 *
 * @author Thomas Growney
 */

public class FleetManagement {

    /** keyboard input the only Scanner in the program */
    private static Scanner keyboard = new Scanner(System.in);

    /** name of the file the fleet is saved to in serialized form (EX: FleetData.db) */
    private static final String DB_FILE_NAME = "FleetData.db";
    /** menu choice to print the fleet report */
    private static final char PRINT = 'P';
    /** menu choice to add a boat */
    private static final char ADD = 'A';
    /** menu choice to remove a boat */
    private static final char REMOVE = 'R';
    /** menu choice to spend money on a boat */
    private static final char EXPENSE = 'E';
    /** menu choice to exit */
    private static final char EXIT = 'X';
    /** menu of options shown to the user */
    private static final String MENU = "(P)rint, (A)dd, (R)emove, (E)xpense, e(X)it";
    /** width used to line up input prompts */
    private static final int PROMPT_WIDTH = 44;

    /**
     * main program loads the fleet runs the menu saves the fleet on exit
     *
     * @param args name of the CSV file on the initializing run nothing after that
     */
    public static void main(String[] args) {

        Fleet theFleet;

        // load the fleet from the CSV file if one is given otherwise from FleetData.db
        if (args.length > 0) {
            theFleet = readCSV(args[0]);
        } else {
            theFleet = readDB(DB_FILE_NAME);
        } // end of else

        if (theFleet != null) {
            // welcome
            System.out.println("Welcome to the Fleet Management System");
            System.out.println("--------------------------------------");
            System.out.println();

            // menu until exit
            runMenu(theFleet);

            // exit and save
            System.out.println("Exiting the Fleet Management System");
            writeDB(theFleet, DB_FILE_NAME);
        } // end of if statement
    } // end of main method

    /**
     * read CSV reads the fleet from a CSV file one boat per line
     *
     * @param fileName name of the CSV file
     * @return fleet read from the file or null if the file could not be read
     */
    private static Fleet readCSV(String fileName) {

        Fleet theFleet;
        BufferedReader inFile;
        String line;

        // make an empty fleet
        theFleet = new Fleet();

        // add a boat for each line of the file
        try {
            inFile = new BufferedReader(new FileReader(fileName));
            line = inFile.readLine();
            while (line != null) {
                if (!line.equals("")) {
                    theFleet.addBoat(Boat.fromCSV(line));
                } // end of if statement
                line = inFile.readLine();
            } // end of while loop
            inFile.close();
        } catch (IOException e) {
            System.out.println("Error reading " + fileName + " : " + e.getMessage());
            theFleet = null;
        } // end of try-catch

        return theFleet;
    } // end of readCSV method

    /**
     * read database reads the saved fleet from the serialized file
     *
     * @param fileName name of the serialized file
     * @return fleet read from the file or null if the file could not be read
     */
    private static Fleet readDB(String fileName) {

        Fleet theFleet;
        ObjectInputStream inFile;

        // read the whole fleet as one object
        try {
            inFile = new ObjectInputStream(new FileInputStream(fileName));
            theFleet = (Fleet) inFile.readObject();
            inFile.close();
        } catch (IOException e) {
            System.out.println("Error reading " + fileName + " : " + e.getMessage());
            System.out.println("Run the program with a .csv file name first");
            theFleet = null;
        } catch (ClassNotFoundException e) {
            System.out.println("Error reading " + fileName + " : " + e.getMessage());
            theFleet = null;
        } // end of try-catch

        return theFleet;
    } // end of readDB method

    /**
     * menu repeatedly performs the selected action until exit
     *
     * @param theFleet fleet of boats
     */
    private static void runMenu(Fleet theFleet) {

        char option;

        // ask for an option
        option = readMenuOption();

        // while not exit run the option then ask again
        while (option != EXIT) {
            if (option == PRINT) {
                System.out.println();
                System.out.println(theFleet);
            } else if (option == ADD) {
                System.out.printf("%-" + PROMPT_WIDTH + "s: ",
                        "Please enter the new boat CSV data");
                theFleet.addBoat(Boat.fromCSV(keyboard.nextLine()));
            } else if (option == REMOVE) {
                removeBoat(theFleet);
            } else if (option == EXPENSE) {
                spendOnBoat(theFleet);
            } // end of else if
            System.out.println();
            option = readMenuOption();
        } // end of while loop
        System.out.println();
    } // end of runMenu method

    /**
     * menu option reads a menu option in upper or lower case asking again while invalid
     *
     * @return valid menu option in upper case
     */
    private static char readMenuOption() {

        String choice;

        // ask
        System.out.printf("%-" + PROMPT_WIDTH + "s: ", MENU);
        choice = keyboard.nextLine().toUpperCase();

        // ask again while it is not a single letter (EX: P A R E or X)
        while (choice.length() != 1 || (choice.charAt(0) != PRINT && choice.charAt(0) != ADD
                && choice.charAt(0) != REMOVE && choice.charAt(0) != EXPENSE
                && choice.charAt(0) != EXIT)) {
            System.out.println("Invalid menu option, try again");
            System.out.printf("%-" + PROMPT_WIDTH + "s: ", MENU);
            choice = keyboard.nextLine().toUpperCase();
        } // end of while loop

        return choice.charAt(0);
    } // end of readMenuOption method

    /**
     * remove boat reads a boat name and removes that boat from the fleet
     *
     * @param theFleet fleet of boats changed here
     */
    private static void removeBoat(Fleet theFleet) {

        String name;

        // ask for the name
        System.out.printf("%-" + PROMPT_WIDTH + "s: ", "Which boat do you want to remove?");
        name = keyboard.nextLine();

        // remove it or say it cannot be found
        if (!theFleet.removeBoat(name)) {
            System.out.println("Cannot find boat " + name);
        } // end of if statement
    } // end of removeBoat method

    /**
     * expense reads a boat name and an amount and spends it if the Commodores policy
     * allows
     *
     * @param theFleet fleet of boats changed here
     */
    private static void spendOnBoat(Fleet theFleet) {

        String name;
        Boat boat;
        double amount;

        // ask for the name and find the boat
        System.out.printf("%-" + PROMPT_WIDTH + "s: ", "Which boat do you want to spend on?");
        name = keyboard.nextLine();
        boat = theFleet.findBoat(name);

        if (boat == null) {
            // boat is not in the fleet
            System.out.println("Cannot find boat " + name);
        } else {
            // ask for the amount
            System.out.printf("%-" + PROMPT_WIDTH + "s: ", "How much do you want to spend?");
            amount = Double.parseDouble(keyboard.nextLine());

            // spend it if allowed otherwise say how much is left
            if (boat.spend(amount)) {
                System.out.printf("Expense authorized, $%.2f spent.\n", boat.getExpenses());
            } else {
                System.out.printf("Expense not permitted, only $%.2f left to spend.\n",
                        boat.getRemainingBudget());
            } // end of else
        } // end of else
    } // end of spendOnBoat method

    /**
     * write database saves the fleet to the serialized file
     *
     * @param theFleet fleet of boats
     * @param fileName name of the serialized file
     */
    private static void writeDB(Fleet theFleet, String fileName) {

        ObjectOutputStream outFile;

        // write the whole fleet as one object
        try {
            outFile = new ObjectOutputStream(new FileOutputStream(fileName));
            outFile.writeObject(theFleet);
            outFile.close();
        } catch (IOException e) {
            System.out.println("Error saving " + fileName + " : " + e.getMessage());
        } // end of try-catch
    } // end of writeDB method

} // end of FleetManagement class
