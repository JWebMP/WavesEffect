package com.jwebmp.plugins.waveseffect;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.html.DivSimple;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/** Renders the features through a real page and asserts on the JavaScript the page serves. */
class WavesFeatureRenderTest {
    private static String script(Page<?> page) {
        return page.renderJavascript().toString();
    }

    private static Page<?> newPage() {
        Page<?> page = new Page<>();
        page.getOptions().setDynamicRender(false);
        return page;
    }

    private static int count(String text, String part) {
        return text.split(java.util.regex.Pattern.quote(part), -1).length - 1;
    }

    @Test
    void attachingToAComponentInitialisesWavesOnce() {
        Page<?> page = newPage();
        DivSimple<?> first = new DivSimple<>();
        DivSimple<?> second = new DivSimple<>();
        first.addFeature(new WavesAttachFeature(first));
        second.addFeature(new WavesAttachFeature(second));
        page.getBody().add(first).add(second);

        assertEquals(1, count(script(page), "Waves.init();"), script(page));
    }

    @Test
    void aPageWithoutWavesFeaturesRunsNoWavesCode() {
        assertFalse(script(newPage()).contains("Waves."));
    }

    @Test
    void aSelectorIsPassedToWavesAsAStringLiteralTogetherWithItsEffectClasses() {
        Page<?> page = newPage();
        page.getBody().addFeature(new WavesApplyToSelectorFeature(".btn", WavesEffects.Waves_Light, WavesEffects.Waves_Circle));

        assertTrue(script(page).contains("Waves.attach('.btn',['waves-light','waves-circle']);"), script(page));
    }

    @Test
    void withoutEffectClassesOnlyTheSelectorIsPassed() {
        Page<?> page = newPage();
        page.getBody().addFeature(new WavesApplyToSelectorFeature("a.link"));

        assertTrue(script(page).contains("Waves.attach('a.link');"), script(page));
        assertFalse(script(page).contains("[]"), script(page));
    }

    @Test
    void aSelectorThatIsAlreadyAStringLiteralIsNotQuotedTwice() {
        Page<?> single = newPage();
        single.getBody().addFeature(new WavesApplyToSelectorFeature("'.btn'", WavesEffects.Waves_Float));
        Page<?> doubleQuoted = newPage();
        doubleQuoted.getBody().addFeature(new WavesApplyToSelectorFeature("\".btn\"", WavesEffects.Waves_Float));

        assertTrue(script(single).contains("Waves.attach('.btn',['waves-float']);"), script(single));
        assertTrue(script(doubleQuoted).contains("Waves.attach(\".btn\",['waves-float']);"), script(doubleQuoted));
    }

    @Test
    void quotesAndBackslashesInASelectorCannotBreakOutOfTheStringLiteral() {
        Page<?> page = newPage();
        page.getBody().addFeature(new WavesApplyToSelectorFeature("a[title='x']\\y"));

        assertTrue(script(page).contains("Waves.attach('a[title=\\'x\\']\\\\y');"), script(page));
    }

    @Test
    void settersReturnTheFeatureAndChangeWhatIsRendered() {
        WavesApplyToSelectorFeature feature = new WavesApplyToSelectorFeature(".old", WavesEffects.Waves_Block);
        Set<WavesEffects> replacement = new LinkedHashSet<>(Set.of(WavesEffects.Waves_Button));

        assertSame(feature, feature.setSelector(".new"));
        assertSame(feature, feature.setClasses(replacement));

        assertEquals(".new", feature.getSelector());
        assertEquals(replacement, feature.getClasses());
        Page<?> page = newPage();
        page.getBody().addFeature(feature);
        assertTrue(script(page).contains("Waves.attach('.new',['waves-button']);"), script(page));
        assertFalse(script(page).contains(".old"));
    }

    @Test
    void aNullOrBlankSelectorIsRejectedBecauseTheBrowserWouldThrowAndStopThePageScript() {
        assertThrows(IllegalArgumentException.class, () -> new WavesApplyToSelectorFeature(null));
        assertThrows(IllegalArgumentException.class, () -> new WavesApplyToSelectorFeature(""));
        assertThrows(IllegalArgumentException.class, () -> new WavesApplyToSelectorFeature("   ", WavesEffects.Waves_Light));
        WavesApplyToSelectorFeature feature = new WavesApplyToSelectorFeature(".ok");
        assertThrows(IllegalArgumentException.class, () -> feature.setSelector(" "));
        assertEquals(".ok", feature.getSelector(), "a rejected value leaves the selector alone");
    }

    @Test
    void nullEffectClassesAreIgnored() {
        Page<?> page = newPage();
        page.getBody().addFeature(new WavesApplyToSelectorFeature(".btn", WavesEffects.Waves_Light, null));

        assertTrue(script(page).contains("Waves.attach('.btn',['waves-light']);"), script(page));
    }
}
