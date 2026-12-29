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
public interface CallbackResult {

    /**
     * Adds a message to the messages collection. The message will be displayed in the UI with the specified style and
     * severity.
     *
     * @param style    the style of the message (e.g., Toast, Dialog)
     * @param severity the severity of the message (e.g., Info, Warning, Error)
     * @param key      the key for the message text (used for localization)
     * @param params   a map of parameters to be used in the message text
     */
    void addMessage(MessageStyle style, Severity severity, String key, Map<String, Object> params);

    /**
     * Adds a message to the messages collection. The message will be displayed in the UI with the specified style.
     *
     * @param style the style of the message (e.g., Toast, Dialog)
     * @param msg   the message object containing severity, key, and parameters
     */
    void addMessage(MessageStyle style, com.sap.bfx.definition.Message msg);

    /**
     * Adds a text message to the messages collection. The message will be displayed in the UI with the specified style
     * and severity.
     *
     * @param style    the style of the message (e.g., Toast, Dialog)
     * @param severity the severity of the message (e.g., Info, Warning, Error)
     * @param text     the text content of the message
     */
    void addTextMessage(final MessageStyle style, final Severity severity, final String text);
    /**
     * Clears the messages collection, after calling this the message structre is empty and no vaalues will be
     * returned to the UI (only if added after this call).
     */
    void clearMessages();

    /**
     * Adds a value help to the valueHelpVersions map. The value help is identified by a key and contains a map of values.
     *
     * @param key    the key for the value help
     * @param values a map of values associated with the value help
     */
    void addValuehelp(String key, Map<String, String> values);

    /**
     * Finds a value help in the valueHelpVersions map based on the provided key.
     *
     * @param key the key for the value help to find
     * @return a map of values associated with the value help, or null if not found
     */
    Map<String, String> findValuehelp(String key);

    /**
     * Checks if a value help exists in the valueHelpVersions map based on the provided key.
     *
     * @param key the key for the value help to check
     * @return true if the value help exists, false otherwise
     */
    boolean hasValuehelp(String key);

    /**
     * Deletes a value help from the valueHelpVersions map based on the provided key.
     *
     * @param key the key for the value help to delete
     */
    void deleteValuehelp(String key);

    /**
     * Clears all value helps from the valueHelpVersions map, after calling this the value help structure is empty and no
     * values will be returned to the UI (only if added after this call).
     */
    void cleanValuehelps();

    /**
     * Checks if the current context is in global edit mode.
     *
     * @return true if in global edit mode, false otherwise
     */
    boolean isGlobalEdit();

    /**
     * Sets whether the current context is in global edit mode.
     *
     * @param globalEdit true to set global edit mode, false otherwise
     */
    void setGlobalEdit(boolean globalEdit);

    /**
     * Enum representing the style of a message. It can be either a Toast message or a Dialog message.
     */
    public enum MessageStyle {
        Toast,
        Dialog
    }

    /**
     * Message class represents a message with a specific style, severity, key, and parameters. It extends the
     * com.sap.bfx.definition.Message class.
     */
    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class Message extends com.sap.bfx.definition.Message {
        private MessageStyle style;

        /**
         * @param style
         * @param severity
         * @param key
         * @param params
         */
        public Message(MessageStyle style, Severity severity, String key, Map<String, Object> params) {
            super(severity, key, params);
            this.style = style;
        }
    }

    /**
     * Checks if the current context is in validation mode.
     *
     * @return true if in validation mode, false otherwise
     */
    boolean isValidate();

    /**
     * Sets the validation mode for the current context.
     *
     * @param validate true to enable validation mode, false to disable it
     */
    void setValidate(boolean validate);

    /**
     * Checks if the processing of the current context should be stopped.
     *
     * @return true if processing should be stopped, false otherwise
     */
    boolean isStopProcessing();

    /**
     * Sets whether the processing of the current context should be stopped.
     *
     * @param stopProcessing true to stop processing, false to continue
     */
    void setStopProcessing(boolean stopProcessing);

    /**
     * Sets the header title for the current context.
     *
     * @param headerTitle the header title to set
     */
    void setHeaderTitle(String headerTitle);

    /**
     * Sets the page title for the current context.
     *
     * @param pageTitle the page title to set
     */
    void setPageTitle(String pageTitle);

    /**
     * Gets the messages for the current context.
     *
     * @return a collection of messages
     */
    Collection<Message> getMessages();

    /**
     * Gets the value helps for the current context.
     *
     * @return a map of value helps
     */
    Map<String, Map<String, String>> getValueHelps();

    /**
     * Gets the frontend operation for the current context.
     *
     * @return the frontend operation
     */
    FrontendOperation getOperation();

    /**
     * Sets the frontend operation for the current context.
     *
     * @param operation the frontend operation to set
     */
    void setOperation(FrontendOperation operation);
}
