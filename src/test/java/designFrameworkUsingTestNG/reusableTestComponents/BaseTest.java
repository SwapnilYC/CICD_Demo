package designFrameworkUsingTestNG.reusableTestComponents;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Properties;

import org.apache.commons.io.FileUtils;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import designFrameworkUsingTestNG.pageObjects.LandingPage;

public class BaseTest {
	public WebDriver driver;
	public LandingPage landingPage;

	public WebDriver initializeDriver() throws IOException {

		// Properties from properties class
		Properties prop = new Properties();
		String rootDir = System.getProperty("user.dir");
		String fileDir = rootDir + "/src/main/java/designFrameworkUsingTestNG/resources/";
		FileInputStream fisObj1 = new FileInputStream(fileDir + "GlobalData.properties");
		prop.load(fisObj1);

		// Extract browser value from Maven command line e.g. mvn test -PRegression
		// -DBrowser=firefox
//		String browserName = System.getProperty("Browser"); // accepting Global values for system level
//															// parameters/properties from maven command

		// Check that whether browser got value from command line if not set from
		// properties file
//		String browser = (browserName != null) ? browserName.trim().toLowerCase() : (prop.getProperty("Browser").trim().toLowerCase());
		String browser = System.getProperty("Browser", prop.getProperty("Browser")).trim().toLowerCase(); // search for
																											// global
																											// Browser
																											// value
																											// from
																											// Maven CLI
																											// else set
																											// to value
																											// from
																											// .Fproperties
																											// file

		// Compare browser value & initialize webdriver accordingly
		if (browser.contains("chrome")) {

			if (browser.contains("headLess")) {
				ChromeOptions options = new ChromeOptions();
				options.addArguments("headLess");
				driver = new ChromeDriver(options);
			} else
				driver = new ChromeDriver();

		} else if (browser.contains("edge")) {
			if (browser.contains("headLess")) {
				EdgeOptions options = new EdgeOptions();
				options.addArguments("headLess");
				driver = new EdgeDriver(options);
			} else
				driver = new EdgeDriver();
		} else if (browser.contains("firefox")) {
			if (browser.contains("headLess")) {
			FirefoxOptions options = new FirefoxOptions();
			options.addArguments("headLess");
			driver = new FirefoxDriver(options);
			}else
				driver = new FirefoxDriver();
		}
		driver.manage().window().setSize(new Dimension(1920, 1080));
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
		return driver;
	}

	@BeforeMethod(alwaysRun = true)
	public void launchApp() throws IOException {
		this.driver = initializeDriver();
		landingPage = new LandingPage(driver);
		landingPage.goTo();
	}

	@AfterMethod(alwaysRun = true)
	public void tearDown() {
		this.driver.manage().deleteAllCookies();
		this.driver.quit();
	}

// convert jasonData TO Map
	public static List<HashMap<String, String>> getJsonDataToMap(String filePath)
			throws JsonMappingException, JsonProcessingException {

		String jsonFilePath = filePath;
		String jsonContent;
		// convert jason to string (inbuilt)
		try {
			jsonContent = new String(Files.readAllBytes(Paths.get(jsonFilePath)));
		} catch (Exception e) {
			throw new RuntimeException("Error reading JSON file", e);
		}

		// convert string into list of Hashmaps (Must use jackson dataBind dependency)
		ObjectMapper mapper = new ObjectMapper();
		List<HashMap<String, String>> data = mapper.readValue(jsonContent,
				new TypeReference<List<HashMap<String, String>>>() {
				});
		return data;
	}

// Take screenshot on failure
	public String getScreenShot(String testCaseName, WebDriver driver) throws IOException {
		String rootDir = System.getProperty("user.dir");
		String screenShotsPath = rootDir + "/Reports/ExtentScreenShots/" + testCaseName + ".png";
		TakesScreenshot ts = (TakesScreenshot) driver; // driver is initialized inside initialization method. So at this
														// point driver has no life. Hence life is coming from listeners
		File src = ts.getScreenshotAs(OutputType.FILE);
		File dest = new File(screenShotsPath);
		FileUtils.copyFile(src, dest);
		return screenShotsPath;
	}

}
