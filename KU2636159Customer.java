import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

// Customer - a registered FreshMart customer.
// Keeps the personal details and the list of orders this customer has made.
public class KU2636159Customer {

    // validation patterns (regular expressions) used when registering/updating
    // NIC: old format = 9 digits + V or X, new format = 12 digits
    private static final Pattern NIC = Pattern.compile("^(\\d{9}[VvXx]|\\d{12})$");
    // Sri Lankan mobile/phone number: 10 digits starting with 0
    private static final Pattern PHONE = Pattern.compile("^0\\d{9}$");
    // simple email check: something@something.something
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final String nic;
    private String fullName;
    private String contactNumber;
    private String deliveryAddress;
    private String email;
    private final List<KU2636159DeliveryOrder> orders = new ArrayList<>();

    public KU2636159Customer(String nic, String fullName, String contactNumber, String deliveryAddress, String email) {
        this.nic = (nic == null) ? "" : nic.trim().toUpperCase();
        this.fullName = fullName;
        this.contactNumber = contactNumber;
        this.deliveryAddress = deliveryAddress;
        this.email = email;
    }

    // ---------- single-field checks, the menu uses these to re-ask just the wrong field ----------
    public static boolean isValidNic(String value) {
        return value != null && NIC.matcher(value.trim()).matches();
    }

    public static boolean isValidPhone(String value) {
        return value != null && PHONE.matcher(value.trim()).matches();
    }

    public static boolean isValidEmail(String value) {
        return value != null && EMAIL.matcher(value.trim()).matches();
    }

    // Checks all the registration details. Throws an exception with a message
    // if something is wrong, the menu class catches it and shows the message.
    public void registerAccount() {
        if (!isValidNic(nic)) {
            throw new IllegalArgumentException("Invalid NIC (use 9 digits + V/X, or 12 digits).");
        }
        validateDetails(fullName, contactNumber, deliveryAddress, email);
        // remove extra spaces once everything is valid
        fullName = fullName.trim();
        contactNumber = contactNumber.trim();
        deliveryAddress = deliveryAddress.trim();
        email = email.trim();
    }

    // lets the customer change contact number, address and email (NIC and name stay the same)
    public void updateAccount(String contact, String address, String newEmail) {
        validateDetails(fullName, contact, address, newEmail);
        this.contactNumber = contact.trim();
        this.deliveryAddress = address.trim();
        this.email = newEmail.trim();
    }

    // shared validation for registering and updating, so the rules are written only once
    private static void validateDetails(String name, String phone, String address, String mail) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (!isValidPhone(phone)) {
            throw new IllegalArgumentException("Invalid contact number (10 digits starting with 0).");
        }
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException("Delivery address is required.");
        }
        if (!isValidEmail(mail)) {
            throw new IllegalArgumentException("Invalid email address.");
        }
    }

    // shows all the products of one category
    public void browseProducts(KU2636159ProductCatalog catalog, KU2636159ProductCategory category) {
        List<KU2636159Product> list = catalog.getProductsByCategory(category);
        System.out.println("\n--- " + category + " ---");
        if (list.isEmpty()) {
            System.out.println("No products in this category.");
            return;
        }
        System.out.println(KU2636159Product.header());
        for (KU2636159Product p : list) {
            System.out.println(p);
        }
    }

    // search by product name or product id
    public void searchProducts(KU2636159ProductCatalog catalog, String keyword) {
        List<KU2636159Product> list = catalog.searchByNameOrId(keyword);
        if (list.isEmpty()) {
            System.out.println("No products match \"" + keyword + "\".");
            return;
        }
        System.out.println(KU2636159Product.header());
        for (KU2636159Product p : list) {
            System.out.println(p);
        }
    }

    // Saves a built order for this customer.
    // It also attaches the notifier (Observer pattern) and reserves the stock.
    public void placeOrder(KU2636159DeliveryOrder order) {
        order.attachObserver(new KU2636159CustomerNotifier(this));
        orders.add(order);
        for (KU2636159OrderItem item : order.getItems()) {
            item.getProduct().reduceStock(item.getQuantity());
        }
        order.notifyObservers("Your order has been placed (status: " + order.getStatusName() + ").");
    }

    // prints a table of this customer's orders
    public void viewOrderHistory() {
        if (orders.isEmpty()) {
            System.out.println("You have no orders yet.");
            return;
        }
        System.out.printf("%-10s %-12s %-15s %-18s %14s%n", "Order ID", "Delivery", "Time Slot", "Status", "Payable(LKR)");
        for (KU2636159DeliveryOrder o : orders) {
            System.out.printf("%-10s %-12s %-15s %-18s %,14.2f%n", o.getOrderId(), o.getDeliveryDate(),
                    o.getDeliveryTimeSlot(), o.getStatusName(), o.generateInvoice().getFinalAmount());
        }
    }

    // finds one of this customer's orders by id (null if it isn't theirs)
    public KU2636159DeliveryOrder findOrder(String orderId) {
        for (KU2636159DeliveryOrder o : orders) {
            if (o.getOrderId().equalsIgnoreCase(orderId.trim())) {
                return o;
            }
        }
        return null;
    }

    // Cancels an order. The State pattern decides if it is allowed -
    // it will throw an exception if the order is already Out for Delivery.
    public void cancelOrder(String orderId) {
        KU2636159DeliveryOrder order = findOrder(orderId);
        if (order == null) {
            throw new IllegalArgumentException("You have no order with ID " + orderId);
        }
        order.cancelOrder();
    }

    public String getNic() { return nic; }

    public String getFullName() { return fullName; }

    public String getContactNumber() { return contactNumber; }

    public String getDeliveryAddress() { return deliveryAddress; }

    public String getEmail() { return email; }

    public List<KU2636159DeliveryOrder> getOrders() { return Collections.unmodifiableList(orders); }
}
