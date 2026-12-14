// State 1: the order has been placed and is waiting.
// From here it can be dispatched or cancelled.
public class KU2636159PlacedState implements KU2636159OrderState {

    @Override
    public void placeOrder(KU2636159DeliveryOrder order) {
        throw new IllegalStateException("Order is already placed.");
    }

    @Override
    public void dispatchOrder(KU2636159DeliveryOrder order) {
        order.changeState(new KU2636159OutForDeliveryState()); // Placed -> Out for Delivery
    }

    @Override
    public void deliverOrder(KU2636159DeliveryOrder order) {
        throw new IllegalStateException("Order must go Out for Delivery before it can be delivered.");
    }

    @Override
    public void cancelOrder(KU2636159DeliveryOrder order) {
        order.changeState(new KU2636159CancelledState());      // allowed, still before Out for Delivery
    }

    @Override
    public String getName() {
        return "Placed";
    }
}
