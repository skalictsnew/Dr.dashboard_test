package runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * TestRunner class for executing Cucumber features using the TestNG framework.
 */
@CucumberOptions(
        // Path to the feature files
        features = "src/test/resources/features/DoctorDashboard.feature",

        // Package where the Step Definition classes are located
        glue = {"steps"},

        // Plugins for reporting and console output
        plugin = {
                "pretty", // Prints the standard Cucumber output
                "html:target/cucumber-reports/cucumber.html", // Generates an HTML report
                "json:target/cucumber-reports/cucumber.json" // Generates a JSON report
        },
        // Set to true to make the console output more readable
        monochrome = true,
        // Set to true to only check if steps are defined, without executing
        dryRun = false
)
public class TestRunner extends AbstractTestNGCucumberTests {

    /**
     * Overrides the scenarios method to enable parallel execution of scenarios using TestNG.
     */
    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}