package dev.aquilacms.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * The host application. @SpringBootApplication = configuration + auto-configuration + scanning of THIS package
 * (dev.aquilacms.example). The CMS is not scanned: it switches itself on through its own auto-configuration.
 */
@SpringBootApplication
public class ExampleSiteApplication {
    public static void main(String[] args) {
        SpringApplication.run(ExampleSiteApplication.class, args);
    }
}
