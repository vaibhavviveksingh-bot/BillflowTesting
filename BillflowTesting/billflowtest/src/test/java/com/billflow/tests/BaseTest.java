package com.billflow.tests;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Shared Selenium WebDriver setup, teardown, authentication, navigation,
 * and idempotent test-data helpers for the BillFlow test suite.
 */
public class BaseTest {

    protected static final String BASE_URL =
        System.getProperty("billflow.url", "https://mobile-app-from-pdf-6hs6.bolt.host/");
    protected static final String SUITE_BUSINESS = "Vaibhav Test Store";
    protected static final String SUITE_OWNER = "Vaibhav Vivek Singh";
    protected static final String SUITE_PASSWORD = "BfTest#2026!Qx9z";

    protected static final String TEST_PRODUCT_NAME = "Wireless Mouse";
    protected static final String TEST_CUSTOMER_NAME = "Ravi Sharma";

    private static final String SUITE_EMAIL =
        "vaibhav.billflow." + System.currentTimeMillis() + "@gmail.com";
    private static boolean suiteAccountCreated = false;

    protected WebDriver driver;
    protected WebDriverWait wait;

    /**
     * Launches ChromeDriver before each test method and navigates to BillFlow.
     */
    @BeforeMethod
    public void setUp() {
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1440,900");

        driver = new ChromeDriver(options);
        if (headless) {
            driver.manage().window().setSize(new Dimension(1440, 900));
        } else {
            driver.manage().window().maximize();
        }
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.get(BASE_URL);
        waitForSpinners();
    }

    /**
     * Closes the browser session after each test method.
     */
    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void click(By locator) {
        waitClickable(locator).click();
    }

    protected void type(By locator, String text) {
        WebElement el = waitVisible(locator);
        el.click();
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);
        el.sendKeys(text);
    }

    protected void waitForSpinners() {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector("svg.animate-spin")));
    }

    protected void fillModalFieldByLabel(String labelText, String value) {
        By field = By.xpath(
            "//div[contains(@class,'fixed')]//form//label[contains(normalize-space(),'" + labelText
                + "')]/following-sibling::*[self::input or self::textarea][1]"
        );
        type(field, value);
    }

    protected void selectModalFieldByLabel(String labelText, String value) {
        By selectLocator = By.xpath(
            "//div[contains(@class,'fixed')]//form//label[contains(normalize-space(),'" + labelText
                + "')]/following-sibling::select[1]"
        );
        new Select(waitVisible(selectLocator)).selectByValue(value);
    }

    /**
     * Registers a new BillFlow account via the Create Account tab and waits for Dashboard load.
     */
    protected void createAccountAndLogin(String businessName, String ownerName, String email, String password) {
        click(By.xpath("//button[normalize-space()='Create Account']"));
        type(By.cssSelector("input[placeholder='My Shop']"), businessName);
        type(By.cssSelector("input[placeholder='John Doe']"), ownerName);
        type(By.cssSelector("input[type='email'][placeholder='you@example.com']"), email);
        type(By.cssSelector("input[type='password']"), password);
        click(By.cssSelector("form button[type='submit']"));
        waitVisible(By.xpath("//h2[contains(.,'Welcome back')]"));
        waitForSpinners();
        // Allow Auth.tsx's asynchronous profiles.insert() to complete before refreshing
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        driver.navigate().refresh();
        waitVisible(By.xpath("//h2[contains(.,'Welcome back')]"));
        waitForSpinners();
    }

    /**
     * Signs in using the Sign In form and waits for Dashboard load.
     */
    protected void signIn(String email, String password) {
        click(By.xpath("//button[normalize-space()='Sign In']"));
        type(By.cssSelector("input[type='email'][placeholder='you@example.com']"), email);
        type(By.cssSelector("input[type='password']"), password);
        click(By.cssSelector("form button[type='submit']"));
        waitVisible(By.xpath("//h2[contains(.,'Welcome back')]"));
        waitForSpinners();
    }

    /**
     * Logs in as the isolated per-suite test account, creating it on first use.
     */
    protected void ensureSuiteUserLoggedIn() {
        if (!suiteAccountCreated) {
            createAccountAndLogin(SUITE_BUSINESS, SUITE_OWNER, SUITE_EMAIL, SUITE_PASSWORD);
            suiteAccountCreated = true;
        } else {
            signIn(SUITE_EMAIL, SUITE_PASSWORD);
        }
    }

    protected String getSuiteEmail() {
        return SUITE_EMAIL;
    }

    /**
     * Navigates using the sidebar navigation menu, opening the mobile drawer if needed.
     */
    protected void navigateTo(String navLabel) {
        By navButton = By.xpath("//aside//nav//button[contains(normalize-space(),'" + navLabel + "')]");
        WebElement button = driver.findElement(navButton);
        if (!button.isDisplayed()) {
            click(By.cssSelector("header button:first-of-type"));
        }
        waitClickable(navButton).click();
        waitForSpinners();
    }

    /**
     * Ensures the default test product exists in the suite account before dependent tests run.
     */
    protected void ensureProductExists() {
        navigateTo("Products");
        waitVisible(By.xpath("//h2[normalize-space()='Products']"));
        if (!driver.findElements(By.xpath("//table//p[normalize-space()='" + TEST_PRODUCT_NAME + "']")).isEmpty()) {
            return;
        }
        click(By.xpath("//button[contains(normalize-space(),'Add Product')]"));
        fillModalFieldByLabel("Name *", TEST_PRODUCT_NAME);
        fillModalFieldByLabel("Description", "Ergonomic 2.4GHz wireless mouse");
        fillModalFieldByLabel("Selling Price *", "500");
        fillModalFieldByLabel("Cost Price", "350");
        fillModalFieldByLabel("Stock", "20");
        fillModalFieldByLabel("HSN Code", "8471");
        selectModalFieldByLabel("GST Rate (%)", "18");
        click(By.xpath("//div[contains(@class,'fixed')]//form//button[@type='submit']"));
        waitVisible(By.xpath("//table//p[normalize-space()='" + TEST_PRODUCT_NAME + "']"));
    }

    /**
     * Ensures the default test customer exists in the suite account before dependent tests run.
     */
    protected void ensureCustomerExists() {
        navigateTo("Customers");
        waitVisible(By.xpath("//h2[normalize-space()='Customers']"));
        if (!driver.findElements(By.xpath("//main//p[normalize-space()='" + TEST_CUSTOMER_NAME + "']")).isEmpty()) {
            return;
        }
        click(By.xpath("//button[contains(normalize-space(),'Add Customer')]"));
        fillModalFieldByLabel("Name *", TEST_CUSTOMER_NAME);
        fillModalFieldByLabel("Phone", "9876543210");
        fillModalFieldByLabel("Email", "ravi.sharma@example.com");
        fillModalFieldByLabel("Address", "123 MG Road");
        fillModalFieldByLabel("GSTIN", "27AAAAA0000A1Z5");
        click(By.xpath("//div[contains(@class,'fixed')]//form//button[@type='submit']"));
        waitVisible(By.xpath("//main//p[normalize-space()='" + TEST_CUSTOMER_NAME + "']"));
    }

    /**
     * Opens the New Bill modal and populates Ravi Sharma + Wireless Mouse + 10% discount.
     */
    protected void prepareSampleGstBillInModal() {
        navigateTo("Bills");
        waitVisible(By.xpath("//h2[normalize-space()='Bills & Invoices']"));
        click(By.xpath("//button[contains(normalize-space(),'New Bill')]"));
        waitVisible(By.xpath("//h3[normalize-space()='New Bill']"));

        Select customerSelect = new Select(waitVisible(
            By.xpath("//h4[normalize-space()='Customer']/following-sibling::div//select")
        ));
        for (WebElement opt : customerSelect.getOptions()) {
            if (opt.getText().contains(TEST_CUSTOMER_NAME)) {
                customerSelect.selectByVisibleText(opt.getText());
                break;
            }
        }

        WebElement gstCheckbox = waitVisible(
            By.xpath("//span[normalize-space()='GST Bill']/preceding-sibling::input[@type='checkbox']")
        );
        if (!gstCheckbox.isSelected()) {
            gstCheckbox.click();
        }

        click(By.xpath("//button[contains(normalize-space(),'Add Item')]"));
        waitVisible(By.xpath("//h3[normalize-space()='Select Product']"));
        click(By.xpath("//button[.//p[normalize-space()='" + TEST_PRODUCT_NAME + "']]"));

        WebElement discountInput = waitVisible(
            By.xpath("//span[normalize-space()='Discount (%)']/following-sibling::input")
        );
        discountInput.click();
        discountInput.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE, "10");
    }

    /**
     * Saves the open New Bill modal and reloads Bills so the saved invoice appears.
     */
    protected void saveBillAndReloadList() {
        WebElement saveButton = waitClickable(By.xpath("//button[contains(normalize-space(),'Save Bill')]"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", saveButton);
        saveButton.click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
            By.xpath("//h3[normalize-space()='New Bill']")
        ));
        navigateTo("Dashboard");
        navigateTo("Bills");
        waitVisible(By.xpath("//h2[normalize-space()='Bills & Invoices']"));
    }

    /**
     * Ensures at least one confirmed bill exists in the suite account.
     */
    protected void ensureInvoiceExists() {
        ensureProductExists();
        ensureCustomerExists();
        navigateTo("Bills");
        waitVisible(By.xpath("//h2[normalize-space()='Bills & Invoices']"));
        if (!driver.findElements(By.xpath("//table//td[contains(.,'" + TEST_CUSTOMER_NAME + "')]")).isEmpty()) {
            return;
        }
        prepareSampleGstBillInModal();
        saveBillAndReloadList();
    }
}
