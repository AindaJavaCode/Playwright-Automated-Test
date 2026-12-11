package org.example.pages;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import org.example.model.LandingPageData;
import java.util.ArrayList;
import java.util.List;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

public class LandingPage {


    private final Page page;
    private final String baseUrl;

    private final Locator searchBar;
    private final Locator searchButton;
    private final Locator items;
    private final Locator card;
    private final Locator productTitle;
    private final Locator nextPageButton;

    public LandingPage(Page page, String baseUrl) {
        this.page = page;
        this.baseUrl = baseUrl;

        this.searchBar = page.getByTestId("search-query");
        this.searchButton = page.getByTestId("search-submit");
        this.items = page.getByTestId("product-name");
        this.card = page.locator("a[data-test^='product-']").first();
        this.productTitle = page.locator("h5[data-test^='product-name']").first();
        //this.inStockProduct = items.filter(new Locator.FilterOptions().setHasNot(page.locator("span.float-start.text-danger")));
        this.nextPageButton = page.getByTestId("pagination-next");

    }

    public void open() {
        page.navigate(baseUrl);
    }

    public void searchForItem(LandingPageData data) {
        searchBar.fill(data.getSearchTerm1());
        waitForSearchCompletion();
    }

    public List<String> cycleThroughReturnedItems() {
        List<String> returnedItems = new ArrayList<>();
        for (int i = 0; i < items.count(); i++) {
            returnedItems.add(items.nth(i).innerText());
        }

        return returnedItems;
    }

    public void waitForSearchCompletion() {
        Response response = page.waitForResponse(
                r -> r.url().contains("/products/search") && (r.status() == 200 || r.status() == 204),
                searchButton::click);

        // Results have arrived, now the DOM just needs to render them
        items.first().waitFor();
        List<Locator> all = items.all();
    }

    public void selectProduct() {
        Response response = page.waitForResponse(
                r -> r.url().contains("/products/") && (r.status() == 200 || r.status() == 204),
                items.first()::click);
    }

    public String returnProductCode() {
        String dataTest = card.getAttribute("data-test");  // "product-01M9B64RXM8GGPZMTA073PGYG4"
        return dataTest.replace("product-", "");
    }

    public String returnProductName() {
        return productTitle.innerText().trim();
    }

    public void openFirstInStockItem() {
        System.out.println("Product count: " + items.count());
        items.first().waitFor();
        List<Locator> allItems = items.all();
        List<Locator> inStockProduct = allItems.stream()
                .filter(item -> item.locator("span.float-start.text-danger").count() == 0)
                .toList();

        while (inStockProduct.isEmpty()) {
            if (isLastPage()) {
                throw new AssertionError("No in-stock product found on any page");
            }
            goToNextPage();
        }

        Locator inStock = inStockProduct.getFirst();
        inStock.click();
    }

    private boolean isLastPage() {
        if (nextPageButton.count() == 0) {
            return true; // no pagination at all
        }
        // Assumes the <li> around Next gets the "disabled" class on the last page
        String cssClass = nextPageButton.locator("xpath=..").getAttribute("class");
        return cssClass != null && cssClass.contains("disabled");
    }

    private void goToNextPage() {
        String previousFirst = items.first().getAttribute("href");
        nextPageButton.click();
        // Retries until the new page of products has replaced the old one
        assertThat(items.first()).not().hasAttribute("href", previousFirst);
    }
}


