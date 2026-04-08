package com.bonbonite.steps;

import com.bonbonite.pages.PQRSPage;
import com.bonbonite.utils.DriverManager;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.junit.Assert;

import java.util.Map;

public class PQRSSteps {

    private PQRSPage page() {
        return new PQRSPage(DriverManager.getDriver());
    }

    @Given("el usuario se encuentra en la pagina de PQRS de Bon-bonite")
    public void usuarioEnPaginaPQRS() {
        page().navigateToPQRS();
    }

    @When("el usuario completa el formulario PQRS con los siguientes datos:")
    public void completarFormularioPQRS(DataTable dataTable) {
        Map<String, String> datos = dataTable.asMap(String.class, String.class);
        PQRSPage p = page();
        // Email único por ejecución para evitar bloqueo anti-spam
        String uniqueEmail = "qa.test." + System.currentTimeMillis() + "@test.com";
        p.seleccionarPuntoVenta(datos.getOrDefault("puntoVenta", ""));
        p.ingresarNombreCompleto(datos.getOrDefault("nombreCompleto", ""));
        p.ingresarDireccion(datos.getOrDefault("direccion", ""));
        p.seleccionarTipoDocumento(datos.getOrDefault("tipoDocumento", ""));
        p.ingresarNumeroDocumento(datos.getOrDefault("numeroDocumento", ""));
        p.ingresarTelefono(datos.getOrDefault("telefono", ""));
        p.ingresarEmail(uniqueEmail);
        p.seleccionarTipo(datos.getOrDefault("tipo", ""));
        p.seleccionarCausal(datos.getOrDefault("causal", ""));
        p.ingresarDescripcion(datos.getOrDefault("descripcion", ""));
    }

    @When("el usuario marca el checkbox de consentimiento de datos")
    public void marcarConsentimiento() {
        page().marcarConsentimiento();
    }

    @When("el usuario hace clic en el boton CREAR PQRS")
    public void clickCrearPQRS() {
        page().clickCrearPQRS();
    }

    @Then("el sistema confirma el envio del formulario PQRS exitosamente")
    public void verificarEnvioPQRS() {
        Assert.assertTrue("Tu solicitud ha sido enviada con éxito",
                page().envioExitoso());

    }

    @When("el usuario no completa ningun campo del formulario PQRS")
    public void noCompletarCampos() {
        // No se completa ningún campo intencionalmente
    }

    @Then("el formulario PQRS no es enviado")
    public void verificarNoEnviado() {
        Assert.assertTrue("Este campo es obligatorio. Por favor, selecciona un valor.",
                page().formularioNoFueEnviado());
    }
}
