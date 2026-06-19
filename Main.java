import java.io.FileWriter;
import java.io.IOException;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Scanner;

// ==========================================
// 1. CUSTOM EXCEPTION HANDLING
// ==========================================
class OverweightLimitException extends Exception {
    public OverweightLimitException(String message) {
        super(message);
    }
}

// ==========================================
// 2. ABSTRACTION & ENCAPSULATION
// ==========================================
abstract class Package {
    protected String packageId;
    protected double weight;
    protected String destination;

    public Package(String packageId, double weight, String destination) {
        this.packageId = packageId;
        this.weight = weight;
        this.destination = destination;
    }

    public String getPackageId() { return packageId; }
    public double getWeight() { return weight; }
    public String getDestination() { return destination; }

    // Abstract method for Polymorphic implementation
    public abstract double calculateDeliveryCost();
}

// ==========================================
// 3. INHERITANCE & POLYMORPHISM
// ==========================================
class StandardPackage extends Package {
    public StandardPackage(String packageId, double weight, String destination) {
        super(packageId, weight, destination);
    }

    @Override
    public double calculateDeliveryCost() {
        return weight * 40.0; // Standard base rate: ₹40 per kg
    }
}

class ExpressPackage extends Package {
    private boolean urgentFlag;

    public ExpressPackage(String packageId, double weight, String destination, boolean urgentFlag) {
        super(packageId, weight, destination);
        this.urgentFlag = urgentFlag;
    }

    @Override
    public double calculateDeliveryCost() {
        double baseCost = weight * 70.0; // Premium express rate: ₹70 per kg
        if (urgentFlag) {
            baseCost += 150.0; // Flat surge pricing for immediate delivery windows
        }
        return baseCost;
    }
}

// ==========================================
// 4. CORE ENGINE USING COLLECTIONS & FILE I/O
// ==========================================
class DispatchManager {
    // PriorityQueue automatically keeps the heaviest packages at the top
    private PriorityQueue<Package> deliveryQueue;
    private static final String LOG_FILE = "dispatch_manifest.txt";

    public DispatchManager() {
        // Implementing a Custom Comparator for structural sorting logic
        this.deliveryQueue = new PriorityQueue<>(new Comparator<Package>() {
            @Override
            public int compare(Package p1, Package p2) {
                return Double.compare(p2.getWeight(), p1.getWeight()); // Descending Order
            }
        });
    }

    public void addPackageToPool(Package p) throws OverweightLimitException {
        if (p.getWeight() > 200.0) { // Limit rule check
            throw new OverweightLimitException("ALERT: Package " + p.getPackageId() + 
                    " exceeds 200kg. Divert to heavy freight transportation.");
        }
        deliveryQueue.add(p);
        System.out.println(">> Success: Package " + p.getPackageId() + " added to the dispatch pool.");
    }

    public void processNextDispatch() {
        if (deliveryQueue.isEmpty()) {
            System.out.println("\n[Info] No packages left in the sorting hub distribution pool.");
            return;
        }

        // Pull the highest priority package
        Package nextPackage = deliveryQueue.poll();
        String summary = "DISPATCH LOG -> ID: " + nextPackage.getPackageId() + 
                         " | Destination: " + nextPackage.getDestination() + 
                         " | Weight: " + nextPackage.getWeight() + " kg" +
                         " | Cost: ₹" + nextPackage.calculateDeliveryCost();

        System.out.println("\n=== AI OPTIMIZED ROUTE DISPATCH ===");
        System.out.println(summary);
        System.out.println("====================================");

        // Persistent File Logging
        try (FileWriter writer = new FileWriter(LOG_FILE, true)) {
            writer.write(summary + "\n");
        } catch (IOException e) {
            System.out.println("Error writing to system file logs: " + e.getMessage());
        }
    }
}

// ==========================================
// 5. INTERACTIVE CONSOLE EXECUTION (MAIN)
// ==========================================
public class Main {
    public static void main(String[] args) {
        DispatchManager manager = new DispatchManager();
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("*************************************************");
        System.out.println("  WELCOME TO INTELLIROUTE DISPATCH CONTROL HUB   ");
        System.out.println("*************************************************");

        while (true) {
            System.out.println("\n--- MENU ---");
            System.out.println("1. Register Standard Package");
            System.out.println("2. Register Express Package");
            System.out.println("3. Run Next AI Dispatch Sort Process");
            System.out.println("4. Exit Control Dashboard");
            System.out.print("Enter choice: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine(); // Clear scanner buffer

            if (choice == 4) {
                System.out.println("Shutting down IntelliRoute Hub System. Goodbye!");
                break;
            }

            try {
                switch (choice) {
                    case 1:
                        System.out.print("Enter Package ID (e.g., PKG101): ");
                        String id1 = scanner.nextLine();
                        System.out.print("Enter Weight (kg): ");
                        double w1 = scanner.nextDouble();
                        scanner.nextLine();
                        System.out.print("Enter Destination City: ");
                        String d1 = scanner.nextLine();
                        
                        manager.addPackageToPool(new StandardPackage(id1, w1, d1));
                        break;

                    case 2:
                        System.out.print("Enter Package ID (e.g., EXP505): ");
                        String id2 = scanner.nextLine();
                        System.out.print("Enter Weight (kg): ");
                        double w2 = scanner.nextDouble();
                        scanner.nextLine();
                        System.out.print("Enter Destination City: ");
                        String d2 = scanner.nextLine();
                        System.out.print("Is it critically urgent? (true/false): ");
                        boolean urgent = scanner.nextBoolean();
                        
                        manager.addPackageToPool(new ExpressPackage(id2, w2, d2, urgent));
                        break;

                    case 3:
                        manager.processNextDispatch();
                        break;

                    default:
                        System.out.println("Invalid selection option. Try again.");
                }
            } catch (OverweightLimitException e) {
                System.out.println("\n[Exception Handled] " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Input format error caught: " + e.getMessage());
                scanner.nextLine(); // clear buffer
            }
        }
        scanner.close();
    }
}
