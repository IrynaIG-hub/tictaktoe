package framework.base;

import com.nordstrom.automation.testng.LinkedListeners;
import framework.listener.WebDriverListener;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.ITestResult;
import org.testng.Reporter;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeTest;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Calendar;
import java.net.InetSocketAddress;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static framework.WebDriverManager.*;
import static framework.WebDriverManager.getDriver;

@LinkedListeners({
     WebDriverListener.class
})
public class BaseTest {
    BasePage basePage = new BasePage();
    private static HttpServer staticServer;

    @BeforeMethod(alwaysRun = true)
    public void beforeMethod() {
        quitDriver();
        Configuration.getResourcesFromPropertyFile();
        // ensure local static server is running to serve the test HTML file
        startStaticServerIfNeeded();
        startBrowser();
        getDriver().manage().window().maximize();
        getDriver().manage().deleteAllCookies();
        // Navigate to local test HTML served by embedded HTTP server
        try {
            String base = String.format("http://localhost:%d/", staticServer.getAddress().getPort());
            getDriver().navigate().to(base + "index.html");
        } catch (Exception ex) {
            // fallback to configured URL if server navigation fails
            getDriver().navigate().to(Configuration.getUrl());
        }
        getDriver().manage().timeouts().pageLoadTimeout(Duration.ofSeconds(20));
    }

    private void startStaticServerIfNeeded() {
        if (staticServer != null) return;
        try {
            Path resourcesRoot = Paths.get("src/test/resources").toAbsolutePath();
            staticServer = HttpServer.create(new InetSocketAddress(0), 0);
            staticServer.createContext("/", new HttpHandler() {
                @Override
                public void handle(HttpExchange exchange) throws IOException {
                    String uriPath = exchange.getRequestURI().getPath();
                    if (uriPath == null || uriPath.equals("/")) uriPath = "/index.html";
                    Path filePath = resourcesRoot.resolve(uriPath.substring(1)).normalize();
                    if (!filePath.startsWith(resourcesRoot) || !Files.exists(filePath)) {
                        String resp = "Not Found";
                        exchange.sendResponseHeaders(404, resp.length());
                        exchange.getResponseBody().write(resp.getBytes());
                        exchange.close();
                        return;
                    }
                    String contentType = Files.probeContentType(filePath);
                    byte[] bytes = Files.readAllBytes(filePath);
                    if (contentType != null) exchange.getResponseHeaders().add("Content-Type", contentType);
                    exchange.sendResponseHeaders(200, bytes.length);
                    exchange.getResponseBody().write(bytes);
                    exchange.close();
                }
            });
            staticServer.setExecutor(null);
            staticServer.start();
        } catch (IOException e) {
            // ignore - will fallback to configured URL later
        }
    }

    @AfterTest(alwaysRun = true)
    public void stopStaticServer() {
        if (staticServer != null) {
            staticServer.stop(0);
            staticServer = null;
        }
    }

    @AfterMethod(alwaysRun = true)
    public void afterAll(ITestResult result) {
        new WebDriverListener().onTestFailure(result);
        quitDriver();
    }

}
