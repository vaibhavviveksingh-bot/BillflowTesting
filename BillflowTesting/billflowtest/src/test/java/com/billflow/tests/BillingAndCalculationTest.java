package com.billflow.tests;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Verifies New Bill validations, live GST/discount calculations, bill saving, preview, and stock decrement.
 */
public class BillingAndCalculationTest extends BaseTest {

    @Test(priority = 1)
    public void verifySaveBillDisabledWithoutItems() {
        ensureSuiteUserLoggedIn();
        navigateTo("Bills");
        waitVisible(By.xpath("//h2[normalize-space()='Bills & Invoices']"));

        click(By.xpath("//button[contains(normalize-space(),'New Bill')]"));
        waitVisible(By.xpath("//h3[normalize-space()='New Bill']"));

        WebElement saveButton = waitVisible(By.xpath("//button[contains(normalize-space(),'Save Bill')]"));
        Assert.assertFalse(saveButton.isEnabled(), "Save Bill must remain disabled when no items are added.");
        System.out.println("Empty bill validation (Save Bill disabled) verified.");
    }

    @Test(priority = 2)
    public void verifyGstAndDiscountCalculationInNewBill() {
        ensureSuiteUserLoggedIn();
        ensureProductExists();
        ensureCustomerExists();

        prepareSampleGstBillInModal();

        String subtotal = waitVisible(By.xpath("//span[normalize-space()='Subtotal']/following-sibling::span")).getText();
        String discount = waitVisible(By.xpath("//span[normalize-space()='Discount Amount']/following-sibling::span")).getText();
        String tax = waitVisible(By.xpath("//span[normalize-space()='Tax (GST)']/following-sibling::span")).getText();
        String total = waitVisible(By.xpath("//span[normalize-space()='Total']/following-sibling::span")).getText();

        Assert.assertEquals(subtotal, "₹500.00");
        Assert.assertEquals(discount, "-₹50.00");
        Assert.assertEquals(tax, "₹81.00");
        Assert.assertEquals(total, "₹531.00");
        System.out.println("GST (18%) and Discount (10%) calculation verified: Total = " + total);
    }

    @Test(priority = 3)
    public void verifySaveBillAndPreviewInvoice() {
        ensureSuiteUserLoggedIn();
        ensureInvoiceExists();

        Assert.assertTrue(
            waitVisible(By.xpath("//table//td[contains(.,'" + TEST_CUSTOMER_NAME + "')]")).isDisplayed()
        );
        Assert.assertTrue(waitVisible(By.xpath("//table//td[contains(.,'531.00')]")).isDisplayed());

        click(By.xpath("(//table//button[.//*[contains(@class,'lucide-eye')]])[1]"));
        waitForSpinners();

        Assert.assertTrue(waitVisible(By.xpath("//h3[normalize-space()='Bill Preview']")).isDisplayed());
        Assert.assertTrue(waitVisible(By.xpath("//h2[normalize-space()='Invoice']")).isDisplayed());
        Assert.assertTrue(
            waitVisible(By.xpath("//div[contains(@class,'fixed')]//p[normalize-space()='" + TEST_CUSTOMER_NAME + "']"))
                .isDisplayed()
        );
        System.out.println("Saved bill list and Bill Preview modal verified.");
    }

    @Test(priority = 4)
    public void verifyStockDecrementedAfterBill() {
        ensureSuiteUserLoggedIn();
        ensureInvoiceExists();

        navigateTo("Inventory");
        waitVisible(By.xpath("//h2[normalize-space()='Inventory Management']"));

        Assert.assertTrue(
            waitVisible(By.xpath("//main//p[normalize-space()='" + TEST_PRODUCT_NAME + "']")).isDisplayed()
        );
        Assert.assertTrue(waitVisible(By.xpath("//main//span[contains(.,'19 pcs')]")).isDisplayed());
        System.out.println("Inventory stock decrement (20 pcs -> 19 pcs) verified.");
    }
}
