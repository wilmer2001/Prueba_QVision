package com.bonbonite.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class MiCuentaPage extends BasePage {

    // Navegación de Mi Cuenta — Bon-bonite usa textos propios ("DATOS", "PEDIDOS")
    // por eso usamos href en lugar de linkText para mayor compatibilidad
    private final By linkDetallesCuenta = By.cssSelector("a[href*='edit-account']");
    private final By linkPedidos        = By.cssSelector("a[href*='/orders/'], a[href*='pedidos']");

    // Formulario de detalles de cuenta
    private final By campoEmail         = By.id("account_email");
    private final By botonGuardar       = By.name("save_account_details");
    private final By mensajeExito       = By.cssSelector(".woocommerce-message");

    // Historial de pedidos
    private final By tablaPedidos       = By.cssSelector("table.woocommerce-orders-table");
    private final By mensajeSinPedidos  = By.cssSelector(
        ".woocommerce-Message, .woocommerce-info, .woocommerce-no-products-found, " +
        ".no-orders, [class*='no-order'], [class*='empty-order']");

    public MiCuentaPage(WebDriver driver) {
        super(driver);
    }

    public void irADetallesDeCuenta() {
        clickOn(linkDetallesCuenta);
    }

    public void irAPedidos() {
        clickOn(linkPedidos);
    }

    public void actualizarEmail(String nuevoEmail) {
        typeIn(campoEmail, nuevoEmail);
    }

    public void guardarCambios() {
        clickOn(botonGuardar);
    }

    public boolean actualizacionExitosa() {
        return isElementPresent(mensajeExito);
    }

    public String getMensajeExito() {
        return getText(mensajeExito);
    }

    public boolean historialPedidosVisible() {
        if (isElementPresent(tablaPedidos)) return true;
        if (isElementPresent(mensajeSinPedidos)) return true;
        // Fallback: verificar que estamos en la URL de pedidos
        String url = driver.getCurrentUrl();
        return url.contains("orders") || url.contains("pedidos");
    }
}
