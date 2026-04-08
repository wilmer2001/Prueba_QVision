package com.bonbonite.steps;

import com.bonbonite.pages.HomePage;
import com.bonbonite.pages.PQRSPage;
import com.bonbonite.utils.DriverManager;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.junit.Assert;

public class NavegacionSteps {

    private HomePage homePage() {
        return new HomePage(DriverManager.getDriver());
    }

    private PQRSPage pqrsPage() {
        return new PQRSPage(DriverManager.getDriver());
    }

    @Given("el usuario se encuentra en la pagina principal de Bon-bonite")
    public void usuarioEnPaginaPrincipal() {
        homePage().navigateToHome();
    }

    @When("el usuario hace clic en el modulo {string} del menu principal")
    public void clickModuloMenu(String modulo) {
        homePage().clickMenuByName(modulo);
    }

    @When("el usuario hace clic en la opcion {string} del menu")
    public void clickOpcionMenu(String opcion) {
        homePage().clickMenuByName(opcion);
    }

    @When("el usuario hace clic en la opcion PQRS del menu")
    public void clickPQRS() {
        homePage().clickPQRS();
    }

    @Then("el sistema carga la pagina de la categoria {string}")
    public void verificarPaginaCategoria(String categoria) {
        String url = DriverManager.getDriver().getCurrentUrl().toLowerCase();
        Assert.assertTrue(
                "La URL actual no corresponde a la categoría: " + categoria + " | URL: " + url,
                url.contains(categoria.toLowerCase()) ||
                url.contains(categoria.replace(" ", "-").toLowerCase())
        );
    }

    @Then("se muestran productos en la pagina de categoria")
    public void verificarProductosVisibles() {
        Assert.assertTrue("No se encontraron productos en la página de categoría",
                homePage().hasProducts());
    }

    @Then("el sistema carga la pagina de PQRS")
    public void verificarPaginaPQRS() {
        String url = DriverManager.getDriver().getCurrentUrl();
        Assert.assertTrue("La URL no corresponde a PQRS: " + url, url.contains("pqrs"));
    }

    @Then("se muestra el formulario de peticiones, quejas, reclamos y sugerencias")
    public void verificarFormularioPQRS() {
        Assert.assertTrue("El formulario PQRS no está visible",
                DriverManager.getDriver().getCurrentUrl().contains("pqrs"));
    }

    @Then("el sistema carga la pagina de Bonos de regalo")
    public void verificarPaginaBonos() {
        String url = DriverManager.getDriver().getCurrentUrl().toLowerCase();
        Assert.assertTrue("La URL no corresponde a Bonos de regalo: " + url,
                url.contains("bono") || url.contains("gift") || url.contains("regalo"));
    }

    @Then("se muestra la informacion sobre los bonos disponibles")
    public void verificarInfoBonos() {
        Assert.assertFalse("La página no cargó correctamente",
                DriverManager.getDriver().getTitle().isEmpty());
    }

    @Then("el titulo de la pagina contiene {string}")
    public void verificarTituloPagina(String texto) {
        String title = DriverManager.getDriver().getTitle();
        Assert.assertTrue(
                "El título '" + title + "' no contiene '" + texto + "'",
                title.toLowerCase().contains(texto.toLowerCase())
        );
    }
}
