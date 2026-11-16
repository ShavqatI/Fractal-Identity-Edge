package com.icb.identity_edge.base.ui;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.popover.Popover;
import com.vaadin.flow.component.popover.PopoverPosition;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.provider.ListDataProvider;
import com.vaadin.flow.data.value.ValueChangeMode;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * Column filter for any of our grids, next to the standard search box: a "Filter" button (with the number of active
 * filters) that opens a panel with one filter per field of the grid's rows, chosen by the field's data type, and a
 * filter bar that shows the active filters as removable chips above the grid.
 * <p>
 * The rows of our grids are records, and many cells are rendered as components (pills, avatars), so the filters
 * read the row's record fields rather than the cells: text and enum fields with few distinct values get a
 * multi-select of those values, other text fields a "contains" box, yes/no fields Any / Yes / No, numbers a range,
 * and dates a from–to range. A nested record (e.g. a permission's role) is filtered by its code or name. Ids,
 * secrets, passwords, lists and large bodies are left out.
 * <p>
 * The filter is combined with the grid's own search filter. {@link CrudUi} attaches it to every list page: the
 * button goes into the toolbar ({@link #button()}), the bar between the toolbar and the grid ({@link #bar()}), and
 * {@link #refresh()} runs after every load, so the filter applies to the new items and offers their values.
 */
public final class GridFilter<T> {

    /** A text field with at most this many distinct values is filtered by picking values instead of typing. */
    private static final int MAX_CHOICES = 15;

    private static final Set<String> SKIPPED = Set.of("id", "password", "clientSecret", "secret", "headers",
            "requestBody", "responseBody");
    private static final Map<String, String> LABELS = Map.ofEntries(
            Map.entry("accountNonLocked", "Not locked"),
            Map.entry("accountNonExpired", "Not expired"),
            Map.entry("credentialsNonExpired", "Credentials not expired"),
            Map.entry("passwordChangeRequired", "Password change required"),
            Map.entry("proofKey", "PKCE"),
            Map.entry("authorizationConsent", "Consent"),
            Map.entry("liveTime", "Live time"),
            Map.entry("requestTimestamp", "Time"),
            Map.entry("createdDate", "Created"),
            Map.entry("updatedDate", "Updated"));
    private static final Set<String> ACRONYMS = Set.of("url", "uri", "http", "jwk", "id", "cors");
    private static final Pattern CAMEL = Pattern.compile("(?<=[a-z0-9])(?=[A-Z])");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM);

    private enum Kind { TEXT, BOOLEAN, NUMBER, DATE }

    /** A filterable field of the row record: how to read it from a row and what kind of filter it gets. */
    private record Field(String label, Kind kind, Function<Object, @Nullable Object> reader) {
    }

    /** The filter input of one field and its current condition ({@code null} while it filters nothing). */
    private final class Editor {
        final Field field;
        final Component input;
        @Nullable Predicate<@Nullable Object> condition;
        String description = "";
        final Runnable clear;
        final Runnable updateChoices;

        Editor(Field field, Component input, Runnable clear, Runnable updateChoices) {
            this.field = field;
            this.input = input;
            this.clear = clear;
            this.updateChoices = updateChoices;
        }

        void set(@Nullable Predicate<@Nullable Object> condition, String description) {
            this.condition = condition;
            this.description = description;
            apply();
        }
    }

    private final Grid<T> grid;
    private final Button button = new Button("Filter", VaadinIcon.FILTER.create());
    private final Span badge = new Span();
    private final Popover popover = new Popover();
    private final VerticalLayout panelFields = new VerticalLayout();
    private final HorizontalLayout bar = new HorizontalLayout();
    private final Div anchor = new Div(button, popover);
    private final List<Editor> editors = new ArrayList<>();
    private @Nullable Class<?> itemClass;
    private @Nullable Object filteredProvider;

    public GridFilter(Grid<T> grid) {
        this.grid = grid;

        badge.addClassName("crud-filter-badge");
        button.setSuffixComponent(badge);
        button.addClassName("crud-filter-button");
        button.setTooltipText("Filter by column values");
        anchor.addClassName("crud-filter-anchor");

        var title = new Span("Filter by column");
        title.addClassName("crud-filter-title");
        var clearAll = new Button("Clear all", event -> clearAll());
        clearAll.addThemeVariants(ButtonVariant.TERTIARY);
        var header = new HorizontalLayout(title, clearAll);
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);

        panelFields.setPadding(false);
        panelFields.addClassName("crud-filter-fields");
        var panel = new VerticalLayout(header, panelFields);
        panel.setPadding(false);
        panel.addClassName("crud-filter-panel");

        popover.setTarget(button);
        popover.setPosition(PopoverPosition.BOTTOM_END);
        popover.setWidth("24rem");
        popover.setAutofocus(true);
        popover.add(panel);

        bar.addClassName("crud-filter-bar");
        bar.setAlignItems(FlexComponent.Alignment.CENTER);
        bar.setWidthFull();
        bar.setVisible(false);

        showPlaceholder();
        updateBadge();
    }

    /** The Filter button (with its panel), for the toolbar. */
    public Component button() {
        return anchor;
    }

    /** The bar with the active filters as chips, to place between the toolbar and the grid. */
    public Component bar() {
        return bar;
    }

    /**
     * After the grid got new items: builds the filters from the row type (once), offers the values of the new items
     * and applies the active filters to them.
     */
    public void refresh() {
        ListDataProvider<T> provider = listProvider();
        if (provider == null) {
            return;
        }
        Collection<T> items = provider.getItems();
        if (itemClass == null && !items.isEmpty()) {
            itemClass = items.iterator().next().getClass();
            buildEditors(items);
        }
        editors.forEach(editor -> editor.updateChoices.run());
        if (provider != filteredProvider) {
            // A new data view (setItems) starts with only the grid's own search filter; add ours on top.
            filteredProvider = provider;
            grid.getListDataView().addFilter(this::matches);
        }
        grid.getListDataView().refreshAll();
    }

    private boolean matches(T item) {
        for (Editor editor : editors) {
            if (editor.condition != null && !editor.condition.test(editor.field.reader().apply(item))) {
                return false;
            }
        }
        return true;
    }

    private void apply() {
        if (grid.getDataProvider() instanceof ListDataProvider<?>) {
            grid.getListDataView().refreshAll();
        }
        updateBadge();
        updateBar();
    }

    private void clearAll() {
        editors.forEach(editor -> editor.clear.run());
    }

    private void updateBadge() {
        long active = editors.stream().filter(editor -> editor.condition != null).count();
        badge.setText(String.valueOf(active));
        badge.setVisible(active > 0);
        button.setClassName("crud-filter-active", active > 0);
    }

    private void updateBar() {
        bar.removeAll();
        var label = new Span("Filtered by");
        label.addClassName("crud-filter-bar-label");
        bar.add(label);
        editors.stream().filter(editor -> editor.condition != null).forEach(editor -> {
            var text = new Span(editor.field.label() + ": " + editor.description);
            var remove = new Button(VaadinIcon.CLOSE_SMALL.create(), event -> editor.clear.run());
            remove.addThemeVariants(ButtonVariant.TERTIARY);
            remove.setAriaLabel("Remove filter " + editor.field.label());
            var chip = new HorizontalLayout(text, remove);
            chip.addClassName("crud-filter-chip");
            chip.setAlignItems(FlexComponent.Alignment.CENTER);
            chip.setSpacing(false);
            bar.add(chip);
        });
        var clear = new Button("Clear all", event -> clearAll());
        clear.addThemeVariants(ButtonVariant.TERTIARY);
        clear.addClassName("crud-filter-bar-clear");
        bar.add(clear);
        bar.setVisible(editors.stream().anyMatch(editor -> editor.condition != null));
    }

    private void showPlaceholder() {
        var text = new Span("Filters appear once the list has rows.");
        text.addClassName("crud-empty-hint");
        panelFields.add(text);
    }

    // ---- Building the filters from the row record ----

    private void buildEditors(Collection<T> items) {
        panelFields.removeAll();
        for (Field field : fieldsOf(Objects.requireNonNull(itemClass))) {
            Editor editor = switch (field.kind()) {
                case TEXT -> textEditor(field, items);
                case BOOLEAN -> booleanEditor(field);
                case NUMBER -> numberEditor(field);
                case DATE -> dateEditor(field);
            };
            editors.add(editor);
            panelFields.add(editor.input);
        }
        if (editors.isEmpty()) {
            var text = new Span("This list has no columns to filter by.");
            text.addClassName("crud-empty-hint");
            panelFields.add(text);
        }
    }

    /** Few distinct values: pick some of them; many: type a part of the text. */
    private Editor textEditor(Field field, Collection<T> items) {
        Set<String> values = distinctValues(field, items);
        if (values.size() <= MAX_CHOICES) {
            var input = new MultiSelectComboBox<String>(field.label());
            input.setItems(values);
            input.setPlaceholder("Any");
            input.setWidthFull();
            input.setClearButtonVisible(true);
            var editor = new Editor(field, input, input::clear, () -> {
                // Offer the values of the current items, keeping what is already picked.
                Set<String> current = new TreeSet<>(distinctValues(field, currentItems()));
                current.addAll(input.getValue());
                Set<String> picked = input.getValue();
                input.setItems(current);
                input.setValue(picked);
            });
            input.addValueChangeListener(event -> {
                Set<String> picked = event.getValue();
                editor.set(picked.isEmpty() ? null : value -> value != null && picked.contains(value.toString()),
                        String.join(", ", picked));
            });
            return editor;
        }
        var input = new TextField(field.label());
        input.setPlaceholder("Contains…");
        input.setPrefixComponent(VaadinIcon.SEARCH.create());
        input.setValueChangeMode(ValueChangeMode.LAZY);
        input.setClearButtonVisible(true);
        input.setWidthFull();
        var editor = new Editor(field, input, input::clear, () -> { });
        input.addValueChangeListener(event -> {
            String part = event.getValue().strip().toLowerCase(Locale.ROOT);
            editor.set(part.isEmpty() ? null
                            : value -> value != null && value.toString().toLowerCase(Locale.ROOT).contains(part),
                    "contains \"" + event.getValue().strip() + "\"");
        });
        return editor;
    }

    private Editor booleanEditor(Field field) {
        var input = new Select<String>();
        input.setLabel(field.label());
        input.setItems("Any", "Yes", "No");
        input.setValue("Any");
        input.setWidthFull();
        var editor = new Editor(field, input, () -> input.setValue("Any"), () -> { });
        input.addValueChangeListener(event -> {
            boolean wanted = "Yes".equals(event.getValue());
            editor.set("Any".equals(event.getValue()) ? null : value -> Boolean.valueOf(wanted).equals(value),
                    event.getValue());
        });
        return editor;
    }

    private Editor numberEditor(Field field) {
        var min = new NumberField();
        min.setPlaceholder("Min");
        var max = new NumberField();
        max.setPlaceholder("Max");
        var input = range(field.label(), min, max);
        var editor = new Editor(field, input, () -> {
            min.clear();
            max.clear();
        }, () -> { });
        Runnable update = () -> {
            Double from = min.getValue();
            Double to = max.getValue();
            editor.set(from == null && to == null ? null : value -> value instanceof Number number
                            && (from == null || number.doubleValue() >= from)
                            && (to == null || number.doubleValue() <= to),
                    rangeText(from == null ? null : format(from), to == null ? null : format(to)));
        };
        min.addValueChangeListener(event -> update.run());
        max.addValueChangeListener(event -> update.run());
        return editor;
    }

    private Editor dateEditor(Field field) {
        var from = new DatePicker();
        from.setPlaceholder("From");
        var to = new DatePicker();
        to.setPlaceholder("To");
        var input = range(field.label(), from, to);
        var editor = new Editor(field, input, () -> {
            from.clear();
            to.clear();
        }, () -> { });
        Runnable update = () -> {
            LocalDate start = from.getValue();
            LocalDate end = to.getValue();
            editor.set(start == null && end == null ? null : value -> {
                        LocalDate date = value instanceof LocalDateTime dateTime ? dateTime.toLocalDate()
                                : value instanceof LocalDate localDate ? localDate : null;
                        return date != null && (start == null || !date.isBefore(start))
                                && (end == null || !date.isAfter(end));
                    },
                    rangeText(start == null ? null : DATE.format(start), end == null ? null : DATE.format(end)));
        };
        from.addValueChangeListener(event -> update.run());
        to.addValueChangeListener(event -> update.run());
        return editor;
    }

    /** A labelled pair of inputs (from / to) side by side. */
    private static Component range(String label, Component from, Component to) {
        var caption = new Span(label);
        caption.addClassName("crud-filter-range-label");
        var dash = new Span("–");
        var inputs = new HorizontalLayout(from, dash, to);
        inputs.setAlignItems(FlexComponent.Alignment.CENTER);
        inputs.setWidthFull();
        inputs.setFlexGrow(1, from, to);
        var range = new VerticalLayout(caption, inputs);
        range.setPadding(false);
        range.setSpacing(false);
        range.addClassName("crud-filter-range");
        return range;
    }

    private static String rangeText(@Nullable String from, @Nullable String to) {
        if (from != null && to != null) {
            return from + " – " + to;
        }
        return from != null ? "from " + from : "up to " + to;
    }

    private static String format(double number) {
        return number == Math.rint(number) ? String.valueOf((long) number) : String.valueOf(number);
    }

    private Collection<T> currentItems() {
        ListDataProvider<T> provider = listProvider();
        return provider == null ? List.of() : provider.getItems();
    }

    /** The grid's in-memory data provider, or {@code null} when it has none (our grids always have one). */
    @SuppressWarnings("unchecked")
    private @Nullable ListDataProvider<T> listProvider() {
        return grid.getDataProvider() instanceof ListDataProvider<?> provider ? (ListDataProvider<T>) provider : null;
    }

    private static <T> Set<String> distinctValues(Field field, Collection<T> items) {
        var values = new TreeSet<String>(String.CASE_INSENSITIVE_ORDER);
        for (T item : items) {
            Object value = field.reader().apply(item);
            if (value != null && !value.toString().isBlank()) {
                values.add(value.toString());
            }
        }
        return values;
    }

    /** The filterable fields of a record type, in declaration order. */
    private static List<Field> fieldsOf(Class<?> type) {
        if (!type.isRecord()) {
            return List.of();
        }
        var fields = new LinkedHashMap<String, Field>();
        for (RecordComponent component : type.getRecordComponents()) {
            String name = component.getName();
            Class<?> fieldType = component.getType();
            if (SKIPPED.contains(name) || (name.endsWith("Id") && Number.class.isAssignableFrom(box(fieldType)))
                    || Collection.class.isAssignableFrom(fieldType) || Map.class.isAssignableFrom(fieldType)) {
                continue;
            }
            Method accessor = component.getAccessor();
            Function<Object, @Nullable Object> reader = item -> invoke(accessor, item);
            String label = label(name);
            Class<?> boxed = box(fieldType);
            if (fieldType == String.class || fieldType.isEnum()) {
                fields.put(name, new Field(label, Kind.TEXT, reader));
            } else if (boxed == Boolean.class) {
                fields.put(name, new Field(label, Kind.BOOLEAN, reader));
            } else if (Number.class.isAssignableFrom(boxed)) {
                fields.put(name, new Field(label, Kind.NUMBER, reader));
            } else if (fieldType == LocalDateTime.class || fieldType == LocalDate.class) {
                fields.put(name, new Field(label, Kind.DATE, reader));
            } else if (fieldType.isRecord()) {
                // A nested lookup (role, scope, type...): filter by its code, else its name.
                Method key = accessorOf(fieldType, "code");
                if (key == null) {
                    key = accessorOf(fieldType, "name");
                }
                if (key != null) {
                    Method nestedKey = key;
                    fields.put(name, new Field(label, Kind.TEXT, item -> {
                        Object nested = reader.apply(item);
                        return nested == null ? null : invoke(nestedKey, nested);
                    }));
                }
            }
        }
        return List.copyOf(fields.values());
    }

    private static @Nullable Method accessorOf(Class<?> recordType, String name) {
        for (RecordComponent component : recordType.getRecordComponents()) {
            if (component.getName().equals(name) && component.getType() == String.class) {
                return component.getAccessor();
            }
        }
        return null;
    }

    private static @Nullable Object invoke(Method accessor, Object target) {
        try {
            return accessor.invoke(target);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private static Class<?> box(Class<?> type) {
        if (!type.isPrimitive()) {
            return type;
        }
        if (type == boolean.class) {
            return Boolean.class;
        }
        if (type == int.class) {
            return Integer.class;
        }
        if (type == long.class) {
            return Long.class;
        }
        if (type == double.class) {
            return Double.class;
        }
        return type;
    }

    /** "httpMethod" → "HTTP method", "jwkSetUrl" → "JWK set URL"; a few fields have fixed labels. */
    static String label(String name) {
        String fixed = LABELS.get(name);
        if (fixed != null) {
            return fixed;
        }
        String[] words = CAMEL.split(name);
        var label = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            String word = words[i].toLowerCase(Locale.ROOT);
            if (ACRONYMS.contains(word)) {
                word = word.toUpperCase(Locale.ROOT);
            } else if (i == 0) {
                word = Character.toUpperCase(word.charAt(0)) + word.substring(1);
            }
            label.append(i == 0 ? "" : " ").append(word);
        }
        return label.toString();
    }
}
