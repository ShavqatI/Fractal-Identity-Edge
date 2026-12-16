package com.icb.identity_edge.gateway.domain.route.ui;

import com.icb.identity_edge.gateway.domain.route.filter.dto.RouteFilterRequest;
import com.icb.identity_edge.gateway.domain.route.filter.param.dto.FilterParamRequest;
import com.icb.identity_edge.gateway.domain.route.filter.type.dto.FilterTypeResponse;
import com.icb.identity_edge.gateway.domain.route.predicate.dto.RoutePredicateRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.param.dto.PredicateParamRequest;
import com.icb.identity_edge.gateway.domain.route.predicate.type.dto.PredicateTypeResponse;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.html.Div;
import com.icb.identity_edge.base.ui.CrudUi;
import com.icb.identity_edge.gateway.domain.route.dto.RouteRequest;
import com.icb.identity_edge.gateway.domain.route.dto.RouteResponse;
import com.icb.identity_edge.gateway.domain.route.type.dto.RouteTypeResponse;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * Form for creating or editing a gateway route. Produces a {@link RouteRequest}; the URI and the route type are
 * required.
 * <p>
 * When creating a route, its predicates and filters can be added here too, each with a type and its parameters
 * ({@code key=value}, one per line). When editing, those sections are hidden and the request has empty lists: the
 * gateway ignores them on update, and an existing route's filters and predicates are managed on their own pages,
 * opened from the link columns of the Routes page. Path pattern and rewrite path are shown in the grid but are not
 * part of the request. The priority is shown read-only: the gateway ignores it on create and update.
 */
class RouteForm extends FormLayout {

    /** What the predicate and filter rows of a new route offer; each list is empty when it could not be loaded. */
    record Choices(List<PredicateTypeResponse> predicateTypes, List<FilterTypeResponse> filterTypes) {
        static final Choices NONE = new Choices(List.of(), List.of());
    }

    private final Div preview;
    private final TextField uri = new TextField("URI");
    private final ComboBox<RouteTypeResponse> routeType = new ComboBox<>("Route type");
    private final IntegerField priority = new IntegerField("Priority");
    private final Checkbox enabled = new Checkbox("Enabled");
    private final EntryList<PredicateTypeResponse> predicates;
    private final EntryList<FilterTypeResponse> filters;

    /** Whether the form is for a new route; only then are predicates and filters sent. */
    private boolean creating = true;

    RouteForm(List<RouteTypeResponse> routeTypes, Choices choices) {
        uri.setRequiredIndicatorVisible(true);
        uri.setMaxLength(255);
        uri.setHelperText("Target of the route, e.g. http://ibanking-service:8080 or lb://ibanking");
        routeType.setItems(routeTypes);
        routeType.setItemLabelGenerator(RouteTypeResponse::name);
        routeType.setRenderer(new ComponentRenderer<>(item -> CrudUi.lookupItem(item.name(), item.description())));
        routeType.setRequiredIndicatorVisible(true);
        routeType.setPlaceholder("Choose a route type");
        routeType.setHelperText("How the gateway handles the route, e.g. DELEGATED or M2M");
        routeType.setPrefixComponent(VaadinIcon.TAGS.create());
        // The gateway ignores the priority sent on create and update (it keeps its own, 1 for new routes), so it is
        // shown here but not editable.
        priority.setReadOnly(true);
        priority.setHelperText("Set on the gateway; it does not accept changes from this console");
        uri.setPrefixComponent(VaadinIcon.SERVER.create());
        priority.setPrefixComponent(VaadinIcon.SORT.create());
        add(uri, routeType, priority);
        enabled.setHelperText("Disabled routes don't match any request");
        CrudUi.addOptions(this, "Status", enabled);
        setColspan(uri, 2);

        predicates = new EntryList<>("Predicates", "predicate", choices.predicateTypes(),
                PredicateTypeResponse::id, PredicateTypeResponse::name, PredicateTypeResponse::description,
                "e.g. _genkey_0=/api/**");
        filters = new EntryList<>("Filters", "filter", choices.filterTypes(),
                FilterTypeResponse::id, FilterTypeResponse::name, FilterTypeResponse::description,
                "e.g. regexp=/api/(?<segment>.*) and replacement=/${segment}");
        add(predicates, filters);
        setColspan(predicates, 2);
        setColspan(filters, 2);

        preview = CrudUi.addPreview(this);
        CrudUi.onChange(this::updatePreview, uri, routeType, priority, enabled);
        updatePreview();
    }

    /** Fills the form from an existing route, or sets new-route defaults when {@code route} is {@code null}. */
    void setRoute(@Nullable RouteResponse route) {
        uri.setValue(route == null || route.uri() == null ? "" : route.uri());
        Long routeTypeId = route == null || route.routeType() == null ? null : route.routeType().id();
        routeType.getListDataView().getItems()
                .filter(type -> Objects.equals(type.id(), routeTypeId))
                .findFirst()
                .ifPresentOrElse(routeType::setValue, routeType::clear);
        priority.setValue(route == null ? 1 : route.priority());
        enabled.setValue(route == null || Boolean.TRUE.equals(route.enabled()));
        creating = route == null;
        for (EntryList<?> list : List.of(predicates, filters)) {
            list.clear();
            list.setVisible(creating);
        }
    }

    /** Returns the request, or empty and marks the fields and rows that are missing or invalid. */
    Optional<RouteRequest> toRequest() {
        boolean uriMissing = uri.getValue().isBlank();
        uri.setErrorMessage("URI is required");
        uri.setInvalid(uriMissing);
        boolean typeMissing = routeType.isEmpty();
        routeType.setErrorMessage("Route type is required");
        routeType.setInvalid(typeMissing);
        Optional<List<Entry>> predicateEntries = creating ? predicates.entries() : Optional.of(List.of());
        Optional<List<Entry>> filterEntries = creating ? filters.entries() : Optional.of(List.of());
        if (uriMissing || typeMissing || predicateEntries.isEmpty() || filterEntries.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new RouteRequest(uri.getValue().strip(), enabled.getValue(), priority.getValue(),
                routeType.getValue().id(),
                filterEntries.get().stream().map(entry -> new RouteFilterRequest(entry.typeId(),
                        entry.params().stream().map(p -> new FilterParamRequest(p.key(), p.value())).toList())).toList(),
                predicateEntries.get().stream().map(entry -> new RoutePredicateRequest(entry.typeId(),
                        entry.params().stream().map(p -> new PredicateParamRequest(p.key(), p.value())).toList())).toList()));
    }

    /** Shows the item as it will look in the list. */
    private void updatePreview() {
        var type = routeType.getValue();
        CrudUi.fillPreview(preview, VaadinIcon.ARROW_FORWARD.create(),
                CrudUi.previewUrl(uri.getValue(), "http://service:8080"),
                CrudUi.codePill(type == null ? null : type.name(), "no type"),
                CrudUi.statusPill("Priority " + (priority.getValue() == null ? 1 : priority.getValue()), "neutral"),
                CrudUi.statusPill(enabled.getValue() ? "Enabled" : "Disabled", enabled.getValue() ? "good" : "neutral"));
    }

    /** A predicate or filter of a new route: its type and parameters. */
    record Entry(Long typeId, List<Param> params) {
    }

    record Param(String key, String value) {
    }

    /**
     * Parses parameters written as {@code key=value}, one per line; blank lines are skipped and the value is
     * everything after the first {@code =}. Returns empty with {@code error} set when a line has no key or a key is
     * repeated (the gateway keeps one value per key).
     */
    static Optional<List<Param>> parseParams(String text, String[] error) {
        var params = new ArrayList<Param>();
        var keys = new HashSet<String>();
        for (String line : text.split("\\R")) {
            if (line.isBlank()) {
                continue;
            }
            int equals = line.indexOf('=');
            String key = equals < 0 ? "" : line.substring(0, equals).strip();
            if (key.isEmpty()) {
                error[0] = "Write each parameter as key=value: \"" + line.strip() + "\"";
                return Optional.empty();
            }
            if (!keys.add(key)) {
                error[0] = "Parameter \"" + key + "\" is given twice";
                return Optional.empty();
            }
            params.add(new Param(key, line.substring(equals + 1).strip()));
        }
        return Optional.of(params);
    }

    /**
     * Rows of predicates or filters for a new route: each row has a type picker, a parameters box and a remove
     * button; "Add" adds a row.
     */
    private static final class EntryList<T> extends VerticalLayout {

        private final String itemLabel;
        private final List<T> types;
        private final Function<T, Long> typeId;
        private final Function<T, String> typeName;
        private final Function<T, @Nullable String> typeDescription;
        private final VerticalLayout rows = new VerticalLayout();
        private final List<Row<T>> rowList = new ArrayList<>();

        EntryList(String title, String itemLabel, List<T> types, Function<T, Long> typeId,
                  Function<T, String> typeName, Function<T, @Nullable String> typeDescription, String paramsExample) {
            this.itemLabel = itemLabel;
            this.types = types;
            this.typeId = typeId;
            this.typeName = typeName;
            this.typeDescription = typeDescription;

            var heading = new Span(title);
            heading.addClassName("crud-form-options-title");
            var add = new Button("Add " + itemLabel, VaadinIcon.PLUS.create(), event -> addRow());
            add.addThemeVariants(ButtonVariant.TERTIARY);
            add.setEnabled(!types.isEmpty());
            if (types.isEmpty()) {
                add.setTooltipText("No " + itemLabel + " types available. Add " + itemLabel
                        + "s later on the route's page");
            }
            var header = new HorizontalLayout(heading, add);
            header.setAlignItems(FlexComponent.Alignment.CENTER);
            header.setWidthFull();
            header.expand(heading);

            var hint = CrudUi.text("Optional. Parameters one per line as key=value, " + paramsExample + ".",
                    "secondary");

            rows.setPadding(false);
            rows.setSpacing(false);
            setPadding(false);
            setSpacing(false);
            addClassName("crud-form-options");
            add(header, hint, rows);
        }

        void addRow() {
            var row = new Row<>(this);
            rowList.add(row);
            rows.add(row.layout);
        }

        void clear() {
            rowList.clear();
            rows.removeAll();
        }

        /** The rows as entries, or empty and marks the rows without a type or with unreadable parameters. */
        Optional<List<Entry>> entries() {
            var entries = new ArrayList<Entry>();
            boolean valid = true;
            for (Row<T> row : rowList) {
                Optional<Entry> entry = row.toEntry();
                valid &= entry.isPresent();
                entry.ifPresent(entries::add);
            }
            return valid ? Optional.of(entries) : Optional.empty();
        }

        private static final class Row<T> {

            private final EntryList<T> list;
            private final ComboBox<T> type = new ComboBox<>();
            private final TextArea params = new TextArea();
            private final HorizontalLayout layout;

            Row(EntryList<T> list) {
                this.list = list;
                type.setItems(list.types);
                type.setItemLabelGenerator(list.typeName::apply);
                type.setRenderer(new ComponentRenderer<>(item -> CrudUi.lookupItem(list.typeName.apply(item),
                        list.typeDescription.apply(item))));
                type.setPlaceholder(capitalize(list.itemLabel) + " type");
                type.setAriaLabel(capitalize(list.itemLabel) + " type");
                type.setRequiredIndicatorVisible(true);
                type.setErrorMessage(capitalize(list.itemLabel) + " type is required");
                type.setWidth("14em");
                params.setPlaceholder("key=value");
                params.setAriaLabel(capitalize(list.itemLabel) + " parameters");
                params.setMinRows(1);
                params.setMaxRows(5);
                var remove = new Button(VaadinIcon.CLOSE_SMALL.create(), event -> remove());
                remove.addThemeVariants(ButtonVariant.TERTIARY, ButtonVariant.ERROR);
                remove.setTooltipText("Remove this " + list.itemLabel);
                remove.setAriaLabel("Remove this " + list.itemLabel);
                layout = new HorizontalLayout(type, params, remove);
                layout.setWidthFull();
                layout.setAlignItems(FlexComponent.Alignment.START);
                layout.expand(params);
            }

            private void remove() {
                list.rowList.remove(this);
                list.rows.remove(layout);
            }

            Optional<Entry> toEntry() {
                type.setInvalid(type.isEmpty());
                String[] error = new String[1];
                Optional<List<Param>> parsed = parseParams(params.getValue(), error);
                params.setErrorMessage(error[0]);
                params.setInvalid(parsed.isEmpty());
                if (type.isEmpty() || parsed.isEmpty()) {
                    return Optional.empty();
                }
                return Optional.of(new Entry(list.typeId.apply(type.getValue()), parsed.get()));
            }

            private static String capitalize(String text) {
                return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
            }
        }
    }
}
