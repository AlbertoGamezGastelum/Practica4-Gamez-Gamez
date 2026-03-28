package demo;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;


public class SeleniumHTMLTest {
    WebDriver driver;
    WebDriverWait wait;

    @BeforeMethod
    public void setup() {
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @Test
    public void OpenBoniGarciaTestPage() throws InterruptedException {

        // Open the page
        driver.get("https://bonigarcia.dev/selenium-webdriver-java/web-form.html");

        //Locators
        // Text input
        WebElement txtinput = wait.until(ExpectedConditions.elementToBeClickable(By.id("my-text-id")));
        txtinput.sendKeys("Hola Grupo 371");
        System.out.println("Text input test completed successfully");

        // Password
        WebElement txt_password = wait.until(ExpectedConditions.elementToBeClickable(By.name("my-password")));
        WebElement check_default = wait.until(ExpectedConditions.elementToBeClickable(By.name("my-check")));
        check_default.click();
        wait.until(ExpectedConditions.elementSelectionStateToBe(check_default, false));
        txt_password.sendKeys("123456");
        System.out.println("Password test completed successfully");

        // Text area
        WebElement txtarea = wait.until(ExpectedConditions.elementToBeClickable(By.name("my-textarea")));
        txtarea.sendKeys("Prueba Practica 4");
        System.out.println("Text area test completed successfully");

        // Dropdown
        WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(By.name("my-select")));
        Select select = new Select(dropdown);
        select.selectByValue("1");
        System.out.println("Dropdown test completed successfully");

        // Checkbox
        WebElement check_checkbox = wait.until(ExpectedConditions.elementToBeClickable(By.id("my-check-2")));
        check_checkbox.click();
        System.out.println("Checkbox test completed successfully");

        // Radio Button
        WebElement check_radiobutton = wait.until(ExpectedConditions.elementToBeClickable(By.id("my-radio-2")));
        check_radiobutton.click();
        System.out.println("Radio button test completed successfully");

        // Date Picker
        WebElement datepicker = wait.until(ExpectedConditions.elementToBeClickable(By.name("my-date")));
        datepicker.sendKeys("03/28/2026");
        System.out.println("Date picker test completed successfully");

        // Submit Button
        WebElement submit_btn = wait.until(ExpectedConditions.elementToBeClickable(By.className("btn-outline-primary")));
        submit_btn.click();
        System.out.println("Submit button test completed successfully");

        // Solo lo pusimos para ver que se completen todas las acciones visualmente
        Thread.sleep(4000);

    }

    @AfterTest
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }

    }
}

