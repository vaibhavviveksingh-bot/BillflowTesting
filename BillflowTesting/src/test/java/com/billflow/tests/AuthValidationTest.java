package com.billflow.tests;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * Verifies account creation, sign-in/sign-out flows, and negative authentication validations.
 */
public class AuthValidationTest extends BaseTest {

    @Test(priority = 1)
    public void verifyCreateAccountLogsIntoDashboard() {
        ensureSuiteUserLoggedIn();

        String greeting = waitVisible(By.xpath("//h2[contains(.,'Welcome back')]")).getText();
        Assert.assertTrue(greeting.contains(SUITE_OWNER), "Expected greeting with owner name, got: " + greeting);
        Assert.assertTrue(
            waitVisible(By.xpath("//p[contains(.,'" + SUITE_BUSINESS + "')]")).isDisplayed()
        );
        System.out.println("Create Account flow and Dashboard greeting verified.");
    }

    @Test(priority = 2)
    public void verifySignOutAndSignIn() {
        ensureSuiteUserLoggedIn();

        click(By.xpath("//aside//button[contains(normalize-space(),'Sign Out')]"));
        Assert.assertTrue(waitVisible(By.xpath("//button[normalize-space()='Sign In']")).isDisplayed());

        signIn(getSuiteEmail(), SUITE_PASSWORD);
        Assert.assertTrue(
            waitVisible(By.xpath("//h2[contains(.,'Welcome back')]")).getText().contains(SUITE_OWNER)
        );
        System.out.println("Sign Out and Sign In flow verified.");
    }

    @Test(priority = 3)
    public void verifyInvalidLoginShowsError() {
        type(By.cssSelector("input[type='email'][placeholder='you@example.com']"), getSuiteEmail());
        type(By.cssSelector("input[type='password']"), "WrongPassword#999!");
        click(By.cssSelector("form button[type='submit']"));

        String errorText = waitVisible(By.cssSelector("form div.text-red-600")).getText();
        Assert.assertFalse(errorText.isEmpty(), "Expected authentication error banner for invalid login.");
        System.out.println("Invalid login error verified: " + errorText);
    }

    @Test(priority = 4)
    public void verifyWeakPasswordSignupShowsError() {
        click(By.xpath("//button[normalize-space()='Create Account']"));
        type(By.cssSelector("input[placeholder='My Shop']"), SUITE_BUSINESS);
        type(By.cssSelector("input[placeholder='John Doe']"), SUITE_OWNER);
        type(
            By.cssSelector("input[type='email'][placeholder='you@example.com']"),
            "vaibhav.weak." + System.currentTimeMillis() + "@gmail.com"
        );
        type(By.cssSelector("input[type='password']"), "TestPassword123!");
        click(By.cssSelector("form button[type='submit']"));

        String errorText = waitVisible(By.cssSelector("form div.text-red-600")).getText();
        Assert.assertTrue(
            errorText.toLowerCase().contains("weak") || errorText.toLowerCase().contains("password"),
            "Expected weak password validation message, got: " + errorText
        );
        System.out.println("Weak password signup validation verified: " + errorText);
    }
}
