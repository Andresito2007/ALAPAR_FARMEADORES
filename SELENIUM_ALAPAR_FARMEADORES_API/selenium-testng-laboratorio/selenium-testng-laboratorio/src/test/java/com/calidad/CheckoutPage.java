package com.calidad;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class CheckoutPage {

    private static final By ACCESS = By.id("accesoRequerido");
    private static final By DEMO_LOGIN = By.id("entrarDemo");
    private static final By DATA_PANEL = By.id("datosReserva");
    private static final By FORM = By.id("formularioReserva");
    private static final By PHONE = By.id("telefono");
    private static final By OFFER_GROUP = By.cssSelector("[data-campo='ofrece']");
    private static final By OFFER = By.id("ofrece");
    private static final By AVAILABILITY = By.id("disponibilidad");
    private static final By ACCEPT = By.id("acepto");
    private static final By SUBMIT = By.xpath("//form[@id='formularioReserva']//button[@type='submit']");
    private static final By INVALID = By.cssSelector("#formularioReserva .is-invalid");
    private static final By FEEDBACK = By.cssSelector("#formularioReserva .invalid-feedback");
    private static final By TOAST = By.cssSelector("#avisoGlobal .toast-body");
    private static final By CASHIER = By.id("modalCaja");
    private static final By CARD_TAB = By.id("cajaPestanaTarjeta");
    private static final By USE_TEST_CARD = By.cssSelector("[data-usar-prueba]");
    private static final By CARD_NUMBER = By.id("cajaNumero");
    private static final By CARD_NAME = By.id("cajaNombre");
    private static final By CARD_EXPIRY = By.id("cajaVence");
    private static final By CARD_CVC = By.id("cajaCvc");
    private static final By PAY = By.xpath("//form[@class='caja__form']//button[@type='submit' and contains(., 'Pagar $')]");
    private static final By CASHIER_ERROR = By.cssSelector(".caja__error");
    private static final By SUCCESS = By.cssSelector(".caja-exito h3");
    private static final By FOLIO = By.cssSelector(".recibo__folio");
    private static final By CONFIRMATION = By.id("avisoReserva");
    private static final By CONFIRMATION_TITLE = By.cssSelector("[data-aviso-titulo]");

    private final WebDriver driver;
    private final WebDriverWait wait;

    public CheckoutPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public void enterDemo() {
        AlaparTestBase.visible(driver, wait, ACCESS);
        AlaparTestBase.visible(driver, wait, DEMO_LOGIN).click();
        AlaparTestBase.visible(driver, wait, DATA_PANEL);
        AlaparTestBase.visible(driver, wait, FORM);
    }

    public void fill(String phone, String availability, boolean accept) {
        fillField(PHONE, phone);
        fillField(AVAILABILITY, availability);
        WebElement check = AlaparTestBase.visible(driver, wait, ACCEPT);
        if (check.isSelected() != accept) {
            check.click();
        }
    }

    public void chooseOfferedSubject(String subjectCode) {
        if (AlaparTestBase.countVisible(driver, OFFER_GROUP) > 0) {
            new Select(AlaparTestBase.visible(driver, wait, OFFER)).selectByValue(subjectCode);
        }
    }

    public void submitReservation() {
        AlaparTestBase.visible(driver, wait, SUBMIT).click();
    }

    public boolean waitForInvalidFields(int minimum) {
        try {
            return wait.until(d -> AlaparTestBase.countVisible(d, INVALID) >= minimum);
        } catch (Exception e) {
            return false;
        }
    }

    public String visibleFeedback() {
        return String.join(" | ", driver.findElements(FEEDBACK).stream()
                .filter(WebElement::isDisplayed).map(WebElement::getText).toList());
    }

    public boolean hasToast(String expected) {
        try {
            return wait.until(d -> d.findElements(TOAST).stream()
                    .anyMatch(e -> e.isDisplayed() && e.getText().contains(expected)));
        } catch (Exception e) {
            return false;
        }
    }

    public boolean cashierVisible() {
        return AlaparTestBase.countVisible(driver, CASHIER) > 0;
    }

    public void payWithTestCard() {
        AlaparTestBase.visible(driver, wait, CASHIER);
        AlaparTestBase.visible(driver, wait, CARD_TAB).click();
        AlaparTestBase.visible(driver, wait, USE_TEST_CARD).click();
        wait.until(d -> AlaparTestBase.value(d, wait, CARD_NUMBER).contains("4242"));
        AlaparTestBase.visible(driver, wait, PAY).click();
        AlaparTestBase.visible(driver, wait, SUCCESS);
    }

    public String cashierError() {
        return AlaparTestBase.text(driver, wait, CASHIER_ERROR);
    }

    public String successHeading() {
        return AlaparTestBase.text(driver, wait, SUCCESS);
    }

    public String receiptFolio() {
        return AlaparTestBase.text(driver, wait, FOLIO);
    }

    public void closeCashier() {
        AlaparTestBase.visible(driver, wait, By.cssSelector("#modalCaja [data-caja-cerrar]")).click();
        AlaparTestBase.visible(driver, wait, CONFIRMATION);
    }

    public String confirmationTitle() {
        return AlaparTestBase.text(driver, wait, CONFIRMATION_TITLE);
    }

    private void fillField(By locator, String value) {
        WebElement field = AlaparTestBase.visible(driver, wait, locator);
        field.clear();
        if (value != null) {
            field.sendKeys(value);
        }
    }
}
