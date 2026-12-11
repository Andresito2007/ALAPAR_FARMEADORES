package com.calidad;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class LoginAlaparFlowTest {

    private static final String URL_ENTRAR = "https://alapar-utp.vercel.app/entrar";

    private static final By INPUT_CORREO     = By.id("entrarCorreo");
    private static final By INPUT_CLAVE      = By.id("entrarClave");
    private static final By BTN_ENTRAR       = By.xpath("//button[@type='submit' and (contains(.,'Entrar') or contains(.,'Iniciar'))]");
    private static final By BTN_DEMO_ESTUD   = By.cssSelector("[data-demo='estudiante']");
    private static final By CAMPOS_INVALIDOS = By.cssSelector(".is-invalid, [aria-invalid='true']");
    private static final By MENSAJES_ERROR   = By.cssSelector(".invalid-feedback, .alert, [role='alert']");

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeClass
    public void setUp() {
        ChromeOptions options = new ChromeOptions();

        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        options.setExperimentalOption("prefs", prefs);
        options.addArguments("--disable-features=PasswordLeakDetection");

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.ignoring(StaleElementReferenceException.class);
    }

    @BeforeMethod
    public void irALoginLimpio() {
        driver.manage().deleteAllCookies();
        driver.get(URL_ENTRAR);
        ((JavascriptExecutor) driver).executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
        driver.navigate().refresh();
        buscarVisible(INPUT_CORREO);
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test(priority = 1, description = "CP-LOGIN-001: Inicio de sesión exitoso como Estudiante")
    public void cpLogin001() {
        llenarYEntrar("estudiante@alapar.demo", "Estudiante2026");
        wait.until(ExpectedConditions.urlContains("mi-cuenta"));
        assertTrue(driver.getCurrentUrl().contains("mi-cuenta"), "No redirigió a mi-cuenta");
    }

    @Test(priority = 2, description = "CP-LOGIN-002: Inicio de sesión con correo en mayúsculas/mixto")
    public void cpLogin002() {
        llenarYEntrar("Estudiante@Alapar.DEMO", "Estudiante2026");
        wait.until(ExpectedConditions.urlContains("mi-cuenta"));
        assertTrue(driver.getCurrentUrl().contains("mi-cuenta"), "No redirigió a mi-cuenta con correo mixto");
    }

    @Test(priority = 3, description = "CP-LOGIN-003: Inicio de sesión con botón rápido Estudiante demo")
    public void cpLogin003() {
        buscarClickable(BTN_DEMO_ESTUD).click();
        wait.until(ExpectedConditions.urlContains("mi-cuenta"));
        assertTrue(driver.getCurrentUrl().contains("mi-cuenta"), "El botón Estudiante demo no redirigió a mi-cuenta");
    }

    @Test(priority = 4, description = "CP-LOGIN-004: Inicio de sesión incorrecto por contraseña errónea")
    public void cpLogin004() {
        llenarYEntrar("estudiante@alapar.demo", "ClaveIncorrecta999");
        assertTrue(existeMensajeError("El correo o la contraseña no coinciden"),
                "No mostró la alerta de credenciales inválidas");
        assertFalse(driver.getCurrentUrl().contains("mi-cuenta"), "No debió iniciar sesión con clave incorrecta");
    }

    @Test(priority = 5, description = "CP-LOGIN-005: Inicio de sesión incorrecto con correo no registrado")
    public void cpLogin005() {
        llenarYEntrar("nadie@alapar.demo", "CualquierClave123");
        assertTrue(existeMensajeError("El correo o la contraseña no coinciden"),
                "No mostró el mensaje genérico de credenciales inválidas");
        assertFalse(driver.getCurrentUrl().contains("mi-cuenta"), "No debió iniciar sesión con correo inexistente");
    }

    @Test(priority = 6, description = "CP-LOGIN-006: Validación de campos obligatorios vacíos")
    public void cpLogin006() {
        llenarYEntrar("", "");
        int invalidos = esperarYContarInvalidos(2);
        assertFalse(driver.getCurrentUrl().contains("mi-cuenta"), "No debió enviar el formulario vacío");
        assertTrue(invalidos >= 2, "Se esperaban los 2 campos marcados en rojo (is-invalid), se hallaron: " + invalidos);
    }

    private void llenarYEntrar(String correo, String clave) {
        WebElement campoCorreo = buscarVisible(INPUT_CORREO);
        campoCorreo.clear();
        if (correo != null && !correo.isEmpty()) {
            campoCorreo.sendKeys(correo);
        }

        WebElement campoClave = buscarVisible(INPUT_CLAVE);
        campoClave.clear();
        if (clave != null && !clave.isEmpty()) {
            campoClave.sendKeys(clave);
        }

        buscarClickable(BTN_ENTRAR).click();
    }

    private WebElement buscarVisible(By locator) {
        return wait.until(d -> {
            for (WebElement el : d.findElements(locator)) {
                if (el.isDisplayed()) {
                    return el;
                }
            }
            return null;
        });
    }

    private WebElement buscarClickable(By locator) {
        return wait.until(d -> {
            for (WebElement el : d.findElements(locator)) {
                if (el.isDisplayed() && el.isEnabled()) {
                    return el;
                }
            }
            return null;
        });
    }

    private int esperarYContarInvalidos(int minimoEsperado) {
        try {
            wait.until(d -> contarElementosVisibles(CAMPOS_INVALIDOS) >= minimoEsperado);
        } catch (TimeoutException ignored) {
            // Si no alcanzó el mínimo esperado, devolvemos la cantidad real para que el assert indique el detalle
        }
        return contarElementosVisibles(CAMPOS_INVALIDOS);
    }

    private int contarElementosVisibles(By locator) {
        int cuenta = 0;
        for (WebElement el : driver.findElements(locator)) {
            if (el.isDisplayed()) {
                cuenta++;
            }
        }
        return cuenta;
    }

    private boolean existeMensajeError(String textoEsperado) {
        try {
            return wait.until(d -> {
                for (WebElement el : d.findElements(MENSAJES_ERROR)) {
                    if (el.isDisplayed() && el.getText().contains(textoEsperado)) {
                        return true;
                    }
                }
                return false;
            });
        } catch (TimeoutException e) {
            return false;
        }
    }
}
