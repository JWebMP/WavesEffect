package com.jwebmp.plugins.waveseffect;

import com.jwebmp.core.Page;
import com.jwebmp.core.base.html.Button;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.core.base.html.inputs.InputButtonType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Writes the pages the headless-browser specs in {@code src/test/browser} drive in Chrome (run them with
 * {@code node ../../testlib/browser/run.mjs .} after this test).
 */
@SuppressWarnings({"rawtypes", "unchecked"})
class WavesBrowserFixtureTest {

    private static Button<?, ?, ?, ?, ?> button(String id, String... classes) {
        Button<?, ?, ?, ?, ?> button = new Button<>(id);
        button.setID(id);
        for (String c : classes) {
            button.addClass(c);
        }
        return button;
    }

    @Test
    @DisplayName("Waves attached by component and by selector, with disabled, quoted-selector and input variants")
    void waves() {
        Page<?> page = new Page<>();

        // a component carrying the effect class and the init feature (two components ask for init: it must still run once)
        Button<?, ?, ?, ?, ?> init = button("init", WavesEffects.Waves_Effect.toString(), WavesEffects.Waves_Light.toString());
        init.addFeature(new WavesAttachFeature(init));
        Button<?, ?, ?, ?, ?> second = button("second", WavesEffects.Waves_Effect.toString());
        second.addFeature(new WavesAttachFeature(second));
        // never given the effect
        Button<?, ?, ?, ?, ?> plain = button("plain");

        // selector driven: classes are added by Waves.attach
        Button<?, ?, ?, ?, ?> s1 = button("s1", "sel");
        Button<?, ?, ?, ?, ?> s2 = button("s2", "sel");
        Button<?, ?, ?, ?, ?> other = button("other", "notsel");
        DivSimple<?> selHolder = new DivSimple<>().setID("selHolder");
        selHolder.addFeature(new WavesApplyToSelectorFeature(".sel", WavesEffects.Waves_Light, WavesEffects.Waves_Circle));

        // disabled by attribute and by class: the effect must not start
        Button<?, ?, ?, ?, ?> offAttr = button("offAttr", "sel2");
        offAttr.addAttribute("disabled", "disabled");
        Button<?, ?, ?, ?, ?> offClass = button("offClass", "sel2", "disabled");
        DivSimple<?> offHolder = new DivSimple<>().setID("offHolder");
        offHolder.addFeature(new WavesApplyToSelectorFeature(".sel2"));

        // selectors with quote characters in them
        Button<?, ?, ?, ?, ?> apostrophe = button("apostrophe");
        apostrophe.addAttribute("title", "it's");
        Button<?, ?, ?, ?, ?> mixed = button("mixed");
        mixed.addAttribute("data-k", "a]b");
        DivSimple<?> quoteHolder = new DivSimple<>().setID("quoteHolder");
        quoteHolder.addFeature(new WavesApplyToSelectorFeature("[title=\"it's\"]", WavesEffects.Waves_Float));
        DivSimple<?> quoteHolder2 = new DivSimple<>().setID("quoteHolder2");
        quoteHolder2.addFeature(new WavesApplyToSelectorFeature("[data-k='a]b']", WavesEffects.Waves_Block));

        // an input is wrapped so that it can hold the ripple
        InputButtonType<?> input = new InputButtonType<>();
        input.setID("inp");
        input.addClass("wv");
        input.addAttribute("value", "Go");
        DivSimple<?> inputHolder = new DivSimple<>().setID("inputHolder");
        inputHolder.addFeature(new WavesApplyToSelectorFeature("input.wv", WavesEffects.Waves_Button));

        // a selector that matches nothing is harmless
        DivSimple<?> nothingHolder = new DivSimple<>().setID("nothingHolder");
        nothingHolder.addFeature(new WavesApplyToSelectorFeature(".nobody-has-this"));

        // the same selector applied twice must not stack classes
        Button<?, ?, ?, ?, ?> twice = button("twice", "twice");
        DivSimple<?> twiceHolder1 = new DivSimple<>().setID("twiceHolder1");
        twiceHolder1.addFeature(new WavesApplyToSelectorFeature(".twice", WavesEffects.Waves_Float));
        DivSimple<?> twiceHolder2 = new DivSimple<>().setID("twiceHolder2");
        twiceHolder2.addFeature(new WavesApplyToSelectorFeature(".twice", WavesEffects.Waves_Float));

        DivSimple formHolder = new DivSimple();
        formHolder.add(input);
        page.getBody().add(init).add(second).add(plain).add(s1).add(s2).add(other).add(offAttr).add(offClass)
                .add(apostrophe).add(mixed).add(formHolder).add(twice)
                .add(selHolder).add(offHolder).add(quoteHolder).add(quoteHolder2).add(inputHolder)
                .add(nothingHolder).add(twiceHolder1).add(twiceHolder2);
        BrowserPages.write("waves", page);

        assertTrue(BrowserPages.globalStyles().stream().anyMatch(s -> s.equals("node_modules/node-waves/src/scss/waves.scss")),
                "the plugin registers the scss the Angular build compiles: " + BrowserPages.globalStyles());
    }

    @Test
    @DisplayName("A page with only the library loaded and no waves features")
    void none() {
        Page<?> page = new Page<>();
        page.getBody().add(button("lonely", WavesEffects.Waves_Effect.toString()));
        BrowserPages.write("waves-none", page);
    }
}
