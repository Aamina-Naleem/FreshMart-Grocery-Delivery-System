// State 4: the order was cancelled. Also a final state, no more actions are possible.
public class KU2636159CancelledState implements KU2636159OrderState {

    @Override
    public void placeOrder(KU2636159DeliveryOrder order) {
        throw new IllegalStateException("Order is cancelled.");
    }

    @Override
    public void dispatchOrder(KU2636159DeliveryOrder order) {
        throw new IllegalStateException("Order is cancelled.");
    }

    @Override
    public void deliverOrder(KU2636159DeliveryOrder order) {
        throw new IllegalStateException("Order is cancelled.");
    }

    @Override
    public void cancelOrder(KU2636159DeliveryOrder order) {
        throw new IllegalStateException("Order is already cancelled.");
    }

    @Override
    public String getName() {
        return "Cancelled";
    }
}
