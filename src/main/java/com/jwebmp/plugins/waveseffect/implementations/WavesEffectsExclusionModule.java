package com.jwebmp.plugins.waveseffect.implementations;

import com.guicedee.client.services.config.IGuiceScanModuleExclusions;
import com.guicedee.client.services.config.IGuiceScanJarExclusions;
import java.util.LinkedHashSet;
import java.util.Set;

/** SPI services and direct resource access do not require scanning this library. */
public class WavesEffectsExclusionModule
        implements IGuiceScanModuleExclusions<WavesEffectsExclusionModule>,
                IGuiceScanJarExclusions<WavesEffectsExclusionModule> {
    @Override
    public Set<String> excludeModules() {
        return Set.of("com.jwebmp.plugins.waveseffect");
    }

    @Override
    public Set<String> excludeJars() {
        Set<String> jars = new LinkedHashSet<>();
        jars.add("waveseffect.jar");
        for (int digit = 0; digit <= 9; digit++) jars.add("waveseffect-" + digit + "*.jar");
        return jars;
    }
}
