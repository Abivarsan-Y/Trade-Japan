package com.tradejapan.web;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class StaticAssetsAndLinksTest {

    private static final Path STATIC_DIR = Paths.get("src/main/resources/static");

    @Test
    void seoAndErrorAssetsExist() throws IOException {
        Path robots = STATIC_DIR.resolve("robots.txt");
        Path sitemap = STATIC_DIR.resolve("sitemap.xml");
        Path favicon = STATIC_DIR.resolve("favicon.svg");
        Path notFound = STATIC_DIR.resolve("error/404.html");

        assertTrue(Files.exists(robots), "robots.txt must exist");
        assertTrue(Files.exists(sitemap), "sitemap.xml must exist");
        assertTrue(Files.exists(favicon), "favicon.svg must exist");
        assertTrue(Files.exists(notFound), "error/404.html must exist");

        String robotsText = Files.readString(robots);
        assertTrue(robotsText.contains("Disallow: /pages/admin/"));
        assertTrue(robotsText.contains("Sitemap: /sitemap.xml"));

        String sitemapText = Files.readString(sitemap);
        assertTrue(sitemapText.contains("/pages/inventory.html"));
        assertTrue(sitemapText.contains("/pages/contact.html"));
    }

    @Test
    void brokenLegacyPathsAreGoneAndEveryHtmlPageIncludesFavicon() throws IOException {
        assertFalse(Files.exists(STATIC_DIR.resolve("pages/home.html")),
                "Legacy broken pages/home.html should be removed");

        String registerHtml = Files.readString(STATIC_DIR.resolve("pages/register.html"));
        assertFalse(registerHtml.contains("/pagesntent.html"), "Broken T&C link must not exist");
        assertFalse(registerHtml.contains("/js/pagesges/login.html"), "Broken login link must not exist");
        assertTrue(registerHtml.contains("/pages/content.html?page=tc"));
        assertTrue(registerHtml.contains("/pages/login.html"));

        List<Path> htmlFiles;
        try (Stream<Path> walk = Files.walk(STATIC_DIR)) {
            htmlFiles = walk.filter(p -> p.toString().endsWith(".html")).toList();
        }
        assertFalse(htmlFiles.isEmpty());
        for (Path html : htmlFiles) {
            String content = Files.readString(html);
            assertTrue(content.contains("href=\"/favicon.svg\""),
                    "HTML file missing favicon link: " + html);
        }
    }
}
