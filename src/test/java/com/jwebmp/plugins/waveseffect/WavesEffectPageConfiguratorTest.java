package com.jwebmp.plugins.waveseffect;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgScript;
import com.jwebmp.core.base.angular.client.annotations.angularconfig.NgStyleSheet;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.plugins.PluginInformation;
import com.jwebmp.core.services.IPageConfigurator;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.module.ModuleDescriptor;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WavesEffectPageConfiguratorTest {
    private static final Class<WavesEffectPageConfigurator> TYPE = WavesEffectPageConfigurator.class;

    @Test
    void contributesTheNodeWavesPackageToThePackageJson() {
        TsDependency[] dependencies = TYPE.getAnnotationsByType(TsDependency.class);
        assertEquals(1, dependencies.length);
        assertEquals("node-waves", dependencies[0].value());
        assertEquals("^0.7.6", dependencies[0].version());
    }

    @Test
    void loadsTheScriptAndStylesheetFromTheSourceTreeOfThePackage() {
        assertEquals("node_modules/node-waves/src/js/waves.js", TYPE.getAnnotation(NgScript.class).value());
        assertEquals("node_modules/node-waves/src/scss/waves.scss", TYPE.getAnnotation(NgStyleSheet.class).value());
    }

    @Test
    void pluginMetadataMatchesTheDeclaredVersion() {
        String declared = TYPE.getAnnotation(TsDependency.class).version().replace("^", "");
        assertEquals(declared, TYPE.getAnnotation(PluginInformation.class).pluginVersion());
        assertEquals("waveseffect", TYPE.getAnnotation(PluginInformation.class).pluginArtifactId());
    }

    @Test
    void isEnabledAndLeavesThePageAlone() {
        WavesEffectPageConfigurator configurator = new WavesEffectPageConfigurator();
        Page<?> page = new Page<>();

        assertTrue(configurator.enabled());
        assertSame(page, configurator.configure(page));
    }

    @Test
    void isRegisteredForModuleAndClasspathDiscovery() throws IOException {
        Module module = TYPE.getModule();
        assertEquals("com.jwebmp.plugins.waveseffect", module.getName());
        ModuleDescriptor.Provides provides = module.getDescriptor().provides().stream()
                .filter(p -> p.service().equals(IPageConfigurator.class.getName()))
                .findFirst()
                .orElseThrow();
        assertEquals(List.of(TYPE.getName()), provides.providers());
        try (var in = TYPE.getResourceAsStream("/META-INF/services/" + IPageConfigurator.class.getName())) {
            assertNotNull(in);
            assertEquals(TYPE.getName(), new String(in.readAllBytes(), StandardCharsets.UTF_8).trim());
        }
    }

    @Test
    void theNpmPackageIsAttributedInTheNoticeFileWithItsLicence() throws IOException {
        String notice = Files.readString(Path.of("NOTICE"));
        assertTrue(notice.contains("  node-waves - MIT - "), notice);
    }
}
