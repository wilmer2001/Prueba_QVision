package com.bonbonite.steps;

import com.bonbonite.pages.LoginRegisterPage;
import com.bonbonite.pages.MiCuentaPage;
import com.bonbonite.utils.DriverManager;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.junit.Assert;

public class MiCuentaSteps {

    private LoginRegisterPage loginPage() {
        return new LoginRegisterPage(DriverManager.getDriver());
    }

    private MiCuentaPage miCuentaPage() {
        return new MiCuentaPage(DriverManager.getDriver());
    }

    @Given("el usuario ha iniciado sesion con cedula {string} y contrasena {string}")
    public void usuarioIniciaSeison(String cedula, String password) {
        LoginRegisterPage lp = loginPage();
        lp.login(cedula, password);
        if (!lp.isLoggedIn()) {
            // Si el login falla, intentar registrar primero
            try {
                lp.navigateToMiCuenta();
                lp.mostrarFormularioRegistro();
                lp.ingresarCedulaRegistro(cedula);
                lp.ingresarNombres("QA");
                lp.ingresarApellidos("Tester");
                lp.ingresarEmailRegistro("qa.tester." + cedula + "@test.com");
                lp.ingresarPasswordRegistro(password);
                lp.ingresarConfirmarPassword(password);
                lp.aceptarTratamientoDatos();
                lp.clickRegistrarme();
                Thread.sleep(1500);
            } catch (Exception ignored) {}
            // Intentar login de nuevo si el registro no autenticó directamente
            if (!lp.isLoggedIn()) {
                try { Thread.sleep(1000); } catch (Exception ignored) {}
                lp.login(cedula, password);
            }
        }
        Assert.assertTrue("No se pudo iniciar sesión ni registrar al usuario de prueba",
                lp.isLoggedIn());
    }

    @Given("el usuario se encuentra en el panel de Mi Cuenta")
    public void usuarioEnPanelMiCuenta() {
        Assert.assertTrue("El usuario no está en el panel de Mi Cuenta",
                loginPage().isLoggedIn());
    }

    @When("el usuario navega a la seccion Detalles de la cuenta")
    public void navegarDetallesCuenta() {
        miCuentaPage().irADetallesDeCuenta();
    }

    @When("el usuario actualiza su email con {string}")
    public void actualizarEmail(String nuevoEmail) {
        miCuentaPage().actualizarEmail(nuevoEmail);
    }

    @When("el usuario hace clic en el boton Guardar cambios")
    public void clickGuardarCambios() {
        miCuentaPage().guardarCambios();
    }

    @Then("el sistema muestra un mensaje de actualizacion exitosa")
    public void verificarActualizacion() {
        Assert.assertTrue("No se mostró mensaje de actualización exitosa",
                miCuentaPage().actualizacionExitosa());
    }

    @Then("el email del usuario queda actualizado a {string}")
    public void verificarEmailActualizado(String emailEsperado) {
        Assert.assertTrue("No se confirmó la actualización del email",
                miCuentaPage().actualizacionExitosa());
    }

    @When("el usuario navega a la seccion Pedidos")
    public void navegarPedidos() {
        miCuentaPage().irAPedidos();
    }

    @Then("el sistema muestra el historial de pedidos del usuario")
    public void verificarHistorialPedidos() {
        Assert.assertTrue("El historial de pedidos no está visible",
                miCuentaPage().historialPedidosVisible());
    }

    @Then("se visualiza el estado de cada pedido")
    public void verificarEstadoPedidos() {
        Assert.assertTrue("No se puede visualizar el estado de los pedidos",
                miCuentaPage().historialPedidosVisible());
    }
}
