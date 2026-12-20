package com.billflow.tests;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Verifies Dashboard metrics, Sales Reports totals, and Settings profile pre-population.
 */
public class DashboardAndReportsTest extends BaseTest {

    @Test(priority = 1)
    public void verifyDashboardMetricsAndRecentBills() {
        ensureSuiteUserLoggedIn();
        ensureInvoiceExists();

        navigateTo("Dashboard");
        waitVisible(By.xpath("//h2[contains(.,'Welcome back')]"));

        Assert.assertTrue(waitVisible(By.xpath("//p[normalize-space()=\"Today's Sales\"]")).isDisplayed());
        Assert.assertTrue(waitVisible(By.xpath("//p[normalize-space()='Total Bills']")).isDisplayed());
        Assert.assertTrue(waitVisible(By.xpath("//h3[normalize-space()='Recent Bills']")).isDisplayed());
        Assert.assertTrue(waitVisible(By.xpath("//*[contains(text(),'531.00')]")).isDisplayed());
        System.out.println("Dashboard metrics and Recent Bills verified.");
    }

    @Test(priority = 2)
    public void verifySalesReportsAndSettingsProfile() {
        ensureSuiteUserLoggedIn();
        ensureInvoiceExists();

        navigateTo("Reports");
        waitVisible(By.xpath("//h2[normalize-space()='Sales Reports']"));
        Assert.assertTrue(waitVisible(By.xpath("//p[normalize-space()='Total Sales']")).isDisplayed());
        Assert.assertTrue(waitVisible(By.xpath("//*[contains(text(),'531.00')]")).isDisplayed());
        Assert.assertTrue(waitVisible(By.xpath("//*[contains(text(),'81.00')]")).isDisplayed());

        navigateTo("Settings");
        waitVisible(By.xpath("//h2[normalize-space()='Settings']"));
        String businessVal = waitVisible(
            By.xpath("//label[normalize-space()='Business Name']/following-sibling::input[1]")
        ).getAttribute("value");
        String ownerVal = waitVisible(
            By.xpath("//label[normalize-space()='Owner Name']/following-sibling::input[1]")
        ).getAttribute("value");

        Assert.assertEquals(businessVal, SUITE_BUSINESS);
        Assert.assertEquals(ownerVal, SUITE_OWNER);
        System.out.println("Sales Reports and Settings business profile verified.");
    }
}
