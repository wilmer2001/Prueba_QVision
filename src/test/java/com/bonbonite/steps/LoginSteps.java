package com.bonbonite.steps;

import com.bonbonite.pages.LoginRegisterPage;
import com.bonbonite.utils.DriverManager;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.junit.Assert;

public class LoginSteps {

    private LoginRegisterPage page() {
        return new LoginRegisterPage(DriverManager.getDriver());
    }

    @Given("el usuario accede al login de la Pagina")
    public void usuarioEnFormularioLogin() {
        // Solo navegar al formulario de login (registro del usuario se maneja en @Before por tag)
        page().navigateToMiCuenta();
    }

    @When("el usuario ingresa su cedula {string} en el campo de usuario")
    public void ingresarCedula(String cedula) {
        page().ingresarCedula(cedula);
    }

    @When("el usuario ingresa su contrasena {string}")
    public void ingresarContrasena(String password) {
        page().ingresarPassword(password);
    }

    @When("el usuario hace clic en el boton Iniciar Sesion")
    public void clickIniciarSesion() {
        page().clickIniciarSesion();
    }

    @Then("el sistema autentica al usuario correctamente")
    public void verificarAutenticacion() {
        Assert.assertTrue("El usuario no fue autenticado correctamente",
                page().isLoggedIn());
    }

    @Then("el usuario es redirigido al panel de Mi Cuenta")
    public void verificarRedireccion() {
        Assert.assertTrue("El usuario no fue redirigido al panel de Mi Cuenta",
                page().isLoggedIn());
    }

    @Then("el sistema muestra un mensaje de error de credenciales incorrectas")
    public void verificarErrorCredenciales() {
        Assert.assertTrue("No se mostró mensaje de error de credenciales",
                page().loginErrorDisplayed());
    }

    @Then("el usuario permanece en la pagina de login")
    public void verificarPermanecenLogin() {
        // Verificación positiva: el formulario de login sigue visible = usuario NO autenticado
        Assert.assertTrue("El usuario fue autenticado con credenciales incorrectas",
                page().loginFormVisible());
    }

}
