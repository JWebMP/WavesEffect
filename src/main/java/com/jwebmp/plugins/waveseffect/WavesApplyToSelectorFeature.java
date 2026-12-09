package com.jwebmp.plugins.waveseffect;

import com.jwebmp.core.Feature;
import com.jwebmp.core.base.html.interfaces.GlobalFeatures;
import com.jwebmp.core.htmlbuilder.javascript.JavaScriptPart;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Applies the Waves ripple to every element matching a CSS selector, optionally adding effect classes:
 * {@code Waves.attach('.btn', ['waves-light'])}.
 */
public class WavesApplyToSelectorFeature
        extends Feature<GlobalFeatures, JavaScriptPart<?>, WavesApplyToSelectorFeature> {
    private String selector;
    private Set<WavesEffects> classes;

    /**
     * Creates the feature.
     *
     * @param selector the CSS selector of the elements to apply the effect to, for example {@code .btn}; a selector that
     *                 is already a quoted JavaScript string is used as it is
     * @param classes  the effect classes to add to the matched elements
     */
    public WavesApplyToSelectorFeature(String selector, WavesEffects... classes) {
        super("WavesApplyToSelectorFeature");
        this.selector = selector;
        if (classes != null) {
            setClasses(new LinkedHashSet<>());
            for (WavesEffects aClass : classes) {
                getClasses().add(aClass);
            }
        }
    }

    /**
     * Gets the effect classes that are added to the matched elements.
     *
     * @return the effect classes, or null when none were given
     */
    public Set<WavesEffects> getClasses() {
        return classes;
    }

    /**
     * Sets the effect classes that are added to the matched elements.
     *
     * @param classes the effect classes
     * @return this feature
     */
    public WavesApplyToSelectorFeature setClasses(Set<WavesEffects> classes) {
        this.classes = classes;
        return this;
    }

    @Override
    protected void assignFunctionsToComponent() {
        StringBuilder sb = new StringBuilder();
        sb.append("Waves.attach(");
        sb.append(toJavaScriptString(selector));
        if (classes != null && !classes.isEmpty()) {
            sb.append(",[");
            for (WavesEffects aClass : classes) {
                sb.append(toJavaScriptString(aClass.toString())).append(",");
            }
            sb.deleteCharAt(sb.length() - 1);
            sb.append("]");
        }
        sb.append(");");
        addQuery(sb);
    }

    /**
     * Renders a value as a single quoted JavaScript string literal; a value that already is one is kept as it is.
     */
    private static String toJavaScriptString(String value) {
        if (value.length() >= 2
                && (value.startsWith("'") && value.endsWith("'") || value.startsWith("\"") && value.endsWith("\""))) {
            return value;
        }
        return "'" + value.replace("\\", "\\\\").replace("'", "\\'") + "'";
    }

    /**
     * Gets the CSS selector of the elements the effect is applied to.
     *
     * @return the selector
     */
    public String getSelector() {
        return selector;
    }

    /**
     * Sets the CSS selector of the elements the effect is applied to.
     *
     * @param selector the selector, for example {@code .btn}
     * @return this feature
     */
    public WavesApplyToSelectorFeature setSelector(String selector) {
        this.selector = selector;
        return this;
    }
}
