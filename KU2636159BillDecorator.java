// Abstract decorator. It holds the BillComponent it is wrapping and by default just
// passes the calls on. The real decorators extend this and add their own step.
public abstract class KU2636159BillDecorator implements KU2636159BillComponent {

    protected final KU2636159BillComponent component;

    protected KU2636159BillDecorator(KU2636159BillComponent component) {
        this.component = component;
    }

    @Override
    public double calculateAmount() {
        return component.calculateAmount();
    }

    @Override
    public String getDescription() {
        return component.getDescription();
    }
}