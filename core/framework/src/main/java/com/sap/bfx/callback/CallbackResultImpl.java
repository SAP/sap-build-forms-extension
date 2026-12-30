package com.sap.bfx.callback;

import com.sap.bfx.callback.operation.FrontendOperation;
import com.sap.bfx.definition.Severity;
import lombok.*;

import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

/**
 * CallbackResult is a class that represents the result of a callback operation. It contains information about the
 * validation status, whether to stop processing, header and page titles, messages, and value helps.
 */
@Data
public class CallbackResultImpl implements CallbackResult {

    private boolean validate = false;
    private boolean stopProcessing = false;
    private String headerTitle;
    private String pageTitle;
    private Collection<Message> messages = new LinkedList<>();
    private Map<String, Map<String, String>> valueHelps = new HashMap<>();
    private FrontendOperation operation;
    private ContextImpl<? extends AccessClass> ctx;

    /**
     * Constructs a CallbackResult with the specified context.
     *
     * @param ctx the context associated with this callback result
     */
    public CallbackResultImpl(final ContextImpl<? extends AccessClass> ctx) {
        this.ctx = ctx;
    }

    /**
     * Adds a message to the messages collection. The message will be displayed in the UI with the specified style and
     * severity.
     *
     * @param style    the style of the message (e.g., Toast, Dialog)
     * @param severity the severity of the message (e.g., Info, Warning, Error)
     * @param key      the key for the message text (used for localization)
     * @param params   a map of parameters to be used in the message text
     */
    @Override
    public void addMessage(MessageStyle style, Severity severity, String key, Map<String, Object> params) {
        messages.add(new Message(style, severity, key, params));
    }

    /**
     * Adds a message to the messages collection. The message will be displayed in the UI with the specified style.
     *
     * @param style the style of the message (e.g., Toast, Dialog)
     * @param msg   the message object containing severity, key, and parameters
     */
    @Override
    public void addMessage(MessageStyle style, com.sap.bfx.definition.Message msg) {
        messages.add(new Message(style, msg.getSeverity(), msg.getKey(), msg.getParams()));
    }

    /**
     * Adds a text message to the messages collection. The message will be displayed in the UI with the specified style
     * and severity.
     *
     * @param style    the style of the message (e.g., Toast, Dialog)
     * @param severity the severity of the message (e.g., Info, Warning, Error)
     * @param text     the text content of the message
     */
    @Override
    public void addTextMessage(final MessageStyle style, final Severity severity, final String text) {
        final var params = new HashMap<String, Object>();
        params.put("text", text);

        messages.add(new Message(style, severity, "default.msg.text", params));
    }

    /**
     * Clears the messages collection, after calling this the message structre is empty and no vaalues will be
     * returned to the UI (only if added after this call).
     */
    @Override
    public void clearMessages() {
        messages.clear();
    }

    /**
     * Adds a value help to the valueHelpVersions map. The value help is identified by a key and contains a map of values.
     *
     * @param key    the key for the value help
     * @param values a map of values associated with the value help
     */
    @Override
    public void addValuehelp(String key, Map<String, String> values) {
        valueHelps.put(key, values);
    }

    /**
     * Finds a value help in the valueHelpVersions map based on the provided key.
     *
     * @param key the key for the value help to find
     * @return a map of values associated with the value help, or null if not found
     */
    @Override
    public Map<String, String> findValuehelp(String key) {
        return valueHelps.get(key);
    }

    /**
     * Checks if a value help exists in the valueHelpVersions map based on the provided key.
     *
     * @param key the key for the value help to check
     * @return true if the value help exists, false otherwise
     */
    @Override
    public boolean hasValuehelp(String key) {
        return valueHelps.containsKey(key);
    }

    /**
     * Deletes a value help from the valueHelpVersions map based on the provided key.
     *
     * @param key the key for the value help to delete
     */
    @Override
    public void deleteValuehelp(String key) {
        valueHelps.remove(key);
    }

    /**
     * Clears all value helps from the valueHelpVersions map, after calling this the value help structure is empty and no
     * values will be returned to the UI (only if added after this call).
     */
    @Override
    public void cleanValuehelps() {
        valueHelps.clear();
    }

    @Override
    public boolean isGlobalEdit() {
        return ctx.isGlobalEdit();
    }

    @Override
    public void setGlobalEdit(final boolean globalEdit) {
        ctx.setGlobalEdit(globalEdit);
    }

    /**
     * Gets the page title associated with this callback result.
     *
     * @return the page title
     */
    public String getPageTitle() {
        return pageTitle;
    }

    /**
     * Gets the header title associated with this callback result.
     *
     * @return the header title
     */
    public String getHeaderTitle() {
        return headerTitle;
    }
}
