# A la Par — Pruebas Automatizadas

Automatización de pruebas del sitio [A la Par](https://alapar-utp.vercel.app) usando Java,
Selenium WebDriver, TestNG y el patrón Page Object Model (POM).

## ¿Qué es Selenium?

Selenium es una herramienta de código abierto que permite controlar un navegador web de
forma automática. Con Selenium se pueden abrir páginas, hacer clic en botones, escribir en
formularios y comprobar resultados, igual que lo haría una persona. En este proyecto se usa
para validar los flujos de registro, inicio de sesión, carrito y checkout.

## Requisitos

- **Java 17 o superior** (probado con Java 27).
- **Google Chrome** instalado. Selenium Manager descarga el driver automáticamente.
- **Dependencias del proyecto**
  - Selenium Java 4.37.0
  - TestNG 7.11.0
- **Conexión a internet**, porque las pruebas se ejecutan contra el sitio publicado.
- **Opcional:** Maven 3.9 o superior.

## Cómo ejecutar

### Sin Maven

puedes hacer doble clic en `run-tests.cmd`.

Si PowerShell bloquea el script:

```powershell
powershell -ExecutionPolicy Bypass -File .\run-tests.ps1
```

### Con Maven

```powershell
mvn -Dtest=CarritoCheckoutAlaparTest test
```

### Reporte

- Sin Maven: `target/testng-run/index.html`
- Con Maven: `target/surefire-reports/`

## Casos de prueba realizados

### Carrito y Checkout

| Código | Caso | Qué verifica |
|--------|------|--------------|
| CP01 | Agregar un tutor al carrito | La línea aparece en el carrito lateral, el contador muestra 1 h, el botón cambia a "En carrito · 1 h" y se anuncia la adición. |
| CP02 | Visualizar el carrito | El carrito lateral muestra nombre, materia y tarifa; el enlace "Revisar y reservar" abre `/carrito` con una línea. |
| CP03 | Modificar horas y total | Al sumar una hora el total pasa a $12.00; al restarla vuelve a $6.00. |
| CP04 | Eliminar un tutor | La acción "Quitar" elimina solo esa línea y, al quitar la última, aparece el estado vacío. |
| CP05 | Verificar el total | Subtotal $26.00, 5 h con 1 h de intercambio, descuento del 10 % (−$2.60) y total $23.40. |
| CP06 | Checkout con datos válidos | Login demo, formulario completo, pago con tarjeta de prueba, pago aprobado, folio `RES-` y reserva confirmada. |
| CP07 | Campos obligatorios vacíos | Se marcan 3 campos inválidos, aparece el aviso global y la caja no se abre. |
| CP08 | Datos inválidos | Teléfono y disponibilidad inválidos, mensajes de error visibles y pago bloqueado. |
| CP09 | Checkout con carrito vacío | Se muestra el estado vacío, no aparece el formulario y la ruta `/checkout` no existe. |

### Registro

| Código | Caso | Qué verifica |
|--------|------|--------------|
| CP-REG-001 | Registro exitoso con carrera | El formulario se envía correctamente y redirige a `mi-cuenta`. |
| CP-REG-002 | Registro exitoso sin carrera | El registro se completa sin ingresar carrera. |
| CP-REG-003 | Campos obligatorios vacíos | No permite registrar y muestra campos inválidos. |
| CP-REG-004 | Nombre corto y con números | Muestra errores por nombre con menos de 3 letras o con números. |
| CP-REG-005 | Correo inválido | Muestra el mensaje de correo inválido. |
| CP-REG-006 | Contraseña corta | Muestra error cuando la contraseña tiene menos de 8 caracteres. |
| CP-REG-007 | Casilla sin marcar | Muestra error si no se acepta el aviso. |
| CP-REG-008 | Correo ya registrado | Muestra alerta de correo duplicado. |
| CP-REG-009 | Correo duplicado en mayúsculas | Detecta el correo duplicado aunque esté en mayúsculas. |

### Inicio de sesión

| Código | Caso | Qué verifica |
|--------|------|--------------|
| CP-LOGIN-001 | Inicio de sesión exitoso | Credenciales válidas redirigen a `mi-cuenta`. |
| CP-LOGIN-002 | Correo en mayúsculas/mixto | Permite iniciar sesión con correo en mayúsculas o mixto. |
| CP-LOGIN-003 | Botón Estudiante demo | El acceso rápido de estudiante demo redirige a `mi-cuenta`. |
| CP-LOGIN-004 | Contraseña errónea | No inicia sesión y muestra error de credenciales. |
| CP-LOGIN-005 | Correo no registrado | No inicia sesión y muestra error genérico de credenciales. |
| CP-LOGIN-006 | Campos obligatorios vacíos | Marca los campos requeridos como inválidos. |

## Estructura

```
src/test/java/com/calidad/
├── AlaparTestBase.java              # Configuración del navegador y utilidades comunes
├── CarritoPage.java                 # Page Object del carrito
├── CheckoutPage.java                # Page Object del checkout y la caja
├── CarritoCheckoutAlaparTest.java   # Casos CP01 a CP09
├── RegistroAlaparFlowTest.java      # Casos CP-REG-001 a CP-REG-009
└── LoginAlaparFlowTest.java         # Casos CP-LOGIN-001 a CP-LOGIN-006
```
