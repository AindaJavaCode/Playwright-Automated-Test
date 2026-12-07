package org.example.pages;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import org.example.model.LandingPageData;

import java.util.ArrayList;
import java.util.List;

public class LandingPage {


    private final Page page;
    private final String baseUrl;

    private final Locator searchBar;
    private final Locator searchButton;
    private final Locator items;


    public LandingPage(Page page, String baseUrl) {
        this.page = page;
        this.baseUrl = baseUrl;

        this.searchBar = page.getByTestId("search-query");
        this.searchButton = page.getByTestId("search-submit");
        this.items = page.getByTestId("product-name");

    }

    public void open() {
        page.navigate(baseUrl);
    }

    public void searchForItem(LandingPageData data){
        page.waitForResponse(
                r -> r.url().contains("/products/search") && r.status() == 200 || r.status() == 204,
                () -> {
                    searchBar.fill(data.getSearchTerm1());
                });
        //waitForSearchCompletion();
    }

    public List<String> cycleThroughReturnedItems(){
        List<String> returnedItems = new ArrayList<>();
        for (int i = 0; i < items.count(); i++) {
            returnedItems.add(items.nth(i).innerText());
        }

        return returnedItems;
    }

    public void waitForSearchCompletion(){
        Response response = page.waitForResponse(
                r -> r.url().equals("https://api.practicesoftwaretesting.com/products/search") && r.status() == 200 || r.status() == 204,
                searchButton::click);

        items.first().waitFor();
        List<Locator> all = items.all();
    }
}


