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
     * @param classes  the effect classes to add to the matched elements; null entries are ignored
     * @throws IllegalArgumentException when the selector is null or blank, because the browser rejects an empty selector
     *                                  with a SyntaxError that stops the rest of the page script
     */
    public WavesApplyToSelectorFeature(String selector, WavesEffects... classes) {
        super("WavesApplyToSelectorFeature");
        this.selector = requireSelector(selector);
        if (classes != null) {
            setClasses(new LinkedHashSet<>());
            for (WavesEffects aClass : classes) {
                if (aClass != null) {
                    getClasses().add(aClass);
                }
            }
        }
    }

    /**
     * Rejects a selector that no browser accepts.
     *
     * @param selector the selector to check
     * @return the selector
     * @throws IllegalArgumentException when the selector is null or blank
     */
    private static String requireSelector(String selector) {
        if (selector == null || selector.isBlank()) {
            throw new IllegalArgumentException("a Waves selector may not be null or blank");
        }
        return selector;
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
     * @throws IllegalArgumentException when the selector is null or blank
     */
    public WavesApplyToSelectorFeature setSelector(String selector) {
        this.selector = requireSelector(selector);
        return this;
    }
}
