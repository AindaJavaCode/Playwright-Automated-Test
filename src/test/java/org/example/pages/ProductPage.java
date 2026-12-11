package org.example.pages;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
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
    private final Locator orderCountErrorMessage;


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
        this.orderCountErrorMessage = page.locator("//div[@aria-label='You can order at most 99 of this product.']");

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
        return (Boolean) productImage.evaluate("(img) => img.complete && img.naturalWidth > 0");
    }

    public void addItemToCart(){
        addToCartButton.click();
        Locator addedToBasketMessage = page.locator("//div[@aria-label='Product added to shopping cart.']");
        //assert is done here as declaring locator outside the message would
        //throw an error as message only exists on screen and
        //in the DOM when add to basket button is clicked
        assertThat(addedToBasketMessage).isVisible();
    }

    public void addItemToCart(int number){
        for(int i = 0; i < number; i++){
            addToCartButton.click();
        }
        List<Locator> addedToBasketMessage = page.locator("//div[@aria-label='Product added to shopping cart.']").all();
        assertThat(addedToBasketMessage.getLast()).isVisible();
    }

    public int basketValue(int expectedValue){
        waitForBasketValue(expectedValue);
        String basketNumberValue = page.getByTestId("cart-quantity").innerText();
        return Integer.parseInt(basketNumberValue);
    }

    public void waitForBasketValue(int expectedValue) {
        assertThat(page.getByTestId("cart-quantity"))
                .hasText(String.valueOf(expectedValue));
    }

    public void enterValueInProductCountField(String count){
        productCountField.fill(count);
    }

    public boolean getOrderCountErrorMessage(){
        return orderCountErrorMessage.isVisible();
    }

    public void incrementValue(int incrementValue){
        for(int i = 0; i < incrementValue; i++){
            incrementProductButton.click();
        }
    }

    public void decrementValue(int incrementValue) {
        for (int i = 0; i < (incrementValue + 4); i++) {
            decrementProductButton.click();
        }

    }

    public int getProductFieldCount(){
        return Integer.parseInt(productCountField.inputValue());
    }

}
