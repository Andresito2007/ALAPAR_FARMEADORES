package com.calidad;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

public abstract class AlaparTestBase {

    protected static final String BASE_URL = "https://alapar-utp.vercel.app";

    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeClass(alwaysRun = true)
    public void createDriver() {
        ChromeOptions options = new ChromeOptions();
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        options.setExperimentalOption("prefs", prefs);
        options.addArguments("--disable-features=PasswordLeakDetection");
        // On Linux (e.g. Wayland) a real Chrome window is unstable and crashes mid-run;
        // headless is stable. Windows keeps the visible browser as before.
        if (System.getProperty("os.name", "").toLowerCase().contains("linux")) {
            // Default on Linux: visible window using X11 (stable on Wayland via XWayland),
            // so you can watch the test run. Set ALAPAR_BROWSER=headless for CI/stable runs.
            if ("headless".equalsIgnoreCase(System.getenv("ALAPAR_BROWSER"))) {
                options.addArguments("--headless=new", "--no-sandbox", "--disable-gpu",
                        "--disable-dev-shm-usage", "--window-size=1920,1080");
            } else {
                options.addArguments("--ozone-platform=x11", "--disable-gpu",
                        "--window-size=1920,1080");
            }
        }
        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterClass(alwaysRun = true)
    public void closeDriver() {
        if (driver != null) {
            driver.quit();
        }
    }

    protected void open(String path) {
        driver.get(BASE_URL + path);
        driver.manage().deleteAllCookies();
        ((JavascriptExecutor) driver).executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
        driver.get(BASE_URL + path);
        wait.until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
        disableRevealAnimations();
    }

    /**
     * The site hides sections with a scroll-reveal animation (opacity: 0 on .reveal)
     * until the user scrolls to them. For tests we force those elements visible so
     * Selenium can interact without replicating the scroll. Elements hidden with the
     * `hidden` attribute or display:none stay hidden, so state assertions still work.
     */
    private void disableRevealAnimations() {
        ((JavascriptExecutor) driver).executeScript(
                "if (!document.getElementById('qa-no-reveal')) {" +
                "  var s = document.createElement('style');" +
                "  s.id = 'qa-no-reveal';" +
                "  s.textContent = '.reveal{opacity:1!important;transform:none!important;" +
                "transition:none!important;animation:none!important}';" +
                "  document.head.appendChild(s);" +
                "}");
    }

    protected static WebElement visible(WebDriver driver, WebDriverWait wait, By locator) {
        WebElement element = wait.until(d -> d.findElements(locator).stream()
                .filter(WebElement::isDisplayed).findFirst().orElse(null));
        // Center the element before a possible click. Selenium's default scroll can leave it
        // behind sticky headers, which makes the native click get intercepted.
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center',inline:'center',behavior:'instant'});",
                element);
        return element;
    }

    protected WebElement visible(By locator) {
        return visible(driver, wait, locator);
    }

    protected static String text(WebDriver driver, WebDriverWait wait, By locator) {
        return visible(driver, wait, locator).getText().trim();
    }

    protected static String textContent(WebDriver driver, WebDriverWait wait, By locator) {
        return wait.until(d -> {
            List<WebElement> all = d.findElements(locator);
            for (WebElement e : all) {
                String t = e.getAttribute("textContent");
                if (e.isDisplayed() && t != null && !t.trim().isEmpty()) {
                    return t.trim();
                }
            }
            for (WebElement e : all) {
                String t = e.getAttribute("textContent");
                if (t != null && !t.trim().isEmpty()) {
                    return t.trim();
                }
            }
            return null;
        });
    }

    protected static String value(WebDriver driver, WebDriverWait wait, By locator) {
        return visible(driver, wait, locator).getAttribute("value");
    }

    protected static int countVisible(WebDriver driver, By locator) {
        return (int) driver.findElements(locator).stream().filter(WebElement::isDisplayed).count();
    }

    protected int countVisible(By locator) {
        return countVisible(driver, locator);
    }

    protected static double money(String value) {
        return Double.parseDouble(value.replace("−", "-").replaceAll("[^0-9.-]", ""));
    }
}
