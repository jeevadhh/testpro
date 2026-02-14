package hooks;
import utils.Base;
import utils.ConfigReader;
import java.time.Duration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.chrome.ChromeDriver;

import io.cucumber.*;
import io.cucumber.java.After;
import io.cucumber.java.Before;
public class Hooks extends Base{
	private static final Logger logger=LogManager.getLogger(Hooks.class);
	@Before
	public void setUp() {
		//String browser=ConfigReader.getProperty("browser");
		//String url=ConfigReader.getProperty("url");
		logger.info("Launching browser");
		driver=new ChromeDriver();
		driver.manage().window().maximize();
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		driver.get("https://www.amazon.in");
		logger.info("Amazon website openede");
	}
	@After
	public void tearDown() {
		logger.info("clearing browser");
		if(driver!=null) {
			driver.quit();
		}
	}
}
