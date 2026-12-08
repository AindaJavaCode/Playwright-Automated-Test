package org.example.pages;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import org.example.model.LandingPageData;

import java.util.ArrayList;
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

    }

    public void open() {
        page.navigate(baseUrl + "/product/" + landingPage.returnProductCode());
    }

    public String grabTitle(){
        return productName.innerText().trim();
    }


}
