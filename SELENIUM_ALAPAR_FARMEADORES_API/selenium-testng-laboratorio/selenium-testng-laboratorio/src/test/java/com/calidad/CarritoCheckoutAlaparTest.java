package com.calidad;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import org.openqa.selenium.By;
import org.testng.annotations.Test;

public class CarritoCheckoutAlaparTest extends AlaparTestBase {

    private static final String MARIA = "maria-castillo";
    private static final String ANA = "ana-rios";
    private static final String DANIELA = "daniela-chen";

    private CarritoPage cartAtCheckout(String tutorId, String subject) {
        open("/tutores");
        CarritoPage cart = new CarritoPage(driver, wait);
        cart.addTutor(tutorId, subject, 1);
        cart.goToCartPage();
        return cart;
    }

    @Test(description = "CP01 - Agregar un tutor disponible al carrito desde el directorio de tutores")
    public void cp01AddTutorToCart() {
        open("/tutores");
        CarritoPage cart = new CarritoPage(driver, wait);
        cart.addTutor(MARIA, "CAL-2", 1);
        assertTrue(cart.hasLineForTutor(MARIA), "María debe aparecer como una línea del carrito");
        assertEquals(cart.cartCount(), "1", "El contador de la cabecera debe mostrar una hora");
        assertEquals(cart.tutorButtonText(MARIA), "En carrito · 1 h", "El botón del tutor debe reflejar el carrito");
        assertTrue(cart.announcement().contains("Añadiste"), "La región accesible debe anunciar la adición");
    }

    @Test(description = "CP02 - Abrir el carrito lateral y verificar la información del tutor agregado en /carrito")
    public void cp02ViewCart() {
        open("/tutores");
        CarritoPage cart = new CarritoPage(driver, wait);
        cart.addTutor(MARIA, "CAL-2", 1);
        String sideInfo = cart.sideCartInfo();
        assertTrue(sideInfo.contains("María Fernanda Castillo"), "El carrito lateral debe mostrar el nombre del tutor");
        assertTrue(sideInfo.contains("Cálculo II"), "El carrito lateral debe mostrar la materia");
        assertTrue(sideInfo.contains("$6.00 por hora"), "El carrito lateral debe mostrar la tarifa por hora");
        cart.goToCartPage();
        assertTrue(driver.getCurrentUrl().contains("/carrito"), "El enlace de revisión debe abrir la página del carrito");
        assertEquals(cart.lines().size(), 1, "La página del carrito debe contener una línea");
    }

    @Test(description = "CP03 - Cambiar las horas de una línea del carrito y verificar el total; la disponibilidad del tutor no es editable")
    public void cp03ChangeHoursAndTotal() {
        CarritoPage cart = cartAtCheckout(MARIA, "CAL-2");
        String key = cart.keyForTutor(MARIA);
        cart.changeHours(key, 1);
        assertEquals(cart.hours(key), 2, "La línea del carrito debe tener dos horas");
        assertEquals(cart.total(), 12.00, 0.001, "Dos horas a $6 deben costar $12.00");
        cart.changeHours(key, -1);
        assertEquals(cart.hours(key), 1, "La línea del carrito debe volver a una hora");
        assertEquals(cart.total(), 6.00, 0.001, "Una hora a $6 debe costar $6.00");
    }

    @Test(description = "CP04 - Eliminar un tutor con la acción directa Quitar de su línea; no existe un paso de selección")
    public void cp04RemoveTutor() {
        open("/tutores");
        CarritoPage cart = new CarritoPage(driver, wait);
        cart.addTutor(MARIA, "CAL-2", 1);
        cart.addTutor(ANA, "FIS-2", 1);
        cart.goToCartPage();
        String mariaKey = cart.keyForTutor(MARIA);
        String anaKey = cart.keyForTutor(ANA);
        cart.removeLine(mariaKey);
        assertFalse(cart.hasLine(mariaKey), "María ya no debe aparecer en el carrito");
        assertTrue(cart.hasLine(anaKey), "Cada línea tiene su propia acción directa Quitar");
        cart.removeLine(anaKey);
        assertTrue(cart.emptyStateVisible(), "Al quitar la última línea debe mostrarse el estado vacío");
    }

    @Test(description = "CP05 - Verificar subtotal, exclusión de intercambio y el descuento del 10 % a partir de cuatro horas pagadas")
    public void cp05VerifyTotal() {
        open("/tutores");
        CarritoPage cart = new CarritoPage(driver, wait);
        cart.addTutor(MARIA, "CAL-2", 3);
        cart.addTutor(DANIELA, "ESTA-1", 1);
        cart.addTutor(ANA, "FIS-2", 1);
        cart.goToCartPage();
        assertEquals(cart.subtotal(), 26.00, 0.001, "3 x $6 más 1 x $8 deben ser $26.00");
        assertTrue(cart.summaryValue("Horas").startsWith("5 h"), "El total de horas debe incluir la hora de intercambio");
        assertTrue(cart.summaryValue("Horas").contains("1 por intercambio"), "Las horas de intercambio deben informarse");
        assertTrue(cart.discountVisible(), "Cuatro horas pagadas deben habilitar el descuento del paquete");
        assertEquals(cart.discount(), -2.60, 0.001, "El descuento del 10 % debe ser $2.60");
        assertEquals(cart.total(), 23.40, 0.001, "El total debe ser $23.40");
    }

    @Test(description = "CP06 - Completar el checkout con datos válidos después del login demo y confirmar el pago en /carrito")
    public void cp06ValidCheckout() {
        cartAtCheckout(MARIA, "CAL-2");
        CheckoutPage checkout = new CheckoutPage(driver, wait);
        checkout.enterDemo();
        checkout.fill("61234567", "Martes y jueves después de las 4:00 p. m.", true);
        checkout.submitReservation();
        checkout.payWithTestCard();
        assertTrue(checkout.successHeading().contains("Pago aprobado"), "La caja debe aprobar el pago");
        assertTrue(checkout.receiptFolio().startsWith("RES-"), "El recibo debe mostrar un folio de reserva");
        checkout.closeCashier();
        assertTrue(checkout.confirmationTitle().contains("confirmada"), "La reserva debe quedar confirmada");
    }

    @Test(description = "CP07 - Enviar campos obligatorios vacíos con sesión demo en /carrito; verificar las validaciones de cada campo")
    public void cp07EmptyRequiredFields() {
        cartAtCheckout(MARIA, "CAL-2");
        CheckoutPage checkout = new CheckoutPage(driver, wait);
        checkout.enterDemo();
        checkout.submitReservation();
        assertTrue(checkout.waitForInvalidFields(3), "Se deben marcar tres controles obligatorios como inválidos");
        assertTrue(checkout.hasToast("Revisa los campos marcados en rojo."), "Se debe mostrar un aviso global");
        assertFalse(checkout.cashierVisible(), "La caja no debe abrirse con datos inválidos");
    }

    @Test(description = "CP08 - Enviar datos inválidos con sesión demo en /carrito; verificar que el sistema bloquee el pago")
    public void cp08InvalidData() {
        cartAtCheckout(MARIA, "CAL-2");
        CheckoutPage checkout = new CheckoutPage(driver, wait);
        checkout.enterDemo();
        checkout.fill("123", "Corto", true);
        checkout.submitReservation();
        assertTrue(checkout.waitForInvalidFields(2), "El teléfono y la disponibilidad deben marcarse como inválidos");
        String messages = checkout.visibleFeedback();
        assertTrue(messages.contains("número de Panamá"), "El error del formato del teléfono debe ser visible");
        assertTrue(messages.contains("mínimo 10 caracteres"), "El error de longitud de la disponibilidad debe ser visible");
        assertFalse(checkout.cashierVisible(), "Los datos mal formados no deben llegar a la caja");
    }

    @Test(description = "CP09 - Entrar al checkout con el carrito vacío: no existe la ruta /checkout, el checkout vive en /carrito")
    public void cp09EmptyCartCheckout() {
        open("/carrito");
        CarritoPage cart = new CarritoPage(driver, wait);
        assertTrue(cart.emptyStateVisible(), "Debe mostrarse el estado vacío del carrito");
        assertFalse(cart.cartSectionVisible(), "La sección del carrito con líneas debe permanecer oculta");
        assertEquals(countVisible(By.id("formularioReserva")), 0, "No debe haber formulario de reserva disponible");
        assertFalse(driver.getCurrentUrl().contains("/checkout"), "La página literal /checkout no existe");
    }
}
