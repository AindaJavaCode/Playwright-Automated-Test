package org.example.pages;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import java.util.List;

public class ProductPage {

    private final Page page;
    private final LandingPage landingPage;
    private final String baseUrl;

    private final Locator productName;
    private final Locator incrementProductButton;
    private final Locator decrementProductButton;
    private final Locator productCountField;
    private final Locator addToCartButton;
    private final Locator addToFavouritesButton;
    private final Locator productDescription;
    private final Locator productImage;
    private final Locator co2Chart;
    private final Locator price;


    public ProductPage(Page page, LandingPage landingPage, String baseUrl) {
        this.page = page;
        this.landingPage = landingPage;
        this.baseUrl = baseUrl;

        this.productName = page.getByTestId("product-name");
        this.incrementProductButton = page.getByTestId("increase-quantity");
        this.decrementProductButton = page.getByTestId("decrease-quantity");
        this.productCountField = page.getByTestId("quantity");
        this.addToCartButton = page.getByTestId("add-to-cart");
        this.addToFavouritesButton = page.getByTestId("add-to-favorites");
        this.productDescription = page.getByTestId("product-description");
        this.productImage = page.locator("//img[@class='figure-img img-fluid']");
        this.co2Chart = page.getByTestId("co2-rating-badge");
        this.price = page.getByTestId("unit-price");

    }

    public void open() {
        page.navigate(baseUrl + "/product/" + landingPage.returnProductCode());
    }

    public String grabTitle(){
        return productName.innerText().trim();
    }

    public List<Locator> grabProductPageElements(){
        return List.of(incrementProductButton, decrementProductButton, productCountField, addToCartButton,
                addToFavouritesButton, productDescription, co2Chart, price);
    }

    public boolean getImage(){
        if(productImage.isVisible()){
            productImage.evaluate("(img) => img.complete && img.naturalWidth > 0");
            return true;
        }
        return false;
    }


}
