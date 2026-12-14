import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

// DeliveryOrder - one order placed by a customer.
// It plays two roles:
//   1. the "context" of the State pattern (it holds currentState)
//   2. the "subject" of the Observer pattern (it keeps a list of observers to notify)
public class KU2636159DeliveryOrder {

    private static int counter = 1000;      // used to make order ids like ORD-1001

    private final String orderId;
    private final KU2636159Customer customer;
    private final List<KU2636159OrderItem> items;
    private final LocalDate orderDate;
    private final LocalDate deliveryDate;
    private final String deliveryTimeSlot;
    private double totalAmount;             // product total (before discount, fee and tax)
    private KU2636159OrderState currentState;
    private final List<KU2636159OrderObserver> observers = new ArrayList<>();
    private KU2636159Invoice invoice;       // created the first time it is needed

    // the constructor is package-private on purpose, so orders can only be created
    // through the OrderBuilder (which checks all the rules first)
    KU2636159DeliveryOrder(KU2636159Customer customer, List<KU2636159OrderItem> items, LocalDate deliveryDate,
                           String timeSlot, KU2636159OrderState initialState) {
        counter++;
        this.orderId = "ORD-" + counter;
        this.customer = customer;
        this.items = new ArrayList<>(items);
        this.orderDate = LocalDate.now();
        this.deliveryDate = deliveryDate;
        this.deliveryTimeSlot = timeSlot;
        this.currentState = initialState;
        calculateTotal();
    }

    public void addItem(KU2636159OrderItem item) {
        items.add(item);
        calculateTotal();
        invoice = null;   // the old invoice is out of date now, so it will be made again
    }

    // "DeliveryOrder generates Invoice" (from the class diagram).
    // The invoice is made only once and then the same one is reused, so the
    // preview and the final invoice always have the same invoice id.
    public KU2636159Invoice generateInvoice() {
        if (invoice == null) {
            invoice = new KU2636159Invoice(this);
        }
        return invoice;
    }

    public KU2636159Invoice getInvoice() {
        return invoice;
    }

    // product total = sum of all the item subtotals
    public double calculateTotal() {
        double sum = 0;
        for (KU2636159OrderItem item : items) {
            sum += item.calculateSubtotal();
        }
        totalAmount = sum;
        return sum;
    }

    // totals per category, needed because every category has its own discount and tax.
    // An EnumMap is used since the keys are enum values (and it keeps them in order).
    public Map<KU2636159ProductCategory, Double> getCategorySubtotals() {
        Map<KU2636159ProductCategory, Double> map = new EnumMap<>(KU2636159ProductCategory.class);
        for (KU2636159OrderItem item : items) {
            map.merge(item.getProduct().getCategory(), item.getSubtotal(), Double::sum);
        }
        return map;
    }

    // ---------- State pattern: the order passes the request to its current state ----------
    public void dispatchOrder() {
        currentState.dispatchOrder(this);
    }

    public void deliverOrder() {
        currentState.deliverOrder(this);
    }

    public void cancelOrder() {
        currentState.cancelOrder(this);   // this throws an exception if cancelling isn't allowed
        // only reached when the cancel worked, so put the stock back
        for (KU2636159OrderItem item : items) {
            item.getProduct().restoreStock(item.getQuantity());
        }
    }

    // called by the state classes to move the order to the next state
    public void changeState(KU2636159OrderState newState) {
        String oldName = currentState.getName();
        currentState = newState;
        // every status change automatically tells the customer (Observer pattern)
        notifyObservers("Status changed: " + oldName + " -> " + newState.getName());
    }

    // ---------- Observer pattern: this order is the subject ----------
    public void attachObserver(KU2636159OrderObserver o) {
        if (!observers.contains(o)) {
            observers.add(o);
        }
    }

    public void detachObserver(KU2636159OrderObserver o) {
        observers.remove(o);
    }

    public void notifyObservers(String message) {
        for (KU2636159OrderObserver o : observers) {
            o.update(this, message);
        }
    }

    // ---------- getters ----------
    public String getOrderId() { return orderId; }

    public KU2636159Customer getCustomer() { return customer; }

    public List<KU2636159OrderItem> getItems() { return Collections.unmodifiableList(items); }

    public LocalDate getOrderDate() { return orderDate; }

    public LocalDate getDeliveryDate() { return deliveryDate; }

    public String getDeliveryTimeSlot() { return deliveryTimeSlot; }

    public double getTotalAmount() { return totalAmount; }

    public KU2636159OrderState getCurrentState() { return currentState; }

    public String getStatusName() { return currentState.getName(); }
}
