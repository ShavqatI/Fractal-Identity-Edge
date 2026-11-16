package com.icb.identity_edge.base.ui;

import com.vaadin.flow.component.Component;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

/**
 * Form of a {@link ChildListView}: shows one item of a parent's list ({@code T}) and produces the request ({@code Q})
 * that creates or updates it.
 */
public interface ChildForm<T, Q> {

    /** The form component placed in the dialog. */
    Component component();

    /** Fills the form from an existing item, or clears it when {@code item} is {@code null}. */
    void setItem(@Nullable T item);

    /** Returns the request, or empty and marks the invalid fields. */
    Optional<Q> toRequest();
}
