import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// BUILDER PATTERN - builds a DeliveryOrder step by step.
// The customer, products, date and time slot are set one at a time and then build()
// creates the order. Before creating it, all the order rules from the brief are checked.
public class KU2636159OrderBuilder {

    // the time slots a customer can choose from (the brief doesn't list them, so assumed)
    public static final List<String> TIME_SLOTS = List.of("09:00 - 12:00", "12:00 - 15:00", "15:00 - 18:00");

    private KU2636159Customer customer;
    private final List<KU2636159OrderItem> items = new ArrayList<>();
    private LocalDate deliveryDate;
    private String deliveryTimeSlot;
    private KU2636159OrderState initialStatus = new KU2636159PlacedState(); // every new order starts as Placed

    // each setter returns "this" so the calls can be chained together
    public KU2636159OrderBuilder setCustomer(KU2636159Customer c) {
        this.customer = c;
        return this;
    }

    // adds a product with a quantity. If the product is already in the order the
    // quantities are added together instead of making a second line.
    public KU2636159OrderBuilder addProduct(KU2636159Product product, int quantity) {
        if (product == null) {
            throw new IllegalArgumentException("Product not found.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1.");
        }
        for (KU2636159OrderItem item : items) {
            if (item.getProduct() == product) {
                item.addQuantity(quantity);
                return this;
            }
        }
        items.add(new KU2636159OrderItem(product, quantity));
        return this;
    }

    // takes a product out of the cart (the customer may change their mind)
    public KU2636159OrderBuilder removeProduct(String productId) {
        boolean removed = items.removeIf(i -> i.getProduct().getProductId().equalsIgnoreCase(productId.trim()));
        if (!removed) {
            throw new IllegalArgumentException("That product is not in your cart.");
        }
        return this;
    }

    // read-only view of the cart so the menu can display it
    public List<KU2636159OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    // running total of the cart (before discount, delivery fee and tax)
    public double getCurrentTotal() {
        double sum = 0;
        for (KU2636159OrderItem item : items) {
            sum += item.getSubtotal();
        }
        return sum;
    }

    public KU2636159OrderBuilder setDeliveryDate(LocalDate date) {
        this.deliveryDate = date;
        return this;
    }

    public KU2636159OrderBuilder setDeliveryTimeSlot(String slot) {
        this.deliveryTimeSlot = slot;
        return this;
    }

    public KU2636159OrderBuilder setInitialStatus(KU2636159OrderState state) {
        this.initialStatus = state;
        return this;
    }

    // Checks all the business rules and returns a list of every problem found.
    // I collect all the errors (instead of stopping at the first) so the customer
    // can fix everything in one go.
    public List<String> getValidationErrors() {
        List<String> errors = new ArrayList<>();

        if (customer == null) {
            errors.add("A customer is required.");
        }
        // rule: an order must have at least one product
        if (items.isEmpty()) {
            errors.add("Order must contain at least one product.");
        }

        double productTotal = 0;
        double requiredMinimum = 0;
        KU2636159ProductCategory strictest = null;

        for (KU2636159OrderItem item : items) {
            KU2636159Product p = item.getProduct();

            // rule: every product must be In Stock
            if (!p.checkAvailability()) {
                errors.add(p.getProductName() + " is not In Stock (" + p.getStockStatus() + ").");
            } else if (item.getQuantity() > p.getStockQuantity()) {
                // also make sure there are enough units left
                errors.add("Only " + p.getStockQuantity() + " of " + p.getProductName()
                        + " available (requested " + item.getQuantity() + ").");
            }

            productTotal += item.getSubtotal();

            // remember the highest minimum order value among the categories in the order
            double min = KU2636159PricingStrategy.forCategory(p.getCategory()).getMinimumOrderValue();
            if (min > requiredMinimum) {
                requiredMinimum = min;
                strictest = p.getCategory();
            }
        }

        // minimum order value check (Table 1)
        if (!items.isEmpty() && productTotal < requiredMinimum) {
            errors.add(String.format("Minimum order value for %s is LKR %,.2f (order total LKR %,.2f).",
                    strictest, requiredMinimum, productTotal));
        }

        // rule: delivery date must be chosen and cannot be today (no same-day delivery)
        if (deliveryDate == null) {
            errors.add("Delivery date is required.");
        } else if (!deliveryDate.isAfter(LocalDate.now())) {
            errors.add("Same-day or past delivery is not allowed; choose a later date.");
        }

        // rule: a delivery time slot must be chosen
        if (deliveryTimeSlot == null || !TIME_SLOTS.contains(deliveryTimeSlot)) {
            errors.add("A valid delivery time slot is required.");
        }

        if (!(initialStatus instanceof KU2636159PlacedState)) {
            errors.add("A new order must start in the Placed state.");
        }
        return errors;
    }

    // true when there are no errors
    public boolean validateOrder() {
        return getValidationErrors().isEmpty();
    }

    // creates the order, but only if everything is valid
    public KU2636159DeliveryOrder build() {
        List<String> errors = getValidationErrors();
        if (!errors.isEmpty()) {
            throw new IllegalStateException(String.join("\n  - ", errors));
        }
        return new KU2636159DeliveryOrder(customer, items, deliveryDate, deliveryTimeSlot, initialStatus);
    }
}
