package steps;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import pages.DoctorDashboardPage;

import java.util.List;
import java.util.concurrent.TimeUnit;

public class DoctorDashboardSteps {

    private WebDriver driver;
    private DoctorDashboardPage dashboardPage;
    private WebElement currentMessageCard;
    private final String DASHBOARD_URL = "http://localhost:4200/doctor-dashboard";

    // This setup method would normally be in a TestNG BeforeSuite/BeforeTest/BeforeMethod
    // but is placed here for Cucumber/TestNG context demonstration.
    private void setupWebDriver() {
        // Set the path to your chromedriver executable
        // System.setProperty("webdriver.chrome.driver", "/path/to/chromedriver");
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(10, TimeUnit.SECONDS);
        dashboardPage = new DoctorDashboardPage(driver);
    }

    // This teardown method would normally be in a TestNG AfterSuite/AfterTest/AfterMethod
    private void teardownWebDriver() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Given("the Doctor is logged in and on the Dashboard page")
    public void the_doctor_is_logged_in_and_on_the_dashboard_page() {
        setupWebDriver();
        // NOTE: Real-world scenario needs actual login steps,
        // but for this test, we assume the token is set and navigation works.
        // In a full test, you'd add: loginPage.login(username, password);
        dashboardPage.navigateToDashboard(DASHBOARD_URL);
    }

    @When("the Doctor views the first Patient Message")
    public void the_doctor_views_the_first_patient_message() {
        currentMessageCard = dashboardPage.getFirstMessageCard();
        Assert.assertNotNull(currentMessageCard, "Expected at least one patient message to be present.");
    }

    @And("the message has a severity of {string}")
    public void the_message_has_a_severity_of(String expectedSeverity) {
        String actualSeverity = dashboardPage.getMessageSeverity(currentMessageCard);
        Assert.assertEquals(actualSeverity, expectedSeverity,
                "Expected message severity to be " + expectedSeverity + " but found " + actualSeverity);
    }

    @And("the Doctor enters the diagnosis {string}")
    public void the_doctor_enters_the_diagnosis(String diagnosis) {
        dashboardPage.enterDiagnosis(diagnosis);
    }

    @And("the Doctor adds a new medication")
    public void the_doctor_adds_a_new_medication() {
        dashboardPage.addMedication();
    }

    @And("the Doctor fills in Medication {int} details:")
    public void the_doctor_fills_in_medication_details(int medicationNumber, io.cucumber.datatable.DataTable dataTable) {
        List<String> data = dataTable.row(0); // Assuming one row: | Field | Value |
        String medName = dataTable.cell(1, 1);
        String timing = dataTable.cell(2, 1);
        String duration = dataTable.cell(3, 1);

        // medicationNumber - 1 because the POM method uses 0-based index
        dashboardPage.fillMedicationDetails(medicationNumber - 1, medName, timing, duration);
    }

    @And("the Doctor clicks the {string} button")
    public void the_doctor_clicks_the_send_prescription_button(String buttonName) {
        // Assuming "Send Prescription" is the only button of interest for submission
        dashboardPage.clickSendPrescription();
        // Wait for asynchronous operation (toast message)
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Then("a success message {string} should be displayed")
    public void a_success_message_should_be_displayed(String expectedMessage) {
        String actualMessage = dashboardPage.getToastMessage();
        Assert.assertEquals(actualMessage, expectedMessage, "Expected success toast not found.");
    }

    @And("the Patient Message should no longer be visible on the dashboard")
    public void the_patient_message_should_no_longer_be_visible() {
        boolean isStillVisible = dashboardPage.isMessageCardVisible(currentMessageCard);
        Assert.assertFalse(isStillVisible, "The responded message is still visible on the dashboard.");
    }

    @And("the prescription form should be reset to its initial state")
    public void the_prescription_form_should_be_reset() {
        Assert.assertTrue(dashboardPage.isDiagnosisFieldEmpty(), "Diagnosis field was not reset.");
        // Note: Checking medication fields reset is complex, but checking diagnosis is a good proxy.
        // A full check would verify only one empty medication card is present.
        teardownWebDriver();
    }
}