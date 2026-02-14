package stepdefinitions;
import io.cucumber.java.en.*;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import pages.SearchPage;
import java.time.Duration;
public class SearchSteps {
	private static final Logger logger=LogManager.getLogger(SearchSteps.class);
	WebDriver driver;
	SearchPage searchPage;
	@Given("User opens Amazon website")
	public void user_opens_amazon_website() {
		driver=new ChromeDriver();
		driver.manage().window().maximize();
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		searchPage =new SearchPage(driver);
		searchPage.openAmazon();
	}
	
	@When("User searches for {string}")
	public void user_searches_for(String product) {
		logger.info("Searching for products:"+ product);
		searchPage.searchProduct(product);
	}
	@When("User clicks on brand {string}")
	public void user_click_on_brand(String brand) {
		searchPage.clickRealme();
	}
	@Then("Realme filter should be applied")
	public void realme_filter_should_be_applied() {
		Assert.assertTrue(searchPage.isFilterApplied());
		searchPage.getAmazonChoiceProductDetails();
		//driver.quit();
	}
}
