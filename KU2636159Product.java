// Product class - stores the details of one grocery item.

// All the fields are private (encapsulation) and are only changed through methods

// so that bad data like a negative price can be rejected.

public class KU2636159Product {



// if the quantity is this number or lower (but not 0) the product is "Low Stock".

// The brief doesn't say a number so I assumed 10.

public static final int LOW_STOCK_THRESHOLD = 10;



private final String productId; // unique id, cannot change after creation

private String productName;

private KU2636159ProductCategory category;

private double unitPrice; // price of ONE unit

private int stockQuantity;

private KU2636159StockStatus stockStatus;



public KU2636159Product(String productId, String productName, KU2636159ProductCategory category,

double unitPrice, int stockQuantity) {

// basic validation so we never create a product with missing details

if (productId == null || productId.isBlank()) {

throw new IllegalArgumentException("Product ID is required.");

}

if (productName == null || productName.isBlank()) {

throw new IllegalArgumentException("Product name is required.");

}

if (category == null) {

throw new IllegalArgumentException("Category is required.");

}

this.productId = productId.trim().toUpperCase();

this.productName = productName.trim();

this.category = category;

updatePrice(unitPrice); // reuse the methods below so the checks are in one place

updateStock(stockQuantity);

}



// changes the price, price must be more than 0

public void updatePrice(double newPrice) {

if (newPrice <= 0) {

throw new IllegalArgumentException("Unit price must be greater than zero.");

}

this.unitPrice = newPrice;

}



// sets the quantity and works out the stock status by itself

public void updateStock(int quantity) {

if (quantity < 0) {

throw new IllegalArgumentException("Stock quantity cannot be negative.");

}

this.stockQuantity = quantity;



if (quantity == 0) {

this.stockStatus = KU2636159StockStatus.OUT_OF_STOCK;

} else if (quantity <= LOW_STOCK_THRESHOLD) {

this.stockStatus = KU2636159StockStatus.LOW_STOCK;

} else {

this.stockStatus = KU2636159StockStatus.IN_STOCK;

}

}



// lets the administrator set the status by hand (requirement: update stock status)

public void setStockStatus(KU2636159StockStatus status) {

this.stockStatus = status;

}



// a product can only be ordered if it is "In Stock" (business rule)

public boolean checkAvailability() {

return stockStatus == KU2636159StockStatus.IN_STOCK && stockQuantity > 0;

}



// used when an order is placed - takes items out of stock

public void reduceStock(int qty) {

updateStock(Math.max(0, stockQuantity - qty));

}



// used when an order is cancelled - puts the items back

public void restoreStock(int qty) {

updateStock(stockQuantity + qty);

}



// ---------- getters and setters ----------

public String getProductId() { return productId; }



public String getProductName() { return productName; }



public void setProductName(String name) {

if (name == null || name.isBlank()) {

throw new IllegalArgumentException("Product name is required.");

}

this.productName = name.trim();

}



public KU2636159ProductCategory getCategory() { return category; }



public void setCategory(KU2636159ProductCategory category) { this.category = category; }



public double getUnitPrice() { return unitPrice; }



public int getStockQuantity() { return stockQuantity; }



public KU2636159StockStatus getStockStatus() { return stockStatus; }



// heading line for the product tables shown in the CLI

public static String header() {

return String.format("%-6s %-26s %-22s %12s %7s %-12s",

"ID", "Name", "Category", "Price(LKR)", "Qty", "Status");

}



// one row of the product table

@Override

public String toString() {

return String.format("%-6s %-26s %-22s %,12.2f %7d %-12s",

productId, productName, category, unitPrice, stockQuantity, stockStatus);

}

}