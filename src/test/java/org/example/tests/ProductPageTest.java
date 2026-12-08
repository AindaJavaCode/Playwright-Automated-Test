package org.example.tests;

import com.microsoft.playwright.Response;
import org.example.pages.LandingPage;
import org.example.pages.ProductPage;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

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

}
