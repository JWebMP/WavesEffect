import com.jwebmp.core.services.IPageConfigurator;
import com.jwebmp.plugins.waveseffect.WavesEffectPageConfigurator;

module com.jwebmp.plugins.waveseffect {
    exports com.jwebmp.plugins.waveseffect;

    requires com.jwebmp.client;
    requires com.jwebmp.core;
    requires transitive com.jwebmp.core.base.angular.client;
    requires com.guicedee.jsonrepresentation;

    provides IPageConfigurator with
            WavesEffectPageConfigurator;

    opens com.jwebmp.plugins.waveseffect to
            com.google.guice,
            com.jwebmp.core.angular,
            tools.jackson.databind;
    opens com.jwebmp.plugins.waveseffect.implementations to
            com.google.guice;

    provides com.guicedee.client.services.config.IGuiceScanModuleExclusions with
            com.jwebmp.plugins.waveseffect.implementations.WavesEffectsExclusionModule;
    provides com.guicedee.client.services.config.IGuiceScanJarExclusions with
            com.jwebmp.plugins.waveseffect.implementations.WavesEffectsExclusionModule;
}
