package com.bonbonite.steps;

import com.bonbonite.pages.LoginRegisterPage;
import com.bonbonite.utils.DriverManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

public class Hooks {

    @Before(order = 1)
    public void setUp(Scenario scenario) {
        System.out.println("===> Iniciando escenario: " + scenario.getName());
        DriverManager.getDriver();
    }

    /**
     * Setup específico para ESC-002: registra el usuario de prueba "123456781"
     * si no existe aún, antes de que el escenario de login exitoso se ejecute.
     * El orden 2 garantiza que corre DESPUÉS de setUp (order=1).
     */
    @Before(value = "@ESC-002", order = 2)
    public void setupUsuarioLogin() {
        LoginRegisterPage lp = new LoginRegisterPage(DriverManager.getDriver());
        lp.navigateToMiCuenta();
        try {
            lp.mostrarFormularioRegistro();
            lp.ingresarCedulaRegistro("123456781");
            lp.ingresarNombres("QA");
            lp.ingresarApellidos("Tester");
            lp.ingresarEmailRegistro("qa.tester.123456781@test.com");
            lp.ingresarPasswordRegistro("123456QA2");
            lp.ingresarConfirmarPassword("123456QA2");
            lp.aceptarTratamientoDatos();
            lp.clickRegistrarme();
            Thread.sleep(1000);
            // Si se auto-logueó, borrar cookies para que el test de login funcione
            if (lp.isLoggedIn()) {
                DriverManager.getDriver().manage().deleteAllCookies();
            }
        } catch (Exception ignored) {}
    }

    /**
     * Setup para todos los escenarios de Mi Cuenta (@miCuenta): registra el usuario
     * "123456789"/"Test1234*" si no existe, y limpia cookies para que el login funcione.
     */
    @Before(value = "@miCuenta", order = 2)
    public void setupUsuarioMiCuenta() {
        LoginRegisterPage lp = new LoginRegisterPage(DriverManager.getDriver());
        lp.navigateToMiCuenta();
        try {
            lp.mostrarFormularioRegistro();
            lp.ingresarCedulaRegistro("123456789");
            lp.ingresarNombres("QA");
            lp.ingresarApellidos("Tester");
            lp.ingresarEmailRegistro("qa.tester.123456789@test.com");
            lp.ingresarPasswordRegistro("Test1234*");
            lp.ingresarConfirmarPassword("Test1234*");
            lp.aceptarTratamientoDatos();
            lp.clickRegistrarme();
            Thread.sleep(1000);
        } catch (Exception ignored) {}
        // Si el registro auto-logueó, borrar cookies para que el step de login funcione
        DriverManager.getDriver().manage().deleteAllCookies();
    }

    @After
    public void tearDown(Scenario scenario) {
        WebDriver driver = DriverManager.getDriver();
        if (scenario.isFailed()) {
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            scenario.attach(screenshot, "image/png", "Screenshot-" + scenario.getName());
            System.out.println("===> FALLO en escenario: " + scenario.getName());
        } else {
            System.out.println("===> PASO escenario: " + scenario.getName());
        }
        DriverManager.quitDriver();
    }
}
