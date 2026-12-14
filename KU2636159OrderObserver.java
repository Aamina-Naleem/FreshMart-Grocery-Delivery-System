// OBSERVER PATTERN - the observer interface.
// Anything that wants to be told about order changes implements update().
public interface KU2636159OrderObserver {

    // called by the order (the subject) every time something changes
    void update(KU2636159DeliveryOrder order, String message);
}
