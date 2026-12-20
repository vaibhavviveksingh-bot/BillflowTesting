package com.billflow.tests;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Verifies customer creation and search filtering in BillFlow.
 */
public class CustomerManagementTest extends BaseTest {

    @Test(priority = 1)
    public void verifyAddCustomerAndDisplayCard() {
        ensureSuiteUserLoggedIn();
        ensureCustomerExists();

        Assert.assertTrue(
            waitVisible(By.xpath("//main//p[normalize-space()='" + TEST_CUSTOMER_NAME + "']")).isDisplayed()
        );
        Assert.assertTrue(
            waitVisible(By.xpath("//main//p[contains(.,'GSTIN: 27AAAAA0000A1Z5')]")).isDisplayed()
        );
        System.out.println("Customer creation and card details verified.");
    }

    @Test(priority = 2)
    public void verifyCustomerSearchFilter() {
        ensureSuiteUserLoggedIn();
        ensureCustomerExists();

        By searchBox = By.cssSelector("input[placeholder='Search by name, phone, or email...']");
        type(searchBox, "Ravi");
        Assert.assertTrue(
            waitVisible(By.xpath("//main//p[normalize-space()='" + TEST_CUSTOMER_NAME + "']")).isDisplayed()
        );

        type(searchBox, "UnknownCustomer999");
        Assert.assertTrue(
            waitVisible(By.xpath("//p[normalize-space()='No customers found.']")).isDisplayed()
        );
        System.out.println("Customer search filter and empty-search state verified.");
    }
}
