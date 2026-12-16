package com.icb.identity_edge.gateway.domain.route.ui;

import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.gateway.domain.route.ui.RouteArgumentHints.Hint;
import com.vaadin.flow.component.HasValidation;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * The predicates or filters of a new route, on a titled panel: one card per entry with its type, the type's
 * description and its parameters as key/value rows. Choosing a type adds rows for the parameters it expects (see
 * {@link RouteArgumentHints}), with example values as placeholders; any other key can be added too.
 *
 * @param <T> the predicate or filter type
 */
class RouteEntryEditor<T> extends Div {

    /** A predicate or filter of a new route: its type and parameters. */
    record Entry(Long typeId, List<Param> params) {
    }

    record Param(String key, String value) {
    }

    private final String itemLabel;
    private final List<T> types;
    private final Function<T, Long> typeId;
    private final Function<T, String> typeName;
    private final Function<T, @Nullable String> typeDescription;
    private final Function<String, List<Hint>> hints;

    private final VerticalLayout cards = new VerticalLayout();
    private final List<Card> cardList = new ArrayList<>();
    private final HorizontalLayout emptyState = new HorizontalLayout();

    /**
     * @param quickAddType name of a type offered as a one-click button while the list is empty (e.g. {@code Path}),
     *                     or {@code null}
     */
    RouteEntryEditor(String title, String itemLabel, List<T> types, Function<T, Long> typeId,
                     Function<T, String> typeName, Function<T, @Nullable String> typeDescription,
                     Function<String, List<Hint>> hints, @Nullable String quickAddType) {
        this.itemLabel = itemLabel;
        this.types = types;
        this.typeId = typeId;
        this.typeName = typeName;
        this.typeDescription = typeDescription;
        this.hints = hints;

        var heading = new Span(title);
        heading.addClassName("crud-form-options-title");

        cards.setPadding(false);
        cards.setSpacing(false);
        cards.addClassName("route-entry-cards");

        var empty = CrudUi.text(types.isEmpty()
                ? "No " + itemLabel + " types available. Add " + itemLabel + "s later on the route's page."
                : "No " + itemLabel + "s yet.", "secondary");
        emptyState.add(empty);
        emptyState.setAlignItems(FlexComponent.Alignment.CENTER);
        types.stream()
                .filter(type -> typeName.apply(type).equals(quickAddType))
                .findFirst()
                .ifPresent(type -> {
                    var quickAdd = new Button(typeName.apply(type), VaadinIcon.PLUS.create(), event -> addCard(type));
                    quickAdd.addThemeVariants(ButtonVariant.TERTIARY, ButtonVariant.SMALL);
                    quickAdd.setTooltipText("Add a " + typeName.apply(type) + " " + itemLabel);
                    emptyState.add(CrudUi.text("Most routes need one:", "secondary"), quickAdd);
                });

        var add = new Button("Add " + itemLabel, VaadinIcon.PLUS.create(), event -> addCard(null));
        add.addThemeVariants(ButtonVariant.TERTIARY);
        add.setEnabled(!types.isEmpty());

        var body = new VerticalLayout(cards, emptyState, add);
        body.addClassName("route-entries");
        body.setSpacing(false);

        addClassName("crud-form-options");
        add(heading, body);
        updateEmptyState();
    }

    /** Adds a card, with {@code type} chosen (and its expected parameters) or without a type. */
    void addCard(@Nullable T type) {
        var card = new Card();
        cardList.add(card);
        cards.add(card.layout);
        if (type != null) {
            card.type.setValue(type);
        } else {
            card.type.focus();
        }
        updateEmptyState();
    }

    /** Removes all cards. */
    void clear() {
        cardList.clear();
        cards.removeAll();
        updateEmptyState();
    }

    /** The cards as entries, or empty and marks what is missing or invalid. */
    Optional<List<Entry>> entries() {
        var entries = new ArrayList<Entry>();
        boolean valid = true;
        for (Card card : cardList) {
            Optional<Entry> entry = card.toEntry();
            valid &= entry.isPresent();
            entry.ifPresent(entries::add);
        }
        return valid ? Optional.of(entries) : Optional.empty();
    }

    private void updateEmptyState() {
        emptyState.setVisible(cardList.isEmpty());
    }

    private String capitalizedLabel() {
        return itemLabel.substring(0, 1).toUpperCase(Locale.ROOT) + itemLabel.substring(1);
    }

    /** One predicate or filter: type, description and parameter rows. */
    private final class Card {

        private final ComboBox<T> type = new ComboBox<>();
        private final Span description = new Span();
        private final VerticalLayout params = new VerticalLayout();
        private final List<ParamRow> paramRows = new ArrayList<>();
        private final VerticalLayout layout;

        Card() {
            type.setItems(types);
            type.setItemLabelGenerator(typeName::apply);
            type.setRenderer(new ComponentRenderer<>(item -> CrudUi.lookupItem(typeName.apply(item),
                    typeDescription.apply(item))));
            type.setPlaceholder("Choose a " + itemLabel + " type");
            type.setAriaLabel(capitalizedLabel() + " type");
            type.setRequiredIndicatorVisible(true);
            type.setErrorMessage(capitalizedLabel() + " type is required");
            type.addValueChangeListener(event -> typeChanged());

            var remove = new Button(VaadinIcon.TRASH.create(), event -> remove());
            remove.addThemeVariants(ButtonVariant.TERTIARY, ButtonVariant.ERROR);
            remove.setTooltipText("Remove this " + itemLabel);
            remove.setAriaLabel("Remove this " + itemLabel);

            var header = new HorizontalLayout(type, remove);
            header.setWidthFull();
            header.setAlignItems(FlexComponent.Alignment.START);
            header.expand(type);

            description.addClassName("route-entry-description");
            description.setVisible(false);

            params.setPadding(false);
            params.setSpacing(false);

            var addParam = new Button("Add parameter", VaadinIcon.PLUS.create(), event -> addParamRow("", null));
            addParam.addThemeVariants(ButtonVariant.TERTIARY, ButtonVariant.SMALL);

            layout = new VerticalLayout(header, description, params, addParam);
            layout.addClassName("route-entry-card");
            layout.setSpacing(false);
        }

        private void remove() {
            cardList.remove(this);
            cards.remove(layout);
            updateEmptyState();
        }

        /**
         * Shows the type's description and adds rows for its expected parameters. Rows still without a value (e.g.
         * those added for the previous type) are dropped first; rows with a value are kept.
         */
        private void typeChanged() {
            T value = type.getValue();
            String text = value == null ? null : typeDescription.apply(value);
            description.setText(text == null ? "" : text);
            description.setVisible(text != null && !text.isBlank());

            new ArrayList<>(paramRows).stream()
                    .filter(row -> row.value.getValue().isBlank())
                    .forEach(ParamRow::remove);
            for (Hint hint : currentHints()) {
                if (paramRows.stream().noneMatch(row -> hint.key().equals(row.key()))) {
                    addParamRow(hint.key(), hint.example());
                }
            }
            paramRows.forEach(row -> {
                row.refreshSuggestions(row.key());
                row.updatePlaceholder();
            });
        }

        private List<Hint> currentHints() {
            T value = type.getValue();
            return value == null ? List.of() : hints.apply(typeName.apply(value));
        }

        private void addParamRow(String key, @Nullable String example) {
            var row = new ParamRow(this, key);
            paramRows.add(row);
            params.add(row.layout);
            if (example != null) {
                row.value.setPlaceholder(example);
            }
        }

        Optional<Entry> toEntry() {
            boolean valid = !type.isEmpty();
            type.setInvalid(!valid);
            var parsed = new ArrayList<Param>();
            var keys = new HashSet<String>();
            for (ParamRow row : paramRows) {
                Optional<Param> param = row.toParam(keys);
                valid &= row.isValid();
                param.ifPresent(parsed::add);
            }
            return valid ? Optional.of(new Entry(typeId.apply(type.getValue()), parsed)) : Optional.empty();
        }
    }

    /** One parameter of a card: a key (suggested from the type, or any other) and a value. */
    private final class ParamRow {

        private final Card card;
        private final ComboBox<String> key = new ComboBox<>();
        private final TextField value = new TextField();
        private final HorizontalLayout layout;
        private boolean valid = true;

        ParamRow(Card card, String initialKey) {
            this.card = card;
            value.setPlaceholder("value");
            value.setAriaLabel("Parameter value");
            value.setClearButtonVisible(true);
            refreshSuggestions(initialKey);
            key.setAllowCustomValue(true);
            key.addCustomValueSetListener(event -> {
                String custom = event.getDetail().strip();
                if (!custom.isEmpty()) {
                    if (key.getListDataView().getItems().noneMatch(custom::equals)) {
                        key.getListDataView().addItem(custom);
                    }
                    key.setValue(custom);
                }
            });
            key.addValueChangeListener(event -> updatePlaceholder());
            key.setPlaceholder("key");
            key.setAriaLabel("Parameter key");
            key.setWidth("11em");

            var remove = new Button(VaadinIcon.CLOSE_SMALL.create(), event -> remove());
            remove.addThemeVariants(ButtonVariant.TERTIARY);
            remove.setTooltipText("Remove this parameter");
            remove.setAriaLabel("Remove this parameter");

            layout = new HorizontalLayout(key, value, remove);
            layout.setWidthFull();
            layout.setAlignItems(FlexComponent.Alignment.START);
            layout.expand(value);
        }

        /** Offers the keys the card's type expects, plus {@code current} when it is another one. */
        void refreshSuggestions(String current) {
            var suggestions = new ArrayList<>(card.currentHints().stream().map(Hint::key).toList());
            if (!current.isEmpty() && !suggestions.contains(current)) {
                suggestions.add(current);
            }
            key.setItems(suggestions);
            if (!current.isEmpty()) {
                key.setValue(current);
            }
        }

        String key() {
            return key.getValue() == null ? "" : key.getValue().strip();
        }

        void remove() {
            card.paramRows.remove(this);
            card.params.remove(layout);
        }

        /** Uses the example of the key's expected parameter, if any, as the value's placeholder. */
        void updatePlaceholder() {
            card.currentHints().stream()
                    .filter(hint -> hint.key().equals(key()))
                    .findFirst()
                    .ifPresent(hint -> value.setPlaceholder(hint.example()));
        }

        boolean isValid() {
            return valid;
        }

        /**
         * The parameter, or empty when the row is blank (ignored) or invalid (marked): a value needs a key, a key
         * needs a value, and a key may appear once per card ({@code keys} collects those seen so far).
         */
        Optional<Param> toParam(Set<String> keys) {
            String k = key();
            String v = value.getValue().strip();
            key.setInvalid(false);
            value.setInvalid(false);
            valid = true;
            if (k.isEmpty() && v.isEmpty()) {
                return Optional.empty();
            }
            if (k.isEmpty()) {
                return invalid(key, "Key is required");
            }
            if (!keys.add(k)) {
                return invalid(key, "Given twice");
            }
            if (v.isEmpty()) {
                return invalid(value, "Value is required");
            }
            return Optional.of(new Param(k, v));
        }

        private Optional<Param> invalid(HasValidation field, String message) {
            field.setErrorMessage(message);
            field.setInvalid(true);
            valid = false;
            return Optional.empty();
        }
    }
}
