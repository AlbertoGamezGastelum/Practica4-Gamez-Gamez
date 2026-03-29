package org.example;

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
 * PARTE 1 — Automatización con Selenium WebDriver puro (sin Healenium)
 *
 * Sitio de práctica:
 * https://bonigarcia.dev/selenium-webdriver-java/web-form.html
 *
 * Los locators usados aquí son los REALES del HTML de la página.
 * Se usan By.id() cuando el elemento tiene id, y By.name() cuando no.
 *
 * NOTA IMPORTANTE sobre By.id() en este formulario:
 * - El campo "Text Input" NO tiene id en el HTML → se usa By.name("my-text")
 * - El campo "Password"  NO tiene id en el HTML → se usa By.name("my-password")
 * - El campo "Textarea"  NO tiene id en el HTML → se usa By.name("my-textarea")
 * - El Dropdown          NO tiene id en el HTML → se usa By.name("my-select")
 * - El Checkbox 2        SÍ tiene id="my-check-2" → se usa By.id()
 * - El Radio button 2    SÍ tiene id="my-radio-2" → se usa By.id()
 * - El Date picker       NO tiene id en el HTML → se usa By.name("my-date")
 */
public class Practica4Test {

    private WebDriver driver;

    @BeforeEach
    public void setUp() {
        // WebDriverManager descarga ChromeDriver automáticamente según tu versión de Chrome.
        // No necesitas descargar ni configurar nada manualmente.
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        System.out.println("[SETUP] ChromeDriver iniciado correctamente.");
    }

    @Test
    @DisplayName("Parte 1: Flujo completo del formulario web con Selenium puro")
    public void testFormularioCompleto() throws InterruptedException {

        // ─── 1. ABRIR LA PÁGINA ──────────────────────────────────────────────
        System.out.println("[1] Abriendo la página web...");
        driver.get("https://bonigarcia.dev/selenium-webdriver-java/web-form.html");
        Thread.sleep(1500); // Espera a que la página cargue completamente

        // ─── 2. TEXT INPUT ───────────────────────────────────────────────────
        // El campo no tiene id en el HTML real, se localiza por name="my-text"
        System.out.println("[2] Llenando Text Input...");
        WebElement textInput = driver.findElement(By.name("my-text"));
        textInput.sendKeys("Texto de prueba automatizada");
        System.out.println("    [OK] Text Input completado.");

        // ─── 3. PASSWORD ─────────────────────────────────────────────────────
        System.out.println("[3] Llenando Password...");
        WebElement passwordInput = driver.findElement(By.name("my-password"));
        passwordInput.sendKeys("MiPasswordSecreto123");
        System.out.println("    [OK] Password completado.");

        // ─── 4. TEXTAREA ─────────────────────────────────────────────────────
        System.out.println("[4] Llenando Textarea...");
        WebElement textarea = driver.findElement(By.name("my-textarea"));
        textarea.sendKeys("Esta es una descripción detallada en el textarea para la práctica 4.");
        System.out.println("    [OK] Textarea completado.");

        // ─── 5. DROPDOWN (SELECT) ─────────────────────────────────────────────
        // La clase Select de Selenium maneja los elementos <select> del HTML
        System.out.println("[5] Seleccionando opción en Dropdown...");
        WebElement selectElement = driver.findElement(By.name("my-select"));
        Select dropdown = new Select(selectElement);
        dropdown.selectByValue("1"); // value="1" corresponde a la opción "One"
        System.out.println("    [OK] Dropdown: opción 'One' seleccionada.");

        // ─── 6. CHECKBOX ──────────────────────────────────────────────────────
        // En el HTML, el segundo checkbox tiene id="my-check-2" → usamos By.id()
        System.out.println("[6] Marcando Checkbox...");
        WebElement checkbox = driver.findElement(By.id("my-check-2"));
        if (!checkbox.isSelected()) {
            checkbox.click();
        }
        System.out.println("    [OK] Checkbox marcado: " + checkbox.isSelected());

        // ─── 7. RADIO BUTTON ──────────────────────────────────────────────────
        // El segundo radio button tiene id="my-radio-2" → usamos By.id()
        System.out.println("[7] Seleccionando Radio Button...");
        WebElement radioBtn = driver.findElement(By.id("my-radio-2"));
        radioBtn.click();
        System.out.println("    [OK] Radio button 2 seleccionado.");

        // ─── 8. DATE PICKER ───────────────────────────────────────────────────
        System.out.println("[8] Ingresando fecha en Date Picker...");
        WebElement datePicker = driver.findElement(By.name("my-date"));
        datePicker.sendKeys("10/10/2023");
        System.out.println("    [OK] Fecha '10/10/2023' ingresada.");

        // ─── 9. SUBMIT ────────────────────────────────────────────────────────
        // El botón Submit no tiene id ni name, se localiza por su atributo type
        System.out.println("[9] Presionando botón Submit...");
        WebElement submitBtn = driver.findElement(By.cssSelector("button[type='submit']"));
        submitBtn.click();
        System.out.println("    [OK] Submit presionado.");

        Thread.sleep(2000); // Espera para observar la página de confirmación

        // ─── 10. VALIDACIÓN ───────────────────────────────────────────────────
        // Después del submit, la página muestra el mensaje "Form submitted"
        System.out.println("[10] Validando resultado...");
        String bodyText = driver.findElement(By.tagName("body")).getText();
        if (bodyText.contains("Form submitted")) {
            System.out.println("    ✓ [VALIDACIÓN EXITOSA] La página confirmó el envío del formulario.");
        } else {
            System.err.println("    ✗ [ADVERTENCIA] No se encontró confirmación de envío en la página.");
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