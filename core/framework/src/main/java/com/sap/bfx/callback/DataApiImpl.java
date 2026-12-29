package com.sap.bfx.callback;

import com.sap.bfx.definition.Message;
import com.sap.bfx.definition.Severity;
import com.sap.bfx.exception.FormsCoreException;
import com.sap.bfx.session.*;
import com.sap.bfx.utils.Identifier;
import lombok.Getter;

import java.util.*;
import java.util.function.Predicate;

/**
 * Implementation of the DataApi interface, providing access and mutation methods for form data,
 * visual attributes, messages, and table operations.
 */
@SuppressWarnings("unused")
public class DataApiImpl implements DataApi {
    private final Form form;
    @Getter
    private final Map<Identifier, Map<Identifier, Identifier>> mixinMap;

    /**
     * Constructs a new DataApiImpl.
     *
     * @param form     the form instance to operate on
     * @param mixinMap the mixin mapping for nested/mixin keys
     */
    public DataApiImpl(final Form form, final Map<Identifier, Map<Identifier, Identifier>> mixinMap) {
        this.form = form;
        this.mixinMap = mixinMap;
    }

    //-----------------------------------------------------------------------------------------------------------------
    // Value Getters

    /**
     * Returns an {@link Optional} containing the value of the field at (rowId, id), or {@link Optional#empty()}
     * if no value is set. Never returns {@code null}.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @return An {@link Optional} wrapping the field value.
     */
    @Override
    public Optional<Object> getOptVal(final String rowId, final Identifier id) {
        return getOptVal(rowId, id.getIdentifier());
    }

    /**
     * Returns an {@link Optional} containing the value of the field identified by its raw string key within rowId,
     * or {@link Optional#empty()} if no value is set. Never returns {@code null}.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param key   The raw string key of the field (equivalent to {@code id.getIdentifier()}).
     * @return An {@link Optional} wrapping the field value.
     */
    @Override
    public Optional<Object> getOptVal(final String rowId, final String key) {
        final var opt = form.getValue(rowId, key);
        if (opt.isPresent() && opt.get() instanceof Table) {
            throw new FormsCoreException("cannot access table element directly!");
        }
        return opt;
    }

    /**
     * Returns an {@link Optional} containing the value of the field at (rowId, id) cast to the given type,
     * or {@link Optional#empty()} if no value is set. Never returns {@code null}.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @param clz   The expected type of the field value.
     * @return An {@link Optional} wrapping the typed field value.
     */
    @Override
    public <T> Optional<T> getOptVal(final String rowId, final Identifier id, final Class<T> clz) {
        final var opt = form.getValue(rowId, id.getIdentifier(), clz);
        if (opt.isPresent() && opt.get() instanceof Table) {
            throw new FormsCoreException("cannot access table element directly!");
        }
        return opt;
    }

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
    @Override
    public <T> Optional<T> getOptVal(String rowId, Identifier prefixId, Identifier id, final Class<T> clz) {
        return getOptVal(rowId, mixinMap.get(prefixId).get(id), clz);
    }

    /**
     * Returns an {@link Optional} containing the value of the mixin-scoped field at (rowId, prefixId, id),
     * or {@link Optional#empty()} if no value is set. Never returns {@code null}.
     *
     * @param rowId    The runtime identifier of the row containing the field.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @return An {@link Optional} wrapping the field value.
     */
    @Override
    public Optional<Object> getOptVal(String rowId, Identifier prefixId, Identifier id) {
        return getOptVal(rowId, mixinMap.get(prefixId).get(id));
    }

    /**
     * Returns the value of the field at (rowId, id), or {@code null} if no value is set.
     * Prefer {@link #getOptVal(String, Identifier)} for null-safe access.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @return The field value, or {@code null} if absent.
     */
    @Override
    public Object getValue(final String rowId, final Identifier id) {
        var opt = getOptVal(rowId, id.getIdentifier());
        return opt.orElse(null);
    }

    /**
     * Returns the value of the field identified by its raw string key within rowId, or {@code null} if no value
     * is set. Prefer {@link #getOptVal(String, String)} for null-safe access.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param key   The raw string key of the field (equivalent to {@code id.getIdentifier()}).
     * @return The field value, or {@code null} if absent.
     */
    @Override
    public Object getValue(final String rowId, final String key) {
        final var opt = getOptVal(rowId, key);
        return opt.orElse(null);
    }

    /**
     * Returns the value of the field at (rowId, id) cast to the given type, or {@code null} if no value is set.
     * Prefer {@link #getOptVal(String, Identifier, Class)} for null-safe access.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @param clz   The expected type of the field value.
     * @return The typed field value, or {@code null} if absent.
     */
    @Override
    public <T> T getValue(final String rowId, final Identifier id, final Class<T> clz) {
        final var opt = getOptVal(rowId, id, clz);
        return opt.orElse(null);
    }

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
    @Override
    public <T> T getValue(final String rowId, final Identifier prefixId, final Identifier id, final Class<T> clz) {
        return getValue(rowId, mixinMap.get(prefixId).get(id), clz);
    }

    /**
     * Returns the value of the mixin-scoped field at (rowId, prefixId, id), or {@code null} if no value is set.
     * Prefer {@link #getOptVal(String, Identifier, Identifier)} for null-safe access.
     *
     * @param rowId    The runtime identifier of the row containing the field.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @return The field value, or {@code null} if absent.
     */
    @Override
    public Object getValue(final String rowId, final Identifier prefixId, final Identifier id) {
        return getValue(rowId, mixinMap.get(prefixId).get(id));
    }

    /**
     * Returns an {@link Optional} containing the value of the field identified by id in the root row,
     * or {@link Optional#empty()} if no value is set. Never returns {@code null}.
     *
     * @param id The identifier of the field.
     * @return An {@link Optional} wrapping the field value.
     */
    @Override
    public Optional<Object> getOptVal(Identifier id) {
        return getOptVal(ElementRow.ROOT, id);
    }

    /**
     * Returns an {@link Optional} containing the value of the field identified by id in the root row cast to the
     * given type, or {@link Optional#empty()} if no value is set. Never returns {@code null}.
     *
     * @param id  The identifier of the field.
     * @param clz The expected type of the field value.
     * @return An {@link Optional} wrapping the typed field value.
     */
    @Override
    public <T> Optional<T> getOptVal(Identifier id, final Class<T> clz) {
        return getOptVal(ElementRow.ROOT, id, clz);
    }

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
    @Override
    public <T> Optional<T> getOptVal(Identifier prefixId, Identifier id, final Class<T> clz) {
        return getOptVal(ElementRow.ROOT, prefixId, id, clz);
    }

    /**
     * Returns an {@link Optional} containing the value of the mixin-scoped field identified by prefixId and id
     * in the root row, or {@link Optional#empty()} if no value is set. Never returns {@code null}.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @return An {@link Optional} wrapping the field value.
     */
    @Override
    public Optional<Object> getOptVal(Identifier prefixId, Identifier id) {
        return getOptVal(ElementRow.ROOT, prefixId, id);
    }

    /**
     * Returns the value of the field identified by id in the root row, or {@code null} if no value is set.
     * Prefer {@link #getOptVal(Identifier)} for null-safe access.
     *
     * @param id The identifier of the field.
     * @return The field value, or {@code null} if absent.
     */
    @Override
    public Object getValue(Identifier id) {
        return getValue(ElementRow.ROOT, id);
    }

    /**
     * Returns the value of the mixin-scoped field identified by prefixId and id in the root row,
     * or {@code null} if no value is set. Prefer {@link #getOptVal(Identifier, Identifier)} for null-safe access.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @return The field value, or {@code null} if absent.
     */
    @Override
    public Object getValue(Identifier prefixId, Identifier id) {
        return getValue(ElementRow.ROOT, prefixId, id);
    }

    /**
     * Returns the value of the field identified by id in the root row cast to the given type,
     * or {@code null} if no value is set. Prefer {@link #getOptVal(Identifier, Class)} for null-safe access.
     *
     * @param id  The identifier of the field.
     * @param clz The expected type of the field value.
     * @return The typed field value, or {@code null} if absent.
     */
    @Override
    public <T> T getValue(Identifier id, final Class<T> clz) {
        return getValue(ElementRow.ROOT, id, clz);
    }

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
    @Override
    public <T> T getValue(Identifier prefixId, Identifier id, final Class<T> clz) {
        return getValue(ElementRow.ROOT, prefixId, id, clz);
    }

    //-----------------------------------------------------------------------------------------------------------------
    // Value Setters

    /**
     * Sets the value of the field at (rowId, id).
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @param value The value to set.
     */
    @Override
    public void setValue(String rowId, Identifier id, Object value) {
        form.setValue(rowId, id.getIdentifier(), value);
    }

    /**
     * Sets the value of the mixin-scoped field at (rowId, prefixId, id).
     *
     * @param rowId    The runtime identifier of the row containing the field.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param value    The value to set.
     */
    @Override
    public void setValue(String rowId, Identifier prefixId, Identifier id, Object value) {
        form.setValue(rowId, mixinMap.get(prefixId).get(id).getIdentifier(), value);
    }

    /**
     * Sets the value of the field identified by id in the root row.
     *
     * @param id    The identifier of the field.
     * @param value The value to set.
     */
    @Override
    public void setValue(Identifier id, Object value) {
        form.setValue(ElementRow.ROOT, id.getIdentifier(), value);
    }

    /**
     * Sets the value of the mixin-scoped field identified by prefixId and id in the root row.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param value    The value to set.
     */
    @Override
    public void setValue(Identifier prefixId, Identifier id, Object value) {
        form.setValue(ElementRow.ROOT, mixinMap.get(prefixId).get(id).getIdentifier(), value);
    }

    //-----------------------------------------------------------------------------------------------------------------
    // Visual attributes

    /**
     * Returns whether the field identified by its raw string key within rowId is currently required.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param key   The raw string key of the field (equivalent to {@code id.getIdentifier()}).
     * @return {@code true} if the field is required, {@code false} otherwise.
     */
    @Override
    public boolean isRequired(final String rowId, final String key) {
        var opt = form.getRequired(rowId, key);
        return opt != null && opt.isPresent() && opt.get();
    }

    /**
     * Returns whether the field at (rowId, id) is currently required.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @return {@code true} if the field is required, {@code false} otherwise.
     */
    @Override
    public boolean isRequired(final String rowId, final Identifier id) {
        return isRequired(rowId, id.getIdentifier());
    }

    /**
     * Returns whether the field identified by id in the root row is currently required.
     *
     * @param id The identifier of the field.
     * @return {@code true} if the field is required, {@code false} otherwise.
     */
    @Override
    public boolean isRequired(Identifier id) {
        return isRequired(ElementRow.ROOT, id.getIdentifier());
    }

    /**
     * Returns whether the mixin-scoped field identified by prefixId and id in the root row is currently required.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @return {@code true} if the field is required, {@code false} otherwise.
     */
    @Override
    public boolean isRequired(Identifier prefixId, Identifier id) {
        return isRequired(ElementRow.ROOT, mixinMap.get(prefixId).get(id));
    }

    /**
     * Returns whether the mixin-scoped field at (rowId, prefixId, id) is currently required.
     *
     * @param rowId    The runtime identifier of the row containing the field.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @return {@code true} if the field is required, {@code false} otherwise.
     */
    @Override
    public boolean isRequired(String rowId, Identifier prefixId, Identifier id) {
        return isRequired(rowId, mixinMap.get(prefixId).get(id));
    }

    /**
     * Sets the required state of the field at (rowId, id), overriding the expression-evaluated default.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @param value {@code true} to mark the field as required, {@code false} to mark it as optional.
     */
    @Override
    public void setRequired(String rowId, Identifier id, boolean value) {
        form.setRequired(rowId, id.getIdentifier(), value);
    }

    /**
     * Sets the required state of the mixin-scoped field at (rowId, prefixId, id),
     * overriding the expression-evaluated default.
     *
     * @param rowId    The runtime identifier of the row containing the field.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param value    {@code true} to mark the field as required, {@code false} to mark it as optional.
     */
    @Override
    public void setRequired(String rowId, Identifier prefixId, Identifier id, boolean value) {
        setRequired(rowId, mixinMap.get(prefixId).get(id), value);
    }

    /**
     * Sets the required state of the field identified by id in the root row,
     * overriding the expression-evaluated default.
     *
     * @param id    The identifier of the field.
     * @param value {@code true} to mark the field as required, {@code false} to mark it as optional.
     */
    @Override
    public void setRequired(Identifier id, boolean value) {
        setRequired(ElementRow.ROOT, id, value);
    }

    /**
     * Sets the required state of the mixin-scoped field identified by prefixId and id in the root row,
     * overriding the expression-evaluated default.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param value    {@code true} to mark the field as required, {@code false} to mark it as optional.
     */
    @Override
    public void setRequired(Identifier prefixId, Identifier id, boolean value) {
        setRequired(ElementRow.ROOT, mixinMap.get(prefixId).get(id), value);
    }

    /**
     * Returns whether the field at (rowId, id) is currently visible.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @return {@code true} if the field is visible, {@code false} otherwise.
     */
    @Override
    public boolean isVisible(String rowId, Identifier id) {
        var opt = form.getVisible(rowId, id.getIdentifier());
        return opt != null && opt.isPresent() && opt.get();
    }

    /**
     * Returns whether the mixin-scoped field at (rowId, prefixId, id) is currently visible.
     *
     * @param rowId    The runtime identifier of the row containing the field.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @return {@code true} if the field is visible, {@code false} otherwise.
     */
    @Override
    public boolean isVisible(String rowId, Identifier prefixId, Identifier id) {
        return isVisible(rowId, mixinMap.get(prefixId).get(id));
    }

    /**
     * Returns whether the field identified by id in the root row is currently visible.
     *
     * @param id The identifier of the field.
     * @return {@code true} if the field is visible, {@code false} otherwise.
     */
    @Override
    public boolean isVisible(Identifier id) {
        return isVisible(ElementRow.ROOT, id);
    }

    /**
     * Returns whether the mixin-scoped field identified by prefixId and id in the root row is currently visible.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @return {@code true} if the field is visible, {@code false} otherwise.
     */
    @Override
    public boolean isVisible(Identifier prefixId, Identifier id) {
        return isVisible(ElementRow.ROOT, mixinMap.get(prefixId).get(id));
    }

    /**
     * Sets the visibility of the field at (rowId, id), overriding the expression-evaluated default.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @param value {@code true} to show the field, {@code false} to hide it.
     */
    @Override
    public void setVisible(final Context<? extends AccessClass> ctx, String rowId, Identifier id, boolean value) {
        setVisible(ctx, rowId, id.getIdentifier(), value);
    }

    /**
     * Sets the visible attribute for a field by its raw string key.
     *
     * @param rowId the row identifier
     * @param key   the field key
     * @param value true if visible, false otherwise
     */
    void setVisible(final Context<? extends AccessClass> ctx, String rowId, String key, boolean value) {
        form.setVisible(ctx, rowId, key, value);
    }

    /**
     * Sets the visibility of the mixin-scoped field at (rowId, prefixId, id),
     * overriding the expression-evaluated default.
     *
     * @param rowId    The runtime identifier of the row containing the field.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param value    {@code true} to show the field, {@code false} to hide it.
     */
    @Override
    public void setVisible(final Context<? extends AccessClass> ctx, String rowId, Identifier prefixId, Identifier id, boolean value) {
        setVisible(ctx, rowId, mixinMap.get(prefixId).get(id), value);
    }

    /**
     * Sets the visibility of the mixin-scoped field identified by prefixId and id in the root row,
     * overriding the expression-evaluated default.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param value    {@code true} to show the field, {@code false} to hide it.
     */
    @Override
    public void setVisible(final Context<? extends AccessClass> ctx, Identifier prefixId, Identifier id, boolean value) {
        setVisible(ctx, ElementRow.ROOT, mixinMap.get(prefixId).get(id), value);
    }

    /**
     * Sets the visibility of the field identified by id in the root row,
     * overriding the expression-evaluated default.
     *
     * @param id    The identifier of the field.
     * @param value {@code true} to show the field, {@code false} to hide it.
     */
    @Override
    public void setVisible(final Context<? extends AccessClass> ctx, Identifier id, boolean value) {
        setVisible(ctx, ElementRow.ROOT, id, value);
    }

    /**
     * Sets the visibility of the field at (rowId, id) and cascades the change to all descendant elements,
     * overriding the expression-evaluated default for each.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @param value {@code true} to show the field and its descendants, {@code false} to hide them.
     */
    @Override
    public void setVisibleCascading(final Context<? extends AccessClass> ctx, final String rowId, final Identifier id, final boolean value) {
        setVisibleCascading(ctx, rowId, id.getIdentifier(), value);
    }

    /**
     * Sets the visibility of the field identified by id in the root row and cascades the change to all
     * descendant elements, overriding the expression-evaluated default for each.
     *
     * @param id    The identifier of the field.
     * @param value {@code true} to show the field and its descendants, {@code false} to hide them.
     */
    @Override
    public void setVisibleCascading(final Context<? extends AccessClass> ctx, final Identifier id, final boolean value) {
        setVisibleCascading(ctx, ElementRow.ROOT, id, value);
    }

    /**
     * Sets the visibility of the mixin-scoped field at (rowId, prefixId, id) and cascades the change to all
     * descendant elements, overriding the expression-evaluated default for each.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param rowId    The runtime identifier of the row containing the field.
     * @param id       The mixin-scoped identifier of the field.
     * @param value    {@code true} to show the field and its descendants, {@code false} to hide them.
     */
    @Override
    public void setVisibleCascading(final Context<? extends AccessClass> ctx, Identifier prefixId, String rowId, Identifier id, boolean value) {
        setVisibleCascading(ctx, rowId, mixinMap.get(prefixId).get(id), value);
    }

    /**
     * Sets the visibility of the mixin-scoped field identified by prefixId and id in the root row and cascades
     * the change to all descendant elements, overriding the expression-evaluated default for each.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param value    {@code true} to show the field and its descendants, {@code false} to hide them.
     */
    @Override
    public void setVisibleCascading(final Context<? extends AccessClass> ctx, Identifier prefixId, Identifier id, boolean value) {
        setVisibleCascading(ctx, ElementRow.ROOT, mixinMap.get(prefixId).get(id), value);
    }

    /**
     * Sets the visible attribute for a field by its raw string key and cascades recursively to all children.
     *
     * @param rowId the row identifier
     * @param key   the field key
     * @param value true if visible, false otherwise
     */
    void setVisibleCascading(final Context<? extends AccessClass> ctx, final String rowId, final String key, final boolean value) {
        setVisible(ctx, rowId, key, value);
        final var ed = form.getSd().findElementByKey(key);
        ed.getChildren().forEach(it -> it.forEach(
                e -> setVisibleCascading(ctx, rowId, e.getKey(), value)));
    }

    /**
     * Returns whether the field at (rowId, id) is currently editable.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @return {@code true} if the field is editable, {@code false} otherwise.
     */
    @Override
    public boolean isEditable(String rowId, Identifier id) {
        var opt = form.getEditable(rowId, id.getIdentifier());
        return opt != null && opt.isPresent() && opt.get();
    }

    /**
     * Returns whether the mixin-scoped field at (rowId, prefixId, id) is currently editable.
     *
     * @param rowId    The runtime identifier of the row containing the field.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @return {@code true} if the field is editable, {@code false} otherwise.
     */
    @Override
    public boolean isEditable(String rowId, Identifier prefixId, Identifier id) {
        return isEditable(rowId, mixinMap.get(prefixId).get(id));
    }

    /**
     * Returns whether the field identified by id in the root row is currently editable.
     *
     * @param id The identifier of the field.
     * @return {@code true} if the field is editable, {@code false} otherwise.
     */
    @Override
    public boolean isEditable(Identifier id) {
        return isEditable(ElementRow.ROOT, id);
    }

    /**
     * Returns whether the mixin-scoped field identified by prefixId and id in the root row is currently editable.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @return {@code true} if the field is editable, {@code false} otherwise.
     */
    @Override
    public boolean isEditable(Identifier prefixId, Identifier id) {
        return isEditable(ElementRow.ROOT, mixinMap.get(prefixId).get(id));
    }

    /**
     * Sets the editable state of the mixin-scoped field identified by prefixId and id in the root row,
     * overriding the expression-evaluated default.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param value    {@code true} to make the field editable, {@code false} to make it read-only.
     */
    @Override
    public void setEditable(Identifier prefixId, Identifier id, boolean value) {
        setEditable(ElementRow.ROOT, mixinMap.get(prefixId).get(id), value);
    }

    /**
     * Sets the editable state of the field identified by id in the root row,
     * overriding the expression-evaluated default.
     *
     * @param id    The identifier of the field.
     * @param value {@code true} to make the field editable, {@code false} to make it read-only.
     */
    @Override
    public void setEditable(Identifier id, boolean value) {
        setEditable(ElementRow.ROOT, id, value);
    }

    /**
     * Sets the editable state of the field at (rowId, id), overriding the expression-evaluated default.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @param value {@code true} to make the field editable, {@code false} to make it read-only.
     */
    @Override
    public void setEditable(String rowId, Identifier id, boolean value) {
        form.setEditable(rowId, id.getIdentifier(), value);
    }

    /**
     * Sets the editable state of the mixin-scoped field at (rowId, prefixId, id),
     * overriding the expression-evaluated default.
     *
     * @param rowId    The runtime identifier of the row containing the field.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param value    {@code true} to make the field editable, {@code false} to make it read-only.
     */
    @Override
    public void setEditable(String rowId, Identifier prefixId, Identifier id, boolean value) {
        setEditable(rowId, mixinMap.get(prefixId).get(id), value);
    }

    //-----------------------------------------------------------------------------------------------------------------
    // Message handling

    /**
     * Returns the message currently set on the field at (rowId, id), or {@link Optional#empty()} if none is set.
     *
     * @param rowId The runtime identifier of the row containing the field.
     * @param id    The identifier of the field.
     * @return An {@link Optional} wrapping the field's message.
     */
    @Override
    public Optional<Message> getMessage(String rowId, Identifier id) {
        return form.getMessage(rowId, id.getIdentifier());
    }

    /**
     * Returns the message currently set on the field identified by id in the root row,
     * or {@link Optional#empty()} if none is set.
     *
     * @param id The identifier of the field.
     * @return An {@link Optional} wrapping the field's message.
     */
    @Override
    public Optional<Message> getMessage(Identifier id) {
        return getMessage(ElementRow.ROOT, id);
    }

    /**
     * Returns the message currently set on the mixin-scoped field at (rowId, prefixId, id),
     * or {@link Optional#empty()} if none is set.
     *
     * @param rowId    The runtime identifier of the row containing the field.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @return An {@link Optional} wrapping the field's message.
     */
    @Override
    public Optional<Message> getMessage(String rowId, Identifier prefixId, Identifier id) {
        return getMessage(rowId, mixinMap.get(prefixId).get(id));
    }

    /**
     * Returns the message currently set on the mixin-scoped field identified by prefixId and id in the root row,
     * or {@link Optional#empty()} if none is set.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @return An {@link Optional} wrapping the field's message.
     */
    @Override
    public Optional<Message> getMessage(Identifier prefixId, Identifier id) {
        return getMessage(ElementRow.ROOT, prefixId, id);
    }

    /**
     * Attaches a message to the field identified by its raw string key within rowId.
     *
     * @param rowId   The runtime identifier of the row containing the field.
     * @param key     The raw string key of the field (equivalent to {@code id.getIdentifier()}).
     * @param message The message to attach.
     */
    @Override
    public void setMessage(String rowId, String key, Message message) {
        form.setMessage(rowId, key, message);
    }

    /**
     * Attaches a message to the field at (rowId, id).
     *
     * @param rowId   The runtime identifier of the row containing the field.
     * @param id      The identifier of the field.
     * @param message The message to attach.
     */
    @Override
    public void setMessage(String rowId, Identifier id, Message message) {
        setMessage(rowId, id.getIdentifier(), message);
    }

    /**
     * Attaches a message to the mixin-scoped field at (rowId, prefixId, id).
     *
     * @param rowId    The runtime identifier of the row containing the field.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param message  The message to attach.
     */
    @Override
    public void setMessage(String rowId, Identifier prefixId, Identifier id, Message message) {
        setMessage(rowId, mixinMap.get(prefixId).get(id), message);
    }

    /**
     * Attaches a message to the mixin-scoped field identified by prefixId and id in the root row.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the field.
     * @param message  The message to attach.
     */
    @Override
    public void setMessage(Identifier prefixId, Identifier id, Message message) {
        setMessage(ElementRow.ROOT, prefixId, id, message);
    }

    /**
     * Attaches a message to the field identified by id in the root row.
     *
     * @param id      The identifier of the field.
     * @param message The message to attach.
     */
    @Override
    public void setMessage(Identifier id, Message message) {
        setMessage(ElementRow.ROOT, id, message);
    }

    /**
     * Clears all messages for the given rowId and id.
     *
     * @param rowId The row identifier.
     * @param id    The field identifier.
     */
    @Override
    public void clearMessage(String rowId, Identifier id) {
        form.clearMessage(rowId, id.getIdentifier());
    }

    /**
     * Clears the message on the field identified by its raw string key within rowId.
     *
     * @param rowId The row identifier.
     * @param key   The raw string key of the field whose message should be cleared.
     */
    @Override
    public void clearMessage(String rowId, String key) {
        form.clearMessage(rowId, key);
    }

    /**
     * Clears all messages for the given rowId, prefixId, and id.
     *
     * @param rowId    The row identifier.
     * @param prefixId The prefix identifier.
     * @param id       The field identifier.
     */
    @Override
    public void clearMessage(String rowId, Identifier prefixId, Identifier id) {
        clearMessage(rowId, mixinMap.get(prefixId).get(id));
    }

    /**
     * Clears all messages for the given prefixId and id.
     *
     * @param prefixId The prefix identifier.
     * @param id       The field identifier.
     */
    @Override
    public void clearMessage(Identifier prefixId, Identifier id) {
        clearMessage(ElementRow.ROOT, mixinMap.get(prefixId).get(id));
    }

    /**
     * Clears all messages for the given id.
     *
     * @param id The field identifier.
     */
    @Override
    public void clearMessage(Identifier id) {
        form.clearMessage(ElementRow.ROOT, id.getIdentifier());
    }

    /**
     * Clears all messages with the specified severities.
     *
     * @param minSeverity The minimum severity of the messages to clear. If none is specified,
     *                    all messages will be cleared.
     */
    @Override
    public void clearMessages(Severity minSeverity) {
        clearMessages(ElementRow.ROOT, minSeverity);
    }

    /**
     * Clears all messages for the given rowId with the specified severities.
     *
     * @param rowId       The row identifier.
     * @param minSeverity The minimum severity of the messages to clear. If none is specified,
     *                    all messages will be cleared.
     */
    @Override
    public void clearMessages(String rowId, Severity minSeverity) {
        final var result = FormUtils.findRowById(form, null, rowId);
        if (result != null && result.getLeft() != null) {
            final var row = result.getLeft();
            row.getElements().keySet().forEach(key -> clearMessages(row.getRowId(), key, minSeverity));
        }
    }

    /**
     * Clears all messages for the given rowId and id with the specified severities.
     *
     * @param rowId      The row identifier.
     * @param id         The field identifier.
     * @param minSeverity The minimum severity of the messages to clear. If none is specified,
     *                    all messages will be cleared.
     */
    @Override
    public void clearMessages(String rowId, Identifier id, Severity minSeverity) {
        clearMessages(rowId, id.getIdentifier(), minSeverity);
    }

    /**
     * Clears all messages for the given rowId, prefixId, and id with the specified severities.
     *
     * @param rowId      The row identifier.
     * @param key        The field key.
     * @param minSeverity The minimum severity of the messages to clear. If none is specified,
     *                    all messages will be cleared.
     */
    private void clearMessages(String rowId, String key, Severity minSeverity) {
        final var element = FormUtils.findElementByRowAndKey(form, rowId, key);
        if (element != null && element.getMessage() != null
                && (minSeverity == null || Severity.hasMinSeverity(element.getMessage(), minSeverity))) {
            form.clearMessage(rowId, element);
            if (element.getValue() instanceof Table) {
                for (var tableRowId : ((Table) element.getValue()).getRows()) {
                    clearMessages(tableRowId, minSeverity);
                }
            }
        }
    }

    /**
     * Clears all messages for the given rowId, prefixId, and id with the specified severities.
     *
     * @param rowId      The row identifier.
     * @param prefixId   The prefix identifier.
     * @param id         The field identifier.
     * @param minSeverity The minimum severity of the messages to clear. If none is specified,
     *                    all messages will be cleared.
     */
    @Override
    public void clearMessages(String rowId, Identifier prefixId, Identifier id, Severity minSeverity) {
        clearMessages(rowId, mixinMap.get(prefixId).get(id), minSeverity);
    }

    /**
     * Clears all messages for the given prefixId and id with the specified severities.
     *
     * @param id         The field identifier.
     * @param minSeverity The minimum severity of the messages to clear. If none is specified,
     *                    all messages will be cleared.
     */
    @Override
    public void clearMessages(Identifier id, Severity minSeverity) {
        clearMessages(ElementRow.ROOT, id, minSeverity);
    }

    /**
     * Clears all messages for the given prefixId and id with the specified severities.
     *
     * @param prefixId   The prefix identifier.
     * @param id         The field identifier.
     * @param minSeverity The minimum severity of the messages to clear. If none is specified,
     *                    all messages will be cleared.
     */
    @Override
    public void clearMessages(Identifier prefixId, Identifier id, Severity minSeverity) {
        clearMessages(ElementRow.ROOT, prefixId, id, minSeverity);
    }

    /**
     * Returns a collection of positions that have messages with a severity greater than or equal to the specified
     * minimum severity for the given rowId.
     *
     * @param rowId The row identifier.
     * @param minSeverity The minimum severity level to check for.
     */
    @Override
    public Collection<Position> getFieldsWithMessage(String rowId, Severity minSeverity) {
        final var coll = new ArrayList<Position>();
        final var row = FormUtils.findRowById(form, null, rowId);

        if (row != null && row.getLeft() != null) {
            iterateFindFieldsWithMessage(row.getLeft(), coll, minSeverity);
        }

        return coll;
    }

    /**
     * Recursively finds fields with messages of at least the given severity.
     *
     * @param row         the element row
     * @param coll        the collection to add positions to
     * @param minSeverity the minimum severity
     */
    private void iterateFindFieldsWithMessage(final ElementRow row, final Collection<Position> coll,
                                              final Severity minSeverity) {
        for (var element : row.getElements().values()) {
            if (element.getMessage() != null && Severity.hasMinSeverity(element.getMessage(), minSeverity)) {
                coll.add(new Position(row.getRowId(), element.getKey()));
            }
            if (element.getValue() instanceof Table) {
                for (var it : ((Table) element.getValue()).getData().values()) {
                    iterateFindFieldsWithMessage(it, coll, minSeverity);
                }
            }
        }
    }

    /**
     * Returns true if there are any messages with a severity greater than or equal to the specified minimum severity
     * for the given rowId.
     *
     * @param rowId The row identifier.
     * @param minSeverity The minimum severity level to check for.
     */
    @Override
    public boolean hasMessages(String rowId, Severity minSeverity) {
        final var row = FormUtils.findRowById(form, null, rowId);
        if (row != null) {
            return iterateHasMessages(row.getLeft(), minSeverity);
        }
        return false;
    }

    /**
     * Recursively checks for messages of at least the given severity.
     *
     * @param row         the element row
     * @param minSeverity the minimum severity
     * @return true if such messages exist, false otherwise
     */
    private boolean iterateHasMessages(final ElementRow row, final Severity minSeverity) {
        if (row != null) {
            for (var element : row.getElements().values()) {
                if (element.getMessage() != null && Severity.hasMinSeverity(element.getMessage(), minSeverity)) {
                    return true;
                }
                if (element.getValue() instanceof Table) {
                    for (var it : ((Table) element.getValue()).getData().values()) {
                        if (iterateHasMessages(it, minSeverity)) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    /**
     * Returns true if there are any messages with a severity greater than or equal to the specified minimum severity.
     *
     * @param minSeverity The minimum severity level to check for.
     */
    @Override
    public boolean hasMessages(Severity minSeverity) {
        return hasMessages(ElementRow.ROOT, minSeverity);
    }

    /**
     * Returns true if there are any messages with a severity of ERROR.
     */
    @Override
    public boolean hasErrors() {
        return hasMessages(Severity.Error);
    }

    /**
     * Returns true if there are any messages with a severity of WARNING or ERROR.
     */
    @Override
    public boolean hasWarningsOrErrors() {
        return hasMessages(Severity.Warning);
    }

    //-----------------------------------------------------------------------------------------------------------------

    /**
     * Iterates over each element in the data structure, applying the provided visitor to each element.
     *
     * @param visitor The visitor to apply to each element.
     * @param ctx     The context for the iteration, which may include access control information.
     */
    @Override
    public void forEach(ElementVisitor visitor, Context<? extends AccessClass> ctx) {
        form.forEach(form, visitor, ctx);
    }

    //-----------------------------------------------------------------------------------------------------------------
    // table handling

    /**
     * Adds a new row to the table with the specified identifier in the root row
     *
     * @param id  The identifier for the new row.
     * @param ctx The context for the operation, which may include access control information.
     * @return A string representing the result of the operation, such as a success message or an error description.
     */
    @Override
    public String addRow(final Identifier id, final Context<? extends AccessClass> ctx) {
        return addRow(ElementRow.ROOT, id, ctx);
    }

    /**
     * Adds a new row to the table with the specified identifier in the row identified by prefixId.
     *
     * @param prefixId The identifier of the parent row where the new row will be added.
     * @param id       The identifier for the new row.
     * @param ctx      The context for the operation, which may include access control information.
     * @return A string representing the result of the operation, such as a success message or an error description.
     */
    @Override
    public String addRow(final Identifier prefixId, final Identifier id, final Context<? extends AccessClass> ctx) {
        return addRow(ElementRow.ROOT, prefixId, id, ctx);
    }

    /**
     * Adds a new row to the table with the specified identifier in the row identified by rowId.
     *
     * @param rowId The identifier of the parent row where the new row will be added.
     * @param id    The identifier for the new row.
     * @param ctx   The context for the operation, which may include access control information.
     * @return A string representing the result of the operation, such as a success message or an error description.
     */
    @Override
    public String addRow(final String rowId, final Identifier id, final Context<? extends AccessClass> ctx) {
        final var row = FormUtils.addRow(form, rowId, id.getIdentifier(), ctx);
        return row == null ? null : row.getRowId();
    }

    /**
     * Adds a new row to the table with the specified identifier in the row identified by rowId and prefixId.
     *
     * @param rowId    The identifier of the parent row where the new row will be added.
     * @param prefixId The identifier of the parent row where the new row will be added.
     * @param id       The identifier for the new row.
     * @param ctx      The context for the operation, which may include access control information.
     * @return A string representing the result of the operation, such as a success message or an error description.
     */
    @Override
    public String addRow(final String rowId, final Identifier prefixId, final Identifier id, final Context<? extends AccessClass> ctx) {
        final var row = FormUtils.addRow(form, rowId, mixinMap.get(prefixId).get(id).getIdentifier(), ctx);
        return row == null ? null : row.getRowId();
    }

    /**
     * Deletes the row identified by rowId from the data structure.
     *
     * @param rowId The identifier of the row to be deleted.
     */
    @Override
    public void deleteRow(final String rowId) {
        FormUtils.deleteRow(form, rowId);
    }

    /**
     * Deletes all rows associated with the specified identifier in the root row.
     *
     * @param id The identifier of the table whose rows are to be deleted.
     */
    @Override
    public void deleteAll(final Identifier id) {
        this.deleteAll(ElementRow.ROOT, id);
    }

    /**
     * Deletes all rows from the mixin-scoped table identified by prefixId and id in the root row.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the table whose rows are to be deleted.
     */
    @Override
    public void deleteAll(final Identifier prefixId, final Identifier id) {
        deleteAll(mixinMap.get(prefixId).get(id));
    }

    /**
     * Deletes all rows associated with the table of the specified identifier.
     *
     * @param rowId The identifier of the row in which the table is located.
     * @param id    The identifier of the table whose rows are to be deleted.
     */
    @Override
    public void deleteAll(final String rowId, final Identifier id) {
        FormUtils.deleteAll(form, rowId, id.getIdentifier());
    }

    /**
     * Deletes all rows from the mixin-scoped table identified by prefixId and id within the given row.
     *
     * @param rowId    The identifier of the row in which the table is located.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the table whose rows are to be deleted.
     */
    @Override
    public void deleteAll(final String rowId, final Identifier prefixId, final Identifier id) {
        deleteAll(rowId, mixinMap.get(prefixId).get(id));
    }

    /**
     * Filters the rows associated with the specified identifier based on the provided predicate.
     *
     * @param id        The identifier of the rows to be filtered.
     * @param predicate The predicate used to filter the rows.
     */
    @Override
    public void filter(final Identifier id, final Predicate<String> predicate) {
        filter(ElementRow.ROOT, id, predicate);
    }

    /**
     * Filters the rows associated with the specified prefix identifier and identifier based on the provided predicate.
     *
     * @param prefixId  The prefix identifier of the rows to be filtered.
     * @param id        The identifier of the rows to be filtered.
     * @param predicate The predicate used to filter the rows.
     */
    @Override
    public void filter(final Identifier prefixId, final Identifier id, final Predicate<String> predicate) {
        filter(mixinMap.get(prefixId).get(id), predicate);
    }

    /**
     * Filters the rows associated with the specified row identifier and identifier based on the provided predicate.
     *
     * @param rowId     The row identifier of the rows to be filtered.
     * @param id        The identifier of the rows to be filtered.
     * @param predicate The predicate used to filter the rows.
     */
    @Override
    public void filter(final String rowId, final Identifier id, final Predicate<String> predicate) {
        FormUtils.filter(form, rowId, id.getIdentifier(), predicate);
    }

    /**
     * Filters the rows associated with the specified row identifier, prefix identifier, and identifier based on the provided predicate.
     *
     * @param rowId     The row identifier of the rows to be filtered.
     * @param prefixId  The prefix identifier of the rows to be filtered.
     * @param id        The identifier of the rows to be filtered.
     * @param predicate The predicate used to filter the rows.
     */
    @Override
    public void filter(final String rowId, final Identifier prefixId, final Identifier id, final Predicate<String> predicate) {
        filter(rowId, mixinMap.get(prefixId).get(id), predicate);
    }

    /**
     * Retrieves a list of row identifiers associated with the specified identifier.
     *
     * @param id The identifier of the rows to be retrieved.
     * @return A list of row identifiers.
     */
    @Override
    public List<String> getRows(final String rowId, final Identifier id) {
        return FormUtils.getRows(form, rowId, id.getIdentifier());
    }

    /**
     * Retrieves a list of row identifiers associated with the specified row identifier, prefix identifier, and identifier.
     *
     * @param rowId    The row identifier of the rows to be retrieved.
     * @param prefixId The prefix identifier of the rows to be retrieved.
     * @param id       The identifier of the rows to be retrieved.
     * @return A list of row identifiers.
     */
    @Override
    public List<String> getRows(final String rowId, final Identifier prefixId, final Identifier id) {
        return getRows(rowId, mixinMap.get(prefixId).get(id));
    }

    /**
     * Retrieves a list of row identifiers associated with the specified identifier.
     *
     * @param id The identifier of the rows to be retrieved.
     * @return A list of row identifiers.
     */
    @Override
    public List<String> getRows(final Identifier id) {
        return FormUtils.getRows(form, ElementRow.ROOT, id.getIdentifier());
    }

    /**
     * Retrieves a list of row identifiers from the mixin-scoped table identified by prefixId and id in the root row.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the table whose row identifiers are to be retrieved.
     * @return A list of row identifiers.
     */
    @Override
    public List<String> getRows(final Identifier prefixId, final Identifier id) {
        return getRows(mixinMap.get(prefixId).get(id));
    }

    /**
     * Returns whether the row identified by rowId is currently selected in its parent table.
     *
     * @param rowId The runtime identifier of the row to check.
     * @return {@code true} if the row is selected, {@code false} otherwise.
     */
    @Override
    public boolean isSelected(final String rowId) {
        return FormUtils.isSelected(form, rowId);
    }

    /**
     * Sets the selection state of the row identified by rowId. For single-select tables, setting {@code true}
     * automatically clears the selection on all other rows in the same table.
     *
     * @param rowId The runtime identifier of the row whose selection state is to be set.
     * @param value {@code true} to select the row, {@code false} to deselect it.
     */
    @Override
    public void setSelected(final String rowId, final boolean value) {
        FormUtils.setSelected(form, rowId, value);
    }

    /**
     * Returns a list of runtime row identifiers that are currently selected within the table at (rowId, id).
     *
     * @param rowId The runtime identifier of the row containing the table.
     * @param id    The identifier of the table element.
     * @return A list of selected row identifiers.
     */
    @Override
    public List<String> getSelected(String rowId, Identifier id) {
        return FormUtils.getSelected(form, rowId, id.getIdentifier());
    }

    /**
     * Returns a list of runtime row identifiers that are currently selected within the mixin-scoped table
     * at (rowId, prefixId, id).
     *
     * @param rowId    The runtime identifier of the row containing the table.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the table element.
     * @return A list of selected row identifiers.
     */
    @Override
    public List<String> getSelected(String rowId, final Identifier prefixId, Identifier id) {
        return getSelected(rowId, mixinMap.get(prefixId).get(id));
    }

    /**
     * Returns a list of runtime row identifiers that are currently selected within the table identified by id
     * in the root row.
     *
     * @param id The identifier of the table element.
     * @return A list of selected row identifiers.
     */
    @Override
    public List<String> getSelected(Identifier id) {
        return FormUtils.getSelected(form, ElementRow.ROOT, id.getIdentifier());
    }

    /**
     * Returns a list of runtime row identifiers that are currently selected within the mixin-scoped table
     * identified by prefixId and id in the root row.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the table element.
     * @return A list of selected row identifiers.
     */
    @Override
    public List<String> getSelected(final Identifier prefixId, final Identifier id) {
        return getSelected(mixinMap.get(prefixId).get(id));
    }

    /**
     * Iterates over each row in the table at (rowId, id), applying the provided visitor to each row.
     *
     * @param rowId   The runtime identifier of the row containing the table.
     * @param id      The identifier of the table element.
     * @param visitor The visitor to apply to each row.
     * @param ctx     The context for the iteration, which may include access control information.
     */
    @Override
    public void forEach(final String rowId, final Identifier id, RowVisitor visitor, Context<? extends AccessClass> ctx) {
        FormUtils.forEach(form, rowId, id.getIdentifier(), visitor, ctx);
    }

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
    @Override
    public void forEach(final String rowId, final Identifier prefixId, final Identifier id, RowVisitor visitor, Context<? extends AccessClass> ctx) {
        forEach(rowId, mixinMap.get(prefixId).get(id), visitor, ctx);
    }

    /**
     * Iterates over each row in the table identified by id in the root row, applying the provided visitor to each row.
     *
     * @param id      The identifier of the table element.
     * @param visitor The visitor to apply to each row.
     * @param ctx     The context for the iteration, which may include access control information.
     */
    @Override
    public void forEach(final Identifier id, RowVisitor visitor, Context<? extends AccessClass> ctx) {
        FormUtils.forEach(form, ElementRow.ROOT, id.getIdentifier(), visitor, ctx);
    }

    /**
     * Iterates over each row in the mixin-scoped table identified by prefixId and id in the root row,
     * applying the provided visitor to each row.
     *
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the table element.
     * @param visitor  The visitor to apply to each row.
     * @param ctx      The context for the iteration, which may include access control information.
     */
    @Override
    public void forEach(final Identifier prefixId, final Identifier id, RowVisitor visitor, Context<? extends AccessClass> ctx) {
        forEach(mixinMap.get(prefixId).get(id), visitor, ctx);
    }

    /**
     * Returns the zero-based start-index of the first visible row for the table at (rowId, id).
     * This is not a 1-based page number; it is the offset into the row list where the current page begins.
     *
     * @param rowId The runtime identifier of the row containing the table.
     * @param id    The identifier of the table element.
     * @return The zero-based start-index of the current page.
     */
    @Override
    public int getPage(final String rowId, final Identifier id) {
        final var element = FormUtils.findElementByRowAndKey(form, rowId, id.getIdentifier());
        if (element != null && element.getValue() instanceof Table table) {
            return table.getPos();
        }
        throw new FormsCoreException("Element not found or not a table: " + id.getIdentifier());
    }

    /**
     * Returns the zero-based start-index of the first visible row for the mixin-scoped table at (rowId, prefixId, id).
     * This is not a 1-based page number; it is the offset into the row list where the current page begins.
     *
     * @param rowId    The runtime identifier of the row containing the table.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the table element.
     * @return The zero-based start-index of the current page.
     */
    @Override
    public int getPage(final String rowId, final Identifier prefixId, final Identifier id) {
        return getPage(rowId, mixinMap.get(prefixId).get(id));
    }

    /**
     * Returns the number of rows displayed per page for the table at (rowId, id).
     *
     * @param rowId The runtime identifier of the row containing the table.
     * @param id    The identifier of the table element.
     * @return The number of rows per page.
     */
    @Override
    public int getPageSize(final String rowId, final Identifier id) {
        final var element = FormUtils.findElementByRowAndKey(form, rowId, id.getIdentifier());
        if (element != null && element.getValue() instanceof Table table) {
            return table.getPageSize();
        }
        throw new FormsCoreException("Element not found or not a table: " + id.getIdentifier());
    }

    /**
     * Returns the number of rows displayed per page for the mixin-scoped table at (rowId, prefixId, id).
     *
     * @param rowId    The runtime identifier of the row containing the table.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the table element.
     * @return The number of rows per page.
     */
    @Override
    public int getPageSize(final String rowId, final Identifier prefixId, final Identifier id) {
        return getPageSize(rowId, mixinMap.get(prefixId).get(id));
    }

    /**
     * Sets the zero-based start-index of the first visible row for the table at (rowId, id).
     *
     * @param rowId The runtime identifier of the row containing the table.
     * @param id    The identifier of the table element.
     * @param page  The zero-based start-index of the page to display.
     */
    @Override
    public void setPage(final String rowId, final Identifier id, final int page) {
        final var element = FormUtils.findElementByRowAndKey(form, rowId, id.getIdentifier());
        if (element != null && element.getValue() instanceof Table table) {
            table.setPos(page);
            form.getJournal().updateValue(element, rowId, table, true);
        } else {
            throw new FormsCoreException("Element not found or not a table: " + id.getIdentifier());
        }
    }

    /**
     * Sets the zero-based start-index of the first visible row for the mixin-scoped table at (rowId, prefixId, id).
     *
     * @param rowId    The runtime identifier of the row containing the table.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the table element.
     * @param page     The zero-based start-index of the page to display.
     */
    @Override
    public void setPage(final String rowId, final Identifier prefixId, final Identifier id, final int page) {
        setPage(rowId, mixinMap.get(prefixId).get(id), page);
    }

    /**
     * Sets the number of rows displayed per page for the table at (rowId, id).
     *
     * @param rowId    The runtime identifier of the row containing the table.
     * @param id       The identifier of the table element.
     * @param pageSize The number of rows per page.
     */
    @Override
    public void setPageSize(final String rowId, final Identifier id, final int pageSize) {
        final var element = FormUtils.findElementByRowAndKey(form, rowId, id.getIdentifier());
        if (element != null && element.getValue() instanceof Table table) {
            table.setPageSize(pageSize);
            form.getJournal().updateValue(element, rowId, table, true);
        } else {
            throw new FormsCoreException("Element not found or not a table: " + id.getIdentifier());
        }
    }

    /**
     * Sets the number of rows displayed per page for the mixin-scoped table at (rowId, prefixId, id).
     *
     * @param rowId    The runtime identifier of the row containing the table.
     * @param prefixId The mixin namespace identifier used to resolve the qualified field identifier.
     * @param id       The mixin-scoped identifier of the table element.
     * @param pageSize The number of rows per page.
     */
    @Override
    public void setPageSize(final String rowId, final Identifier prefixId, final Identifier id, final int pageSize) {
        setPageSize(rowId, mixinMap.get(prefixId).get(id), pageSize);
    }
}
