package com.billflow.tests;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Verifies the unauthenticated BillFlow landing page branding and auth form controls.
 */
public class AuthPageTest extends BaseTest {

    @Test(priority = 1)
    public void verifyAuthPageBrandingAndTitle() {
        Assert.assertEquals(driver.getTitle(), "Vite + React + TS");
        Assert.assertEquals(waitVisible(By.tagName("h1")).getText().trim(), "BillFlow");
        Assert.assertTrue(
            waitVisible(By.xpath("//p[contains(.,'Smart Billing & Invoice Manager')]")).isDisplayed()
        );
        System.out.println("BillFlow auth page branding and title verified.");
    }

    @Test(priority = 2)
    public void verifySignInFormFieldsDisplayed() {
        Assert.assertTrue(waitVisible(By.xpath("//button[normalize-space()='Sign In']")).isDisplayed());
        Assert.assertTrue(
            waitVisible(By.cssSelector("input[type='email'][placeholder='you@example.com']")).isDisplayed()
        );
        Assert.assertTrue(waitVisible(By.cssSelector("input[type='password']")).isDisplayed());
        Assert.assertEquals(
            waitVisible(By.cssSelector("form button[type='submit']")).getText().trim(),
            "Sign In"
        );
        System.out.println("Sign In form fields verified.");
    }

    @Test(priority = 3)
    public void verifySwitchToCreateAccountShowsExtraFields() {
        click(By.xpath("//button[normalize-space()='Create Account']"));

        Assert.assertTrue(waitVisible(By.cssSelector("input[placeholder='My Shop']")).isDisplayed());
        Assert.assertTrue(waitVisible(By.cssSelector("input[placeholder='John Doe']")).isDisplayed());
        Assert.assertEquals(
            waitVisible(By.cssSelector("form button[type='submit']")).getText().trim(),
            "Create Account"
        );
        System.out.println("Create Account tab and registration fields verified.");
    }
}
