package org.example.tests;

import com.microsoft.playwright.Locator;
import org.example.pages.LandingPage;
import org.example.pages.ProductPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class LoggedInProductTest extends AuthenticatedTest{

    private ProductPage productPage;

    @BeforeEach
    void launchLandingPageAndSelectProductForLoggedInUser(){
        LandingPage landingPage = new LandingPage(page, BASE_URL);
        landingPage.open();
        landingPage.openFirstInStockItem();
        this.productPage = new ProductPage(page, landingPage, BASE_URL);
        for (Locator item : productPage.grabProductPageElements()) {
            assertThat(item).isVisible();
        }
    }


    @Test
    void verifyLoggedInUserCanAddItemToBasket(){
        int numberOfProductsAdded = 1;
        productPage.addItemToCart();
        assertEquals(numberOfProductsAdded, productPage.basketValue(numberOfProductsAdded));

    }

    //It should be noted that the application allows the user
    //to hit the increment button indefinitely
    //allowing the basket to be in the 100s but in the input field
    //the maximum value is 99
    @Test
    void verifyBasketNumberMatchesNumberOfItemsAdded(){
        int numberOfProductsAdded = 101;
        productPage.addItemToCart(numberOfProductsAdded);
        assertEquals(numberOfProductsAdded, productPage.basketValue(numberOfProductsAdded));
    }

    @Test
    void verifyInputFieldMaxValueIs99(){
        String value98 = "98";

        productPage.enterValueInProductCountField(value98);
        assertFalse(productPage.getOrderCountErrorMessage(),
                "Order count message was displayed when user entered " +value98);

        String value99 = "99";
        productPage.enterValueInProductCountField(value99);
        assertFalse(productPage.getOrderCountErrorMessage(),
                "Order count message was displayed when user entered " +value99);

        String value100 = "100";
        productPage.enterValueInProductCountField(value100);
        assertTrue(productPage.getOrderCountErrorMessage(),
                "Order count message was NOT displayed when user entered " +value100);
    }

    @Test
    void verifyIncrementAndDecrementButton(){
        int incrementValue = 9;
        productPage.incrementValue(incrementValue);
        assertEquals((incrementValue + 1), productPage.getProductFieldCount(),
                "Product count field did not have the right value after incrementing");

        productPage.decrementValue(incrementValue);
        assertEquals(1, productPage.getProductFieldCount(),
                "Product count field did not have the right value after decrementing. Verify that the field value does NOT equal zero");

    }

}
