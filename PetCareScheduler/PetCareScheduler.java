import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * Console-based Pet Care Scheduler
 * - Persists data to pets.dat via Java serialization
 * - Register pets, schedule appointments, display records, generate reports
 */
public class PetCareScheduler {
    private static final String DATA_FILE = "pets.dat";
    private static Map<String, Pet> pets = new HashMap<>(); // key = petId
    private static final Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"); // user format
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static void main(String[] args) {
        loadData(); // private method per requirements

        boolean running = true;
        while (running) {
            System.out.println("\n--- Paws & Whiskers: Pet Care Scheduler ---");
            System.out.println("1. Register a pet");
            System.out.println("2. Schedule an appointment");
            System.out.println("3. Display records");
            System.out.println("4. Generate reports");
            System.out.println("5. Save data");
            System.out.println("6. Exit");
            System.out.print("Choose an option (1-6): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    registerPetInteractive();
                    break;
                case "2":
                    scheduleAppointmentInteractive();
                    break;
                case "3":
                    displayRecordsMenu();
                    break;
                case "4":
                    generateReportsMenu();
                    break;
                case "5":
                    saveData();
                    break;
                case "6":
                    saveData();
                    System.out.println("Exiting. Data saved. Bye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please choose 1-6.");
            }
        }
    }

    // -------------------- Persistence --------------------

    /**
     * Load any existing data from file. Private as requested.
     */
    @SuppressWarnings("unchecked")
    private static void loadData() {
        File f = new File(DATA_FILE);
        if (!f.exists()) {
            System.out.println("No saved data found. Starting fresh.");
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            Object obj = ois.readObject();
            if (obj instanceof HashMap) {
                pets = (HashMap<String, Pet>) obj;
                System.out.println("Loaded " + pets.size() + " pet(s) from " + DATA_FILE + ".");
            } else {
                System.out.println("Data file found but format unrecognized. Starting with empty data.");
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Failed to load saved data: " + e.getMessage());
        }
    }

    /**
     * Save data to file (pets map).
     */
    @SuppressWarnings("unchecked")
    private static void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(new HashMap<>(pets));
            System.out.println("Saved " + pets.size() + " pet(s) to " + DATA_FILE + ".");
        } catch (IOException e) {
            System.out.println("Error while saving data: " + e.getMessage());
        }
    }

    // -------------------- Interactive features --------------------

    private static void registerPetInteractive() {
        try {
            System.out.println("\n--- Register a New Pet ---");
            System.out.print("Enter unique Pet ID: ");
            String id = scanner.nextLine().trim();
            if (id.isEmpty()) {
                System.out.println("Pet ID cannot be empty.");
                return;
            }
            if (pets.containsKey(id)) {
                System.out.println("Pet ID already exists. Registration aborted.");
                return;
            }

            System.out.print("Pet name: ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) name = "Unnamed";

            System.out.print("Species / Breed: ");
            String species = scanner.nextLine().trim();
            if (species.isEmpty()) species = "Unknown";

            System.out.print("Age (years, integer): ");
            String ageStr = scanner.nextLine().trim();
            int age;
            try {
                age = Integer.parseInt(ageStr);
                if (age < 0) {
                    System.out.println("Age cannot be negative. Registration aborted.");
                    return;
                }
            } catch (NumberFormatException ex) {
                System.out.println("Invalid age input. Use an integer. Registration aborted.");
                return;
            }

            System.out.print("Owner name: ");
            String owner = scanner.nextLine().trim();
            if (owner.isEmpty()) owner = "Unknown";

            System.out.print("Contact info (phone/email): ");
            String contact = scanner.nextLine().trim();
            if (contact.isEmpty()) contact = "Not provided";

            LocalDate regDate = LocalDate.now();
            System.out.print("Use today's date as registration date (" + regDate.format(DATE_FORMAT) + ")? (Y/n): ");
            String useToday = scanner.nextLine().trim();
            if (useToday.equalsIgnoreCase("n")) {
                System.out.print("Enter registration date (yyyy-MM-dd): ");
                String dt = scanner.nextLine().trim();
                try {
                    regDate = LocalDate.parse(dt, DATE_FORMAT);
                } catch (DateTimeParseException ex) {
                    System.out.println("Invalid date format. Registration aborted.");
                    return;
                }
            }

            Pet p = new Pet(id, name, species, age, owner, contact, regDate);
            pets.put(id, p);
            System.out.println("Pet registered successfully: " + p);
        } catch (Exception ex) {
            System.out.println("An error occurred during registration: " + ex.getMessage());
        }
    }

    private static void scheduleAppointmentInteractive() {
        try {
            System.out.println("\n--- Schedule Appointment ---");
            System.out.print("Enter Pet ID: ");
            String petId = scanner.nextLine().trim();
            if (!pets.containsKey(petId)) {
                System.out.println("Pet ID not found. Cannot schedule appointment.");
                return;
            }
            Pet pet = pets.get(petId);

            System.out.println("Appointment types: Vet Visit, Vaccination, Grooming, Other");
            System.out.print("Enter appointment type: ");
            String type = scanner.nextLine().trim();
            if (!isValidAppointmentType(type)) {
                System.out.println("Invalid appointment type. Allowed types: Vet Visit, Vaccination, Grooming, Other.");
                return;
            }

            System.out.print("Enter date & time (yyyy-MM-dd HH:mm) e.g. 2025-10-25 14:30: ");
            String dtStr = scanner.nextLine().trim();
            LocalDateTime dt;
            try {
                dt = LocalDateTime.parse(dtStr, DATE_TIME_FORMAT);
            } catch (DateTimeParseException ex) {
                System.out.println("Invalid date-time format. Appointment aborted.");
                return;
            }

            if (!dt.isAfter(LocalDateTime.now())) {
                System.out.println("Appointment must be a future date/time. Appointment aborted.");
                return;
            }

            System.out.print("Any notes? (optional): ");
            String notes = scanner.nextLine().trim();

            Appointment appt = new Appointment(type, dt, notes);
            pet.addAppointment(appt);
            System.out.println("Appointment scheduled for pet " + pet.getName() + " (" + petId + "): " + appt);
        } catch (Exception ex) {
            System.out.println("An error occurred while scheduling: " + ex.getMessage());
        }
    }

    private static boolean isValidAppointmentType(String t) {
        if (t == null) return false;
        String lower = t.trim().toLowerCase();
        return lower.equals("vet visit") || lower.equals("vaccination") || lower.equals("grooming") || lower.equals("other");
    }

    // -------------------- Display options --------------------

    private static void displayRecordsMenu() {
        System.out.println("\n--- Display Records ---");
        System.out.println("1. All registered pets");
        System.out.println("2. All appointments for a specific pet");
        System.out.println("3. Upcoming appointments for all pets");
        System.out.println("4. Past appointment history for each pet");
        System.out.print("Choose (1-4): ");
        String ch = scanner.nextLine().trim();
        switch (ch) {
            case "1":
                displayAllPets();
                break;
            case "2":
                displayAppointmentsForPet();
                break;
            case "3":
                displayUpcomingAppointmentsAll();
                break;
            case "4":
                displayPastAppointmentsPerPet();
                break;
            default:
                System.out.println("Invalid option.");
        }
    }

    private static void displayAllPets() {
        System.out.println("\n--- All Registered Pets ---");
        if (pets.isEmpty()) {
            System.out.println("No pets registered.");
            return;
        }
        for (Pet p : pets.values()) {
            System.out.println(p);
        }
    }

    private static void displayAppointmentsForPet() {
        System.out.print("Enter Pet ID: ");
        String id = scanner.nextLine().trim();
        Pet p = pets.get(id);
        if (p == null) {
            System.out.println("Pet not found.");
            return;
        }
        List<Appointment> appts = p.getAppointments();
        if (appts.isEmpty()) {
            System.out.println("No appointments for this pet.");
            return;
        }
        appts.sort(Comparator.comparing(Appointment::getDateTime));
        System.out.println("Appointments for " + p.getName() + " (" + id + "):");
        for (Appointment a : appts) {
            System.out.println(" - " + a);
        }
    }

    private static void displayUpcomingAppointmentsAll() {
        System.out.println("\n--- Upcoming Appointments (future) ---");
        LocalDateTime now = LocalDateTime.now();
        List<String> lines = new ArrayList<>();
        for (Pet p : pets.values()) {
            for (Appointment a : p.getAppointments()) {
                if (a.getDateTime().isAfter(now)) {
                    lines.add(String.format("%s | %s | %s", p.getPetId(), p.getName(), a.toString()));
                }
            }
        }
        if (lines.isEmpty()) {
            System.out.println("No upcoming appointments.");
            return;
        }
        lines.sort(Comparator.comparing(s -> {
            // parse date-time part from toString — safer to sort by retrieving appointment objects again
            // but keep simple and show results unsorted or we can collect pairs
            return s;
        }));
        for (String l : lines) System.out.println(l);
    }

    private static void displayPastAppointmentsPerPet() {
        System.out.println("\n--- Past Appointments Per Pet ---");
        LocalDateTime now = LocalDateTime.now();
        for (Pet p : pets.values()) {
            System.out.println("\nPet: " + p.getName() + " (" + p.getPetId() + ")");
            List<Appointment> past = new ArrayList<>();
            for (Appointment a : p.getAppointments()) {
                if (a.getDateTime().isBefore(now) || a.getDateTime().isEqual(now)) {
                    past.add(a);
                }
            }
            if (past.isEmpty()) {
                System.out.println("  No past appointments.");
            } else {
                past.sort(Comparator.comparing(Appointment::getDateTime).reversed());
                for (Appointment a : past) {
                    System.out.println("  - " + a);
                }
            }
        }
    }

    // -------------------- Reports --------------------

    private static void generateReportsMenu() {
        System.out.println("\n--- Reports ---");
        System.out.println("1. Pets with upcoming appointments in the next week");
        System.out.println("2. Pets overdue for a vet visit (no vet visit in last 6 months)");
        System.out.print("Choose (1-2): ");
        String ch = scanner.nextLine().trim();
        switch (ch) {
            case "1":
                reportUpcomingNextWeek();
                break;
            case "2":
                reportOverdueVetVisit();
                break;
            default:
                System.out.println("Invalid option.");
        }
    }

    private static void reportUpcomingNextWeek() {
        System.out.println("\n--- Pets with appointments in the next 7 days ---");
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime weekAhead = now.plusDays(7);
        boolean any = false;
        for (Pet p : pets.values()) {
            for (Appointment a : p.getAppointments()) {
                if (!a.getDateTime().isBefore(now) && !a.getDateTime().isAfter(weekAhead)) {
                    System.out.println(String.format("%s (%s) — %s", p.getName(), p.getPetId(), a));
                    any = true;
                }
            }
        }
        if (!any) {
            System.out.println("No pets have appointments in the next week.");
        }
    }

    private static void reportOverdueVetVisit() {
        System.out.println("\n--- Pets overdue for vet visit (no vet visit in last 6 months) ---");
        LocalDate nowDate = LocalDate.now();
        LocalDate cutoff = nowDate.minusMonths(6);
        boolean any = false;
        for (Pet p : pets.values()) {
            LocalDate lastVetDate = null;
            for (Appointment a : p.getAppointments()) {
                if (a.getType().toLowerCase().contains("vet")) {
                    LocalDate apDate = a.getDateTime().toLocalDate();
                    if (lastVetDate == null || apDate.isAfter(lastVetDate)) {
                        lastVetDate = apDate;
                    }
                }
            }
            if (lastVetDate == null) {
                // never had a vet visit -> consider overdue
                System.out.println(String.format("%s (%s) — Never had a vet visit.", p.getName(), p.getPetId()));
                any = true;
            } else if (lastVetDate.isBefore(cutoff)) {
                System.out.println(String.format("%s (%s) — Last vet visit: %s", p.getName(), p.getPetId(), lastVetDate.format(DATE_FORMAT)));
                any = true;
            }
        }
        if (!any) {
            System.out.println("No pets are overdue for vet visit.");
        }
    }
}
