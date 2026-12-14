// State 2: the order is on the way.
// It can only be delivered now. Cancelling is NOT allowed (business rule).
public class KU2636159OutForDeliveryState implements KU2636159OrderState {

    @Override
    public void placeOrder(KU2636159DeliveryOrder order) {
        throw new IllegalStateException("Order is already placed.");
    }

    @Override
    public void dispatchOrder(KU2636159DeliveryOrder order) {
        throw new IllegalStateException("Order is already Out for Delivery.");
    }

    @Override
    public void deliverOrder(KU2636159DeliveryOrder order) {
        order.changeState(new KU2636159DeliveredState());      // Out for Delivery -> Delivered
    }

    @Override
    public void cancelOrder(KU2636159DeliveryOrder order) {
        // this is the rule from the brief: no cancelling once it is out for delivery
        throw new IllegalStateException("Cannot cancel: the order is already Out for Delivery.");
    }

    @Override
    public String getName() {
        return "Out for Delivery";
    }
}
