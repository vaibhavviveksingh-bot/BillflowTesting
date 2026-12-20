# BillflowTesting

## Project Overview
BillflowTesting is a Selenium WebDriver and TestNG-based automation testing project for the **BillFlow (Smart Billing & Invoice Manager)** web application deployed at `https://mobile-app-from-pdf-6hs6.bolt.host/`. It verifies authentication, user account creation, product & category management, customer management, GST & discount bill calculations, invoice preview, inventory stock updates, dashboard metrics, sales reports, and business settings.

## Technologies Used
- Java (JDK 17+)
- Selenium WebDriver (`4.55.0`)
- TestNG (`7.12.0`)
- Maven (`maven-surefire-plugin 3.5.4`)
- Eclipse IDE
- Google Chrome

## Modules Tested
- Authentication Landing Page & Mode Switching (`AuthPageTest`)
- Account Creation, Sign In / Sign Out & Auth Validations (`AuthValidationTest`)
- Products, Search Filtering & Categories (`ProductManagementTest`)
- Customers & Search Filtering (`CustomerManagementTest`)
- New Bill Validation, GST/Discount Calculation, Bill Preview & Stock Decrement (`BillingAndCalculationTest`)
- Dashboard Metrics, Sales Reports & Business Settings (`DashboardAndReportsTest`)

## Testing Summary

| Test Result | Count |
|---|---:|
| Total Test Cases | 18 |
| Passed | 18 |
| Failed | 0 |
| Skipped | 0 |
| Errors | 0 |

## Project Features
- Automated end-to-end browser testing using Selenium WebDriver and Chrome.
- Test suite orchestration using TestNG (`src/test/resources/testng.xml`).
- Positive functional flows and negative validation coverage (invalid credentials, weak password rejection, empty bill submission guard, empty search states).
- Per-suite isolated test account registration (`Vaibhav Test Store` / `Vaibhav Vivek Singh`) so runs are repeatable and self-contained.
- Automated Surefire and TestNG HTML/XML execution reports.

## How to Run
1. Clone this repository:
   ```bash
   git clone https://github.com/vaibhavviveksingh-bot/BillflowTesting.git
   ```
2. Import into Eclipse as an **Existing Maven Project** (or open in terminal).
3. Run the suite via Maven:
   ```bash
   mvn test
   ```
   Optional flags:
   - `-Dheadless=true` to run Chrome in headless mode
   - `-Dbillflow.url=<custom-url>` to override the target URL

## Test Reports
Maven Surefire and TestNG reports are generated in:

`target/surefire-reports`

## Author
Vaibhav Vivek Singh

GitHub: https://github.com/vaibhavviveksingh-bot/BillflowTesting
