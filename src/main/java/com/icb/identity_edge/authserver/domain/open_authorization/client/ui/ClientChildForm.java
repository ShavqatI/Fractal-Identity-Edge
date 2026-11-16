package com.icb.identity_edge.authserver.domain.open_authorization.client.ui;

import com.icb.identity_edge.base.ui.ChildForm;

/**
 * Form of a {@link ClientChildView}: shows one item of a client's list ({@code T}) and produces the request
 * ({@code Q}) that creates or updates it.
 */
public interface ClientChildForm<T, Q> extends ChildForm<T, Q> {
}
