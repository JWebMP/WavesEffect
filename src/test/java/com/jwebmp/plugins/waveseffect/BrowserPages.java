package com.jwebmp.plugins.waveseffect;

import com.guicedee.client.IGuiceContext;
import com.jwebmp.core.Page;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgScript;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgStyleSheet;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.base.angular.client.services.AnnotationHelper;
import com.jwebmp.core.base.angular.client.services.PageConfiguratorAnnotations;
import com.jwebmp.testing.BrowserFixture;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Builds the pages the headless-browser specs in {@code src/test/browser} drive in Chrome. The head carries every global
 * {@code @NgScript} and {@code @NgStyleSheet} the Angular asset manager would emit for the page configurators on the test
 * class path, in sort order, and the fixture's npm dependencies are the {@code @TsDependency} packages those assets come
 * from, at the versions the configurators declare. Nothing is hand written: a wrong package, version or path is what the
 * browser catches.
 */
final class BrowserPages {

    private BrowserPages() {
    }

    /** The global scripts as the asset manager emits them (stable sort on the sort order). */
    static List<String> globalScripts() {
        List<NgScript> all = IGuiceContext.get(AnnotationHelper.class).getGlobalAnnotations(NgScript.class);
        return all.stream()
                .sorted(Comparator.comparingInt(NgScript::sortOrder))
                .map(NgScript::value)
                .map(BrowserPages::served)
                .toList();
    }

    /** The global style sheets as the asset manager emits them. */
    static List<String> globalStyles() {
        List<NgStyleSheet> all = IGuiceContext.get(AnnotationHelper.class).getGlobalAnnotations(NgStyleSheet.class);
        return all.stream()
                .sorted(Comparator.comparingInt(NgStyleSheet::sortOrder))
                .map(NgStyleSheet::value)
                .map(BrowserPages::served)
                .toList();
    }

    /** A bare module specifier such as {@code jquery-ui/dist/jquery-ui.js} is served from node_modules like the others. */
    private static String served(String path) {
        return path.startsWith("node_modules/") ? path : "node_modules/" + path;
    }

    /** Package name of a node_modules path, including an npm scope. */
    static String packageOf(String path) {
        String[] parts = path.substring("node_modules/".length()).split("/");
        return parts[0].startsWith("@") ? parts[0] + "/" + parts[1] : parts[0];
    }

    /** The {@code @TsDependency} version declared by any page configurator provider on the class path, by package name. */
    static Map<String, String> declaredVersions() {
        Map<String, String> versions = new HashMap<>();
        for (TsDependency d : PageConfiguratorAnnotations.unscanned(TsDependency.class, Set.of())) {
            versions.put(d.value(), d.version());
        }
        return versions;
    }

    /** The npm packages the given assets come from, at the versions the configurators declare. */
    static Map<String, String> dependenciesFor(List<String> assets) {
        Map<String, String> versions = declaredVersions();
        Map<String, String> needed = new TreeMap<>();
        for (String asset : assets) {
            String pkg = packageOf(asset);
            String version = versions.get(pkg);
            assertTrue(version != null, "no @TsDependency declares " + pkg + " which " + asset + " is loaded from");
            needed.put(pkg, version);
        }
        return needed;
    }

    /** The page as a browser gets it: the global assets in the head, the page script at the end of the body. */
    static String servedPage(Page<?> page) {
        page.getOptions().setDynamicRender(false);
        // a page whose head would be empty renders its head element after the body; a title is ordinary page configuration
        page.getOptions().setTitle("browser fixture");
        String html = page.toString(true);
        StringBuilder head = new StringBuilder();
        for (String style : globalStyles()) {
            if (style.endsWith(".scss")) {
                // the Angular build compiles scss style entries; a browser cannot take them in a link element
                continue;
            }
            head.append("<link rel=\"stylesheet\" href=\"/").append(style).append("\"/>\n");
        }
        for (String script : globalScripts()) {
            head.append("<script src=\"/").append(script).append("\"></script>\n");
        }
        return html.replace("</head>", head + "</head>")
                .replace("</body>", "<script>" + page.renderJavascript() + "</script></body>");
    }

    /** Writes the page and its declared npm dependencies where the browser specs read them. */
    static void write(String name, Page<?> page) {
        String html = servedPage(page);
        List<String> assets = new ArrayList<>(globalScripts());
        assets.addAll(globalStyles());
        BrowserFixture.write(name, html, dependenciesFor(assets));
    }
}
