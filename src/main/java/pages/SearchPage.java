package pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class SearchPage {
    private WebDriver driver;
    private WebDriverWait wait;

    public SearchPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // Locators
    private By searchBox = By.id("twotabsearchtextbox");

    // Based on your HTML snippet: click the <a> that wraps the realme item
    private By realmeLink = By.xpath("//a[.//span[normalize-space()='realme']]");
    // (Optional) if you prefer clicking the checkbox icon inside the same <a>:
    // private By realmeCheckboxIcon = By.xpath("//a[.//span[normalize-space()='realme']]//i[contains(@class,'a-icon-checkbox')]");

    // Simple confirmation locator (kept from your code but made more flexible)
    private By appliedFilter = By.xpath("//*[contains(normalize-space(),'realme') and not(self::script)]");

    public void openAmazon() {
        driver.get("https://www.amazon.in");
    }

    public void searchProduct(String product) {
        WebElement sb = wait.until(ExpectedConditions.elementToBeClickable(searchBox));
        sb.clear();
        sb.sendKeys(product);
        sb.submit();
    }

    public void clickRealme() {
        // Wait for the 'realme' link to be present and clickable
        WebElement link = wait.until(ExpectedConditions.presenceOfElementLocated(realmeLink));
        scrollIntoView(link);

        // Prefer normal click; if intercepted, fallback to JS click
        try {
            wait.until(ExpectedConditions.elementToBeClickable(link)).click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", link);
        }

        // Optional: brief wait for any filter effect (results refresh, chips, etc.)
        try {
            wait.withTimeout(Duration.ofSeconds(10))
                .until(ExpectedConditions.presenceOfElementLocated(appliedFilter));
        } catch (Exception ignored) {
            // Not all variants expose a direct applied-filter element; safe to ignore
        }
    }
    

    public boolean isFilterApplied() {
        try {
            WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(appliedFilter));
            return el.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    // --- helper ---
    private void scrollIntoView(WebElement element) {
        try {
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", element);
        } catch (Exception ignored) {}
    }
    public void getAmazonChoiceProductDetails() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        // 1) Find the search result card that contains the "Amazon's Choice" badge
        By amazonsChoiceResult = By.xpath(
            "//div[@data-component-type='s-search-result'][.//span[@aria-label=\"Amazon's Choice\"]]"
        );

        WebElement result = wait.until(ExpectedConditions.visibilityOfElementLocated(amazonsChoiceResult));

        // 2) Extract title
        String title = "";
        try {
            WebElement titleEl = result.findElement(By.xpath(".//h2//span"));
            title = titleEl.getText().trim();
        } catch (Exception e) {
            title = "(title not found)";
        }

        // 3) Extract price (try offscreen full price first; else whole+fraction)
        String price = "";
        try {
            // Many Amazon cards hold the human-readable price in a-offscreen
            WebElement priceOffscreen = result.findElement(By.xpath(".//span[@class='a-price']//span[@class='a-offscreen']"));
            price = priceOffscreen.getText().trim(); // e.g., ₹10,499
        } catch (Exception e1) {
            try {
                WebElement whole = result.findElement(By.xpath(".//span[@class='a-price']//span[@class='a-price-whole']"));
                // fraction might be missing, so handle gracefully
                String wholePart = whole.getText().trim();              // e.g., 10,499
                String fractionPart = "";
                try {
                    WebElement fraction = result.findElement(By.xpath(".//span[@class='a-price']//span[@class='a-price-fraction']"));
                    fractionPart = fraction.getText().trim();           // e.g., 00
                } catch (Exception ignored) { }
                price = "₹" + wholePart + (fractionPart.isEmpty() ? "" : "." + fractionPart);
            } catch (Exception e2) {
                price = "(price not found)";
            }
        }

        // 4) (Optional) Get ASIN from the card
        String asin = "";
        try {
            asin = result.getAttribute("data-asin");
        } catch (Exception ignored) { }

        System.out.println("Amazon's Choice Product:");
        System.out.println("ASIN : " + asin);
        System.out.println("Title: " + title);
        System.out.println("Price: " + price);
    }
}
