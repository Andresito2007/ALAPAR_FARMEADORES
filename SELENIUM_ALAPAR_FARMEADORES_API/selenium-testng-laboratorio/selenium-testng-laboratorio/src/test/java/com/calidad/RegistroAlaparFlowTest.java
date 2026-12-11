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

public class RegistroAlaparFlowTest {

    private static final String URL_ENTRAR = "https://alapar-utp.vercel.app/entrar";

    private static final By TAB_CREAR_CUENTA = By.xpath("//button[contains(.,'Crear cuenta')] | //a[contains(.,'Crear cuenta')]");
    private static final By INPUT_NOMBRE     = By.cssSelector("input[name='nombre'], input[id*='Nombre'], input[id*='nombre']");
    private static final By INPUT_CORREO     = By.cssSelector("input[name='correo']");
    private static final By INPUT_CARRERA    = By.cssSelector("input[name='carrera'], input[id*='Carrera'], input[id*='carrera']");
    private static final By INPUT_CLAVE      = By.cssSelector("input[name='clave']");
    private static final By CHECK_ACEPTO     = By.cssSelector("input[type='checkbox']");
    private static final By BTN_CREAR_CUENTA = By.xpath("//button[@type='submit' and (contains(.,'Crear') or contains(.,'cuenta'))]");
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
    public void abrirPestanaRegistro() {
        driver.manage().deleteAllCookies();
        driver.get(URL_ENTRAR);
        ((JavascriptExecutor) driver).executeScript("window.localStorage.clear(); window.sessionStorage.clear();");
        driver.navigate().refresh();

        buscarClickable(TAB_CREAR_CUENTA).click();
        buscarVisible(INPUT_NOMBRE);
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test(priority = 1, description = "CP-REG-001: Registro exitoso con carrera")
    public void cpReg001() {
        llenarYEnviar("Laura Prueba", "laura.pruebax1a@utp.ac.pa", "Lic. en Ingeniería de Software", "Estudiante2026", true);
        wait.until(ExpectedConditions.urlContains("mi-cuenta"));
        assertTrue(driver.getCurrentUrl().contains("mi-cuenta"), "No redirigió a mi-cuenta");
        boolean saludoVisible = wait.until(d -> d.getPageSource().contains("Laura"));
        assertTrue(saludoVisible, "No apareció el saludo con el nombre Laura");
    }

    @Test(priority = 2, description = "CP-REG-002: Registro exitoso sin carrera")
    public void cpReg002() {
        llenarYEnviar("Carlos Gómez", "carlos.gomezx2a@utp.ac.pa", "", "ClaveSegura123", true);
        wait.until(ExpectedConditions.urlContains("mi-cuenta"));
        assertTrue(driver.getCurrentUrl().contains("mi-cuenta"), "No redirigió a mi-cuenta");
    }

    @Test(priority = 3, description = "CP-REG-003: Campos obligatorios vacíos")
    public void cpReg003() {
        llenarYEnviar("", "", "", "", false);
        int invalidos = esperarYContarInvalidos(3);
        assertFalse(driver.getCurrentUrl().contains("mi-cuenta"), "No debió permitir el registro vacío");
        assertTrue(invalidos >= 3, "Se esperaban campos en rojo (is-invalid), pero se hallaron: " + invalidos);
    }

    @Test(priority = 4, description = "CP-REG-004: Nombre corto y con números")
    public void cpReg004() {
        llenarYEnviar("Al", "juan.perezx4a@utp.ac.pa", "", "Estudiante2026", true);
        assertTrue(existeMensajeError("Mínimo 3 letras"), "No mostró 'Mínimo 3 letras'");

        escribirCampo(INPUT_NOMBRE, "Juan123");
        buscarClickable(BTN_CREAR_CUENTA).click();
        assertTrue(existeMensajeError("Usa solo letras y espacios"), "No mostró 'Usa solo letras y espacios'");
    }

    @Test(priority = 5, description = "CP-REG-005: Formato de correo inválido")
    public void cpReg005() {
        llenarYEnviar("Ana Pérez", "ana.pereza@utp", "", "Estudiante2026", true);
        assertTrue(existeMensajeError("Escribe un correo válido"), "No mostró el mensaje de correo inválido");
    }

    @Test(priority = 6, description = "CP-REG-006: Contraseña corta menor a 8 caracteres")
    public void cpReg006() {
        llenarYEnviar("Valentina Ríos", "valentina.riosx6a@utp.ac.pa", "", "corta", true);
        assertTrue(existeMensajeError("al menos 8 caracteres"), "No mostró el error de contraseña corta");
    }

    @Test(priority = 7, description = "CP-REG-007: Casilla de aviso sin marcar")
    public void cpReg007() {
        llenarYEnviar("Pedro Gómez", "pedro.gomezx7a@utp.ac.pa", "", "Estudiante2026", false);
        assertTrue(existeMensajeError("Confirma que leíste el aviso"), "No mostró el error de la casilla");
    }

    @Test(priority = 8, description = "CP-REG-008: Correo ya registrado exacto")
    public void cpReg008() {
        llenarYEnviar("Estudiante Nuevo", "estudiante@alapar.demo", "", "OtraClave2026", true);
        assertTrue(existeMensajeError("Ya hay una cuenta con ese correo"), "No mostró alerta de correo duplicado");
    }

    @Test(priority = 9, description = "CP-REG-009: Correo ya registrado en mayúsculas")
    public void cpReg009() {
        llenarYEnviar("Otra Estudiante", "ESTUDIANTE@ALAPAR.DEMO", "", "ClaveValida2026", true);
        assertTrue(existeMensajeError("Ya hay una cuenta con ese correo"), "No detectó correo duplicado en mayúsculas");
    }

    private void llenarYEnviar(String nombre, String correo, String carrera, String clave, boolean aceptar) {
        escribirCampo(INPUT_NOMBRE, nombre);
        escribirCampo(INPUT_CORREO, correo);
        escribirCampo(INPUT_CARRERA, carrera);
        escribirCampo(INPUT_CLAVE, clave);

        WebElement check = buscarClickable(CHECK_ACEPTO);
        if (aceptar && !check.isSelected()) {
            check.click();
        } else if (!aceptar && check.isSelected()) {
            check.click();
        }

        buscarClickable(BTN_CREAR_CUENTA).click();
    }

    private void escribirCampo(By locator, String texto) {
        WebElement el = buscarVisible(locator);
        el.clear();
        if (texto != null && !texto.isEmpty()) {
            el.sendKeys(texto);
        }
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
