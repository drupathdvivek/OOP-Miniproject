import java.util.*;

class Vehicle {
    private String vehicleId, brand, model;
    private double pricePerDay;
    private boolean isAvailable;

    public Vehicle(String id, String brand, String model, double price) {
        this.vehicleId = id; this.brand = brand; this.model = model;
        this.pricePerDay = price; this.isAvailable = true;
    }
    public String  getVehicleId()   { return vehicleId; }
    public String  getBrand()       { return brand; }
    public String  getModel()       { return model; }
    public double  getPricePerDay() { return pricePerDay; }
    public boolean isAvailable()    { return isAvailable; }
    public void    setAvailable(boolean b) { isAvailable = b; }
    public String  getType()        { return (this instanceof Car) ? "Car" : "Bike"; }
}

class Car extends Vehicle {
    public Car(String id, String brand, String model, double price) { super(id, brand, model, price); }
}

class Bike extends Vehicle {
    public Bike(String id, String brand, String model, double price) { super(id, brand, model, price); }
}

class RentalRecord {
    private String recordId, customerName;
    private Vehicle vehicle;
    private double totalCost;
    private boolean returned = false;

    public RentalRecord(String id, String name, Vehicle v, int days) {
        this.recordId = id; this.customerName = name; this.vehicle = v;
        this.totalCost = v.getPricePerDay() * days;
    }
    public String  getRecordId()   { return recordId; }
    public String  getCustomer()   { return customerName; }
    public Vehicle getVehicle()    { return vehicle; }
    public double  getTotalCost()  { return totalCost; }
    public boolean isReturned()    { return returned; }
    public void    setReturned(boolean b) { returned = b; }
}

class RentalSystem {
    private ArrayList<Vehicle> vehicles = new ArrayList<>();
    private ArrayList<RentalRecord> records = new ArrayList<>();
    private int rc = 1;

    public RentalSystem() {
        vehicles.add(new Car("V001", "Toyota", "Fortuner", 3000));
        vehicles.add(new Car("V002", "Honda", "Civic", 2000));
        vehicles.add(new Car("V003", "Hyundai", "Creta", 1800));
        vehicles.add(new Bike("V004", "Royal Enfield", "Himalayan", 1200));
        vehicles.add(new Bike("V005", "Yamaha", "MT-15", 800));
    }

    public String rentVehicle(String vid, String name, int days) {
        Vehicle v = findVehicle(vid);
        if (v == null) return "ERROR: Vehicle not found.";
        if (!v.isAvailable()) return "ERROR: Vehicle already rented.";
        
        v.setAvailable(false);
        RentalRecord r = new RentalRecord("REC" + (rc++), name, v, days);
        records.add(r);
        return "SUCCESS:" + r.getRecordId() + ":" + r.getTotalCost();
    }

    public String returnVehicle(String vid) {
        for (RentalRecord r : records) {
            if (r.getVehicle().getVehicleId().equalsIgnoreCase(vid) && !r.isReturned()) {
                r.getVehicle().setAvailable(true);
                r.setReturned(true);
                return "SUCCESS: Return processed for " + vid;
            }
        }
        return "ERROR: No active rental for this ID.";
    }

    public Vehicle findVehicle(String id) {
        for (Vehicle v : vehicles) if (v.getVehicleId().equalsIgnoreCase(id)) return v;
        return null;
    }
    public ArrayList<Vehicle> getVehicles() { return vehicles; }
    public ArrayList<RentalRecord> getRecords() { return records; }
}

public class Main {
    public static void main(String[] args) {
        RentalSystem system = new RentalSystem();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n--- RR VEHICLE RENTALS ---");
            System.out.println("1. View Available Vehicles\n2. Rent Vehicle\n3. Return Vehicle\n4. View Records\n5. Exit");
            System.out.print("Select: ");
            int choice = sc.nextInt(); sc.nextLine();

            if (choice == 1) {
                System.out.printf("%-5s | %-6s | %-15s | %-10s | %-10s%n", "ID", "Type", "Model", "Price", "Status");
                for (Vehicle v : system.getVehicles())
                    System.out.printf("%-5s | %-6s | %-15s | %-10.0f | %-10s%n", v.getVehicleId(), v.getType(), v.getBrand() + " " + v.getModel(), v.getPricePerDay(), (v.isAvailable() ? "FREE" : "RENTED"));
            } 
            else if (choice == 2) {
                System.out.print("Enter Vehicle ID: "); String vid = sc.nextLine();
                System.out.print("Enter Your Name: "); String name = sc.nextLine();
                System.out.print("Enter Days: "); int days = sc.nextInt(); sc.nextLine();

                String res = system.rentVehicle(vid, name, days);
                if (res.startsWith("SUCCESS")) {
                    String[] p = res.split(":");
                    System.out.println("Amount Due: Rs." + p[2]);
                    System.out.print("Payment Mode (1: Cash, 2: UPI): ");
                    int mode = sc.nextInt(); sc.nextLine();
                    if (mode == 2) {
                        System.out.println("Generating UPI for " + name + "...");
                        System.out.println("UPI ID: " + name.toLowerCase().replace(" ","") + "@okaxis");
                        System.out.println("Transaction ID: TXN" + (1000 + new Random().nextInt(9000)));
                        System.out.println("Payment SUCCESS!");
                    } else {
                        System.out.println("Cash Received.");
                    }
                    System.out.println("Rental Confirmed! ID: " + p[1]);
                } else {
                    System.out.println(res);
                }
            } 
            else if (choice == 3) {
                System.out.print("Enter Vehicle ID to return: "); String vid = sc.nextLine();
                System.out.println(system.returnVehicle(vid));
            } 
            else if (choice == 4) {
                for (RentalRecord r : system.getRecords())
                    System.out.println(r.getRecordId() + " | " + r.getCustomer() + " | " + r.getVehicle().getBrand() + " | Rs." + r.getTotalCost());
            } 
            else if (choice == 5) break;
        }
        sc.close();
    }
}