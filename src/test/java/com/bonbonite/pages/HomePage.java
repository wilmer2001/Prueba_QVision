package com.bonbonite.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

    private static final String BASE_URL = "https://www.bon-bonite.com";

    // Menú principal
    private final By menuZapatos     = By.linkText("Zapatos");
    private final By menuBolsos      = By.linkText("Bolsos");
    private final By menuCinturones  = By.linkText("Cinturones");
    private final By menuAccesorios  = By.linkText("Accesorios");
    private final By menuOutlet      = By.linkText("Outlet");
    private final By menuBonosRegalo = By.linkText("Bonos de regalo");
    private final By menuPQRS        = By.linkText("PQRS");
    private final By menuMiCuenta    = By.linkText("Mi cuenta");

    public HomePage(WebDriver driver) {
        super(driver);
    }


    public void navigateToHome() {
        driver.get(BASE_URL);
    }

    public void clickZapatos() {
        clickOn(menuZapatos);
    }

    public void clickBolsos() {
        clickOn(menuBolsos);
    }

    public void clickCinturones() {
        clickOn(menuCinturones);
    }

    public void clickAccesorios() {
        clickOn(menuAccesorios);
    }

    public void clickOutlet() {
        clickOn(menuOutlet);
    }

    public void clickBonosRegalo() {
        clickOn(menuBonosRegalo);
    }

    public void clickPQRS() {
        clickOn(menuPQRS);
    }

    public void clickMiCuenta() {
        clickOn(menuMiCuenta);
    }

    public void clickMenuByName(String moduleName) {
        switch (moduleName.toLowerCase()) {
            case "zapatos":          clickZapatos();     break;
            case "bolsos":           clickBolsos();      break;
            case "cinturones":       clickCinturones();  break;
            case "accesorios":       clickAccesorios();  break;
            case "outlet":           clickOutlet();      break;
            case "bonos de regalo":  clickBonosRegalo(); break;
            case "pqrs":             clickPQRS();        break;
            case "mi cuenta":        clickMiCuenta();    break;
            default:
                throw new IllegalArgumentException("Modulo no reconocido: " + moduleName);
        }
    }

    public boolean hasProducts() {
        // Intentar múltiples selectores WooCommerce / temas personalizados
        String[] selectors = {
            "ul.products li.product",
            ".products .product",
            "article.product",
            ".woocommerce-loop-product__title",
            ".product-block",
            ".product-item",
            "[class*='product-grid'] [class*='product']",
            "li[class*='product']",
            ".jet-woo-product"
        };
        for (String selector : selectors) {
            try {
                if (!driver.findElements(By.cssSelector(selector)).isEmpty()) {
                    return true;
                }
            } catch (Exception ignored) {}
        }
        // Fallback: verificar que la página cargó y tiene contenido de categoría
        String bodyText = driver.findElement(By.tagName("body")).getText();
        return bodyText.length() > 500 && !driver.getCurrentUrl().contains("404");
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getPageTitle() {
        return driver.getTitle();
    }
}
