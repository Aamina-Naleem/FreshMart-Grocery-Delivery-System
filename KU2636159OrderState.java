// STATE PATTERN - this is the state interface.
// Every order status (Placed, Out for Delivery, Delivered, Cancelled) implements these
// four actions. Each state decides by itself whether the action is allowed or not,
// so DeliveryOrder doesn't need a big if/else on the status.
public interface KU2636159OrderState {

    void placeOrder(KU2636159DeliveryOrder order);

    void dispatchOrder(KU2636159DeliveryOrder order);

    void deliverOrder(KU2636159DeliveryOrder order);

    void cancelOrder(KU2636159DeliveryOrder order);

    // name shown to the customer, e.g. "Out for Delivery"
    String getName();
}
