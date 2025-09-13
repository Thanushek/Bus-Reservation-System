package busreservation;

import java.util.*;
import java.io.*;
import java.time.*;
import java.time.format.*;

class Customer {
    private String name;
    private String mobile;
    private String email;
    private String city;
    private int age;
    private int customerId;
    private static int idCounter = 1; // Static counter for generating unique IDs

    public Customer(String name, String mobile, String email, String city, int age, int customerId) {
        this.name = name;
        this.mobile = mobile;
        this.email = email;
        this.city = city;
        this.age = age;
        this.customerId = customerId;
    }

    public Customer(String name, String mobile, String email, String city, int age) {
        this(name, mobile, email, city, age, idCounter++);
    }

    public String getName() { return name; }
    public String getMobile() { return mobile; }
    public String getEmail() { return email; }
    public String getCity() { return city; }
    public int getAge() { return age; }
    public int getCustomerId() { return customerId; }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be null or empty.");
        }
        this.name = name;
    }

    public void setMobile(String mobile) {
        if (mobile == null || mobile.trim().isEmpty()) {
            throw new IllegalArgumentException("Mobile number cannot be null or empty.");
        }
        if (!mobile.matches("^\\+?\\d{10}$")) {
            throw new IllegalArgumentException("Mobile number must be 10 digits (e.g., 1234567890 or +1234567890).");
        }
        this.mobile = mobile;
    }

    public void setEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be null or empty.");
        }
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Invalid email format (e.g., user@domain.com).");
        }
        this.email = email;
    }

    public void setCity(String city) {
        if (city == null || city.trim().isEmpty()) {
            throw new IllegalArgumentException("City cannot be null or empty.");
        }
        this.city = city;
    }

    public void setAge(int age) {
        if (age <= 0) {
            throw new IllegalArgumentException("Age must be positive.");
        }
        this.age = age;
    }

    public void setCustomerId(int customerId) {
        if (customerId < 1) {
            throw new IllegalArgumentException("Customer ID must be positive.");
        }
        this.customerId = customerId;
    }

    public static void updateIdCounter(int id) {
        if (id >= idCounter) {
            idCounter = id + 1;
        }
    }

    @Override
    public String toString() {
        return customerId + "," + name + "," + mobile + "," + email + "," + city + "," + age;
    }
}

class Reservation {
    private Customer customer;
    private int seatNumber;

    public Reservation(Customer customer, int seatNumber) {
        this.customer = customer;
        this.seatNumber = seatNumber;
    }

    public Customer getCustomer() { return customer; }
    public int getSeatNumber() { return seatNumber; }

    public void setCustomer(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null.");
        }
        this.customer = customer;
    }

    public void setSeatNumber(int seatNumber) {
        if (seatNumber < 1) {
            throw new IllegalArgumentException("Seat number must be positive.");
        }
        this.seatNumber = seatNumber;
    }

    @Override
    public String toString() {
        return "Seat " + seatNumber + " booked by " + customer.getName();
    }
}

class QueueEntry {
    private Customer customer;
    private String busId;

    public QueueEntry(Customer customer, String busId) {
        this.customer = customer;
        this.busId = busId;
    }

    public Customer getCustomer() { return customer; }
    public String getBusId() { return busId; }
}

class StaticQueue {
    private QueueEntry[] queue;
    private int front;
    private int rear;
    private int size;
    private int capacity;

    public StaticQueue(int capacity) {
        this.capacity = capacity;
        this.queue = new QueueEntry[capacity];
        this.front = 0;
        this.rear = -1;
        this.size = 0;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean isFull() {
        return size == capacity;
    }

    public void enqueue(Customer customer, String busId) {
        if (isFull()) {
            throw new IllegalStateException("Waiting queue is full.");
        }
        rear = (rear + 1) % capacity;
        queue[rear] = new QueueEntry(customer, busId);
        size++;
    }

    public QueueEntry dequeue() {
        if (isEmpty()) {
            throw new IllegalStateException("Waiting queue is empty.");
        }
        QueueEntry entry = queue[front];
        queue[front] = null;
        front = (front + 1) % capacity;
        size--;
        return entry;
    }

    public Iterator<QueueEntry> iterator() {
        return new Iterator<QueueEntry>() {
            private int current = front;
            private int count = 0;

            @Override
            public boolean hasNext() {
                return count < size;
            }

            @Override
            public QueueEntry next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                QueueEntry entry = queue[current];
                current = (current + 1) % capacity;
                count++;
                return entry;
            }
        };
    }

    public int size() {
        return size;
    }

    public void removeCustomer(Customer customer) {
        StaticQueue tempQueue = new StaticQueue(capacity);
        Iterator<QueueEntry> iterator = iterator();
        while (iterator.hasNext()) {
            QueueEntry entry = iterator.next();
            if (entry.getCustomer().getCustomerId() != customer.getCustomerId()) {
                tempQueue.enqueue(entry.getCustomer(), entry.getBusId());
            }
        }
        this.queue = tempQueue.queue;
        this.front = tempQueue.front;
        this.rear = tempQueue.rear;
        this.size = tempQueue.size;
    }
}

class Bus {
    private String busId;
    private String startPoint;
    private String endPoint;
    private String startTime;
    private double fare;
    private int totalSeats;
    private boolean[] seats;
    private LinkedList<Reservation> bookedSeats = new LinkedList<>();
    private static StaticQueue waitingQueue = new StaticQueue(100);

    public Bus(String busId, int totalSeats, String startPoint, String endPoint, String startTime, double fare) {
        if (totalSeats <= 0 || fare < 0) throw new IllegalArgumentException("Invalid seats or fare.");
        this.busId = busId;
        this.totalSeats = totalSeats;
        this.startPoint = startPoint;
        this.endPoint = endPoint;
        this.startTime = startTime;
        this.fare = fare;
        this.seats = new boolean[totalSeats + 1];
        for (int i = 1; i <= totalSeats; i++) {
            seats[i] = true;
        }
    }

    public String getBusId() { return busId; }
    public String getStartPoint() { return startPoint; }
    public String getEndPoint() { return endPoint; }
    public String getStartTime() { return startTime; }
    public double getFare() { return fare; }
    public int getTotalSeats() { return totalSeats; }
    public LinkedList<Reservation> getBookedSeats() { return bookedSeats; }
    public static StaticQueue getWaitingQueue() { return waitingQueue; }

    public void setBusId(String busId) {
        if (busId == null || busId.trim().isEmpty()) {
            throw new IllegalArgumentException("Bus ID cannot be null or empty.");
        }
        this.busId = busId;
    }

    public void setStartPoint(String startPoint) {
        if (startPoint == null || startPoint.trim().isEmpty()) {
            throw new IllegalArgumentException("Start point cannot be null or empty.");
        }
        this.startPoint = startPoint;
    }

    public void setEndPoint(String endPoint) {
        if (endPoint == null || endPoint.trim().isEmpty()) {
            throw new IllegalArgumentException("End point cannot be null or empty.");
        }
        this.endPoint = endPoint;
    }

    public void setStartTime(String startTime) {
        if (startTime == null || startTime.trim().isEmpty()) {
            throw new IllegalArgumentException("Start time cannot be null or empty.");
        }
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.US);
            LocalTime.parse(startTime, formatter);
            this.startTime = startTime;
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid time format. Please use HH:MM AM/PM.");
        }
    }

    public void setFare(double fare) {
        if (fare < 0) {
            throw new IllegalArgumentException("Fare cannot be negative.");
        }
        this.fare = fare;
    }

    public void setTotalSeats(int totalSeats) {
        if (totalSeats <= 0) {
            throw new IllegalArgumentException("Total seats must be positive.");
        }
        this.totalSeats = totalSeats;
        this.seats = new boolean[totalSeats + 1];
        for (int i = 1; i <= totalSeats; i++) {
            seats[i] = true;
        }
        bookedSeats.clear();
    }

    public void showBusDetails() {
        System.out.println("Bus ID: " + busId + " | Route: " + startPoint + " to " + endPoint +
                " | Time: " + startTime + " | Fare: Lkr" + fare + " | Total Seats: " + totalSeats);
        int available = 0;
        for (int i = 1; i <= totalSeats; i++) {
            if (seats[i]) available++;
        }
        System.out.println("Seats Available: " + available + " | Booked: " + bookedSeats.size());
    }

    public String toFileString() {
        return busId + "," + totalSeats + "," + startPoint + "," + endPoint + "," + startTime + "," + fare;
    }

    public boolean isSeatAvailable(int seatNumber) {
        if (seatNumber < 1 || seatNumber > totalSeats) return false;
        return seats[seatNumber];
    }

    public boolean hasReservation(Customer customer) {
        for (Reservation r : bookedSeats) {
            if (r.getCustomer().getCustomerId() == customer.getCustomerId()) {
                return true;
            }
        }
        return false;
    }

    public void bookSeat(Customer customer, int seatNumber) {
        if (!isSeatAvailable(seatNumber)) {
            throw new IllegalStateException("Seat " + seatNumber + " is already booked.");
        }
        seats[seatNumber] = false;
        bookedSeats.add(new Reservation(customer, seatNumber));
        System.out.println("Seat no " + seatNumber + " is booked for " + customer.getName());
    }

    public void cancelSeat(int seatNumber, Customer customer) {
        boolean found = false;
        Iterator<Reservation> iterator = bookedSeats.iterator();
        while (iterator.hasNext()) {
            Reservation r = iterator.next();
            if (r.getSeatNumber() == seatNumber && r.getCustomer().getCustomerId() == customer.getCustomerId()) {
                iterator.remove();
                seats[seatNumber] = true;
                found = true;
                System.out.println("Seat no " + seatNumber + " is successfully cancelled.");
                System.out.println("Now " + customer.getName() + "'s seat is available.");
                break;
            }
        }
        if (!found) throw new IllegalStateException("Reservation not found for seat " + seatNumber);
    }
}

class CustomerStack {
    private LinkedList<Customer> stack;

    public CustomerStack() {
        stack = new LinkedList<>();
    }

    public void push(Customer customer) {
        stack.addFirst(customer);
    }

    public void removeCustomer(int customerId) {
        stack.removeIf(customer -> customer.getCustomerId() == customerId);
    }

    public Iterator<Customer> iterator() {
        return stack.iterator();
    }

    public boolean isEmpty() {
        return stack.isEmpty();
    }
}

public class BusReservation {
    private static Scanner sc = new Scanner(System.in);
    private static LinkedList<Customer> customers = new LinkedList<>();
    private static LinkedList<Bus> buses = new LinkedList<>();
    private static CustomerStack customerStack = new CustomerStack();

    public static void main(String[] args) {
        try {
            loadCustomersFromFile();
            loadBusesFromFile();
            loadReservationsFromFile();
            loadWaitingListFromFile();
            loadCustomerStackFromFile();
        } catch (IOException e) {
            System.out.println("Error loading data: " + e.getMessage());
        }

        int choice;
        do {
            System.out.println("\n=== Bus Reservation System ===");
            System.out.println("1. Register Customer");
            System.out.println("2. Register Bus");
            System.out.println("3. Book Seat");
            System.out.println("4. Cancel Reservation");
            System.out.println("5. Request Additional Seat");
            System.out.println("6. View All Buses");
            System.out.println("7. View All Customers");
            System.out.println("8. View All Reservations");
            System.out.println("9. Search Bus by ID");
            System.out.println("10. Search Bus by Route and Time");
            System.out.println("11. View Waiting List");
            System.out.println("12. Delete Customer");
            System.out.println("13. Update Customer");
            System.out.println("14. View Customers (Newest to Oldest)");
            System.out.println("15. Exit");
            System.out.print("Enter choice (1-15): ");

            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number between 1 and 15.");
                choice = -1;
                continue;
            }

            try {
                switch (choice) {
                    case 1:
                        registerCustomer();
                        break;
                    case 2:
                        registerBus();
                        break;
                    case 3:
                        bookSeat();
                        break;
                    case 4:
                        cancelReservation();
                        break;
                    case 5:
                        addToWaitingQueue();
                        break;
                    case 6:
                        viewAllBuses();
                        break;
                    case 7:
                        viewAllCustomers();
                        break;
                    case 8:
                        viewAllReservations();
                        break;
                    case 9:
                        searchBusById();
                        break;
                    case 10:
                        searchBusByRouteAndTime();
                        break;
                    case 11:
                        viewWaitingList();
                        break;
                    case 12:
                        deleteCustomer();
                        break;
                    case 13:
                        updateCustomer();
                        break;
                    case 14:
                        viewCustomersNewestToOldest();
                        break;
                    case 15:
                        saveAllData();
                        System.out.println("Data saved. Exiting...");
                        break;
                    default:
                        System.out.println("Invalid choice. Please select a number between 1 and 15.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        } while (choice != 15);

        sc.close();
    }

    private static void registerCustomer() throws IOException {
        System.out.print("Enter Name: ");
        String name = sc.nextLine();
        if (name.trim().isEmpty()) throw new IllegalArgumentException("Name cannot be empty.");
        System.out.print("Mobile (10 digits, e.g., 1234567890 or +1234567890): ");
        String mobile = sc.nextLine();
        System.out.print("Email (e.g., user@domain.com): ");
        String email = sc.nextLine();
        System.out.print("City: ");
        String city = sc.nextLine();
        System.out.print("Age: ");
        try {
            int age = Integer.parseInt(sc.nextLine());
            if (age <= 0) throw new IllegalArgumentException("Age must be positive.");
            Customer customer = new Customer(name, mobile, email, city, age);
            customers.add(customer);
            customerStack.push(customer);
            System.out.println("Customer registered successfully with ID: " + customer.getCustomerId());
            saveCustomersToFile();
            saveCustomerStackToFile();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid age format.");
        }
    }

    private static void registerBus() throws IOException {
        System.out.print("Enter Bus ID: ");
        String busId = sc.nextLine();
        if (busId.trim().isEmpty()) throw new IllegalArgumentException("Bus ID cannot be empty.");
        System.out.print("Total Seats: ");
        int seats;
        try {
            seats = Integer.parseInt(sc.nextLine());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid seat number format.");
        }
        System.out.print("Starting Point: ");
        String start = sc.nextLine();
        System.out.print("Ending Point: ");
        String end = sc.nextLine();
        System.out.print("Starting Time (HH:MM AM/PM): ");
        String time = sc.nextLine();
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.US);
            LocalTime.parse(time, formatter);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid time format. Please enter a valid time (e.g., 10:30 AM or 10:30 PM).");
        }
        System.out.print("Fare: Lkr");
        double fare;
        try {
            fare = Double.parseDouble(sc.nextLine());
            if (fare < 0) throw new IllegalArgumentException("Fare cannot be negative.");
            buses.add(new Bus(busId, seats, start, end, time, fare));
            System.out.println("Bus registered successfully.");
            saveBusesToFile();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid fare format.");
        }
    }

    private static void deleteCustomer() throws IOException {
        System.out.print("Enter Customer ID: ");
        try {
            int customerId = Integer.parseInt(sc.nextLine());
            Customer customer = findCustomerById(customerId);
            if (customer == null) {
                System.out.println("Customer not found.");
                return;
            }

            for (Bus bus : buses) {
                if (bus.hasReservation(customer)) {
                    throw new IllegalStateException("Cannot delete customer with active reservations. Cancel reservations first.");
                }
            }

            Bus.getWaitingQueue().removeCustomer(customer);
            customers.remove(customer);
            customerStack.removeCustomer(customerId);
            System.out.println("Customer " + customer.getName() + " deleted successfully.");
            saveCustomersToFile();
            saveWaitingListToFile();
            saveCustomerStackToFile();
        } catch (NumberFormatException e) {
            System.out.println("Invalid customer ID format.");
        }
    }

    private static void updateCustomer() throws IOException {
        System.out.print("Enter Customer ID: ");
        try {
            int customerId = Integer.parseInt(sc.nextLine());
            Customer customer = findCustomerById(customerId);
            if (customer == null) {
                System.out.println("Customer not found.");
                return;
            }

            System.out.println("Current details: ID: " + customer.getCustomerId() + ", Name: " + customer.getName() +
                    ", Mobile: " + customer.getMobile() + ", Email: " + customer.getEmail() +
                    ", City: " + customer.getCity() + ", Age: " + customer.getAge());
            System.out.println("Enter new details (press Enter to keep current value):");

            System.out.print("Name (" + customer.getName() + "): ");
            String name = sc.nextLine();
            if (!name.trim().isEmpty()) {
                customer.setName(name);
            }

            System.out.print("Mobile (" + customer.getMobile() + "): ");
            String mobile = sc.nextLine();
            if (!mobile.trim().isEmpty()) {
                customer.setMobile(mobile);
            }

            System.out.print("Email (" + customer.getEmail() + "): ");
            String email = sc.nextLine();
            if (!email.trim().isEmpty()) {
                customer.setEmail(email);
            }

            System.out.print("City (" + customer.getCity() + "): ");
            String city = sc.nextLine();
            if (!city.trim().isEmpty()) {
                customer.setCity(city);
            }

            System.out.print("Age (" + customer.getAge() + "): ");
            String ageInput = sc.nextLine();
            if (!ageInput.trim().isEmpty()) {
                try {
                    int age = Integer.parseInt(ageInput);
                    customer.setAge(age);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Invalid age format.");
                }
            }

            System.out.println("Customer updated successfully.");
            saveCustomersToFile();
            saveCustomerStackToFile();
        } catch (NumberFormatException e) {
            System.out.println("Invalid customer ID format.");
        }
    }

    private static Customer findCustomerById(int customerId) {
        for (Customer c : customers) {
            if (c.getCustomerId() == customerId) return c;
        }
        return null;
    }

    private static Bus findBus(String busId) {
        for (Bus b : buses) {
            if (b.getBusId().equalsIgnoreCase(busId)) return b;
        }
        return null;
    }

    private static Customer findCustomerByName(String name) {
        for (Customer c : customers) {
            if (c.getName().equalsIgnoreCase(name)) return c;
        }
        return null;
    }

    private static void bookSeat() throws IOException {
        System.out.println("Book as: 1. Registered Customer  2. New Customer");
        try {
            int bookChoice = Integer.parseInt(sc.nextLine());
            Customer customer;
            if (bookChoice == 1) {
                System.out.print("Enter Customer Name: ");
                String cname = sc.nextLine();
                customer = findCustomerByName(cname);
                if (customer == null) {
                    System.out.println("Customer not found. Please register first.");
                    return;
                }
            } else if (bookChoice == 2) {
                registerCustomer();
                customer = customers.getLast();
            } else {
                System.out.println("Invalid option.");
                return;
            }

            System.out.println("\nAvailable Buses:");
            for (Bus b : buses) {
                b.showBusDetails();
            }
            System.out.print("Enter Bus ID to book: ");
            String busId = sc.nextLine();
            Bus bus = findBus(busId);
            if (bus == null) {
                System.out.println("Bus not found.");
                return;
            }

            if (bus.hasReservation(customer)) {
                System.out.println("You already have a seat booked. Please add additional seat.");
                return;
            }

            System.out.print("Enter Seat Number (1-" + bus.getTotalSeats() + "): ");
            int seatNumber = Integer.parseInt(sc.nextLine());
            try {
                bus.bookSeat(customer, seatNumber);
                saveReservationsToFile();
            } catch (IllegalStateException e) {
                System.out.println(e.getMessage());
                try {
                    System.out.println("Adding " + customer.getName() + " to waiting list for bus " + busId);
                    Bus.getWaitingQueue().enqueue(customer, busId);
                    saveWaitingListToFile();
                } catch (IllegalStateException e2) {
                    System.out.println(e2.getMessage());
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid seat number format.");
        }
    }

    private static void cancelReservation() throws IOException {
        System.out.print("Enter Bus ID: ");
        String busId = sc.nextLine();
        Bus bus = findBus(busId);
        if (bus == null) {
            System.out.println("Bus not found.");
            return;
        }

        System.out.print("Enter Customer Name: ");
        String cname = sc.nextLine();
        Customer customer = findCustomerByName(cname);
        if (customer == null) {
            System.out.println("Customer not found.");
            return;
        }

        System.out.print("Enter Seat Number: ");
        try {
            int seatNumber = Integer.parseInt(sc.nextLine());
            bus.cancelSeat(seatNumber, customer);
            saveReservationsToFile();
            if (!Bus.getWaitingQueue().isEmpty()) {
                QueueEntry nextEntry = Bus.getWaitingQueue().dequeue();
                Customer next = nextEntry.getCustomer();
                String waitingBusId = nextEntry.getBusId();
                if (waitingBusId.equalsIgnoreCase(busId)) {
                    bus.bookSeat(next, seatNumber);
                    System.out.println("Customer " + next.getName() + " from waiting list has been assigned seat " + seatNumber);
                    saveReservationsToFile();
                    saveWaitingListToFile();
                } else {
                    Bus.getWaitingQueue().enqueue(next, waitingBusId);
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid seat number format.");
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void addToWaitingQueue() throws IOException {
        System.out.print("Enter Customer Name: ");
        String cname = sc.nextLine();
        Customer customer = findCustomerByName(cname);
        if (customer == null) {
            System.out.println("Customer not found. Please register first.");
            return;
        }

        System.out.print("Enter Bus ID: ");
        String busId = sc.nextLine();
        Bus bus = findBus(busId);
        if (bus == null) {
            System.out.println("Bus not found.");
            return;
        }

        try {
            Bus.getWaitingQueue().enqueue(customer, busId);
            System.out.println(customer.getName() + " added to waiting list for bus " + busId);
            saveWaitingListToFile();
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void viewAllBuses() {
        System.out.println("\nRegistered Buses:");
        if (buses.isEmpty()) {
            System.out.println("No buses registered yet.");
            return;
        }
        for (Bus b : buses) {
            b.showBusDetails();
        }
    }

    private static void viewAllCustomers() {
        System.out.println("\nRegistered Customers:");
        if (customers.isEmpty()) {
            System.out.println("No customers registered yet.");
            return;
        }
        for (Customer c : customers) {
            System.out.println("ID: " + c.getCustomerId() + ", Name: " + c.getName() + ", Age: " + c.getAge() +
                    ", Mobile: " + c.getMobile() + ", Email: " + c.getEmail() +
                    ", City: " + c.getCity());
        }
    }

    private static void viewCustomersNewestToOldest() {
        System.out.println("\nCustomers (Newest to Oldest):");
        if (customerStack.isEmpty()) {
            System.out.println("No customers registered yet.");
            return;
        }
        Iterator<Customer> iterator = customerStack.iterator();
        while (iterator.hasNext()) {
            Customer c = iterator.next();
            System.out.println("ID: " + c.getCustomerId() + ", Name: " + c.getName() + ", Age: " + c.getAge() +
                    ", Mobile: " + c.getMobile() + ", Email: " + c.getEmail() +
                    ", City: " + c.getCity());
        }
    }

    private static void viewAllReservations() {
        for (Bus b : buses) {
            System.out.println("\nBus: " + b.getBusId());
            if (b.getBookedSeats().isEmpty()) {
                System.out.println("No reservations.");
            } else {
                for (Reservation r : b.getBookedSeats()) {
                    System.out.println(r);
                }
            }
        }
        System.out.println("\nWaiting List:");
        if (Bus.getWaitingQueue().isEmpty()) {
            System.out.println("No customers in waiting list.");
        } else {
            Iterator<QueueEntry> iterator = Bus.getWaitingQueue().iterator();
            while (iterator.hasNext()) {
                QueueEntry entry = iterator.next();
                Customer c = entry.getCustomer();
                String busId = entry.getBusId();
                System.out.println(c.getName() + " (ID: " + c.getCustomerId() + ", Bus ID: " + busId + ")");
            }
        }
    }

    private static void viewWaitingList() {
        System.out.println("\nWaiting List:");
        if (Bus.getWaitingQueue().isEmpty()) {
            System.out.println("No customers in waiting list.");
        } else {
            Iterator<QueueEntry> iterator = Bus.getWaitingQueue().iterator();
            while (iterator.hasNext()) {
                QueueEntry entry = iterator.next();
                Customer c = entry.getCustomer();
                String busId = entry.getBusId();
                System.out.println("Customer: " + c.getName() + ", ID: " + c.getCustomerId() + ", Bus ID: " + busId);
            }
        }
    }

    private static void searchBusById() {
        System.out.print("Enter Bus ID: ");
        String busId = sc.nextLine();
        Bus bus = findBus(busId);
        if (bus != null) {
            bus.showBusDetails();
        } else {
            System.out.println("Bus not found.");
        }
    }

    private static void searchBusByRouteAndTime() {
        System.out.print("Enter Starting Point: ");
        String start = sc.nextLine();
        System.out.print("Enter Ending Point: ");
        String end = sc.nextLine();
        System.out.print("Enter Time (HH:MM AM/PM): ");
        String time = sc.nextLine();
        boolean found = false;
        for (Bus b : buses) {
            if (b.getStartPoint().equalsIgnoreCase(start) &&
                b.getEndPoint().equalsIgnoreCase(end) &&
                b.getStartTime().equalsIgnoreCase(time)) {
                b.showBusDetails();
                found = true;
            }
        }
        if (!found) System.out.println("No buses found for this route and time.");
    }

    private static void saveAllData() throws IOException {
        saveCustomersToFile();
        saveBusesToFile();
        saveReservationsToFile();
        saveWaitingListToFile();
        saveCustomerStackToFile();
    }

    private static void saveCustomersToFile() throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter("customers.txt"))) {
            for (Customer c : customers) {
                pw.println(c);
            }
        }
    }

    private static void loadCustomersFromFile() throws IOException {
        File file = new File("customers.txt");
        if (!file.exists()) return;
        try (Scanner fs = new Scanner(file)) {
            while (fs.hasNextLine()) {
                String line = fs.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] data = line.split(",");
                if (data.length == 6) {
                    try {
                        int customerId = Integer.parseInt(data[0]);
                        Customer.updateIdCounter(customerId);
                        customers.add(new Customer(data[1], data[2], data[3], data[4], Integer.parseInt(data[5]), customerId));
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid customer data: " + line);
                    }
                }
            }
        }
    }

    private static void saveBusesToFile() throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter("buses.txt"))) {
            for (Bus b : buses) {
                pw.println(b.toFileString());
            }
        }
    }

    private static void loadBusesFromFile() throws IOException {
        File file = new File("buses.txt");
        if (!file.exists()) return;
        try (Scanner fs = new Scanner(file)) {
            while (fs.hasNextLine()) {
                String line = fs.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] data = line.split(",");
                if (data.length == 6) {
                    try {
                        buses.add(new Bus(data[0], Integer.parseInt(data[1]), data[2], data[3], data[4], Double.parseDouble(data[5])));
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid bus data: " + line);
                    }
                }
            }
        }
    }

    private static void saveReservationsToFile() throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter("reservations.txt"))) {
            for (Bus b : buses) {
                for (Reservation r : b.getBookedSeats()) {
                    pw.println(b.getBusId() + "," + r.getCustomer().getName() + "," + r.getSeatNumber());
                }
            }
        }
    }

    private static void loadReservationsFromFile() throws IOException {
        File file = new File("reservations.txt");
        if (!file.exists()) return;
        try (Scanner fs = new Scanner(file)) {
            while (fs.hasNextLine()) {
                String line = fs.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] data = line.split(",");
                if (data.length == 3) {
                    Bus bus = findBus(data[0]);
                    Customer cust = findCustomerByName(data[1]);
                    if (bus != null && cust != null) {
                        try {
                            bus.bookSeat(cust, Integer.parseInt(data[2]));
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid reservation data: " + line);
                        }
                    }
                }
            }
        }
    }

    private static void saveWaitingListToFile() throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter("waitinglist.txt"))) {
            Iterator<QueueEntry> iterator = Bus.getWaitingQueue().iterator();
            while (iterator.hasNext()) {
                QueueEntry entry = iterator.next();
                pw.println(entry.getCustomer().getName() + "," + entry.getBusId());
            }
        }
    }

    private static void loadWaitingListFromFile() throws IOException {
        File file = new File("waitinglist.txt");
        if (!file.exists()) return;
        try (Scanner fs = new Scanner(file)) {
            while (fs.hasNextLine()) {
                String line = fs.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] data = line.split(",");
                if (data.length == 2) {
                    Customer cust = findCustomerByName(data[0]);
                    String busId = data[1];
                    if (cust != null) {
                        try {
                            Bus.getWaitingQueue().enqueue(cust, busId);
                        } catch (IllegalStateException e) {
                            System.out.println("Waiting queue is full, cannot load: " + line);
                        }
                    }
                }
            }
        }
    }

    private static void saveCustomerStackToFile() throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter("customerstack.txt"))) {
            Iterator<Customer> iterator = customerStack.iterator();
            while (iterator.hasNext()) {
                Customer c = iterator.next();
                pw.println(c.getCustomerId());
            }
        }
    }

    private static void loadCustomerStackFromFile() throws IOException {
        File file = new File("customerstack.txt");
        if (!file.exists()) return;
        LinkedList<Integer> tempIds = new LinkedList<>();
        try (Scanner fs = new Scanner(file)) {
            while (fs.hasNextLine()) {
                String line = fs.nextLine().trim();
                if (line.isEmpty()) continue;
                try {
                    tempIds.addFirst(Integer.parseInt(line));
                } catch (NumberFormatException e) {
                    System.out.println("Invalid customer stack data: " + line);
                }
            }
        }
        for (Integer id : tempIds) {
            Customer customer = findCustomerById(id);
            if (customer != null) {
                customerStack.push(customer);
            }
        }
    }
}

