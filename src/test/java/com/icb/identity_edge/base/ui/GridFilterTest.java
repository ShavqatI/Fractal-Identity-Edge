package com.icb.identity_edge.base.ui;

import com.vaadin.browserless.BrowserlessTest;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static com.icb.identity_edge.base.ui.TestComponents.all;
import static com.icb.identity_edge.base.ui.TestComponents.field;
import static com.icb.identity_edge.base.ui.TestComponents.text;
import static com.icb.identity_edge.base.ui.TestComponents.withText;
import static org.assertj.core.api.Assertions.assertThat;

class GridFilterTest extends BrowserlessTest {

    /** A nested lookup, like a permission's role. */
    record Tag(Long id, String code, String name) {
    }

    /** A row like our response records: ids, secrets and lists must not become filters. */
    record Row(Long id, String name, String httpMethod, boolean enabled, Integer priority,
               LocalDateTime createdDate, Tag tag, List<String> children, String password) {
    }

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 11, 16, 12, 0);

    private final Grid<Row> grid = new Grid<>();
    private GridFilter<Row> filter;
    private Component panel;

    @BeforeEach
    void setUp() {
        grid.addColumn(Row::name).setHeader("Name");
        grid.setItems(rows(20));
        filter = new GridFilter<>(grid);
        filter.refresh();
        panel = filter.button();
    }

    /** 20 rows: methods GET/POST/DELETE in turn, every other row enabled, priority = index, one day apart. */
    private static List<Row> rows(int count) {
        var rows = new ArrayList<Row>();
        for (int i = 0; i < count; i++) {
            rows.add(new Row((long) i, "row-" + i, List.of("GET", "POST", "DELETE").get(i % 3), i % 2 == 0, i,
                    NOW.minusDays(i), new Tag((long) (i % 2), i % 2 == 0 ? "ADMIN" : "USER", "Tag " + i % 2),
                    List.of(), "secret"));
        }
        return rows;
    }

    private int shown() {
        return grid.getListDataView().getItemCount();
    }

    @Test
    void labels_are_readable() {
        assertThat(GridFilter.label("httpMethod")).isEqualTo("HTTP method");
        assertThat(GridFilter.label("jwkSetUrl")).isEqualTo("JWK set URL");
        assertThat(GridFilter.label("pathPattern")).isEqualTo("Path pattern");
        assertThat(GridFilter.label("accountNonLocked")).isEqualTo("Not locked");
        assertThat(GridFilter.label("createdDate")).isEqualTo("Created");
    }

    @Test
    void builds_one_filter_per_field_by_data_type_and_skips_ids_lists_and_secrets() {
        assertThat(field(panel, TextField.class, "Name")).isNotNull();                    // 20 values: contains
        assertThat(field(panel, MultiSelectComboBox.class, "HTTP method")).isNotNull();   // 3 values: pick
        assertThat(field(panel, Select.class, "Enabled")).isNotNull();
        assertThat(field(panel, MultiSelectComboBox.class, "Tag")).isNotNull();           // nested: by code
        assertThat(text(panel)).contains("Priority", "Created");

        assertThat(text(panel)).doesNotContain("Password", "Children");
        assertThat(all(panel, Component.class).stream()
                .filter(component -> component instanceof com.vaadin.flow.component.HasLabel hasLabel
                        && ("Id".equals(hasLabel.getLabel()) || "ID".equals(hasLabel.getLabel()))))
                .isEmpty();
    }

    @Test
    void picking_values_filters_and_shows_a_chip_and_the_badge() {
        @SuppressWarnings("unchecked")
        MultiSelectComboBox<String> method = field(panel, MultiSelectComboBox.class, "HTTP method");
        assertThat(method.getListDataView().getItems()).containsExactlyInAnyOrder("DELETE", "GET", "POST");

        method.setValue(Set.of("GET", "POST"));

        assertThat(shown()).isEqualTo(14);
        assertThat(filter.bar().isVisible()).isTrue();
        assertThat(text(filter.bar())).contains("HTTP method:");
        assertThat(text(filter.button())).contains("1");

        withText(filter.bar(), Button.class, "Clear all").click();
        assertThat(shown()).isEqualTo(20);
        assertThat(filter.bar().isVisible()).isFalse();
    }

    @Test
    void text_filter_matches_a_part_ignoring_case() {
        field(panel, TextField.class, "Name").setValue("ROW-1");
        // row-1 and row-10 ... row-19
        assertThat(shown()).isEqualTo(11);
    }

    @Test
    void yes_no_filter() {
        @SuppressWarnings("unchecked")
        Select<String> enabled = field(panel, Select.class, "Enabled");
        enabled.setValue("No");
        assertThat(shown()).isEqualTo(10);
        enabled.setValue("Any");
        assertThat(shown()).isEqualTo(20);
    }

    @Test
    void number_range_filter() {
        List<NumberField> range = all(panel, NumberField.class);
        range.get(0).setValue(5.0);
        range.get(1).setValue(9.0);
        assertThat(shown()).isEqualTo(5);
        assertThat(text(filter.bar())).contains("Priority: 5 – 9");
    }

    @Test
    void date_range_filter_is_inclusive() {
        List<DatePicker> range = all(panel, DatePicker.class);
        range.get(0).setValue(LocalDate.of(2026, 11, 14));
        assertThat(shown()).isEqualTo(3);
        range.get(1).setValue(LocalDate.of(2026, 11, 15));
        assertThat(shown()).isEqualTo(2);
    }

    @Test
    void nested_lookup_is_filtered_by_its_code() {
        @SuppressWarnings("unchecked")
        MultiSelectComboBox<String> tag = field(panel, MultiSelectComboBox.class, "Tag");
        tag.setValue(Set.of("USER"));
        assertThat(shown()).isEqualTo(10);
    }

    @Test
    void combines_with_the_grids_own_search_and_survives_new_items() {
        @SuppressWarnings("unchecked")
        Select<String> enabled = field(panel, Select.class, "Enabled");
        enabled.setValue("Yes");
        assertThat(shown()).isEqualTo(10);

        // A reload: new items with the grid's own search filter, then the refresh every page runs after a load.
        grid.setItems(rows(40)).setFilter(row -> row.priority() < 30);
        filter.refresh();

        assertThat(shown()).isEqualTo(15);
        assertThat(enabled.getValue()).isEqualTo("Yes");
    }

    @Test
    void empty_grid_offers_no_filters_until_rows_arrive() {
        var empty = new Grid<Row>();
        empty.setItems(List.of());
        var emptyFilter = new GridFilter<>(empty);
        emptyFilter.refresh();
        assertThat(text(emptyFilter.button())).contains("Filters appear once the list has rows.");

        empty.setItems(rows(3));
        emptyFilter.refresh();
        assertThat(field(emptyFilter.button(), MultiSelectComboBox.class, "HTTP method")).isNotNull();
    }
}
