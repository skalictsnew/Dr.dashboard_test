package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DoctorDashboardPage {

    private final WebDriver driver;

    // --- Selectors for Core Elements ---
    private final By logoutButton = By.cssSelector(".logout-button");
    private final By statusBox = By.cssSelector(".status-box");
    private final By allMessageCards = By.cssSelector(".message-card");
    private final By diagnosisField = By.cssSelector(".prescription-form .input-field[name='diagnosis']");
    private final By addMedicationButton = By.xpath("//button[contains(text(), 'Add Medication')]");
    private final By sendPrescriptionButton = By.xpath("//button[contains(text(), 'Send Prescription')]");
    private final By notificationToast = By.cssSelector(".notification");

    public DoctorDashboardPage(WebDriver driver) {
        this.driver = driver;
    }

    // --- Core Actions ---

    public void navigateToDashboard(String url) {
        // Assuming login is handled elsewhere, navigate directly to dashboard
        driver.get(url);
    }

    public WebElement getFirstMessageCard() {
        // Assumes messages are loaded, waiting for loader to disappear would be ideal
        List<WebElement> cards = driver.findElements(allMessageCards);
        return cards.isEmpty() ? null : cards.get(0);
    }

    public String getMessageSeverity(WebElement messageCard) {
        return messageCard.findElement(By.cssSelector(".severity-tag")).getText().trim();
    }

    // --- Prescription Form Actions ---

    public void enterDiagnosis(String diagnosis) {
        driver.findElement(diagnosisField).sendKeys(diagnosis);
    }

    public void addMedication() {
        driver.findElement(addMedicationButton).click();
    }

    /**
     * Fills out the details for a specific medication card (0-indexed).
     */
    public void fillMedicationDetails(int index, String name, String timing, String duration) {
        // Select the specific medication card (index + 1 for nth-child)
        WebElement medCard = driver.findElement(By.cssSelector(".medication-card:nth-child(" + (index + 1) + ")"));

        // 1. Name
        medCard.findElement(By.cssSelector("input[name='medicationName" + index + "']")).sendKeys(name);

        // 2. Timing (Select dropdown)
        Select timingSelect = new Select(medCard.findElement(By.cssSelector("select[name='dosageTiming" + index + "']")));
        timingSelect.selectByVisibleText(timing);

        // 3. Duration
        WebElement durationInput = medCard.findElement(By.cssSelector("input[name='durationDays" + index + "']"));
        // Clear the default value '1' and enter new duration
        durationInput.clear();
        durationInput.sendKeys(duration);

        // 4. Start Date (Ensure it's today)
        // Note: The HTML template sets the default date correctly via Angular logic,
        // so we don't strictly need to set it here unless we need a different date.
        // For robustness, we can ensure the date field is present.
        medCard.findElement(By.cssSelector("input[name='startDate" + index + "']"));
    }

    public void clickSendPrescription() {
        driver.findElement(sendPrescriptionButton).click();
    }

    // --- Validation/Assertion Getters ---

    public String getToastMessage() {
        return driver.findElement(notificationToast).getText().trim();
    }

    public boolean isMessageCardVisible(WebElement messageCard) {
        try {
            return messageCard.isDisplayed();
        } catch (org.openqa.selenium.NoSuchElementException e) {
            return false;
        }
    }

    public boolean isDiagnosisFieldEmpty() {
        return driver.findElement(diagnosisField).getAttribute("value").isEmpty();
    }
}