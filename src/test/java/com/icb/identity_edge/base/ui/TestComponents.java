package com.icb.identity_edge.base.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasLabel;
import com.vaadin.flow.component.HasText;
import com.vaadin.flow.component.popover.Popover;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Finds components inside a component tree in tests, e.g. a form's field by its label, so tests can work through
 * the UI the way a user does instead of reaching into private fields.
 */
public final class TestComponents {

    private TestComponents() {
    }

    /** {@code root} and every component below it, depth first (including the content of popovers). */
    public static Stream<Component> descendants(Component root) {
        var all = new ArrayList<Component>();
        collect(root, all);
        return all.stream();
    }

    private static void collect(Component component, List<Component> all) {
        all.add(component);
        component.getChildren().forEach(child -> collect(child, all));
        if (component instanceof Popover popover) {
            // A popover's content is not among its children in every version; walk its element's children too.
            popover.getElement().getChildren()
                    .map(element -> element.getComponent().orElse(null))
                    .filter(Objects::nonNull)
                    .filter(child -> !all.contains(child))
                    .forEach(child -> collect(child, all));
        }
    }

    /** All components of {@code type} below {@code root}. */
    public static <T extends Component> List<T> all(Component root, Class<T> type) {
        return descendants(root).filter(type::isInstance).map(type::cast).toList();
    }

    /** The only field of {@code type} with {@code label} below {@code root}; fails when there is none or several. */
    public static <T extends Component> T field(Component root, Class<T> type, String label) {
        List<T> matches = all(root, type).stream()
                .filter(component -> component instanceof HasLabel hasLabel && label.equals(hasLabel.getLabel()))
                .toList();
        if (matches.size() != 1) {
            throw new AssertionError("Expected one " + type.getSimpleName() + " labelled '" + label + "', found "
                    + matches.size());
        }
        return matches.getFirst();
    }

    /** The first component of {@code type} below {@code root} whose text is {@code text}. */
    public static <T extends Component & HasText> T withText(Component root, Class<T> type, String text) {
        return all(root, type).stream()
                .filter(component -> text.equals(component.getText()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No " + type.getSimpleName() + " with text '" + text + "'"));
    }

    /** Whether any component below {@code root} has the CSS class {@code className}. */
    public static boolean hasClass(Component root, String className) {
        return descendants(root).anyMatch(component -> component.getElement().getClassList().contains(className));
    }

    /** The text of every component below {@code root}, joined: for asserting what a panel says. */
    public static String text(Component root) {
        var text = new StringBuilder();
        descendants(root).forEach(component -> {
            String own = component.getElement().getText();
            if (!own.isBlank()) {
                text.append(own).append(' ');
            }
        });
        return text.toString();
    }
}
