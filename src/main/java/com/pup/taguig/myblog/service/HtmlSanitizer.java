package com.pup.taguig.myblog.service;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Document.OutputSettings;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Component;

@Component
public class HtmlSanitizer {

    private static final Safelist SAFELIST = new Safelist()
            .addTags("p", "br", "strong", "b", "em", "i", "s", "strike", "a",
                     "h1", "h2", "h3", "h4", "blockquote", "ul", "ol", "li")
            .addAttributes("a", "href")
            .addProtocols("a", "href", "http", "https", "mailto");

    private static final String LINK_REL = "nofollow noopener noreferrer";

    public String sanitize(String rawHtml) {
        if (rawHtml == null || rawHtml.isBlank()) {
            return "";
        }
        OutputSettings outputSettings = new OutputSettings().prettyPrint(false);
        String cleaned = Jsoup.clean(rawHtml, "", SAFELIST, outputSettings);
        Document document = Jsoup.parseBodyFragment(cleaned);
        document.outputSettings().prettyPrint(false);
        document.select("a[href]").forEach(link -> link.attr("rel", LINK_REL));
        return document.body().html();
    }

    public boolean hasText(String sanitizedHtml) {
        if (sanitizedHtml == null || sanitizedHtml.isBlank()) {
            return false;
        }
        String text = Jsoup.parseBodyFragment(sanitizedHtml).text();
        return !text.replace('\u00A0', ' ')
                     .replace("\u200B", "")
                     .replace("\u200C", "")
                     .replace("\u200D", "")
                     .replace("\uFEFF", "")
                     .isBlank();
    }
}
