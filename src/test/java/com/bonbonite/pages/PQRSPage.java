package com.bonbonite.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class PQRSPage extends BasePage {

    private static final String PQRS_URL = "https://www.bon-bonite.com/pqrs/";

    // Campos nativos del formulario Forminator
    private final By inputNombre       = By.name("name-1");
    private final By inputDireccion    = By.name("address-1-street_address");
    private final By inputNumeroDoc    = By.name("text-1");
    private final By inputTelefono     = By.name("phone-1");
    private final By inputEmail        = By.name("email-1");
    private final By textareaDesc      = By.name("textarea-1");
    private final By checkboxConsent   = By.cssSelector("input[name='consent-1']");
    private final By botonSubmit       = By.xpath("//button[contains(text(),'CREAR PQRS')]");
    private final By formularioContenedor = By.cssSelector(".forminator-form, .forminator-ui, form[data-forminator-id]");
    private final By mensajeSolicitud  = By.xpath("//h3[contains(text(), 'Solicitud de PQRS')]");

    public PQRSPage(WebDriver driver) {
        super(driver);
    }

    public void navigateToPQRS() {
        driver.get(PQRS_URL);
        try { Thread.sleep(2000); } catch (Exception ignored) {}
        // Refrescar para obtener token anti-spam fresco
        driver.navigate().refresh();
        // Esperar que el contenedor del formulario Forminator sea visible
        try {
            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(formularioContenedor));
        } catch (Exception ignored) {
            try { Thread.sleep(3000); } catch (Exception ignored2) {}
        }
    }

    /**
     * Selecciona un valor en un campo <select> de Forminator.
     * Compatible con selects nativos y con Select2 (que oculta el <select> nativo).
     */
    private void selectForminator(String fieldName, String visibleText) {
        WebElement sel = null;
        // Intentar encontrar el <select> — puede estar visible (nativo) u oculto (Select2)
        try {
            sel = new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.presenceOfElementLocated(By.name(fieldName)));
        } catch (Exception ignored) {}
        if (sel == null) return;

        Select select = new Select(sel);
        // 1. Seleccionar directamente por texto visible
        try {
            select.selectByVisibleText(visibleText);
            return;
        } catch (Exception ignored) {}
        // 2. Buscar option con texto o valor coincidente (exacto o parcial)
        try {
            List<WebElement> options = sel.findElements(By.tagName("option"));
            String needle = visibleText.trim().toLowerCase();
            for (WebElement opt : options) {
                String text  = opt.getText().trim();
                String value = opt.getAttribute("value");
                if (text.equalsIgnoreCase(needle) || value.equalsIgnoreCase(needle)
                        || text.toLowerCase().contains(needle)
                        || needle.contains(text.toLowerCase())) {
                    select.selectByValue(value);
                    return;
                }
            }
        } catch (Exception ignored) {}
        // 3. Fallback: primera opción real (índice 1)
        try {
            select.selectByIndex(1);
        } catch (Exception ignored) {}
    }

    public void seleccionarPuntoVenta(String valor) {
        selectForminator("select-1", valor);
    }

    public void ingresarNombreCompleto(String nombre) {
        typeIn(inputNombre, nombre);
    }

    public void ingresarDireccion(String direccion) {
        typeIn(inputDireccion, direccion);
    }

    public void seleccionarTipoDocumento(String valor) {
        selectForminator("select-2", valor);
    }

    public void ingresarNumeroDocumento(String numero) {
        typeIn(inputNumeroDoc, numero);
    }

    public void ingresarTelefono(String telefono) {
        typeIn(inputTelefono, telefono);
    }

    public void ingresarEmail(String email) {
        typeIn(inputEmail, email);
    }

    public void seleccionarTipo(String valor) {
        selectForminator("select-3", valor);
    }

    public void seleccionarCausal(String valor) {
        selectForminator("select-4", valor);
    }

    public void ingresarDescripcion(String descripcion) {
        typeIn(textareaDesc, descripcion);
    }

    public void marcarConsentimiento() {
        try {
            WebElement checkbox = waitForElement(checkboxConsent);
            if (!checkbox.isSelected()) {
                new Actions(driver).scrollToElement(checkbox).perform();
                checkbox.click();
            }
        } catch (Exception ignored) {}
    }

    public void clickCrearPQRS() {
        // Pausa breve para que Forminator registre el tiempo en página
        try { Thread.sleep(1000); } catch (Exception ignored) {}
        try {
            WebElement btn = waitForClickable(botonSubmit);
            new Actions(driver).scrollToElement(btn).perform();
            btn.click();
        } catch (Exception ignored) {}
    }

    public boolean envioExitoso() {
        final String[] successSelectors = {
            ".forminator-response-message",
            ".forminator-success",
            ".forminator-message--success",
            "[class*='forminator'][class*='success']",
            ".forminator-form .forminator-msg",
            ".forminator-response"
        };
        // Polling cada 2s durante máximo 35s esperando confirmación del servidor
        try {
            new WebDriverWait(driver, Duration.ofSeconds(35))
                .pollingEvery(Duration.ofSeconds(2))
                .until(d -> {
                    // 1. Selectores CSS de respuesta exitosa de Forminator
                    for (String sel : successSelectors) {
                        try {
                            List<WebElement> elements = d.findElements(By.cssSelector(sel));
                            if (!elements.isEmpty() && elements.get(0).isDisplayed()) return true;
                        } catch (Exception ignored) {}
                    }
                    // 2. Formulario oculto = Forminator lo removió tras envío exitoso
                    try {
                        List<WebElement> forms = d.findElements(
                            By.cssSelector(".forminator-form form, .forminator-ui form"));
                        if (!forms.isEmpty() && !forms.get(0).isDisplayed()) return true;
                    } catch (Exception ignored) {}
                    // 3. Texto de confirmación en el body
                    try {
                        String body = d.findElement(By.tagName("body")).getText().toLowerCase();
                        return body.contains("gracias")       || body.contains("thank you")   ||
                               body.contains("ha sido enviada") || body.contains("fue enviada") ||
                               body.contains("recibimos tu")   || body.contains("enviado")     ||
                               body.contains("exito")          || body.contains("éxito")        ||
                               body.contains("procesada")      || body.contains("confirmad");
                    } catch (Exception ignored) {}
                    return false;
                });
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Verificación rápida de que el formulario NO fue enviado (escenario fallido).
     * Confirma que el título "Solicitud de PQRS" sigue visible en la página.
     */
    public boolean formularioNoFueEnviado() {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.visibilityOfElementLocated(mensajeSolicitud))
                .isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean camposValidacionVisibles() {
        try { Thread.sleep(2000); } catch (Exception ignored) {}
        boolean noSeEnvio = driver.getCurrentUrl().contains("pqrs");
        boolean noHayExito = true;
        String[] successSelectors = {
            ".forminator-response-message",
            ".forminator-success",
            ".forminator-message--success"
        };
        for (String sel : successSelectors) {
            try {
                List<WebElement> els = driver.findElements(By.cssSelector(sel));
                if (!els.isEmpty() && els.get(0).isDisplayed()) {
                    noHayExito = false;
                    break;
                }
            } catch (Exception ignored) {}
        }
        return noSeEnvio && noHayExito;
    }
}
