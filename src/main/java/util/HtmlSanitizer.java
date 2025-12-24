package util;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.safety.Safelist;

public class HtmlSanitizer {
    private static final Safelist SAFELIST = Safelist.relaxed()
            .addTags("span", "font", "br", "p", "div")
            .addAttributes("span", "style")
            .addAttributes("font", "color")
            .addAttributes("a", "href", "target", "rel")
            .addAttributes("img", "src", "width", "height", "style", "alt")
            .preserveRelativeLinks(true);

    public static String sanitize(String html) {
        if (html == null || html.trim().isEmpty()) return "";
        Document doc = Jsoup.parse(html);
        Document.OutputSettings settings = new Document.OutputSettings();
        settings.prettyPrint(false);
        return Jsoup.clean(doc.body().html(), "", SAFELIST, settings);
    }
}