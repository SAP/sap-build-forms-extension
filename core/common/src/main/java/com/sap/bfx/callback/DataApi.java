package com.sap.bfx.callback;

import com.sap.bfx.definition.Message;
import com.sap.bfx.definition.Severity;
import com.sap.bfx.session.Position;
import com.sap.bfx.utils.Identifier;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

public interface DataApi extends AccessClass {

    //-----------------------------------------------------------------------------------------------------------------
    // Mixin handling
    /**
     * Returns a map of mixin relationships, where the key is the identifier of the mixin and the value is a map of
     * identifiers that are mixed into it. The inner map's key is the identifier of the mixed-in element, and the value
     * is the identifier of the mixin.
     *
     * @return A map representing mixin relationships.
     */
    Map<Identifier, Map<Identifier, Identifier>> getMixinMap();

    //-----------------------------------------------------------------------------------------------------------------
    // Iterators etc.

    /**
     * Iterates over each element in the data structure, applying the provided visitor to each element.
     *
     * @param visitor The visitor to apply to each element.
     * @param ctx     The context for the iteration, which may include access control information.
     */
    void forEach(ElementVisitor visitor, Context<? extends AccessClass> ctx);

    //-----------------------------------------------------------------------------------------------------------------
    // Table handling

    /**
     * Adds a new row to the table with the specified identifier in the root row
     *
     * @param id  The identifier for the new row.
     * @param ctx The context for the operation, which may include access control information.
     * @return A string representing the result of the operation, such as a success message or an error description.
     */
    String addRow(final Identifier id, final Context<? extends AccessClass> ctx);

    /**
     * Adds a new row to the table with the specified identifier in the row identified by prefixId.
     *
     * @param prefixId The identifier of the parent row where the new row will be added.
     * @param id       The identifier for the new row.
     * @param ctx      The context for the operation, which may include access control information.
     * @return A string representing the result of the operation, such as a success message or an error description.
     */
    String addRow(final Identifier prefixId, final Identifier id, final Context<? extends AccessClass> ctx);

    /**
     * Adds a new row to the table with the specified identifier in the row identified by rowId.
     *
     * @param rowId The identifier of the parent row where the new row will be added.
     * @param id    The identifier for the new row.
     * @param ctx   The context for the operation, which may include access control information.
     * @return A string representing the result of the operation, such as a success message or an error description.
     */
    String addRow(final String rowId, final Identifier id, final Context<? extends AccessClass> ctx);

    /**
     * Adds a new row to the table with the specified identifier in the row identified by rowId and prefixId.
     *
     * @param rowId    The identifier of the parent row where the new row will be added.
     * @param prefixId The identifier of the parent row where the new row will be added.
     * @param id       The identifier for the new row.
     * @param ctx      The context for the operation, which may include access control information.
     * @return A string representing the result of the operation, such as a success message or an error description.
     */
    String addRow(final String rowId, final Identifier prefixId, final Identifier id, final Context<? extends AccessClass> ctx);

    /**
     * Deletes the row identified by rowId from the data structure.
     *
     * @param rowId The identifier of the row to be deleted.
     */
    void deleteRow(final String rowId);

    /**
     * Deletes all rows associated with the table of the specified identifier.
     *
     * @param rowId The identifier of the row in which the table is located.
     * @param id    The identifier of the table whose rows are to be deleted.
     */
    void deleteAll(final String rowId, final Identifier id);

    /**
     * Deletes all rows from the mixin-scoped table identified by prefixId and id within the given row.
     *
     * @param rowId    The identifier of the row in which the table is located.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the table whose rows are to be deleted.
     */
    void deleteAll(final String rowId, final Identifier prefixId, final Identifier id);

    /**
     * Deletes all rows associated with the specified identifier in the root row.
     *
     * @param id The identifier of the table whose rows are to be deleted.
     */
    void deleteAll(final Identifier id);

    /**
     * Deletes all rows from the mixin-scoped table identified by prefixId and id in the root row.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the table whose rows are to be deleted.
     */
    void deleteAll(final Identifier prefixId, final Identifier id);

    /**
     * Filters the rows associated with the specified identifier based on the provided predicate.
     *
     * @param id        The identifier of the rows to be filtered.
     * @param predicate The predicate used to filter the rows.
     */
    void filter(final Identifier id, final Predicate<String> predicate);

    /**
     * Filters the rows associated with the specified prefix identifier and identifier based on the provided predicate.
     *
     * @param prefixId  The prefix identifier of the rows to be filtered.
     * @param id        The identifier of the rows to be filtered.
     * @param predicate The predicate used to filter the rows.
     */
    void filter(final Identifier prefixId, final Identifier id, final Predicate<String> predicate);

    /**
     * Filters the rows associated with the specified row identifier and identifier based on the provided predicate.
     *
     * @param rowId     The row identifier of the rows to be filtered.
     * @param id        The identifier of the rows to be filtered.
     * @param predicate The predicate used to filter the rows.
     */
    void filter(final String rowId, final Identifier id, final Predicate<String> predicate);

    /**
     * Filters the rows associated with the specified row identifier, prefix identifier, and identifier based on the provided predicate.
     *
     * @param rowId     The row identifier of the rows to be filtered.
     * @param prefixId  The prefix identifier of the rows to be filtered.
     * @param id        The identifier of the rows to be filtered.
     * @param predicate The predicate used to filter the rows.
     */
    void filter(final String rowId, final Identifier prefixId, final Identifier id, final Predicate<String> predicate);

    /**
     * Retrieves a list of row identifiers associated with the specified identifier.
     *
     * @param id The identifier of the rows to be retrieved.
     * @return A list of row identifiers.
     */
    List<String> getRows(final String rowId, final Identifier id);

    /**
     * Retrieves a list of row identifiers associated with the specified row identifier, prefix identifier, and identifier.
     *
     * @param rowId    The row identifier of the rows to be retrieved.
     * @param prefixId The prefix identifier of the rows to be retrieved.
     * @param id       The identifier of the rows to be retrieved.
     * @return A list of row identifiers.
     */
    List<String> getRows(final String rowId, final Identifier prefixId, final Identifier id);

    /**
     * Retrieves a list of row identifiers associated with the specified identifier.
     *
     * @param id The identifier of the rows to be retrieved.
     * @return A list of row identifiers.
     */
    List<String> getRows(final Identifier id);

    /**
     * Retrieves a list of row identifiers from the mixin-scoped table identified by prefixId and id in the root row.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the table whose row identifiers are to be retrieved.
     * @return A list of row identifiers.
     */
    List<String> getRows(final Identifier prefixId, final Identifier id);

    /**
     * Returns whether the row identified by rowId is currently selected in its parent table.
     *
     * @param rowId The runtime identifier of the row to check.
     * @return {@code true} if the row is selected, {@code false} otherwise.
     */
    boolean isSelected(final String rowId);

    /**
     * Sets the selection state of the row identified by rowId. For single-select tables, setting {@code true}
     * automatically clears the selection on all other rows in the same table.
     *
     * @param rowId The runtime identifier of the row whose selection state is to be set.
     * @param value {@code true} to select the row, {@code false} to deselect it.
     */
    void setSelected(final String rowId, final boolean value);

    /**
     * Returns a list of runtime row identifiers that are currently selected within the table at (rowId, id).
     *
     * @param rowId The runtime identifier of the row containing the table.
     * @param id    The identifier of the table element.
     * @return A list of selected row identifiers.
     */
    List<String> getSelected(final String rowId, final Identifier id);

    /**
     * Returns a list of runtime row identifiers that are currently selected within the mixin-scoped table
     * at (rowId, prefixId, id).
     *
     * @param rowId    The runtime identifier of the row containing the table.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the table element.
     * @return A list of selected row identifiers.
     */
    List<String> getSelected(final String rowId, final Identifier prefixId, final Identifier id);

    /**
     * Returns a list of runtime row identifiers that are currently selected within the table identified by id
     * in the root row.
     *
     * @param id The identifier of the table element.
     * @return A list of selected row identifiers.
     */
    List<String> getSelected(final Identifier id);

    /**
     * Returns a list of runtime row identifiers that are currently selected within the mixin-scoped table
     * identified by prefixId and id in the root row.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the table element.
     * @return A list of selected row identifiers.
     */
    List<String> getSelected(final Identifier prefixId, final Identifier id);

    /**
     * Iterates over each row in the table at (rowId, id), applying the provided visitor to each row.
     *
     * @param rowId   The runtime identifier of the row containing the table.
     * @param id      The identifier of the table element.
     * @param visitor The visitor to apply to each row.
     * @param ctx     The context for the iteration, which may include access control information.
     */
    void forEach(final String rowId, final Identifier id, RowVisitor visitor, Context<? extends AccessClass> ctx);

    /**
     * Iterates over each row in the mixin-scoped table at (rowId, prefixId, id), applying the provided visitor
     * to each row.
     *
     * @param rowId    The runtime identifier of the row containing the table.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the table element.
     * @param visitor  The visitor to apply to each row.
     * @param ctx      The context for the iteration, which may include access control information.
     */
    void forEach(final String rowId, final Identifier prefixId, final Identifier id, RowVisitor visitor, Context<? extends AccessClass> ctx);

    /**
     * Iterates over each row in the table identified by id in the root row, applying the provided visitor to each row.
     *
     * @param id      The identifier of the table element.
     * @param visitor The visitor to apply to each row.
     * @param ctx     The context for the iteration, which may include access control information.
     */
    void forEach(final Identifier id, RowVisitor visitor, Context<? extends AccessClass> ctx);

    /**
     * Iterates over each row in the mixin-scoped table identified by prefixId and id in the root row,
     * applying the provided visitor to each row.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the table element.
     * @param visitor  The visitor to apply to each row.
     * @param ctx      The context for the iteration, which may include access control information.
     */
    void forEach(final Identifier prefixId, final Identifier id, RowVisitor visitor, Context<? extends AccessClass> ctx);

    /**
     * Returns the zero-based start-index of the first visible row for the table at (rowId, id).
     * This is not a 1-based page number; it is the offset into the row list where the current page begins.
     *
     * @param rowId The runtime identifier of the row containing the table.
     * @param id    The identifier of the table element.
     * @return The zero-based start-index of the current page.
     */
    int getPage(final String rowId, final Identifier id);

    /**
     * Returns the zero-based start-index of the first visible row for the mixin-scoped table at (rowId, prefixId, id).
     * This is not a 1-based page number; it is the offset into the row list where the current page begins.
     *
     * @param rowId    The runtime identifier of the row containing the table.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the table element.
     * @return The zero-based start-index of the current page.
     */
    int getPage(final String rowId, final Identifier prefixId, final Identifier id);

    /**
     * Returns the number of rows displayed per page for the table at (rowId, id).
     *
     * @param rowId The runtime identifier of the row containing the table.
     * @param id    The identifier of the table element.
     * @return The number of rows per page.
     */
    int getPageSize(final String rowId, final Identifier id);

    /**
     * Returns the number of rows displayed per page for the mixin-scoped table at (rowId, prefixId, id).
     *
     * @param rowId    The runtime identifier of the row containing the table.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the table element.
     * @return The number of rows per page.
     */
    int getPageSize(final String rowId, final Identifier prefixId, final Identifier id);

    /**
     * Sets the zero-based start-index of the first visible row for the table at (rowId, id).
     *
     * @param rowId The runtime identifier of the row containing the table.
     * @param id    The identifier of the table element.
     * @param page  The zero-based start-index of the page to display.
     */
    void setPage(final String rowId, final Identifier id, final int page);

    /**
     * Sets the zero-based start-index of the first visible row for the mixin-scoped table at (rowId, prefixId, id).
     *
     * @param rowId    The runtime identifier of the row containing the table.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the table element.
     * @param page     The zero-based start-index of the page to display.
     */
    void setPage(final String rowId, final Identifier prefixId, final Identifier id, final int page);

    /**
     * Sets the number of rows displayed per page for the table at (rowId, id).
     *
     * @param rowId    The runtime identifier of the row containing the table.
     * @param id       The identifier of the table element.
     * @param pageSize The number of rows per page.
     */
    void setPageSize(final String rowId, final Identifier id, final int pageSize);

    /**
     * Sets the number of rows displayed per page for the mixin-scoped table at (rowId, prefixId, id).
     *
     * @param rowId    The runtime identifier of the row containing the table.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the table element.
     * @param pageSize The number of rows per page.
     */
    void setPageSize(final String rowId, final Identifier prefixId, final Identifier id, final int pageSize);

    //-----------------------------------------------------------------------------------------------------------------
    // Getting values

    /**
     * Returns an {@link Optional} containing the value of the field at (rowId, id), or {@link Optional#empty()}
     * if no value is set. Never returns {@code null}.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @return An {@link Optional} wrapping the field value.
     */
    Optional<Object> getOptVal(final String rowId, final Identifier id);

    /**
     * Returns an {@link Optional} containing the value of the field identified by id in the root row,
     * or {@link Optional#empty()} if no value is set. Never returns {@code null}.
     *
     * @param id The identifier of the field.
     * @return An {@link Optional} wrapping the field value.
     */
    Optional<Object> getOptVal(final Identifier id);

    /**
     * Returns an {@link Optional} containing the value of the field identified by its raw string key within rowId,
     * or {@link Optional#empty()} if no value is set. Never returns {@code null}.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param key   The raw string key of the field (equivalent to {@code id.getIdentifier()}).
     * @return An {@link Optional} wrapping the field value.
     */
    Optional<Object> getOptVal(final String rowId, final String key);

    /**
     * Returns an {@link Optional} containing the value of the field at (rowId, id) cast to the given type,
     * or {@link Optional#empty()} if no value is set. Never returns {@code null}.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @param clz   The expected type of the field value.
     * @return An {@link Optional} wrapping the typed field value.
     */
    <T> Optional<T> getOptVal(final String rowId, final Identifier id, final Class<T> clz);

    /**
     * Returns an {@link Optional} containing the value of the field identified by id in the root row cast to the
     * given type, or {@link Optional#empty()} if no value is set. Never returns {@code null}.
     *
     * @param id  The identifier of the field.
     * @param clz The expected type of the field value.
     * @return An {@link Optional} wrapping the typed field value.
     */
    <T> Optional<T> getOptVal(final Identifier id, final Class<T> clz);

    /**
     * Returns an {@link Optional} containing the value of the mixin-scoped field at (rowId, prefixId, id) cast to
     * the given type, or {@link Optional#empty()} if no value is set. Never returns {@code null}.
     *
     * @param rowId    The runtime identifier of the row containing the field.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param clz      The expected type of the field value.
     * @return An {@link Optional} wrapping the typed field value.
     */
    <T> Optional<T> getOptVal(final String rowId, final Identifier prefixId, final Identifier id, final Class<T> clz);

    /**
     * Returns an {@link Optional} containing the value of the mixin-scoped field identified by prefixId and id
     * in the root row cast to the given type, or {@link Optional#empty()} if no value is set.
     * Never returns {@code null}.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param clz      The expected type of the field value.
     * @return An {@link Optional} wrapping the typed field value.
     */
    <T> Optional<T> getOptVal(final Identifier prefixId, final Identifier id, final Class<T> clz);

    /**
     * Returns an {@link Optional} containing the value of the mixin-scoped field at (rowId, prefixId, id),
     * or {@link Optional#empty()} if no value is set. Never returns {@code null}.
     *
     * @param rowId    The runtime identifier of the row containing the field.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @return An {@link Optional} wrapping the field value.
     */
    Optional<Object> getOptVal(final String rowId, final Identifier prefixId, final Identifier id);

    /**
     * Returns an {@link Optional} containing the value of the mixin-scoped field identified by prefixId and id
     * in the root row, or {@link Optional#empty()} if no value is set. Never returns {@code null}.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @return An {@link Optional} wrapping the field value.
     */
    Optional<Object> getOptVal(final Identifier prefixId, final Identifier id);

    /**
     * Returns the value of the field at (rowId, id), or {@code null} if no value is set.
     * Prefer {@link #getOptVal(String, Identifier)} for null-safe access.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @return The field value, or {@code null} if absent.
     */
    Object getValue(final String rowId, final Identifier id);

    /**
     * Returns the value of the field identified by id in the root row, or {@code null} if no value is set.
     * Prefer {@link #getOptVal(Identifier)} for null-safe access.
     *
     * @param id The identifier of the field.
     * @return The field value, or {@code null} if absent.
     */
    Object getValue(final Identifier id);

    /**
     * Returns the value of the field identified by its raw string key within rowId, or {@code null} if no value
     * is set. Prefer {@link #getOptVal(String, String)} for null-safe access.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param key   The raw string key of the field (equivalent to {@code id.getIdentifier()}).
     * @return The field value, or {@code null} if absent.
     */
    Object getValue(final String rowId, final String key);

    /**
     * Returns the value of the mixin-scoped field at (rowId, prefixId, id), or {@code null} if no value is set.
     * Prefer {@link #getOptVal(String, Identifier, Identifier)} for null-safe access.
     *
     * @param rowId    The runtime identifier of the row containing the field.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @return The field value, or {@code null} if absent.
     */
    Object getValue(final String rowId, final Identifier prefixId, final Identifier id);

    /**
     * Returns the value of the mixin-scoped field identified by prefixId and id in the root row,
     * or {@code null} if no value is set. Prefer {@link #getOptVal(Identifier, Identifier)} for null-safe access.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @return The field value, or {@code null} if absent.
     */
    Object getValue(final Identifier prefixId, final Identifier id);

    /**
     * Returns the value of the field at (rowId, id) cast to the given type, or {@code null} if no value is set.
     * Prefer {@link #getOptVal(String, Identifier, Class)} for null-safe access.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @param clz   The expected type of the field value.
     * @return The typed field value, or {@code null} if absent.
     */
    <T> T getValue(final String rowId, final Identifier id, final Class<T> clz);

    /**
     * Returns the value of the field identified by id in the root row cast to the given type,
     * or {@code null} if no value is set. Prefer {@link #getOptVal(Identifier, Class)} for null-safe access.
     *
     * @param id  The identifier of the field.
     * @param clz The expected type of the field value.
     * @return The typed field value, or {@code null} if absent.
     */
    <T> T getValue(final Identifier id, final Class<T> clz);

    /**
     * Returns the value of the mixin-scoped field at (rowId, prefixId, id) cast to the given type,
     * or {@code null} if no value is set. Prefer {@link #getOptVal(String, Identifier, Identifier, Class)}
     * for null-safe access.
     *
     * @param rowId    The runtime identifier of the row containing the field.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param clz      The expected type of the field value.
     * @return The typed field value, or {@code null} if absent.
     */
    <T> T getValue(final String rowId, final Identifier prefixId, final Identifier id, final Class<T> clz);

    /**
     * Returns the value of the mixin-scoped field identified by prefixId and id in the root row cast to the
     * given type, or {@code null} if no value is set.
     * Prefer {@link #getOptVal(Identifier, Identifier, Class)} for null-safe access.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param clz      The expected type of the field value.
     * @return The typed field value, or {@code null} if absent.
     */
    <T> T getValue(final Identifier prefixId, final Identifier id, final Class<T> clz);

    //-----------------------------------------------------------------------------------------------------------------
    // Setting values

    /**
     * Sets the value of the field at (rowId, id).
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @param value The value to set.
     */
    void setValue(final String rowId, final Identifier id, final Object value);

    /**
     * Sets the value of the field identified by id in the root row.
     *
     * @param id    The identifier of the field.
     * @param value The value to set.
     */
    void setValue(final Identifier id, final Object value);

    /**
     * Sets the value of the mixin-scoped field at (rowId, prefixId, id).
     *
     * @param rowId    The runtime identifier of the row containing the field.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param value    The value to set.
     */
    void setValue(final String rowId, final Identifier prefixId, final Identifier id, final Object value);

    /**
     * Sets the value of the mixin-scoped field identified by prefixId and id in the root row.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param value    The value to set.
     */
    void setValue(final Identifier prefixId, final Identifier id, final Object value);

    //-----------------------------------------------------------------------------------------------------------------
    // Visual attributes

    /**
     * Returns whether the field identified by its raw string key within rowId is currently required.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param key   The raw string key of the field (equivalent to {@code id.getIdentifier()}).
     * @return {@code true} if the field is required, {@code false} otherwise.
     */
    boolean isRequired(final String rowId, final String key);

    /**
     * Returns whether the field at (rowId, id) is currently required.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @return {@code true} if the field is required, {@code false} otherwise.
     */
    boolean isRequired(final String rowId, final Identifier id);

    /**
     * Returns whether the mixin-scoped field at (rowId, prefixId, id) is currently required.
     *
     * @param rowId    The runtime identifier of the row containing the field.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @return {@code true} if the field is required, {@code false} otherwise.
     */
    boolean isRequired(final String rowId, final Identifier prefixId, final Identifier id);

    /**
     * Returns whether the field identified by id in the root row is currently required.
     *
     * @param id The identifier of the field.
     * @return {@code true} if the field is required, {@code false} otherwise.
     */
    boolean isRequired(final Identifier id);

    /**
     * Returns whether the mixin-scoped field identified by prefixId and id in the root row is currently required.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @return {@code true} if the field is required, {@code false} otherwise.
     */
    boolean isRequired(final Identifier prefixId, final Identifier id);

    /**
     * Returns whether the field at (rowId, id) is currently visible.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @return {@code true} if the field is visible, {@code false} otherwise.
     */
    boolean isVisible(final String rowId, final Identifier id);

    /**
     * Returns whether the mixin-scoped field at (rowId, prefixId, id) is currently visible.
     *
     * @param rowId    The runtime identifier of the row containing the field.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @return {@code true} if the field is visible, {@code false} otherwise.
     */
    boolean isVisible(final String rowId, final Identifier prefixId, final Identifier id);

    /**
     * Returns whether the field identified by id in the root row is currently visible.
     *
     * @param id The identifier of the field.
     * @return {@code true} if the field is visible, {@code false} otherwise.
     */
    boolean isVisible(final Identifier id);

    /**
     * Returns whether the mixin-scoped field identified by prefixId and id in the root row is currently visible.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @return {@code true} if the field is visible, {@code false} otherwise.
     */
    boolean isVisible(final Identifier prefixId, final Identifier id);

    /**
     * Returns whether the field at (rowId, id) is currently editable.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @return {@code true} if the field is editable, {@code false} otherwise.
     */
    boolean isEditable(final String rowId, final Identifier id);

    /**
     * Returns whether the mixin-scoped field at (rowId, prefixId, id) is currently editable.
     *
     * @param rowId    The runtime identifier of the row containing the field.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @return {@code true} if the field is editable, {@code false} otherwise.
     */
    boolean isEditable(final String rowId, final Identifier prefixId, final Identifier id);

    /**
     * Returns whether the field identified by id in the root row is currently editable.
     *
     * @param id The identifier of the field.
     * @return {@code true} if the field is editable, {@code false} otherwise.
     */
    boolean isEditable(final Identifier id);

    /**
     * Returns whether the mixin-scoped field identified by prefixId and id in the root row is currently editable.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @return {@code true} if the field is editable, {@code false} otherwise.
     */
    boolean isEditable(final Identifier prefixId, final Identifier id);

    /**
     * Sets the required state of the field at (rowId, id), overriding the expression-evaluated default.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @param value {@code true} to mark the field as required, {@code false} to mark it as optional.
     */
    void setRequired(final String rowId, final Identifier id, final boolean value);

    /**
     * Sets the required state of the mixin-scoped field at (rowId, prefixId, id),
     * overriding the expression-evaluated default.
     *
     * @param rowId    The runtime identifier of the row containing the field.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param value    {@code true} to mark the field as required, {@code false} to mark it as optional.
     */
    void setRequired(final String rowId, final Identifier prefixId, final Identifier id, final boolean value);

    /**
     * Sets the required state of the field identified by id in the root row,
     * overriding the expression-evaluated default.
     *
     * @param id    The identifier of the field.
     * @param value {@code true} to mark the field as required, {@code false} to mark it as optional.
     */
    void setRequired(final Identifier id, final boolean value);

    /**
     * Sets the required state of the mixin-scoped field identified by prefixId and id in the root row,
     * overriding the expression-evaluated default.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param value    {@code true} to mark the field as required, {@code false} to mark it as optional.
     */
    void setRequired(final Identifier prefixId, final Identifier id, final boolean value);

    /**
     * Sets the visibility of the field at (rowId, id), overriding the expression-evaluated default.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @param value {@code true} to show the field, {@code false} to hide it.
     */
    void setVisible(final Context<? extends AccessClass> ctx, final String rowId, final Identifier id, final boolean value);

    /**
     * Sets the visibility of the mixin-scoped field at (rowId, prefixId, id),
     * overriding the expression-evaluated default.
     *
     * @param rowId    The runtime identifier of the row containing the field.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param value    {@code true} to show the field, {@code false} to hide it.
     */
    void setVisible(final Context<? extends AccessClass> ctx, final String rowId, final Identifier prefixId, final Identifier id, final boolean value);

    /**
     * Sets the visibility of the mixin-scoped field identified by prefixId and id in the root row,
     * overriding the expression-evaluated default.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param value    {@code true} to show the field, {@code false} to hide it.
     */
    void setVisible(final Context<? extends AccessClass> ctx, final Identifier prefixId, final Identifier id, final boolean value);

    /**
     * Sets the visibility of the field identified by id in the root row,
     * overriding the expression-evaluated default.
     *
     * @param id    The identifier of the field.
     * @param value {@code true} to show the field, {@code false} to hide it.
     */
    void setVisible(final Context<? extends AccessClass> ctx, final Identifier id, final boolean value);

    /**
     * Sets the visibility of the field at (rowId, id) and cascades the change to all descendant elements,
     * overriding the expression-evaluated default for each.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @param value {@code true} to show the field and its descendants, {@code false} to hide them.
     */
    void setVisibleCascading(final Context<? extends AccessClass> ctx, final String rowId, final Identifier id, final boolean value);

    /**
     * Sets the visibility of the field identified by id in the root row and cascades the change to all
     * descendant elements, overriding the expression-evaluated default for each.
     *
     * @param id    The identifier of the field.
     * @param value {@code true} to show the field and its descendants, {@code false} to hide them.
     */
    void setVisibleCascading(final Context<? extends AccessClass> ctx, final Identifier id, final boolean value);

    /**
     * Sets the visibility of the mixin-scoped field at (rowId, prefixId, id) and cascades the change to all
     * descendant elements, overriding the expression-evaluated default for each.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param rowId    The runtime identifier of the row containing the field.
     * @param id       The mixin-scoped identifier of the field.
     * @param value    {@code true} to show the field and its descendants, {@code false} to hide them.
     */
    void setVisibleCascading(final Context<? extends AccessClass> ctx, final Identifier prefixId, final String rowId, final Identifier id, final boolean value);

    /**
     * Sets the visibility of the mixin-scoped field identified by prefixId and id in the root row and cascades
     * the change to all descendant elements, overriding the expression-evaluated default for each.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param value    {@code true} to show the field and its descendants, {@code false} to hide them.
     */
    void setVisibleCascading(final Context<? extends AccessClass> ctx, final Identifier prefixId, final Identifier id, final boolean value);

    /**
     * Sets the editable state of the field at (rowId, id), overriding the expression-evaluated default.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @param value {@code true} to make the field editable, {@code false} to make it read-only.
     */
    void setEditable(final String rowId, final Identifier id, final boolean value);

    /**
     * Sets the editable state of the mixin-scoped field at (rowId, prefixId, id),
     * overriding the expression-evaluated default.
     *
     * @param rowId    The runtime identifier of the row containing the field.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param value    {@code true} to make the field editable, {@code false} to make it read-only.
     */
    void setEditable(final String rowId, final Identifier prefixId, final Identifier id, final boolean value);

    /**
     * Sets the editable state of the mixin-scoped field identified by prefixId and id in the root row,
     * overriding the expression-evaluated default.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param value    {@code true} to make the field editable, {@code false} to make it read-only.
     */
    void setEditable(final Identifier prefixId, final Identifier id, final boolean value);

    /**
     * Sets the editable state of the field identified by id in the root row,
     * overriding the expression-evaluated default.
     *
     * @param id    The identifier of the field.
     * @param value {@code true} to make the field editable, {@code false} to make it read-only.
     */
    void setEditable(final Identifier id, final boolean value);

    //-----------------------------------------------------------------------------------------------------------------
    // Messages

    /**
     * Attaches a message to the field identified by its raw string key within rowId.
     *
     * @param rowId   The runtime identifier of the row containing the field.
     * @param key     The raw string key of the field (equivalent to {@code id.getIdentifier()}).
     * @param message The message to attach.
     */
    void setMessage(final String rowId, final String key, final Message message);

    /**
     * Attaches a message to the field at (rowId, id).
     *
     * @param rowId   The runtime identifier of the row containing the field.
     * @param id      The identifier of the field.
     * @param message The message to attach.
     */
    void setMessage(final String rowId, final Identifier id, final Message message);

    /**
     * Attaches a message to the mixin-scoped field at (rowId, prefixId, id).
     *
     * @param rowId    The runtime identifier of the row containing the field.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param message  The message to attach.
     */
    void setMessage(final String rowId, final Identifier prefixId, final Identifier id, final Message message);

    /**
     * Attaches a message to the mixin-scoped field identified by prefixId and id in the root row.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param message  The message to attach.
     */
    void setMessage(final Identifier prefixId, final Identifier id, final Message message);

    /**
     * Attaches a message to the field identified by id in the root row.
     *
     * @param id      The identifier of the field.
     * @param message The message to attach.
     */
    void setMessage(final Identifier id, final Message message);

    /**
     * Returns the message currently set on the field at (rowId, id), or {@link Optional#empty()} if none is set.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @return An {@link Optional} wrapping the field's message.
     */
    Optional<Message> getMessage(final String rowId, final Identifier id);

    /**
     * Returns the message currently set on the mixin-scoped field at (rowId, prefixId, id),
     * or {@link Optional#empty()} if none is set.
     *
     * @param rowId    The runtime identifier of the row containing the field.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @return An {@link Optional} wrapping the field's message.
     */
    Optional<Message> getMessage(final String rowId, final Identifier prefixId, final Identifier id);

    /**
     * Returns the message currently set on the mixin-scoped field identified by prefixId and id in the root row,
     * or {@link Optional#empty()} if none is set.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @return An {@link Optional} wrapping the field's message.
     */
    Optional<Message> getMessage(final Identifier prefixId, final Identifier id);

    /**
     * Returns the message currently set on the field identified by id in the root row,
     * or {@link Optional#empty()} if none is set.
     *
     * @param id The identifier of the field.
     * @return An {@link Optional} wrapping the field's message.
     */
    Optional<Message> getMessage(final Identifier id);

    /**
     * Clears all messages for the given rowId and id.
     *
     * @param rowId The row identifier.
     * @param id    The field identifier.
     */
    void clearMessage(final String rowId, final Identifier id);

    /**
     * Clears the message on the field identified by its raw string key within rowId.
     *
     * @param rowId The row identifier.
     * @param key   The raw string key of the field whose message should be cleared.
     */
    void clearMessage(final String rowId, final String key);

    /**
     * Clears all messages for the given rowId, prefixId, and id.
     *
     * @param rowId    The row identifier.
     * @param prefixId The prefix identifier.
     * @param id       The field identifier.
     */
    void clearMessage(final String rowId, final Identifier prefixId, final Identifier id);

    /**
     * Clears all messages for the given prefixId and id.
     *
     * @param prefixId The prefix identifier.
     * @param id       The field identifier.
     */
    void clearMessage(final Identifier prefixId, final Identifier id);

    /**
     * Clears all messages for the given id.
     *
     * @param id The field identifier.
     */
    void clearMessage(final Identifier id);

    /**
     * Clears all messages with the specified severities.
     *
     * @param minSeverity The minimum severity of the messages to clear. If none is specified,
     *                    all messages will be cleared.
     */
    void clearMessages(final Severity minSeverity);

    /**
     * Clears all messages for the given rowId with the specified severities.
     *
     * @param rowId      The row identifier.
     * @param minSeverity The minimum severity of the messages to clear. If none is specified,
     *                    all messages will be cleared.
     */
    void clearMessages(final String rowId, final Severity minSeverity);

    /**
     * Clears all messages for the given rowId and id with the specified severities.
     *
     * @param rowId      The row identifier.
     * @param id         The field identifier.
     * @param minSeverity The minimum severity of the messages to clear. If none is specified,
     *                    all messages will be cleared.
     */
    void clearMessages(final String rowId, final Identifier id, final Severity minSeverity);

    /**
     * Clears all messages for the given rowId, prefixId, and id with the specified severities.
     *
     * @param rowId      The row identifier.
     * @param prefixId   The prefix identifier.
     * @param id         The field identifier.
     * @param minSeverity The minimum severity of the messages to clear. If none is specified,
     *                    all messages will be cleared.
     */
    void clearMessages(final String rowId, final Identifier prefixId, final Identifier id, final Severity minSeverity);

    /**
     * Clears all messages for the given prefixId and id with the specified severities.
     *
     * @param id         The field identifier.
     * @param minSeverity The minimum severity of the messages to clear. If none is specified,
     *                    all messages will be cleared.
     */
    void clearMessages(final Identifier id, final Severity minSeverity);

    /**
     * Clears all messages for the given prefixId and id with the specified severities.
     *
     * @param prefixId   The prefix identifier.
     * @param id         The field identifier.
     * @param minSeverity The minimum severity of the messages to clear. If none is specified,
     *                    all messages will be cleared.
     */
    void clearMessages(final Identifier prefixId, final Identifier id, final Severity minSeverity);

    /**
     * Returns a collection of positions that have messages with a severity greater than or equal to the specified
     * minimum severity for the given rowId.
     *
     * @param rowId The row identifier.
     */
    Collection<Position> getFieldsWithMessage(final String rowId, final Severity minSeverity);

    /**
     * Returns true if there are any messages with a severity greater than or equal to the specified minimum severity
     * for the given rowId.
     *
     * @param rowId The row identifier.
     * @param minSeverity The minimum severity level to check for.
     */
    boolean hasMessages(final String rowId, final Severity minSeverity);

    /**
     * Returns true if there are any messages with a severity greater than or equal to the specified minimum severity.
     *
     * @param minSeverity The minimum severity level to check for.
     */
    boolean hasMessages(final Severity minSeverity);

    /**
     * Returns true if there are any messages with a severity of ERROR.
     */
    boolean hasErrors();

    /**
     * Returns true if there are any messages with a severity of WARNING or ERROR.
     */
    boolean hasWarningsOrErrors();
}
