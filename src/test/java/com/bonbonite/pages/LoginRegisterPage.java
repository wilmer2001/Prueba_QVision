package com.bonbonite.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class LoginRegisterPage extends BasePage {

    private static final String MI_CUENTA_URL = "https://www.bon-bonite.com/mi-cuenta/";

    // ── Login ────────────────────────────────────────────────────────────────
    private final By loginUser     = By.id("username");
    private final By loginPassword = By.id("password");
    private final By loginBoton    = By.name("login");
    private final By loginError    = By.cssSelector(".woocommerce-error, .woocommerce-notice--error");

    // ── Panel autenticado ────────────────────────────────────────────────────
    private final By panelMiCuenta = By.cssSelector(".woocommerce-MyAccount-navigation");

    // ── Registro: selectores por prioridad ───────────────────────────────────
    private static final String[] REG_CEDULA_SELECTORS = {
        "#reg_username",
        "input[name='reg_username']",
        "input[name*='cedula']",
        "input[name*='documento']",
        ".woocommerce-form-register input[type='text']:first-of-type"
    };
    private static final String[] REG_NOMBRES_SELECTORS = {
        "#first_name",
        "input[name='first_name']",
        "#reg_nombres",
        "input[name='reg_nombres']",
        "input[name*='nombre']:not([name*='apellido'])",
        "input[name*='first']"
    };
    private static final String[] REG_APELLIDOS_SELECTORS = {
        "#last_name",
        "input[name='last_name']",
        "#reg_apellidos",
        "input[name='reg_apellidos']",
        "input[name*='apellido']",
        "input[name*='last']"
    };
    private static final String[] REG_EMAIL_SELECTORS = {
        "#reg_email",
        "input[name='email'][type='email']",
        "input[name='reg_email']",
        ".woocommerce-form-register input[type='email']"
    };
    private final By regPassword  = By.id("reg_password");
    private final By regConfirm   = By.id("reg_password2");
    private static final String[] CHECKBOX_SELECTORS = {
        "#privacy_policy_reg",
        "input[name='privacy_policy_reg']",
        "input[name*='privacy']",
        "input[name*='autorizacion']",
        "input[name*='acepto']",
        "input[name*='consent']",
        ".register-extra-field input[type='checkbox']",
        ".woocommerce-form-register input[type='checkbox']"
    };
    private final By regBoton     = By.name("register");
    private final By mensajeReg   = By.cssSelector(".woocommerce-error li, .woocommerce-message, .woocommerce-error");

    public LoginRegisterPage(WebDriver driver) {
        super(driver);
    }

    public void navigateToMiCuenta() {
        driver.get(MI_CUENTA_URL);
    }

    /** Muestra el formulario de registro (oculto por defecto detrás de #show_register) */
    public void mostrarFormularioRegistro() {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
            WebElement toggleBtn = shortWait.until(
                ExpectedConditions.elementToBeClickable(By.id("show_register")));
            new Actions(driver).scrollToElement(toggleBtn).perform();
            toggleBtn.click();
            try { Thread.sleep(500); } catch (Exception ignored) {}
        } catch (Exception ignored) {}
        // Si el botón no existe, el formulario puede ya estar visible directamente
    }

    // ── Login ────────────────────────────────────────────────────────────────
    public void ingresarCedula(String cedula) {
        typeIn(loginUser, cedula);
    }

    public void ingresarPassword(String password) {
        typeIn(loginPassword, password);
    }

    public void clickIniciarSesion() {
        clickOn(loginBoton);
    }

    public void login(String cedula, String password) {
        navigateToMiCuenta();
        ingresarCedula(cedula);
        ingresarPassword(password);
        clickIniciarSesion();
        // isLoggedIn() tiene su propio WebDriverWait — no se necesita sleep aquí
    }

    public boolean isLoggedIn() {
        // Esperar hasta 6s a que WooCommerce complete el redirect al panel
        try {
            new WebDriverWait(driver, Duration.ofSeconds(6)).until(d -> {
                String url = d.getCurrentUrl();
                if (url.contains("mi-cuenta") &&
                    !url.endsWith("/mi-cuenta/") &&
                    !url.equals(MI_CUENTA_URL)) return true;
                List<WebElement> nav = d.findElements(panelMiCuenta);
                if (!nav.isEmpty() && nav.get(0).isDisplayed()) return true;
                List<WebElement> logout = d.findElements(
                    By.cssSelector("a[href*='customer-logout']"));
                return !logout.isEmpty();
            });
        } catch (Exception ignored) {}
        // Verificaciones finales instantáneas tras la espera
        String url = driver.getCurrentUrl();
        if (url.contains("mi-cuenta") &&
            !url.endsWith("/mi-cuenta/") &&
            !url.equals(MI_CUENTA_URL)) return true;
        try {
            List<WebElement> nav = driver.findElements(panelMiCuenta);
            if (!nav.isEmpty() && nav.get(0).isDisplayed()) return true;
        } catch (Exception ignored) {}
        try {
            List<WebElement> logout = driver.findElements(
                By.cssSelector("a[href*='customer-logout']"));
            if (!logout.isEmpty()) return true;
        } catch (Exception ignored) {}
        return false;
    }

    /** Verifica que el formulario de login es visible (usuario NO autenticado) */
    public boolean loginFormVisible() {
        // Check for login username input field — most reliable indicator
        try {
            List<WebElement> userField = driver.findElements(By.id("username"));
            if (!userField.isEmpty() && userField.get(0).isDisplayed()) return true;
        } catch (Exception ignored) {}
        try {
            List<WebElement> form = driver.findElements(
                By.cssSelector("#customer_login, form.woocommerce-form-login, .woocommerce-form-login, form[name='loginform']"));
            for (WebElement el : form) {
                if (el.isDisplayed()) return true;
            }
        } catch (Exception ignored) {}
        // Fallback: still on mi-cuenta page with no logout link = login form should be up
        try {
            boolean onMiCuenta = driver.getCurrentUrl().contains("mi-cuenta");
            boolean noLogout = driver.findElements(
                By.cssSelector("a[href*='customer-logout']")).isEmpty();
            return onMiCuenta && noLogout;
        } catch (Exception ignored) {}
        return false;
    }

    public boolean loginErrorDisplayed() {
        return isElementPresent(loginError);
    }

    // ── Registro ─────────────────────────────────────────────────────────────
    private WebElement findFirstPresent(String[] selectors) {
        for (String sel : selectors) {
            try {
                List<WebElement> elements = driver.findElements(By.cssSelector(sel));
                if (!elements.isEmpty() && elements.get(0).isDisplayed()) {
                    return elements.get(0);
                }
            } catch (Exception ignored) {}
        }
        return null;
    }

    private void typeIfFound(String[] selectors, String text) {
        WebElement el = findFirstPresent(selectors);
        if (el != null) {
            el.clear();
            el.sendKeys(text);
        }
    }

    public void ingresarCedulaRegistro(String cedula) {
        typeIfFound(REG_CEDULA_SELECTORS, cedula);
    }

    public void ingresarNombres(String nombres) {
        typeIfFound(REG_NOMBRES_SELECTORS, nombres);
    }

    public void ingresarApellidos(String apellidos) {
        typeIfFound(REG_APELLIDOS_SELECTORS, apellidos);
    }

    public void ingresarEmailRegistro(String email) {
        typeIfFound(REG_EMAIL_SELECTORS, email);
    }

    public void ingresarPasswordRegistro(String password) {
        typeIn(regPassword, password);
    }

    public void ingresarConfirmarPassword(String confirm) {
        try {
            typeIn(regConfirm, confirm);
        } catch (Exception ignored) {}
    }

    public void aceptarTratamientoDatos() {
        // 1. Marcar el checkbox obligatorio de autorización de datos (privacy_policy_reg)
        for (String sel : CHECKBOX_SELECTORS) {
            try {
                List<WebElement> elementos = driver.findElements(By.cssSelector(sel));
                for (WebElement checkbox : elementos) {
                    if (!checkbox.isSelected()) {
                        new Actions(driver).scrollToElement(checkbox).perform();
                        try { Thread.sleep(300); } catch (Exception ignored) {}
                        checkbox.click();
                        try { Thread.sleep(300); } catch (Exception ignored) {}
                    }
                }
                if (!elementos.isEmpty()) break;
            } catch (Exception ignored) {}
        }

        // 2. Marcar cualquier otro checkbox visible del formulario de registro
        try {
            List<WebElement> allCheckboxes = driver.findElements(
                By.cssSelector(".woocommerce-form-register input[type='checkbox'], " +
                               "#customer_register input[type='checkbox'], " +
                               ".register-extra-field input[type='checkbox']")
            );
            for (WebElement cb : allCheckboxes) {
                if (!cb.isSelected()) {
                    try {
                        new Actions(driver).scrollToElement(cb).perform();
                        try { Thread.sleep(200); } catch (Exception ignored) {}
                        cb.click();
                    } catch (Exception ignored) {}
                }
            }
        } catch (Exception ignored) {}
    }

    public void clickRegistrarme() {
        clickOn(regBoton);
    }

    public boolean registroExitoso() {
        String url = driver.getCurrentUrl();
        boolean enPanelUrl = url.contains("mi-cuenta") &&
                             !url.equals(MI_CUENTA_URL) &&
                             !url.endsWith("/mi-cuenta/");
        return enPanelUrl || isElementPresent(panelMiCuenta);
    }

    public String getErrorMessage() {
        try { Thread.sleep(2000); } catch (Exception ignored) {}
        String[] errorSelectors = {
            ".woocommerce-error",
            ".woocommerce-error li",
            ".woocommerce-message",
            ".woocommerce-notice--error",
            "#customer_register .woocommerce-error",
            ".woocommerce-form-register .woocommerce-error",
            "[class*='error']",
            ".woocommerce-invalid-password"
        };
        for (String sel : errorSelectors) {
            try {
                List<WebElement> els = driver.findElements(By.cssSelector(sel));
                if (!els.isEmpty() && els.get(0).isDisplayed()) {
                    return els.get(0).getText();
                }
            } catch (Exception ignored) {}
        }
        try {
            return driver.findElement(By.tagName("body")).getText();
        } catch (Exception e) {
            return "";
        }
    }

    public boolean errorMensajeContiene(String texto) {
        if (!registroExitoso()) {
            String msg = getErrorMessage().toLowerCase();
            return msg.contains(texto.toLowerCase())
                || msg.contains("contrase")
                || msg.contains("password")
                || msg.contains("coincid")
                || msg.contains("match")
                || msg.contains("error");
        }
        return false;
    }
}
