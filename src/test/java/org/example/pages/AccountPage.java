package org.example.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.List;

public class AccountPage {

    private static final String PATH = "/auth/account";
    private final Page page;
    private final String baseUrl;

    private final Locator favourites;
    private final Locator profile;
    private final Locator invoices;
    private final Locator messages;


    public AccountPage(Page page, String baseUrl) {
        this.page = page;
        this.baseUrl = baseUrl;

        this.favourites = page.getByTestId("nav-favorites");
        this.profile = page.getByTestId("nav-profile");
        this.invoices = page.getByTestId("nav-invoices");
        this.messages = page.getByTestId("nav-messages");
    }

    public void open() {
        page.navigate(baseUrl + PATH);
    }


    public List<Locator> myAccountBars(){
        return List.of(favourites, profile, invoices, messages);

    }

}
