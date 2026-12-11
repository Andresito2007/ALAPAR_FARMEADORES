package com.calidad;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class CarritoPage {

    private static final By SIDE_CART = By.id("carritoLateral");
    private static final By SIDE_LINES = By.cssSelector("#carritoLateral li.linea-carrito[data-clave]");
    private static final By ALL_LINES = By.cssSelector("li.linea-carrito[data-clave]");
    private static final By PAGE_LINES = By.cssSelector("#carritoLleno li.linea-carrito[data-clave]");
    private static final By RESERVE_MODAL = By.id("modalReserva");
    private static final By RESERVE_SUBJECT = By.id("reservaMateria");
    private static final By MODAL_MORE_HOURS = By.cssSelector("#modalReserva [data-horas='1']");
    private static final By MODAL_HOURS = By.id("reservaHoras");
    private static final By ADD_TO_CART = By.xpath("//button[@type='submit' and contains(., 'Añadir al carrito')]");
    private static final By REVIEW_LINK = By.xpath("//div[@id='carritoLateral']//a[contains(., 'Revisar y reservar')]");
    private static final By SUBTOTAL = By.cssSelector(".resumen-carrito > div:nth-of-type(2) dd");
    private static final By DISCOUNT = By.cssSelector(".resumen-carrito .is-descuento dd");
    private static final By TOTAL = By.cssSelector(".resumen-carrito .is-total dd");
    private static final By EMPTY_STATE = By.id("carritoVacio");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public CarritoPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void addTutor(String tutorId, String subjectCode, int hours) {
        if (isDisplayed(SIDE_CART)) {
            closeSideCart();
        }
        AlaparTestBase.visible(driver, wait, By.cssSelector("button[data-agregar-tutor='" + tutorId + "']")).click();
        AlaparTestBase.visible(driver, wait, RESERVE_MODAL);
        new Select(AlaparTestBase.visible(driver, wait, RESERVE_SUBJECT)).selectByValue(subjectCode);
        for (int i = 1; i < hours; i++) {
            AlaparTestBase.visible(driver, wait, MODAL_MORE_HOURS).click();
        }
        wait.until(d -> AlaparTestBase.text(d, wait, MODAL_HOURS).equals(hours + " h"));
        AlaparTestBase.visible(driver, wait, ADD_TO_CART).click();
        wait.until(d -> d.findElements(RESERVE_MODAL).stream().noneMatch(WebElement::isDisplayed));
        wait.until(d -> AlaparTestBase.countVisible(d, SIDE_LINES) > 0);
    }

    public void closeSideCart() {
        AlaparTestBase.visible(driver, wait, By.cssSelector("#carritoLateral .btn-close")).click();
        wait.until(d -> d.findElements(SIDE_CART).stream().noneMatch(WebElement::isDisplayed));
    }

    public void goToCartPage() {
        AlaparTestBase.visible(driver, wait, REVIEW_LINK).click();
        wait.until(d -> d.getCurrentUrl().contains("/carrito"));
        wait.until(d -> AlaparTestBase.countVisible(d, PAGE_LINES) > 0);
    }

    public List<WebElement> lines() {
        return driver.findElements(PAGE_LINES).stream().filter(WebElement::isDisplayed).toList();
    }

    public boolean hasLine(String key) {
        return AlaparTestBase.countVisible(driver, By.cssSelector(lineCss(key))) > 0;
    }

    public boolean hasLineForTutor(String tutorId) {
        return driver.findElements(ALL_LINES).stream().filter(WebElement::isDisplayed)
                .anyMatch(line -> line.getAttribute("data-clave").startsWith(tutorId + "|"));
    }

    public String keyForTutor(String tutorId) {
        return lines().stream().map(line -> line.getAttribute("data-clave"))
                .filter(key -> key.startsWith(tutorId + "|")).findFirst()
                .orElseThrow(() -> new AssertionError("No hay línea de carrito para el tutor " + tutorId));
    }

    public int hours(String key) {
        return (int) AlaparTestBase.money(AlaparTestBase.text(driver, wait, By.cssSelector(lineCss(key) + " output")));
    }

    public void changeHours(String key, int delta) {
        String action = delta > 0 ? "mas" : "menos";
        int target = hours(key) + delta;
        for (int i = 0; i < Math.abs(delta); i++) {
            AlaparTestBase.visible(driver, wait,
                    By.cssSelector(lineCss(key) + " [data-carrito-accion='" + action + "']")).click();
        }
        wait.until(d -> (int) AlaparTestBase.money(
                AlaparTestBase.text(d, wait, By.cssSelector(lineCss(key) + " output"))) == target);
    }

    public void removeLine(String key) {
        AlaparTestBase.visible(driver, wait,
                By.cssSelector(lineCss(key) + " [data-carrito-accion='quitar']")).click();
        wait.until(d -> d.findElements(By.cssSelector(lineCss(key))).stream().noneMatch(WebElement::isDisplayed));
    }

    public void emptyCart() {
        By clear = By.cssSelector("button[data-carrito-accion='vaciar']");
        AlaparTestBase.visible(driver, wait, clear).click();
        wait.until(d -> AlaparTestBase.text(d, wait, clear).contains("¿Seguro?"));
        AlaparTestBase.visible(driver, wait, clear).click();
        wait.until(d -> AlaparTestBase.countVisible(d, PAGE_LINES) == 0);
    }

    public double subtotal() {
        return AlaparTestBase.money(AlaparTestBase.text(driver, wait, SUBTOTAL));
    }

    public double discount() {
        return AlaparTestBase.money(AlaparTestBase.text(driver, wait, DISCOUNT));
    }

    public double total() {
        return AlaparTestBase.money(AlaparTestBase.text(driver, wait, TOTAL));
    }

    public boolean discountVisible() {
        return isDisplayed(DISCOUNT);
    }

    public String summaryValue(String label) {
        return AlaparTestBase.text(driver, wait, By.xpath("//dl[contains(@class, 'resumen-carrito')]"
                + "//dt[normalize-space(.)='" + label + "']/following-sibling::dd[1]"));
    }

    public String tutorButtonText(String tutorId) {
        return AlaparTestBase.text(driver, wait,
                By.cssSelector("button[data-agregar-tutor='" + tutorId + "'] [data-texto]"));
    }

    public String cartCount() {
        return AlaparTestBase.text(driver, wait, By.cssSelector("span[data-carrito-num]"));
    }

    public String announcement() {
        return AlaparTestBase.textContent(driver, wait, By.id("carritoAnuncio"));
    }

    public String sideCartInfo() {
        return AlaparTestBase.textContent(driver, wait, SIDE_LINES);
    }

    public boolean emptyStateVisible() {
        return isDisplayed(EMPTY_STATE);
    }

    public boolean cartSectionVisible() {
        return isDisplayed(By.id("carritoLleno"));
    }

    private boolean isDisplayed(By locator) {
        return AlaparTestBase.countVisible(driver, locator) > 0;
    }

    private static String lineCss(String key) {
        return "#carritoLleno li.linea-carrito[data-clave='" + key + "']";
    }
}
