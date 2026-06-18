package app;

import java.awt.AWTError;
import java.awt.HeadlessException;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

import app.enums.DisplayMode;

public class MenuManager
{
    private static final Menu MAIN_MENU = new Menu("---Main Menu---");
    private static final Menu ADD_DATA_MENU = new Menu("--Add Data--");
    private static final Menu CHANGE_DATA_MENU = new Menu("--Change Data--");
    private static final Menu REMOVE_DATA_MENU = new Menu("--Remove Data--");
    private static final Menu DISPLAY_DATA_MENU = new Menu("--Display Data--");
    private static final Menu SHIFT_DATA_MENU = new Menu("--Shift Data--");
    private static final Menu SHIFT_STATISTICS_MENU = new Menu("-Shift Statistics-");
    private static final Scanner scanner = new Scanner(System.in);

    private final HashSet<Shift> currentShifts;
    private final WorkTracker workTracker;

    static // Main Menu
    {
        MAIN_MENU.addOption("Add data");
        MAIN_MENU.addOption("Change data");
        MAIN_MENU.addOption("Remove data");
        MAIN_MENU.addOption("Display data");
        MAIN_MENU.addOption("Manage shift data");
    }

    static // Add Menu
    {
        ADD_DATA_MENU.addOption("Add a job");
        ADD_DATA_MENU.addOption("Add a shift");
    }

    static // Change Menu
    {

    }

    static // Remove Menu
    {
        REMOVE_DATA_MENU.addOption("Delete a job");
        REMOVE_DATA_MENU.addOption("Delete a shift");
        REMOVE_DATA_MENU.addOption("Delete all jobs and shifts");
    }

    static // Display Menu
    {
        DISPLAY_DATA_MENU.addOption("Show all jobs");
        DISPLAY_DATA_MENU.addOption("Show all shifts");
        DISPLAY_DATA_MENU.addOption("Show all shifts for a job");
    }

    static // Shift Menu
    {
        SHIFT_DATA_MENU.addOption("Load shifts for a job");
        SHIFT_DATA_MENU.addOption("Load all shifts");
        SHIFT_DATA_MENU.addOption("Load specific shift");
        SHIFT_DATA_MENU.addOption("Remove shift from loaded shifts");
        SHIFT_DATA_MENU.addOption("Clear loaded shifts");
        SHIFT_DATA_MENU.addOption("Show loaded shifts");
        SHIFT_DATA_MENU.addOption("Copy loaded shift data to clipbaord");
        SHIFT_DATA_MENU.addOption("Filter loaded shifts");
        SHIFT_DATA_MENU.addOption("Get statistic from loaded shifts");
    }

    static // Shift Statistics Menu
    {
        SHIFT_STATISTICS_MENU.addOption("Show total time worked");
        SHIFT_STATISTICS_MENU.addOption("Show expected payment");
    }

    /**
     * Creates a new MenuManager. This creates a WorkTracker using the given path.
     * 
     * @param path The path of the file to manage (does not have to actually exist) (cannot be {@code null})
     * @throws IOException If an error occurrs with opening the file that exists at the given path
     * @throws NullPointerException If {@code path} is {@code null}
     */
    public MenuManager(String path) throws IOException
    {
        Objects.requireNonNull(path, "Path cannot be null");

        this.currentShifts = new HashSet<>();
        this.workTracker = new WorkTracker(path);
    }

    /**
     * Waits for the user to press enter before continuing if {@code num} is not 0.
     */
    public static void pause(int num)
    {
        System.out.println();
        if (num == 0) return;

        System.out.print("Press enter to continue...");
        scanner.nextLine();
        System.out.println();
    }

    /**
     * Runs the MenuManager allowing for the user to choose from menus.
     */
    public void run()
    {
        int choice = -1;
        while (choice != 0)
        {
            choice = MAIN_MENU.display();
            System.out.println();
            switch (choice)
            {
                case 1 -> this.addDataMenu();
                case 2 -> this.changeDataMenu();
                case 3 -> this.removeDataMenu();
                case 4 -> this.displayDataMenu();
                case 5 -> this.shiftDataMenu();
                default -> {}
            }
        }
        this.save();
    }

    /**
     * Saves the data in {@code workTracker} to the file while printing messages for success/failure.
     */
    public void save()
    {
        boolean success = this.workTracker.save();
        if (success)
            System.out.println("Data saved successfully.");
        else
            System.out.println("An error occurred while saving data. Please try again.");
    }

    /**
     * Handles the add data menu. Does not repeat.
     */
    public void addDataMenu()
    {
        int choice = ADD_DATA_MENU.display();
        switch (choice)
        {
            case 1 -> this.addJobMenu();
            case 2 -> this.addShiftMenu();
            default -> {}
        }
        this.save();
        pause(choice);
    }

    /**
     * Handles the change data menu. Does not repeat.
     */
    public void changeDataMenu()
    {
        int choice = CHANGE_DATA_MENU.display();
        switch (choice)
        {
            default -> {}
        }
        this.save();
        pause(choice);
    }

    /**
     * Handles the remove data menu. Does not repeat.
     */
    public void removeDataMenu()
    {
        int choice = REMOVE_DATA_MENU.display();
        switch (choice)
        {
            case 1 -> this.deleteJobMenu();
            case 2 -> this.deleteShiftMenu();
            case 3 -> this.deleteAllJobsAndShiftsMenu();
            default -> {}
        }
        this.save();
        pause(choice);
    }

    /**
     * Handles the display data menu. Does not repeat.
     */
    public void displayDataMenu()
    {
        int choice = DISPLAY_DATA_MENU.display();
        switch (choice)
        {
            case 1 -> this.showAllJobsMenu();
            case 2 -> this.showAllShiftsMenu();
            case 3 -> this.showShiftsForJobMenu();
            default -> {}
        }
        pause(choice);
    }

    /**
     * Handles the shift data menu and repeats until exiting.
     */
    public void shiftDataMenu()
    {
        int choice = -1;
        while (choice != 0)
        {
            choice = SHIFT_DATA_MENU.display();
            switch (choice)
            {
                case 1 -> this.loadShiftsForJobMenu();
                case 2 -> this.loadAllShiftsMenu();
                case 3 -> this.loadSpecificShiftMenu();
                case 4 -> this.removeSpecificShiftMenu();
                case 5 -> this.clearCurrentShiftsMenu();
                case 6 -> this.showCurrentShiftsMenu();
                case 7 -> this.copyToClipboardMenu();
                case 8 -> this.filterShiftsMenu();
                case 9 -> this.shiftStatisticsMenu();
                default -> {}
            }
            pause(choice);
        }
    }

    /**
     * Filters loaded shifts based off of user input (user enters a date).
     * <p>
     * The user enters a month (and a year technically) and all Shifts in loaded shifts that do not start in that month are removed from loaded shifts.
     * 
     * @return {@code true} if the filter was successfully applied, otherwise {@code false}
     */
    private boolean filterLoadedShiftsFromMonth()
    {
        System.out.print("Is the month you want to filter for this year ('y' for yes, anything else for no): ");
        boolean thisYear = scanner.nextLine().strip().equalsIgnoreCase("Y");
        int year;
        if (thisYear)
            year = LocalDateTime.now().getYear();
        else
        {
            Integer result = getNonNegativeInteger("Enter the year: ");
            if (result == null) return false;

            year = result;
        }

        Month month = null;
        while (month == null)
        {
            System.out.print("Enter the month you want to filter loaded shifts for ('!' to exit): ");
            String monthName = scanner.nextLine().strip().toUpperCase();
            if (monthName.equals("!"))
            {
                System.out.println("Exiting...");
                return false;
            }

            try
            {
                month = Month.valueOf(monthName);
            }
            catch (IllegalArgumentException e)
            {
                System.out.println("Invalid month.");
            }
        }
        final Month finalMonth = month;
        this.currentShifts.removeIf(shift -> shift.getStart().getYear() != year);
        this.currentShifts.removeIf(shift -> shift.getStart().getMonth() != finalMonth);
        System.out.println("Filter: only include shifts starting in " + month.name().charAt(0) + month.name().substring(1).toLowerCase() + " of " + year);
        return true;
    }

    /**
     * Filters loaded shifts based off of user input (user enters a date).
     * <p>
     * The user enters a date and whether they want to filter before or after the date and every Shift in loaded shifts not matching will be removed from loaded shifts.
     * 
     * @return {@code true} if a filter was successfully applied, otherwise {@code false}
     */
    private boolean filterLoadedShiftsFromDate()
    {
        System.out.print("Do you want to filter shifts (only include) starting after a date inclusive ('a') or before a date inclusive ('b') (anything else to exit): ");
        String choice = scanner.nextLine().strip();
        boolean filterAfter;
        if (choice.equalsIgnoreCase("a")) filterAfter = true;
        else if (choice.equalsIgnoreCase("b")) filterAfter = false;
        else
        {
            System.out.println("Exiting...");
            return false;
        }

        String directionString = filterAfter ? "after" : "before";
        LocalDate date = getDateFromDateString("date you want to filter loaded shifts " + directionString);
        if (date == null) return false;

        LocalDateTime finalDateTime;
        System.out.print("Do you want to specify a time ('y' for yes, anything else for no): ");
        boolean specifyingTime = scanner.nextLine().strip().equalsIgnoreCase("y");
        if (!specifyingTime)
            finalDateTime = date.atTime(0, 0);
        else
        {
            LocalTime time = getTime("time you want to filter loaded shifts " + directionString);
            if (time == null) return false;

            finalDateTime = date.atTime(time);
        }

        if (filterAfter)
        {
            this.currentShifts.removeIf(shift -> shift.getStart().isBefore(finalDateTime));
            System.out.println("Filter: only include shifts starting after and including " + finalDateTime.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy 'at' h:mm a")));
        }
        else
        {
            this.currentShifts.removeIf(shift -> shift.getStart().isAfter(finalDateTime));
            System.out.println("Filter: only include shifts starting before and including " + finalDateTime.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy 'at' h:mm a")));
        }
        return true;
    }

    /**
     * Handles filtering loaded shifts. Does not repeat.
     */
    public void filterShiftsMenu()
    {
        if (this.currentShifts.isEmpty())
        {
            System.out.println("There are currently no loaded shifts. Have you tried loading shifts or changing your filter?");
            return;
        }

        System.out.print("Do you want to filter by a specific month ('m') or before/after a specific date (anything else): ");
        boolean filterByMonth = scanner.nextLine().strip().equalsIgnoreCase("m");
        int originalSize = this.currentShifts.size();
        boolean success;
        if (filterByMonth) success = filterLoadedShiftsFromMonth();
        else success = filterLoadedShiftsFromDate();
        if (!success) return;

        int newSize = this.currentShifts.size();
        int change = Math.abs(newSize - originalSize);
        System.out.print(change + " shift");
        if (change != 1) System.out.print("s were");
        else System.out.print(" was");
        System.out.println(" filtered out based on your filter.");
    }

    /**
     * Handles the copy to clipboard menu. Does not repeat.
     * <p>
     * Copies loaded shift data to paste into an excel sheet. It assumes the first column is the shift date and the second column is the hours worked.
     * <p>
     * Eg.
     * Session Date,Hours
     * <p>
     * March 15,2
     * <p>
     * September 1,5.5
     */
    public void copyToClipboardMenu()
    {
        if (this.currentShifts.isEmpty())
        {
            System.out.println("There are currently no loaded shifts. Have you tried loading shifts or changing your filter?");
            return;
        }

        List<Shift> sortedShifts = new ArrayList<>(this.currentShifts);
        sortedShifts.sort(Comparator.comparing(Shift::getStart));
        StringBuilder sb = new StringBuilder();
        for (Shift shift : sortedShifts)
        {
            LocalDateTime start = shift.getStart();
            if (shift.getName().equalsIgnoreCase("Practice"))
                sb.append("Practice");
            else
                sb.append("Game");
            sb.append("\t");
            sb.append(start.getMonth().name());
            sb.append(" ");
            sb.append(start.getDayOfMonth());
            sb.append("\t");
            Duration duration = shift.getDuration();
            double durationInHours = duration.toSeconds() / 3600d;
            sb.append(String.format("%.2f", durationInHours));
            sb.append("\n");
        }
        String copyString = sb.toString();
        StringSelection selection = new StringSelection(copyString);
        try
        {
            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            clipboard.setContents(selection, null);
            System.out.println("Data copied successfully.");
        }
        catch (AWTError | HeadlessException | IllegalStateException e)
        {
            System.out.println("An error occurred and the data was not copied.");
        }
    }

    /**
     * Handles the shift statistics menu. Does not repeat.
     */
    public void shiftStatisticsMenu()
    {
        int choice = SHIFT_STATISTICS_MENU.display();
        switch (choice)
        {
            case 1 -> this.showTotalTimeWorkedMenu();
            case 2 -> this.showExpectedPaymentMenu();
            default -> {}
        }
    }

    /**
     * Sorts the current shifts and returns it as a list.
     * 
     * @return The {@code List} sorted with all shifts of the same job together.
     */
    private List<Shift> getSortedShifts()
    {
        List<Shift> shifts = new ArrayList<>(this.currentShifts);
        shifts.sort(Comparator.comparing((Shift s) -> s.getJob().hashCode()).thenComparing((Shift s) -> s.hashCode()));
        return shifts;
    }

    /**
     * Gets a list of the names of each job in the list of jobs.
     * 
     * @param jobs The {@code List} of jobs (cannot be {@code null})
     * @return A {@Code List} of {@code String}s with the names of each {@Code Job}
     * @throws NullPointerException If {@code jobs} is {@code null}
     */
    private static List<String> getJobNames(List<Job> jobs)
    {
        Objects.requireNonNull(jobs, "Jobs cannot be null");

        List<String> jobNames = new ArrayList<>();
        for (Job job : jobs)
        {
            jobNames.add(job.getName());
        }
        return jobNames;
    }

    /**
     * Adds a job.
     */
    private void addJobMenu()
    {
        Job job = null;
        boolean jobExists = true;
        while (job == null || jobExists)
        {
            System.out.print("Enter the name of the job (enter '!' to exit): ");
            String name = scanner.nextLine().strip();
            if (name.equals("!"))
            {
                System.out.println("Exiting...");
                return;
            }
            else if (name.isBlank())
            {
                System.out.println("Cannot have a blank name for a job...");
                continue;
            }
            
            job = new Job(name);
            jobExists = workTracker.jobExists(name);
            if (jobExists) System.out.println("That job already exists!");
        }
        double wage = -2;
        while (wage < 0 && wage != -1)
        {
            System.out.print("Enter the hourly wage for the job in dollars (enter -1 if unknown or '!' to exit): ");
            if (scanner.hasNextDouble())
            {
                wage = scanner.nextDouble();
                scanner.nextLine();
                if (wage < 0 && wage != -1)
                {
                    System.out.println("Invalid amount! Can't be negative.");
                }
            }
            else
            {
                if (scanner.nextLine().strip().equals("!"))
                {
                    System.out.println("Exiting...");
                    return;
                }

                System.out.println("That is not a number!");
            }
        }
        if (wage != -1) job.updateHourlyWage(wage);

        boolean success = workTracker.addJob(job);
        if (success)
            System.out.println("Successfully added job " + job.getName() + ".");
        else
            System.out.println("An error occurred and the job was not added. Try again.");
    }

    /**
     * Gets the hours, minutes, and seconds in 24-hour time of a time based on the parts of a time formatted as 'xx:yy:zz' and if it is am or pm.
     * <p>
     * Displays error messages if the time could not be converted into hours, minutes, and seconds
     * 
     * @param parts Each part of the time and can be length 2 or 3 if seconds are not included (should not be {@code null})
     * @param isPm Determines if the time is in the afternoon or not
     * @return A Integer list containing the hours (0-23), minutes (0-59), and seconds (0-59) of the time if the parts could be converted, otherwise {@code null}
     */
    private static Integer[] getHoursMinutesSecondsFromTimeParts(String[] parts, boolean isPm)
    {
        if (!Utility.isIntegerAtLeast(parts[0], 0))
        {
            System.out.println("Invalid time. The hours part is not a valid number.");
            return null;
        }
        int hours = Integer.parseInt(parts[0]);
        if (hours == 0)
        {
            System.out.println("Invalid time. Hours cannot be 0.");
            return null;
        }
        // Convert to 24 hour time
        if (hours == 12 && !isPm) hours = 0;
        else if (hours < 12 && isPm) hours += 12;

        if (!Utility.isIntegerAtLeast(parts[1], 0))
        {
            System.out.println("Invalid time. The minutes part is not a valid number.");
            return null;
        }
        int minutes = Integer.parseInt(parts[1]);
        if (minutes < 0 || minutes >= 60)
        {
            System.out.println("Invalid time. Minutes part must be between 0 and 59.");
            return null;
        }

        int seconds = 0;
        if (parts.length == 3)
        {
            if (!Utility.isIntegerAtLeast(parts[2], 0))
            {
                System.out.println("Invalid time. Seconds part is not a valid number.");
                return null;
            }
            seconds = Integer.parseInt(parts[2]);
            if (seconds < 0 || seconds >= 60)
            {
                System.out.println("Invalid time. Seconds part must be between 0 and 59.");
                return null;
            }
        }
        return new Integer[]{hours, minutes, seconds};
    }

    /**
     * Gets a LocalTime from user input.
     * 
     * @param name The name shown when prompting the user (cannot be {@code null})
     * @return The {@code LocalTime} if the user didn't exit, otherwise {@code null} because the user exited
     * @throws NullPointerException if {@code name} is {@code null}
     */
    private static LocalTime getTime(String name)
    {
        Objects.requireNonNull(name, "Name cannot be null");

        LocalTime time = null;
        while (time == null)
        {
            System.out.print("Enter the " + name + " in the format 'xx:xx am/pm' Eg. 10:15 pm or even 8:00:20 am (can include seconds) ('!' to exit): ");
            String result = scanner.nextLine().strip();
            if (result.equals("!"))
            {
                System.out.println("Exiting...");
                return null;
            }

            String[] sections = result.split(" ");
            if (sections.length != 2)
            {
                System.out.println("Invalid time. Must have a time and am/pm section only.");
                continue;
            }

            if (!sections[1].equalsIgnoreCase("am") && !sections[1].equalsIgnoreCase("pm"))
            {
                System.out.println("Invalid time. Must say am/pm.");
                continue;
            }

            boolean isPm = sections[1].equalsIgnoreCase("pm");
            String[] timeParts = sections[0].split(":");
            if (timeParts.length != 2 && timeParts.length != 3)
            {
                System.out.println("Invalid time. The hour/minute/second part is formatted incorrectly.");
                continue;
            }

            Integer[] numbers = getHoursMinutesSecondsFromTimeParts(timeParts, isPm);
            if (numbers == null) continue;

            time = LocalTime.of(numbers[0], numbers[1], numbers[2]);
        }
        return time;
    }

    /**
     * Gets a date from user input based on the number of days ago the date was.
     * 
     * @param name The name shown when prompting the user (cannot be {@code null})
     * @return The {@code LocalDate} if the user didn't exit, otherwise {@code null} because the user exited
     * @throws NullPointerException if {@code name} is {@code null}
     */
    private static LocalDate getDateFromDaysAgo(String name)
    {
        Objects.requireNonNull(name, "Name cannot be null");

        LocalDate date = null;
        int daysAgo = -1;
        while (daysAgo < 0)
        {
            System.out.print("Enter the number of days ago the " + name + " was (0 for today, '!' to exit): ");
            String daysAgoString = scanner.nextLine().strip();
            if (daysAgoString.equals("!"))
            {
                System.out.println("Exiting...");
                return null;
            }

            if (!Utility.isIntegerAtLeast(daysAgoString, 0))
            {
                System.out.println("Invalid choice. Must be an integer greater than or equal to 0.");
                continue;
            }

            daysAgo = Integer.parseInt(daysAgoString);
            date = LocalDate.now().minusDays(daysAgo);
            System.out.println("Date: " + date.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")));
            System.out.print("Is this correct? ('y' for yes, anything else for no): ");
            if (!scanner.nextLine().strip().equalsIgnoreCase("Y")) daysAgo = -1;
        }

        return date;
    }

    /**
     * Gets a date from user input based on the user-provided string formatted as a date.
     * 
     * @param name The name shown when prompting the user (cannot be {@code null})
     * @return The {@code LocalDate} if the user didn't exit, otherwise {@code null} because the user exited
     * @throws NullPointerException if {@code name} is {@code null}
     */
    private static LocalDate getDateFromDateString(String name)
    {
        Objects.requireNonNull(name, "Name cannot be null");

        LocalDate date = null;
        while (date == null)
        {
            System.out.print("Enter the " + name + " in the format 'yyyy-mm-dd' Eg. 2020-05-15 for May 15, 2020 ('!' to exit): ");
            String result = scanner.nextLine().strip();
            if (result.equals("!"))
            {
                System.out.println("Exiting...");
                return null;
            }

            try
            {
                date = LocalDate.parse(result, DateTimeFormatter.ISO_LOCAL_DATE);
                System.out.println("Date: " + date.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy")));
                System.out.print("Is this correct? ('y' for yes, anything else for no): ");
                if (!scanner.nextLine().strip().equalsIgnoreCase("Y")) date = null;
            }
            catch (DateTimeParseException d)
            {
                System.out.println("Invalid date");
            }
        }
        return date;
    }

    /**
     * Gets a LocalDate from user input.
     * 
     * @param name The name shown when prompting the user
     * @return The {@code LocalDate} if the user didn't exit, otherwise {@code null} because the user exited
     * @throws NullPointerException if {@code name} is {@code null}
     */
    private static LocalDate getDate(String name)
    {
        Objects.requireNonNull(name, "Name cannot be null");

        System.out.print("Was the " + name + " recent (you know the number of days since the " + name + ")? ('y' for yes, '!' to exit, anything else no): ");
        String choice = scanner.nextLine().strip();
        if (choice.equals("!"))
        {
            System.out.println("Exiting...");
            return null;
        }

        if (choice.equalsIgnoreCase("Y"))
            return getDateFromDaysAgo(name);
        else
            return getDateFromDateString(name);
    }

    /**
     * Gets a non negative integer from the user and reprompts until the number is valid, or the user types '!'.
     * 
     * @param message The message to display to the user when prompting for the number (must not be {@code null})
     * @return The non negative integer from the user if the user didn't exit, otherwise {@code null} because the user exited
     */
    private static Integer getNonNegativeInteger(String message)
    {
        Integer num = -1;
        while (num < 0)
        {
            System.out.print(message);
            String numString = scanner.nextLine().strip();
            if (numString.equals("!"))
            {
                System.out.println("Exiting...");
                return null;
            }

            if (numString.isBlank())
            {
                num = 0;
                continue;
            }

            if (!Utility.isIntegerAtLeast(numString, 0))
            {
                System.out.println("Invalid option. Must be an integer greater than or equal to 0.");
                continue;
            }

            num = Integer.valueOf(numString);
        }
        return num;
    }

    /**
     * Gets the positive integer sitting right before a letter in a String.
     * <p>
     * Eg. If the fullString was "21b 56d 9247h" and letter was 'd', the Integer 56 would be returned. This would also work if fullString did not have spaces.
     * <p>
     * Eg 2. If the fullString was "21b 56d 9247h" and letter was 'e', {@code null} would be returned. {@code null} will also be returned if there is no valid number before the letter.
     * 
     * @param fullString The String to search through (cannot be {@code null})
     * @param letter The letter to get the integer before it (does not have to exist in {@code fullString})
     * @return The Integer that is right before the letter {@code letter} in {@code fullString}. Will be {@code null} if {@code letter} is not in {@code fullString} or there is no positive integer before {@code letter} in {@code fullString}
     * @throws NullPointerException If {@code fullString} is {@code null}
     */
    private static Integer getIntegerBeforeLetterInString(String fullString, char letter)
    {
        Objects.requireNonNull(fullString, "FullString cannot be null");

        int letterIndex = fullString.indexOf(letter);
        if (letterIndex == -1) return null;

        int integerStartIndex = letterIndex;
        while (integerStartIndex > 0 && Character.isDigit(fullString.charAt(integerStartIndex - 1)))
            integerStartIndex--;

        String integerString = fullString.substring(integerStartIndex, letterIndex);
        if (!Utility.isInteger(integerString)) return null;

        return Integer.valueOf(integerString);
    }

    /**
     * Parses a String representing a manual duration. Manual duration is specified because Durations are formatted differently.
     * <p>
     * Manual duration Strings should be in the format 'xd xh xm xs' where x is any non-negative integer, d represents days, h represents hours, m represnts minutes, and s represents seconds. Not every part must be included.
     * Parts not included are treated as 0.
     * 
     * @param durationString The String representing a manual duration
     * @return The {@code Duration} represented by the durationString (will never be {@code null})
     * @throws NullPointerException If {@code durationString} is {@code null}
     */
    private static Duration parseManualDuration(String durationString)
    {
        Objects.requireNonNull(durationString);

        Integer days = getIntegerBeforeLetterInString(durationString, 'd');
        if (days == null) days = 0;

        Integer hours = getIntegerBeforeLetterInString(durationString, 'h');
        if (hours == null) hours = 0;

        Integer minutes = getIntegerBeforeLetterInString(durationString, 'm');
        if (minutes == null) minutes = 0;

        Integer seconds = getIntegerBeforeLetterInString(durationString, 's');
        if (seconds == null) seconds = 0;

        long totalSeconds = days * 86400l + hours * 3600l + minutes * 60l + seconds;
        Duration duration = Duration.ofSeconds(totalSeconds);
        return duration;
    }

    /**
     * Gets a duration from user input.
     * 
     * @param name The name shown when prompting the user
     * @return The {@code Duration} if the user didn't exit, otherwise {@code null} because the user exited
     * @throws NullPointerException if {@code name} is {@code null}
     */
    private static Duration getDuration(String name)
    {
        Objects.requireNonNull(name, "Name cannot be null");

        Duration duration = null;
        System.out.println("The duration should be in the following format: 'xd xh xm xs' where x is any non-negative integer, d represents days, h represents hours, m represnts minutes, and s represents seconds. You do not have to include every part.");
        while (duration == null)
        {
            System.out.print("Enter the duration the " + name + " was ('!' to exit): ");
            String durationString = scanner.nextLine().strip();
            duration = parseManualDuration(durationString);

            System.out.print("The duration is " + Utility.formatDuration(duration) + " long. Are you sure this is what you want? ('y' for yes, anything else for no): ");
            if (!scanner.nextLine().strip().equalsIgnoreCase("Y")) duration = null;
        }
        return duration;
    }

    /**
     * Gets the valid Job object that exists in the tracked jobs from user input.
     * 
     * @param message The message displayed the the user when prompting (must not be {@code null})
     * @return The {@code Job} if the user didn't exit, otherwise {@code null} because the user exited
     */
    private Job getValidJob(String message)
    {
        List<String> jobNames = getJobNames(workTracker.getJobs());

        Job matchingJob = null;
        boolean jobExists = false;
        while (matchingJob == null || !jobExists)
        {
            System.out.println(message + ". You can enter the first few letters in the job name as long as it is unique ('!' to exit)");
            System.out.println("Valid jobs: " + jobNames);
            String name = scanner.nextLine().strip();
            if (name.equals("!"))
            {
                System.out.println("Exiting...");
                return null;
            }

            jobExists = workTracker.jobExists(name);
            if (!jobExists)
                System.out.println("Invalid job! That was not an option.");
            else
                matchingJob = workTracker.getMatchingJob(name);
        }
        System.out.println("Chosen: " + matchingJob.getName());
        return matchingJob;
    }

    /**
     * Adds a shift for a job based on user input.
     */
    private void addShiftMenu()
    {
        List<Job> jobs = workTracker.getJobs();
        if (jobs.isEmpty())
        {
            System.out.println("No jobs exist. Have you tried adding a job?");
            return;
        } 

        Job matchingJob = this.getValidJob("Enter the job this shift is for");
        if (matchingJob == null) return;

        if (matchingJob.getCurrentHourlyWage() < 0)
        {
            System.out.println("This job (" + matchingJob.getName() + ") has an unknown hourly wage! Specify this before creating a shift.");
            return;
        }

        LocalDate startDate = getDate("start date");
        if (startDate == null) return;

        LocalTime startTime = getTime("start time");
        if (startTime == null) return;

        LocalDateTime start = LocalDateTime.of(startDate, startTime);
        Duration duration = getDuration("shift");
        if (duration == null) return;

        System.out.print("This shift is from " + start.format(Shift.DEFAULT_DATETIME_FORMAT) + " to " + start.plus(duration).format(Shift.DEFAULT_DATETIME_FORMAT) + " Is this correct? ('y' for yes, anything else for no): ");
        if (!scanner.nextLine().strip().equalsIgnoreCase("Y"))
        {
            System.out.println("Exiting...");
            return;
        }

        System.out.print("Do you want to name the shift or use a default name ('y' for name, anything else for default): ");
        if (scanner.nextLine().strip().equalsIgnoreCase("Y"))
        {
            System.out.print("Enter the name ('!' to exit): ");
            String name = scanner.nextLine().strip();
            if (name.equals("!"))
            {
                System.out.println("Exiting...");
                return;
            }

            Shift shift = new Shift(name, matchingJob, start, duration);
            boolean success = this.workTracker.addShift(shift);
            if (success)
                System.out.println("Shift: " + shift.getName() + " added successfully.");
            else
                System.out.println("An error occurred and the shift was not added successfully.");
        }
        else
        {
            Shift shift = new Shift(matchingJob, start, duration);
            boolean success = this.workTracker.addShift(shift);
            if (success)
                System.out.println("Shift: " + shift.getName() + " added successfully.");
            else
                System.out.println("An error occurred and the shift was not added successfully.");
        }
    }

    /**
     * Deletes a job (and all associated shifts) based on user input.
     */
    private void deleteJobMenu()
    {
        if (this.workTracker.getJobs().isEmpty())
        {
            System.out.println("There are no jobs to delete.");
            return;
        }

        Job matchingJob = this.getValidJob("Enter the name of the job you want to delete");
        if (matchingJob == null) return;

        List<Shift> jobShifts = this.workTracker.getShifts(matchingJob.getName());
        if (jobShifts == null) return;

        int size = jobShifts.size();
        if (jobShifts.isEmpty()) System.out.print("There are no shifts");
        else if (size == 1) System.out.print("There is 1 shift");
        else System.out.print("There are " + size + " shifts");
        System.out.print(" associated with the selected job. Are you sure you want to delete this job and all associated shifts ('yes' for yes, anything else for no): ");
        if (!scanner.nextLine().strip().equalsIgnoreCase("Yes"))
        {
            System.out.println("Exiting...");
            return;
        }

        boolean success = this.workTracker.deleteJob(matchingJob.getName());
        if (success)
        {
            System.out.print("Job: " + matchingJob.getName() + " successfully removed. The job's " + size + " associated shift");
            if (size != 1) System.out.println("s have also been removed.");
            else System.out.println(" has also been removed.");

            if (!jobShifts.isEmpty())
            {
                int removedCount = 0;
                for (Shift shift : jobShifts)
                    if (this.currentShifts.remove(shift))
                        removedCount++;
                if (removedCount != 1) System.out.print(removedCount + " shifts were");
                else System.out.print("1 shift was");
                System.out.println(" also removed from loaded shifts.");
            }
        }
        else
            System.out.println("An error occurred and the job was not deleted. Please try again.");
    }

    /**
     * Deletes a shift based on usre input.
     */
    private void deleteShiftMenu()
    {
        List<Shift> allShifts = this.workTracker.getAllShifts();
        if (allShifts.isEmpty())
        {
            System.out.println("There are not shifts to delete.");
            return;
        }

        System.out.print("Do you know the name of the shift? ('y' for yes, '!' to exit, anything else for no): ");
        String result = scanner.nextLine().strip();
        if (result.equals("!"))
        {
            System.out.println("Exiting...");
            return;
        }

        Shift shift;
        if (result.equalsIgnoreCase("Y"))
            shift = getShiftByNameFromUser(this.workTracker.getAllShifts());
        else
            shift = this.selectShift();
        if (shift == null) return;

        System.out.print("You selected shift: " + shift.display(DisplayMode.Times) + " Are you sure you want to delete this shift ('yes' for yes, anything else for no): ");
        if (!scanner.nextLine().strip().equalsIgnoreCase("Yes"))
        {
            System.out.println("Exiting...");
            return;
        }

        boolean success = this.workTracker.deleteShift(shift);
        if (success)
        {
            System.out.println("Shift: " + shift.display(DisplayMode.Times) + " successfully deleted.");
            boolean removedFromLoadedShifts = this.currentShifts.remove(shift);
            if (removedFromLoadedShifts) System.out.println("The shift was also in loaded shifts, so it was removed from there too.");
        }
        else
            System.out.println("An error occurred deleting the shift and it was not deleted. Please try again.");
    }

    /**
     * Deletes all jobs and shifts based on user input.
     */
    private void deleteAllJobsAndShiftsMenu()
    {
        int jobCount = this.workTracker.getJobs().size();
        int shiftCount = this.workTracker.getAllShifts().size();
        System.out.print("Are you sure you want to delete everything? ");
        if (jobCount == 1) System.out.print("There is 1 job and ");
        else System.out.print("There are " + jobCount + " jobs and ");
        if (shiftCount == 1) System.out.print("1 shift ");
        else System.out.print(shiftCount + " shifts ");
        System.out.print("which will all be deleted ('yes' for yes, anything else for no): ");
        if (!scanner.nextLine().strip().equalsIgnoreCase("Yes"))
        {
            System.out.println("Exiting...");
            return;
        }

        String required = "I am sure I want to delete everything and I know it cannot be undone.";
        System.out.println("Enter the following (exactly) to delete everything: " + required);
        if (!scanner.nextLine().strip().equals(required))
        {
            System.out.println("You did not enter the exact string. Exiting...");
            return;
        }

        this.workTracker.reset();
        this.currentShifts.clear();
        System.out.println("All jobs and shifts have now been deleted.");
    }

    /**
     * Shows all the tracked jobs.
     */
    private void showAllJobsMenu()
    {
        List<Job> jobs = workTracker.getJobs();
        if (jobs.isEmpty())
        {
            System.out.println("No jobs exist. Have you tried adding a job?");
            return;
        }

        System.out.println(jobs);
    }

    /**
     * Shows all the shifts that have been recorded.
     */
    private void showAllShiftsMenu()
    {
        List<Shift> allShifts = this.workTracker.getAllShifts();
        if (allShifts.isEmpty())
        {
            System.out.println("You have not crated any shifts. Have you tried adding a shift?");
            return;
        }

        int size = allShifts.size();
        if (size == 1) System.out.println("Here is the only shift:");
        else System.out.println("Here are the " + size + " shifts:");
        for (Shift shift : allShifts)
        {
            System.out.println(shift.display(DisplayMode.Times));
        }
    }

    /**
     * Shows all the shifts that have been recorded.
     */
    private void showShiftsForJobMenu()
    {
        if (this.workTracker.getJobs().isEmpty())
        {
            System.out.println("There are no jobs to get shifts from. Have you tried adding a job?");
            return;
        }

        Job validJob = this.getValidJob("Enter the job to show shifts from");
        if (validJob == null) return;

        List<Shift> shifts = this.workTracker.getShifts(validJob.getName());
        if (shifts.isEmpty())
        {
            System.out.println("The job (" + validJob.getName() + ") does not have any shifts. Have you tried adding a shift?");
            return;
        }

        int size = shifts.size();
        if (size == 1) System.out.println("Here is the only shift:");
        else System.out.println("Here are the " + size + " shifts:");
        for (Shift shift : shifts)
        {
            System.out.println(shift.display(DisplayMode.Times));
        }
    }

    /**
     * Shows the currently tracked shifts.
     */
    private void showCurrentShiftsMenu()
    {
        if (this.currentShifts.isEmpty())
        {
            System.out.println("There are currently no loaded shifts. Have you tried loading shifts or changing your filter?");
            return;
        }

        int size = this.currentShifts.size();
        if (size == 1) System.out.println("Here is the only shift:");
        else System.out.println("Here are the " + size + " shifts:");
        for (Shift shift : this.getSortedShifts())
        {
            System.out.println(shift.display(DisplayMode.Times));
        }
    }

    /**
     * Clears the currently tracked shifts.
     */
    private void clearCurrentShiftsMenu()
    {
        int elementsCleared = this.currentShifts.size();
        this.currentShifts.clear();
        System.out.print("Cleared " + elementsCleared + " element");
        if (elementsCleared != 1) System.out.print("s");
        System.out.println(" from current shifts.");
    }

    /**
     * Loads the shifts for a job into the currently tracked shifts.
     */
    private void loadShiftsForJobMenu()
    {
        if (this.workTracker.getJobs().isEmpty())
        {
            System.out.println("There are no jobs to get shifts from. Have you tried adding a job?");
            return;
        }

        Job validJob = this.getValidJob("Enter the job to get shifts from");
        if (validJob == null) return;

        int currentSize = this.currentShifts.size();
        List<Shift> shifts = this.workTracker.getShifts(validJob.getName());
        this.currentShifts.addAll(shifts);
        int newSize = this.currentShifts.size();
        int newElements = newSize - currentSize;
        System.out.print(newElements + " new element");
        if (newElements == 1) System.out.print(" was");
        else System.out.print("s were");
        System.out.println(" added to current shifts.");
    }

    /**
     * Loads all the shifts into the currently tracked shifts.
     */
    private void loadAllShiftsMenu()
    {
        int currentSize = this.currentShifts.size();
        List<Shift> allShifts = this.workTracker.getAllShifts();
        if (allShifts.isEmpty())
        {
            System.out.println("You have not crated any shifts. Have you tried adding a shift?");
            return;
        }

        this.currentShifts.addAll(allShifts);
        int newSize = this.currentShifts.size();
        int newElements = newSize - currentSize;
        System.out.print(newElements + " new element");
        if (newElements == 1) System.out.print(" was");
        else System.out.print("s were");
        System.out.println(" added to current shifts.");
    }

    /**
     * Gets a shift from the given options from user input as the user selects a shift by name.
     * 
     * @param shiftOptions The shifts that can be chosen by the user (cannot be {@code null})
     * @return The user's chosen {@code Shift} if the user didn't exit, otherwsie {@code null} because the user exited
     * @throws NullPointerException If {@code shiftOptions} is {@code null}
     */
    private static Shift getShiftByNameFromUser(List<Shift> shiftOptions)
    {
        Objects.requireNonNull(shiftOptions, "Shift options cannot be null");

        Shift shift = null;
        while (shift == null)
        {
            System.out.print("Enter the name of the shift ('!' to exit): ");
            String shiftName = scanner.nextLine().strip();
            if (shiftName.isBlank())
            {
                System.out.println("Shifts cannot have a blank name!");
                continue;
            }
            else if (shiftName.equals("!"))
            {
                System.out.println("Exiting...");
                return null;
            }

            List<Shift> possibleShifts = Shift.getShiftsWithName(shiftOptions, shiftName);
            if (possibleShifts.isEmpty())
                System.out.println("No shifts exit with that name " + shiftName + "!");
            else if (possibleShifts.size() == 1)
                shift = possibleShifts.get(0);
            else
            {
                System.out.println("There are multiple shifts with that name. Please select the one you want to add.");
                Menu shiftMenu = new Menu("Shifts:");
                for (Shift possibleshift : possibleShifts)
                    shiftMenu.addOption(possibleshift.display(DisplayMode.Times));
                int choice = shiftMenu.display();
                if (choice == 0)
                {
                    System.out.println("Exiting...");
                    return null;
                }

                shift = possibleShifts.get(choice - 1);
            }
        }
        return shift;
    }

    /**
     * Prompts the user to select a shift either from all shifts or shifts for a certain job based on their choice and returns the selected shift.
     * 
     * @return The user selected {@code Shift} if the user didn't exit, otherwise {@code null} because the user exited
     */
    private Shift selectShift()
    {
        System.out.print("Do you want to select a shift from a specific job, or from all shifts? ('y' for from a specific job, '!' to exit, anything else for from all shifts): ");
        String result = scanner.nextLine().strip();
        if (result.equals("!"))
        {
            System.out.println("Exiting...");
            return null;
        }

        List<Shift> shiftOptions;
        if (result.equalsIgnoreCase("Y"))
        {
            Job job = getValidJob("Enter the job to get shifts from");
            if (job == null) return null;

            shiftOptions = this.workTracker.getShifts(job.getName());
            if (shiftOptions.isEmpty())
            {
                System.out.println("There are no shifts for that job. Exiting...");
                return null;
            }
        }
        else
            shiftOptions = this.workTracker.getAllShifts();

        Menu shiftMenu = new Menu("Shifts:");
        for (Shift shiftOption : shiftOptions)
            shiftMenu.addOption(shiftOption.display(DisplayMode.Times));
        System.out.println("--Choose a shift--");
        int choice = shiftMenu.display();
        if (choice == 0)
        {
            System.out.println("Exiting...");
            return null;
        }

        return shiftOptions.get(choice - 1);
    }

    /**
     * Loads a user selected shift into the loaded shifts.
     */
    private void loadSpecificShiftMenu()
    {
        List<Shift> allShifts = this.workTracker.getAllShifts();
        if (allShifts.isEmpty())
        {
            System.out.println("You have not crated any shifts. Have you tried adding a shift?");
            return;
        }

        System.out.print("Do you know the name of the shift? ('y' for yes, '!' to exit, anything else for no): ");
        String result = scanner.nextLine().strip();
        if (result.equals("!"))
        {
            System.out.println("Exiting...");
            return;
        }

        Shift shift;
        if (result.equalsIgnoreCase("Y"))
            shift = getShiftByNameFromUser(this.workTracker.getAllShifts());
        else
            shift = this.selectShift();
        if (shift == null) return;

        boolean newAdded = this.currentShifts.add(shift);
        if (newAdded)
            System.out.println("Shift: " + shift.display(DisplayMode.Times) + " successfully added to loaded shifts.");
        else
            System.out.println("Shift: " + shift.display(DisplayMode.Times) + " is already in loaded shifts.");
    }

    /**
     * Removes a shift selected by the user from loaded shifts.
     */
    private void removeSpecificShiftMenu()
    {
        if (this.currentShifts.isEmpty())
        {
            System.out.println("There are no loaded shifts. There's nothing to remove!");
            return;
        }

        List<Shift> sortedLoadedShifts = this.getSortedShifts();
        Menu loadedShiftMenu = new Menu("Loaded shifts:");
        for (Shift loadedShift : sortedLoadedShifts)
            loadedShiftMenu.addOption(loadedShift.display(DisplayMode.Times));

        Shift shiftBeingRemoved = null;
        while (shiftBeingRemoved == null)
        {
            int choice = loadedShiftMenu.display();
            if (choice == 0)
            {
                System.out.println("Exiting...");
                return;
            }

            shiftBeingRemoved = sortedLoadedShifts.get(choice - 1);
            System.out.print("You selected shift: " + shiftBeingRemoved.display(DisplayMode.Times) + " Is this correct? ('y' for yes, '!' to exit, anything else for no): ");
            String result = scanner.nextLine().strip();
            if (result.equals("!"))
            {
                System.out.println("Exiting...");
                return;
            }

            if (!result.equalsIgnoreCase("Y")) shiftBeingRemoved = null;
        }

        boolean success = this.currentShifts.remove(shiftBeingRemoved);
        if (success)
            System.out.println("Shift: " + shiftBeingRemoved.display(DisplayMode.Times) + " successfully removed.");
        else
            System.out.println("An error occurred removing shift: " + shiftBeingRemoved.display(DisplayMode.Times) + " and it was not removed. Please try again.");
    }

    /**
     * Shows the total time worked for the currently tracked shifts.
     */
    private void showTotalTimeWorkedMenu()
    {
        if (this.currentShifts.isEmpty())
        {
            System.out.println("There are currently no loaded shifts. Have you tried loading shifts or changing your filter?");
            return;
        }

        int size = this.currentShifts.size();
        Duration totalDuration = Shift.getTotalDuration(this.currentShifts);
        System.out.println("Total time worked for " + size + " loaded shifts: " + Utility.formatDuration(totalDuration));
    }

    /**
     * Shows the total expected pay from all the currently traked shifts.
     */
    private void showExpectedPaymentMenu()
    {
        if (this.currentShifts.isEmpty())
        {
            System.out.println("There are currently no loaded shifts. Have you tried loading shifts or changing your filter?");
            return;
        }

        int size = this.currentShifts.size();
        double expectedPay = Shift.getTotalPay(this.currentShifts);
        System.out.println("Expected payment total across all " + size + " loaded shifts: " + Utility.formatPay(expectedPay));
    }

}