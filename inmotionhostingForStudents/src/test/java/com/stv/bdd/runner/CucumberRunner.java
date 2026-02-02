package com.stv.bdd.runner;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"com.stv.bdd"},
        plugin = {"pretty"},
        monochrome = true
)
public class CucumberRunner extends AbstractTestNGCucumberTests {
}
