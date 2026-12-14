import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// ProductCatalog - keeps the list of all products FreshMart sells.
// An ArrayList is used because the catalog is small and we mostly loop through it.
public class KU2636159ProductCatalog {

    private final List<KU2636159Product> products = new ArrayList<>();

    // adds a new product, the product id must be unique
    public void addProduct(KU2636159Product product) {
        if (searchById(product.getProductId()) != null) {
            throw new IllegalArgumentException("Product ID " + product.getProductId() + " already exists.");
        }
        products.add(product);
    }

    // removes a product using its id
    public void removeProduct(String productId) {
        KU2636159Product p = searchById(productId);
        if (p == null) {
            throw new IllegalArgumentException("No product with ID " + productId);
        }
        products.remove(p);
    }

    // finds one product by id, returns null if there is no match
    public KU2636159Product searchById(String productId) {
        if (productId == null) {
            return null;
        }
        for (KU2636159Product p : products) {
            if (p.getProductId().equalsIgnoreCase(productId.trim())) {
                return p;
            }
        }
        return null;
    }

    // finds products whose name contains the keyword (not case sensitive)
    public List<KU2636159Product> searchByName(String keyword) {
        List<KU2636159Product> result = new ArrayList<>();
        if (keyword == null || keyword.isBlank()) {
            return result;
        }
        for (KU2636159Product p : products) {
            if (p.getProductName().toLowerCase().contains(keyword.trim().toLowerCase())) {
                result.add(p);
            }
        }
        return result;
    }

    // the customer can type either a name or an id, so check both.
    // the id match is put first and we make sure the same product isn't listed twice
    public List<KU2636159Product> searchByNameOrId(String keyword) {
        List<KU2636159Product> result = searchByName(keyword);
        KU2636159Product byId = searchById(keyword);
        if (byId != null && !result.contains(byId)) {
            result.add(0, byId);
        }
        return result;
    }

    // all products of one category (used for browsing and the inventory view)
    public List<KU2636159Product> getProductsByCategory(KU2636159ProductCategory category) {
        List<KU2636159Product> result = new ArrayList<>();
        for (KU2636159Product p : products) {
            if (p.getCategory() == category) {
                result.add(p);
            }
        }
        return result;
    }

    // read-only copy so other classes can't change the list directly
    public List<KU2636159Product> getProducts() {
        return Collections.unmodifiableList(products);
    }
}
