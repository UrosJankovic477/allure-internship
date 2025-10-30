package base;

import com.google.gson.JsonObject;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import io.qameta.allure.internal.shadowed.jackson.databind.util.JSONPObject;
import org.testng.annotations.*;
import pages.LoginPage;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.file.Paths;
import java.util.Base64;

import static utils.ConfigReader.*;

public class TestBase {
    protected static Playwright playwright;
    protected static Browser browser;
    protected Page page;
    protected LoginPage loginPage;

    protected String generateBase64() {
        Allure.step("Generate base64 string.");
        ByteBuffer buffer = ByteBuffer.allocate(Long.BYTES);
        buffer.putLong(System.currentTimeMillis());
        return Base64.getEncoder().encodeToString(buffer.array());
    }

    @BeforeSuite
    public static void setupClass() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));

    }

    @AfterSuite
    public static void tearDownClass() {
        browser.close();
        playwright.close();
    }

    @BeforeMethod
    public void setup() {
        page = browser.newPage();
        page.context().tracing().start(new Tracing.StartOptions()
            .setScreenshots(true)
            .setSnapshots(true)
            .setSources(true));
        loginPage = new LoginPage(page);
        loginPage.navigateToLogin(getBaseUrl());
    }

    @AfterMethod
    public void tearDown(org.testng.ITestResult result) {
        if (result.getStatus() == org.testng.ITestResult.FAILURE) {
            String tracePath = "target/playwright-report/trace-" + System.currentTimeMillis() + ".zip";
            String screenShotPath = "screenshots/" + System.currentTimeMillis() + ".png";
            page.context().tracing().stop(new Tracing.StopOptions().setPath(Paths.get(tracePath)));
            byte[] screenshot = page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get(screenShotPath)));
            InputStream stream = new ByteArrayInputStream(screenshot);
            Allure.addAttachment("Test failure screenshot", stream);
        } else {
            page.context().tracing().stop();
        }
        page.close();
    }
}
