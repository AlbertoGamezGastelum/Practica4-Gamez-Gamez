package org.example;

import com.epam.healenium.SelfHealingDriver;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.Select;

/**
 * PARTE 2 y 3 — Automatización con Healenium + prueba de locator roto
 *
 * ─────────────────────────────────────────────────────────────────────────────
 * EXPLICACIÓN DEL CAMBIO DE LOCATOR (lo que pide la práctica):
 *
 * En el HTML real de https://bonigarcia.dev/selenium-webdriver-java/web-form.html
 * el checkbox "Default checkbox" tiene id="my-check-2".
 *
 * Para simular que Healenium "cura" un locator roto, lo que hacemos es:
 *   1. Primero ejecutar el test con USE_BROKEN_LOCATOR = false
 *      usando By.id("my-check-2") — el locator CORRECTO y real del HTML.
 *      Healenium guarda en su base de datos el árbol del DOM de ese elemento.
 *   2. Luego cambiar a USE_BROKEN_LOCATOR = true
 *      usando By.id("my-check-ROTO") — un id que NO existe en la página.
 *   3. Healenium detecta que el elemento no se encuentra con ese id,
 *      consulta su base de datos de locators aprendidos,
 *      encuentra el árbol del DOM guardado del checkbox,
 *      calcula el elemento más similar por similitud de árbol DOM,
 *      y recupera el elemento correcto automáticamente (self-healing).
 *
 * La constante USE_BROKEN_LOCATOR controla qué versión ejecutar:
 *   - false → locator correcto (primera ejecución, para que Healenium aprenda)
 *   - true  → locator roto (segunda ejecución, para ver el self-healing)
 * ─────────────────────────────────────────────────────────────────────────────
 *
 * PREREQUISITO: docker-compose up -d debe estar corriendo antes de ejecutar.
 */
public class WebFormHealeniumTest {

    // ══════════════════════════════════════════════════════════
    // CAMBIA ESTA CONSTANTE PARA LA PRUEBA:
    //   false = primera ejecución con locator correcto (Healenium aprende)
    //   true  = segunda ejecución con locator ROTO     (Healenium cura)
    // ══════════════════════════════════════════════════════════
    private static final boolean USE_BROKEN_LOCATOR = true;

    private SelfHealingDriver driver;

    @BeforeEach
    public void setUp() {
        WebDriverManager.chromedriver().setup();

        // 1. Crear el WebDriver tradicional de Chrome
        WebDriver delegate = new ChromeDriver();

        // 2. Envolver el driver con Healenium (SelfHealingDriver)
        //    Esto lee automáticamente src/test/resources/healenium.properties
        driver = SelfHealingDriver.create(delegate);

        System.out.println("[SETUP] SelfHealingDriver (Healenium) iniciado correctamente.");
        System.out.println("[CONFIG] USE_BROKEN_LOCATOR = " + USE_BROKEN_LOCATOR);
    }

    @Test
    @DisplayName("Flujo completo del formulario con Healenium self-healing")
    public void testFormularioConHealenium() throws InterruptedException {

        // ─── 1. ABRIR LA PÁGINA ──────────────────────────────────────────────
        System.out.println("[TEST] Abriendo la página web...");
        driver.get("https://bonigarcia.dev/selenium-webdriver-java/web-form.html");
        Thread.sleep(1500);

        // ─── 2. TEXT INPUT ────────────────────────────────────────────────────
        System.out.println("[TEST] Llenando Text Input...");
        WebElement textInput = driver.findElement(By.name("my-text"));
        textInput.sendKeys("Texto de prueba con Healenium");
        System.out.println("[OK] Text Input completado.");

        // ─── 3. PASSWORD ─────────────────────────────────────────────────────
        System.out.println("[TEST] Llenando Password...");
        WebElement passwordInput = driver.findElement(By.name("my-password"));
        passwordInput.sendKeys("MiPasswordSecreto123");
        System.out.println("[OK] Password completado.");

        // ─── 4. TEXTAREA ─────────────────────────────────────────────────────
        System.out.println("[TEST] Llenando Textarea...");
        WebElement textarea = driver.findElement(By.name("my-textarea"));
        textarea.sendKeys("Texto en textarea con Healenium habilitado.");
        System.out.println("[OK] Textarea completado.");

        // ─── 5. DROPDOWN ─────────────────────────────────────────────────────
        System.out.println("[TEST] Seleccionando Dropdown...");
        WebElement selectElement = driver.findElement(By.name("my-select"));
        Select dropdown = new Select(selectElement);
        dropdown.selectByValue("1");
        System.out.println("[OK] Dropdown seleccionado.");

        // ─── 6. CHECKBOX — AQUÍ ESTÁ EL EXPERIMENTO DE SELF-HEALING ──────────
        // El checkbox "Default checkbox" tiene id="my-check-2" en el HTML real.
        // Con USE_BROKEN_LOCATOR=false: Healenium aprende este elemento.
        // Con USE_BROKEN_LOCATOR=true:  Healenium cura el locator roto.
        WebElement checkbox;

        if (USE_BROKEN_LOCATOR) {
            // ╔══════════════════════════════════════════════════════════════╗
            // ║  LOCATOR ROTO INTENCIONALMENTE                              ║
            // ║                                                              ║
            // ║  By.id("my-check-ROTO") no existe en el HTML de la página.  ║
            // ║  Sin Healenium → NoSuchElementException (test falla).        ║
            // ║  Con Healenium → el driver consulta su base de datos,        ║
            // ║                   encuentra el árbol del DOM guardado del     ║
            // ║                   checkbox, calcula el elemento más similar,  ║
            // ║                   y lo recupera automáticamente.             ║
            // ╚══════════════════════════════════════════════════════════════╝
            System.out.println("[LOCATOR ROTO] Usando By.id(\"my-check-ROTO\") — locator modificado intencionalmente.");
            checkbox = driver.findElement(By.id("my-check-ROTO"));
        } else {
            // LOCATOR CORRECTO — primera ejecución para que Healenium aprenda
            System.out.println("[LOCATOR CORRECTO] Usando By.id(\"my-check-2\") — id real del HTML.");
            checkbox = driver.findElement(By.id("my-check-2"));
        }

        if (!checkbox.isSelected()) {
            checkbox.click();
        }
        System.out.println("[OK] Checkbox marcado.");

        // ─── 7. RADIO BUTTON ──────────────────────────────────────────────────
        System.out.println("[TEST] Seleccionando Radio Button...");
        WebElement radioBtn = driver.findElement(By.id("my-radio-2"));
        radioBtn.click();
        System.out.println("[OK] Radio button seleccionado.");

        // ─── 8. DATE PICKER ───────────────────────────────────────────────────
        System.out.println("[TEST] Ingresando fecha...");
        WebElement datePicker = driver.findElement(By.name("my-date"));
        datePicker.sendKeys("10/10/2023");
        System.out.println("[OK] Fecha ingresada.");

        // ─── 9. SUBMIT ────────────────────────────────────────────────────────
        System.out.println("[TEST] Presionando Submit...");
        WebElement submitBtn = driver.findElement(By.cssSelector("button[type='submit']"));
        submitBtn.click();
        System.out.println("[OK] Botón Submit presionado.");

        Thread.sleep(2000);

        // ─── 10. VALIDACIÓN ───────────────────────────────────────────────────
        String bodyText = driver.findElement(By.tagName("body")).getText();
        if (bodyText.contains("Form submitted")) {
            System.out.println("[VALIDACIÓN EXITOSA] Formulario enviado correctamente con Healenium.");
            if (USE_BROKEN_LOCATOR) {
                System.out.println("[SELF-HEALING] Healenium recuperó el elemento con locator roto exitosamente.");
            }
        } else {
            System.err.println("[ADVERTENCIA] No se confirmó el envío del formulario.");
        }
    }

    @AfterEach
    public void tearDown() {
        if (driver != null) {
            driver.quit();
            System.out.println("[TEARDOWN] Navegador cerrado.");
        }
    }
}