package com.torneos;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "torneos.organizador.usuario=organizador_selenium",
        "torneos.organizador.clave=clave-local-solo-para-selenium"
})
class TorneoSeleniumIT {

    @LocalServerPort
    private int puerto;

    @Test
    void organizadorIniciaSesionYCreaUnTorneo() {
        ChromeOptions opciones = new ChromeOptions();
        opciones.addArguments("--headless=new", "--window-size=1280,900");
        ChromeDriver navegador = new ChromeDriver(opciones);
        try {
            WebDriverWait espera = new WebDriverWait(navegador, Duration.ofSeconds(15));
            String nombreTorneo = "Copa Selenium";
            By filaTorneo = By.xpath("//tbody[@id='tablaTorneos']/tr[td[2]='Copa Selenium']");

            navegador.get("http://localhost:" + puerto + "/app/index.html");
            espera.until(ExpectedConditions.visibilityOfElementLocated(By.id("tablaTorneos")));
            assertFalse(navegador.findElement(By.id("formTorneo")).isDisplayed());
            navegador.findElement(By.id("btnSesion")).click();
            navegador.findElement(By.id("loginUsuario")).sendKeys("organizador_selenium");
            navegador.findElement(By.id("loginClave")).sendKeys("clave-local-solo-para-selenium");
            navegador.findElement(By.id("btnLogin")).click();

            espera.until(ExpectedConditions.textToBe(By.id("usuario"), "organizador_selenium (organizador)"));
            espera.until(ExpectedConditions.elementToBeClickable(By.id("tNombre"))).sendKeys(nombreTorneo);
            navegador.findElement(By.id("btnCrearTorneo")).click();
            espera.until(ExpectedConditions.textToBe(By.id("mensaje"), "Torneo creado"));

            navegador.navigate().refresh();
            var celdas = espera.until(ExpectedConditions.visibilityOfElementLocated(filaTorneo))
                    .findElements(By.tagName("td"));
            assertEquals(nombreTorneo, celdas.get(1).getText());
            assertEquals("LIGA", celdas.get(2).getText());
            assertEquals("INSCRIPCION", celdas.get(3).getText());
            assertEquals("8", celdas.get(4).getText());
        } finally {
            navegador.quit();
        }
    }
}
