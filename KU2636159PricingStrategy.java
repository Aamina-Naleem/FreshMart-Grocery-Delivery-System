import java.util.Map;

// STRATEGY PATTERN - the strategy interface.
// Each product category has its own delivery fee, discount and tax rule (Table 1).
// The billing code only talks to this interface, so it never needs to know which category it is.
public interface KU2636159PricingStrategy {

    // discount only applies when the order value is MORE than this (business rule)
    double DISCOUNT_THRESHOLD = 10000.0;

    // Maps each category to its strategy.
    // To add a new category: add it to the enum, write one new pricing class and add one line here.
    // None of the billing/decorator code has to change.
    Map<KU2636159ProductCategory, KU2636159PricingStrategy> REGISTRY = Map.of(
            KU2636159ProductCategory.VEGETABLES, new KU2636159VegetablesPricing(),
            KU2636159ProductCategory.FRUITS, new KU2636159FruitsPricing(),
            KU2636159ProductCategory.DAIRY, new KU2636159DairyPricing(),
            KU2636159ProductCategory.HOUSEHOLD_ESSENTIALS, new KU2636159HouseholdPricing());

    // gives back the right strategy for a category
    static KU2636159PricingStrategy forCategory(KU2636159ProductCategory category) {
        return REGISTRY.get(category);
    }

    double calculateDeliveryFee();

    // productTotal = total of this category, orderValue = total of the whole order
    double calculateDiscount(double productTotal, double orderValue);

    double calculateTax(double categorySubtotal);

    double getMinimumOrderValue();
}
