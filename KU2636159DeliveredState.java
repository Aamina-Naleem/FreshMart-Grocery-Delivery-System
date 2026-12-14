// State 3: the order reached the customer. This is a final state, nothing else can happen.
public class KU2636159DeliveredState implements KU2636159OrderState {

    @Override
    public void placeOrder(KU2636159DeliveryOrder order) {
        throw new IllegalStateException("Order is already placed.");
    }

    @Override
    public void dispatchOrder(KU2636159DeliveryOrder order) {
        throw new IllegalStateException("Order has already been delivered.");
    }

    @Override
    public void deliverOrder(KU2636159DeliveryOrder order) {
        throw new IllegalStateException("Order has already been delivered.");
    }

    @Override
    public void cancelOrder(KU2636159DeliveryOrder order) {
        throw new IllegalStateException("Cannot cancel: the order has been delivered.");
    }

    @Override
    public String getName() {
        return "Delivered";
    }
}
