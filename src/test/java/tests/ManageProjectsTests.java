package tests;

import assertion.ManageProjectsAsserts;
import base.TestBase;
import com.microsoft.playwright.Locator;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.regex.Pattern;

import static utils.ConfigReader.getValidEmail;
import static utils.ConfigReader.getValidPassword;

public class ManageProjectsTests extends TestBase {

    private final ManageProjectsAsserts asserts = new ManageProjectsAsserts();
    private int projectId = 0;

    private String getProjectEditUrl() {
        return "https://qa-sandbox.ni.htec.rs/edit-project/" + projectId;
    }

    @BeforeMethod(groups = "requires login")
    public void login() {
        loginPage.loginExpectSuccess(getValidEmail(), getValidPassword());
    }

    @Test(groups = "requires login")
    @Description("Add new project")
    public void addProjectTest() {
        String url = "https://qa-sandbox.ni.htec.rs/projects";
        Allure.step("Navigate to " + url);
        page.navigate(url);
        page.getByText("New Project").click();
        var titleField = page.getByPlaceholder("Title");
        String generatedName = generateBase64();

        Allure.step("Fill in title");

        titleField.fill(generatedName);


        Allure.step("Submit");

        page.getByText("Submit").click();

        Allure.step("Find project");

        page.waitForURL(Pattern.compile("https://qa-sandbox.ni.htec.rs/edit-project/*"));

        asserts.projectCreated(page);

        Allure.step("Save project id");

        projectId = Integer.parseInt(page.url().replace("https://qa-sandbox.ni.htec.rs/edit-project/", ""));

    }

    @Test(dependsOnMethods = "addProjectTest", groups = "requires login")
    @Description("Add people to a project")
    public void addPerson() {
        String url = getProjectEditUrl();
        Allure.step("Navigate to " + url);
        page.navigate(url);
        var picky = page.locator("#picky").getByText("PeopleSelect all");
        picky.click();



        List<Integer> options = new ArrayList<>(Arrays.asList(0, 1, 2, 3, 4));
        List<String> names = new ArrayList<String>();
        Random random = new Random();
        int selectCount = random.nextInt(1, 6);
        for (int i = 0; i < selectCount; i++) {
            int index = random.nextInt(0, options.size());
            var option = page.locator("#picky-option-" + options.remove(index));
            option.click();
            String name = option.innerText();
            Allure.step("Add " + name + " to project");
            names.add(name);
        }

        Allure.step("Verify that people have been added");

        asserts.addedPeople(page, names);

        Allure.step("Submit");

        page.getByText("Submit").first().click();

    }

    @Test(dependsOnMethods = "addProjectTest", groups = "requires login")
    public void createPerson() {

        String url = getProjectEditUrl();
        Allure.step("Navigate to " + url);
        page.navigate(url);

        String team = generateBase64();

        Allure.step("Fill in team field");

        var teamInput = page.locator("input[name=\"team\"]");
        teamInput.scrollIntoViewIfNeeded();
        teamInput.fill(team);

        var createButton = page.locator("button").getByText("Create").last();
        createButton.click();

        Allure.step("Fill in name field");

        var nameInput = page.locator("input[name=\"person\"]");
        nameInput.scrollIntoViewIfNeeded();

        String name = generateBase64();
        nameInput.fill(name);

        var picky = page.locator("div").filter(new Locator.FilterOptions().setHasText(Pattern.compile("^TeamsTeam$"))).locator("#picky");
        picky.scrollIntoViewIfNeeded();
        picky.click();

        Allure.step("Select team");

        var option = page.locator("#picky-option-0");
        option.scrollIntoViewIfNeeded();
        option.click();

        Allure.step("Submit");

        var submitButton = page.getByText("Submit").last();
        submitButton.scrollIntoViewIfNeeded();
        submitButton.click();

        Allure.step("Verify that person is in the team");

        asserts.isPersonInTeam(page, name, team);
    }

    @Test(dependsOnMethods = "addProjectTest", groups = "requires login")
    @Description("Create a new person")
    public void deleteProjectTest() {
        String url = getProjectEditUrl();
        Allure.step("Navigate to " + url);
        page.navigate(url);
        String title = page.getByPlaceholder("Title").first().innerText();

        Allure.step("Remove project");

        var removeButton = page.getByText("Remove").first();
        removeButton.scrollIntoViewIfNeeded();
        removeButton.click();
        page.locator("div.confirmation-dialog--buttons--confirm").getByText("Remove").click();

        Allure.step("Verify that project no longer exists");

        asserts.projectNotExists(page, title);

    }


}
