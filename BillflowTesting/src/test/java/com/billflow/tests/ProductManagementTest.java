package com.billflow.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Verifies product creation, search filtering, and category creation in BillFlow.
 */
public class ProductManagementTest extends BaseTest {

    @Test(priority = 1)
    public void verifyAddProductAndDisplayInList() {
        ensureSuiteUserLoggedIn();
        ensureProductExists();

        Assert.assertTrue(
            waitVisible(By.xpath("//table//p[normalize-space()='" + TEST_PRODUCT_NAME + "']")).isDisplayed()
        );
        Assert.assertTrue(
            waitVisible(By.xpath("//table//td[contains(.,'500.00')]")).isDisplayed()
        );
        System.out.println("Product creation and display verified.");
    }

    @Test(priority = 2)
    public void verifyProductSearchFilter() {
        ensureSuiteUserLoggedIn();
        ensureProductExists();

        By searchBox = By.cssSelector("input[placeholder='Search by name or HSN code...']");
        type(searchBox, TEST_PRODUCT_NAME);
        Assert.assertTrue(
            waitVisible(By.xpath("//table//p[normalize-space()='" + TEST_PRODUCT_NAME + "']")).isDisplayed()
        );

        type(searchBox, "NonExistentItem999");
        Assert.assertTrue(
            waitVisible(By.xpath("//p[normalize-space()='No products found.']")).isDisplayed()
        );
        System.out.println("Product search filter and empty-search state verified.");
    }

    @Test(priority = 3)
    public void verifyCreateCategory() {
        ensureSuiteUserLoggedIn();
        navigateTo("Products");
        waitVisible(By.xpath("//h2[normalize-space()='Products']"));

        click(By.xpath("//button[normalize-space()='Categories']"));
        type(By.cssSelector("input[placeholder='New category name']"), "Electronics");
        click(By.xpath("//input[@placeholder='New category name']/following-sibling::button[@type='submit']"));

        // Modal closes on save; re-open Categories to verify persistence
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
            By.cssSelector("input[placeholder='New category name']")
        ));
        click(By.xpath("//button[normalize-space()='Categories']"));

        Assert.assertTrue(
            waitVisible(By.xpath("//div[contains(@class,'fixed')]//span[normalize-space()='Electronics']"))
                .isDisplayed()
        );
        System.out.println("Category creation verified.");
    }
}
