// The concrete observer. It sends a notification to the customer who owns the order.
// Since this is a console application the "notification" is printed on the screen,
// in a real system this would send an email or SMS.
public class KU2636159CustomerNotifier implements KU2636159OrderObserver {

    private final KU2636159Customer customer;

    public KU2636159CustomerNotifier(KU2636159Customer customer) {
        this.customer = customer;
    }

    @Override
    public void update(KU2636159DeliveryOrder order, String message) {
        sendNotification(order, message);
    }

    public void sendNotification(KU2636159DeliveryOrder order, String message) {
        System.out.println("\n  >> [NOTIFICATION to " + customer.getFullName() + " <" + customer.getEmail() + ">] "
                + "Order " + order.getOrderId() + ": " + message);
    }
}
