package org.example.tests;

import org.example.model.LandingPageData;
import org.example.pages.LandingPage;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LandingPageTest extends BaseTest {


    @Test
    void userSearchReturnsCorrectItems(){
        LandingPage landingPage = new LandingPage(page, BASE_URL);
        landingPage.open();
        LandingPageData lpData = new LandingPageData();
        lpData.setSearchTerm1("pliers");
        landingPage.searchForItem(lpData);
        List<String> products = landingPage.cycleThroughReturnedItems();

        for(String product : products){
            System.out.println(product);
            assertTrue(product.toLowerCase().contains(lpData.getSearchTerm1()));
        }

    }

}
