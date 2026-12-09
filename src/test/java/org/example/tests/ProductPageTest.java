package org.example.tests;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Response;
import org.example.pages.LandingPage;
import org.example.pages.ProductPage;
import org.junit.jupiter.api.Test;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ProductPageTest extends BaseTest {

    //Verifies the title on the card on the landing page
    //Matches the title within the description on the product page
    @Test
    void verifyProductTitleMatchesCardDescription(){
        LandingPage landingPage = new LandingPage(page, BASE_URL);
        landingPage.open();
        String lpProductName = landingPage.returnProductName();
        landingPage.selectProduct();
        ProductPage productPage = new ProductPage(page, landingPage, BASE_URL);
        String ppProductName = productPage.grabTitle();
        System.out.println(lpProductName);
        System.out.println(ppProductName);
        assertEquals(lpProductName, ppProductName);
    }

    @Test
    void verifyProductPageLoadsCorrectly() {
        LandingPage landingPage = new LandingPage(page, BASE_URL);
        landingPage.open();
        landingPage.selectProduct();
        ProductPage productPage = new ProductPage(page, landingPage, BASE_URL);

        for (Locator item : productPage.grabProductPageElements()) {
            assertThat(item).isVisible();
        }

        if(productPage.getImage()){
            System.out.println("Image is loaded on product page successfully");
        } else{
            System.out.println("Image is not loaded successfully. It could have a broken link");
        }

        assertTrue(productPage.getImage());
    }

//changed github email

}
