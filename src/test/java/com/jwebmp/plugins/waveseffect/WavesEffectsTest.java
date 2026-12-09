package com.jwebmp.plugins.waveseffect;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class WavesEffectsTest {
    @Test
    void everyEffectIsTheCssClassTheWavesStylesheetDefines() {
        Map<WavesEffects, String> expected = Map.of(
                WavesEffects.Waves_Effect, "waves-effect",
                WavesEffects.Waves_Light, "waves-light",
                WavesEffects.Waves_Circle, "waves-circle",
                WavesEffects.Waves_Button, "waves-button",
                WavesEffects.Waves_Float, "waves-float",
                WavesEffects.Waves_Block, "waves-block");
        assertEquals(WavesEffects.values().length, expected.size(), "a new effect needs its class asserted here");
        expected.forEach((effect, cssClass) -> assertEquals(cssClass, effect.toString()));
    }

    @Test
    void classNamesNeverContainUnderscores() {
        for (WavesEffects effect : WavesEffects.values()) {
            assertFalse(effect.toString().contains("_"), effect.name());
        }
    }
}
