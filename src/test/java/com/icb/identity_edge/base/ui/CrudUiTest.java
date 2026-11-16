package com.icb.identity_edge.base.ui;

import com.vaadin.browserless.BrowserlessTest;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.RouterLink;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.BooleanSupplier;

import static com.icb.identity_edge.base.ui.TestComponents.all;
import static com.icb.identity_edge.base.ui.TestComponents.text;
import static com.icb.identity_edge.base.ui.TestComponents.withText;
import static org.assertj.core.api.Assertions.assertThat;

class CrudUiTest extends BrowserlessTest {

    private Grid<String> grid;

    @BeforeEach
    void createGrid() {
        grid = new Grid<>();
        grid.addColumn(item -> item).setHeader("Name");
        grid.setEmptyStateText("No items found");
    }

    // ---- Small building blocks ----

    @Test
    void count_text_shows_the_total_or_shown_of_total() {
        assertThat(CrudUi.countText(12, 12, "role", "roles")).isEqualTo("12 roles");
        assertThat(CrudUi.countText(1, 1, "role", "roles")).isEqualTo("1 role");
        assertThat(CrudUi.countText(0, 0, "role", "roles")).isEqualTo("0 roles");
        assertThat(CrudUi.countText(3, 12, "role", "roles")).isEqualTo("3 of 12");
    }

    @Test
    void code_pill_shows_a_dashed_placeholder_when_blank() {
        Span filled = CrudUi.codePill("IB_CASHIER", "—");
        assertThat(filled.getText()).isEqualTo("IB_CASHIER");
        assertThat(filled.getClassNames()).contains("code-pill").doesNotContain("code-pill-empty");

        Span empty = CrudUi.codePill("  ", "ROLE_CODE");
        assertThat(empty.getText()).isEqualTo("ROLE_CODE");
        assertThat(empty.getClassNames()).contains("code-pill", "code-pill-empty");
    }

    @Test
    void method_pill_is_upper_case_coloured_by_method_and_any_when_blank() {
        Span get = CrudUi.methodPill(" get ");
        assertThat(get.getText()).isEqualTo("GET");
        assertThat(get.getClassNames()).contains("method-pill", "method-get");

        assertThat(CrudUi.methodPill(null).getText()).isEqualTo("ANY");
    }

    @Test
    void status_pills_carry_their_tone() {
        assertThat(CrudUi.yesNo(true).getText()).isEqualTo("Yes");
        assertThat(CrudUi.yesNo(true).getClassNames()).contains("status-good");
        assertThat(CrudUi.yesNo(false).getClassNames()).contains("status-neutral");
        assertThat(CrudUi.locked(true).getText()).isEqualTo("Locked");
        assertThat(CrudUi.locked(true).getClassNames()).contains("status-bad");
    }

    @Test
    void count_link_shows_the_count_or_an_add_chip() {
        RouterLink some = CrudUi.countLink(new RouterLink(), 3, "ADMIN, USER");
        assertThat(text(some)).contains("3");
        assertThat(some.getClassNames()).contains("count-link").doesNotContain("count-link-empty");
        assertThat(some.getElement().getAttribute("title")).isEqualTo("ADMIN, USER");

        RouterLink none = CrudUi.countLink(new RouterLink(), 0, "");
        assertThat(text(none)).contains("Add");
        assertThat(none.getClassNames()).contains("count-link-empty");
    }

    @Test
    void copyable_returns_the_content_alone_when_there_is_nothing_to_copy() {
        var pill = CrudUi.codePill("", "—");
        assertThat(CrudUi.copyable(pill, "")).isSameAs(pill);
        assertThat(CrudUi.copyable(pill, "web-app")).isNotSameAs(pill);
    }

    // ---- Grid, toolbar and list page ----

    @Test
    void style_grid_gives_the_common_look_and_an_empty_state_panel() {
        CrudUi.styleGrid(grid);

        assertThat(grid.getClassNames()).contains("crud-grid");
        assertThat(grid.getThemeNames()).contains(GridVariant.NO_BORDER.getVariantName());
        assertThat(grid.getColumns()).allMatch(Grid.Column::isResizable);
        assertThat(text(grid.getEmptyStateComponent())).contains("No items found");
    }

    @Test
    void list_page_count_follows_the_items_and_the_search() {
        var view = new VerticalLayout();
        CrudUi.listPage(view, "Things", "Things to test.", new HorizontalLayout(), grid, "thing", "things");
        Span count = all(view, Span.class).stream()
                .filter(span -> span.getClassNames().contains("crud-count")).findFirst().orElseThrow();

        grid.setItems(List.of("a", "b"));
        CrudUi.loadSucceeded(grid);
        assertThat(count.getText()).isEqualTo("2 things");

        grid.getListDataView().setFilter("a"::equals);
        CrudUi.loadSucceeded(grid);
        assertThat(count.getText()).isEqualTo("1 of 2");
    }

    @Test
    void toolbar_groups_row_actions_and_shows_the_selection() {
        var add = new Button("Add");
        add.addThemeVariants(ButtonVariant.PRIMARY);
        var edit = new Button("Edit");
        var delete = new Button("Delete");
        var search = new TextField();
        var reload = new Button(VaadinIcon.REFRESH.create());
        var toolbar = new HorizontalLayout(add, edit, delete, search, reload);
        grid.setItems(List.of("a", "b"));

        CrudUi.styleToolbar(toolbar, grid);

        Component segment = edit.getParent().orElseThrow();
        assertThat(segment.getElement().getClassList()).contains("crud-toolbar-actions");
        assertThat(delete.getParent()).contains(segment);
        assertThat(add.getParent()).contains(toolbar);
        assertThat(reload.getParent()).contains(toolbar);
        assertThat(edit.getThemeNames()).contains(ButtonVariant.TERTIARY.getVariantName());

        Span hint = all(segment, Span.class).getFirst();
        assertThat(hint.getText()).isEqualTo("Select a row");
        grid.select("a");
        assertThat(hint.getText()).isEqualTo("1 selected");
        assertThat(segment.getElement().getClassList()).contains("crud-toolbar-actions-active");
    }

    @Test
    void toolbar_gets_the_column_filter_right_before_the_search() {
        var search = new TextField();
        var toolbar = new HorizontalLayout(new Button("Edit"), search);

        CrudUi.styleToolbar(toolbar, grid);

        int searchAt = toolbar.indexOf(search);
        assertThat(searchAt).isPositive();
        assertThat(toolbar.getComponentAt(searchAt - 1).getElement().getClassList()).contains("crud-filter-anchor");
    }

    @Test
    void failed_load_shows_why_with_retry_and_success_restores_the_empty_state() {
        CrudUi.styleGrid(grid);
        var retried = new AtomicBoolean();

        CrudUi.rememberError(grid, new HttpClientErrorException(HttpStatus.NOT_FOUND));
        CrudUi.loadFailed(grid, () -> retried.set(true));
        assertThat(text(grid.getEmptyStateComponent())).contains("This list is not available").contains("HTTP 404");

        withText(grid.getEmptyStateComponent(), Button.class, "Retry").click();
        assertThat(retried).isTrue();

        CrudUi.rememberError(grid, new ResourceAccessException("connection refused"));
        CrudUi.loadFailed(grid, () -> { });
        assertThat(text(grid.getEmptyStateComponent())).contains("can't be reached");

        CrudUi.loadSucceeded(grid);
        assertThat(text(grid.getEmptyStateComponent())).contains("No items found");
    }

    // ---- Dialogs ----

    @Test
    void change_tracker_sees_edits_and_their_undo() {
        var name = new TextField("Name", "start", "");
        var active = new Checkbox("Active", true);
        BooleanSupplier changed = CrudUi.changeTracker(new VerticalLayout(name, active));

        assertThat(changed.getAsBoolean()).isFalse();
        name.setValue("other");
        assertThat(changed.getAsBoolean()).isTrue();
        name.setValue("start");
        assertThat(changed.getAsBoolean()).isFalse();
        active.setValue(false);
        assertThat(changed.getAsBoolean()).isTrue();
    }

    @Test
    void cancel_closes_an_unchanged_form_right_away() {
        var name = new TextField("Name");
        var dialog = new Dialog(name);
        var save = new Button("Save");
        var cancel = new Button("Cancel");
        dialog.open();
        CrudUi.formDialogKeys(dialog, save, cancel);

        cancel.click();

        assertThat(dialog.isOpened()).isFalse();
        assertThat(save.getTooltip().getText()).isEqualTo("Save (Ctrl+Enter)");
    }

    @Test
    void cancel_asks_before_discarding_changes() {
        var name = new TextField("Name");
        var dialog = new Dialog(name);
        var cancel = new Button("Cancel");
        dialog.open();
        CrudUi.formDialogKeys(dialog, new Button("Save"), cancel);
        name.setValue("typed");

        cancel.click();

        assertThat(dialog.isOpened()).isTrue();
        // The confirmation is a second dialog; it is attached to the UI at the end of the server round trip.
        roundTrip();
        Dialog confirm = TestComponents.all(UI.getCurrent(), Dialog.class).stream()
                .filter(open -> open != dialog && open.isOpened())
                .findFirst().orElseThrow();
        assertThat($(H2.class).from(confirm).withText("Discard changes?").exists()).isTrue();

        $(Button.class).from(confirm).withText("Discard").single().click();
        assertThat(dialog.isOpened()).isFalse();
    }

    @Test
    void confirm_dialog_runs_the_action_only_when_confirmed() {
        var confirmed = new AtomicBoolean();
        Dialog cancelled = CrudUi.confirmDialog("Delete role?", "It will be deleted.", "Delete",
                event -> confirmed.set(true));
        cancelled.open();
        $(Button.class).from(cancelled).withText("Cancel").single().click();
        assertThat(confirmed).isFalse();
        assertThat(cancelled.isOpened()).isFalse();

        Dialog accepted = CrudUi.confirmDialog("Delete role?", "It will be deleted.", "Delete",
                event -> confirmed.set(true));
        accepted.open();
        Button delete = $(Button.class).from(accepted).withText("Delete").single();
        assertThat(delete.getThemeNames()).contains(ButtonVariant.ERROR.getVariantName());
        delete.click();
        assertThat(confirmed).isTrue();
        assertThat(accepted.isOpened()).isFalse();
        assertThat($(Div.class).from(accepted).withClassName("crud-danger-icon").exists()).isTrue();
    }
}
