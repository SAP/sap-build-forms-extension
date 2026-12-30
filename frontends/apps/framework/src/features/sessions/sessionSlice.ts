import { PayloadAction, createSlice } from "@reduxjs/toolkit"

import { FrontendJournal, ElementProp, JournalService } from "./journal"
import { DataTypes, ElementInfo, Form, FormService } from "./forms"
import { SessionState } from "../states"
import { createSession, deleteRow, handleSessionResponse, triggerEvent } from "./sessionActions"
import { DownloadAttachmentInput, deleteAttachment, uploadAttachment } from "./attachmentActions"
import { Definition } from "./definitions"
import { getRouterBaseName } from "commons"

/**
 *
 */
interface UpdateValueInput {
    def: Definition
    rowId?: string
    selectedRowIds?: Array<string>
    value: DataTypes | undefined
    forced?: boolean
    prop?: ElementProp
}

/**
 *
 */
interface DeleteRowInput {
    rowId: string
    key: string
    deleteRowId: string
}

/**
 *
 */
const initialState: SessionState = {
    form: new Form("", {}),
    headerTitle: "...",
    journal: new FrontendJournal(),
    locale: "en",
    pageTitle: "...",
    vhs: {},
    ignore: true,
    dvhs: {},
    globalReadonly: false,
    shouldReset: false,
}

/**
 *
 */
export const sessionSlice = createSlice({
    name: "session",
    initialState,
    reducers: {
        update: (state, action: PayloadAction<UpdateValueInput>) => {
            const element = FormService.findElementByRowAndKey(
                action.payload.rowId,
                action.payload.def.key,
                state.form,
            )

            // console.log(
            //     `Update element for ${action.payload.key} on ${action.payload.rowId} is ${element}`,
            // )

            if (element) {
                // update journal and value
                switch (action.payload.prop) {
                    case ElementProp.Position:
                    case ElementProp.PageSize:
                    case ElementProp.SortField:
                    case ElementProp.SortOrder:
                    case ElementProp.Value:
                        JournalService.update(
                            state.journal,
                            action.payload.def,
                            element!,
                            action.payload.value,
                            action.payload.rowId,
                            action.payload.forced,
                            action.payload.prop,
                        )
                        state.form = new Form("", state.form.values)
                        break
                    case ElementProp.Selected:
                        JournalService.updateSelected(
                            state.journal,
                            action.payload.def,
                            element,
                            action.payload.selectedRowIds!,
                        )
                        break
                    case ElementProp.Visible:
                        JournalService.updateVisible(
                            state.journal,
                            action.payload.def,
                            element!,
                            action.payload.value as boolean,
                            action.payload.rowId,
                        )
                        state.form = new Form("", state.form.values)
                        break
                    case ElementProp.Message:
                        element.msg = action.payload.value as ElementInfo | undefined
                        state.form = new Form("", state.form.values)
                        break
                }
                // console.log(state.journal)
            }
        },
        downloadAttachment: (state, action: PayloadAction<DownloadAttachmentInput>) => {
            window.open(
                getRouterBaseName() +
                    `api/v1/attachments/${state.id}/${action.payload.key}/${action.payload.id}`,
            )
        },
        resetFlag: (state) => {
            state.shouldReset = false
            state.globalReadonly = false
        },
        setGlobalReadonly: (state, action: PayloadAction<boolean>) => {
            state.globalReadonly = action.payload
        },
    },
    extraReducers: (builder) => {
        builder.addCase(createSession.fulfilled, (state, action) =>
            handleSessionResponse(state, action, true),
        )
        // builder.addCase(createSession.rejected, (state, action) => {
        //     handleSessionError(state, action)
        // })
        builder.addCase(triggerEvent.fulfilled, (state, action) =>
            handleSessionResponse(state, action, false),
        )
        builder.addCase(uploadAttachment.fulfilled, (state, action) =>
            handleSessionResponse(state, action, false),
        )
        builder.addCase(deleteAttachment.fulfilled, (state, action) =>
            handleSessionResponse(state, action, false),
        )
        builder.addCase(deleteRow.fulfilled, (state, action) =>
            handleSessionResponse(state, action, false),
        )
    },
})

export const { update, downloadAttachment, resetFlag, setGlobalReadonly } = sessionSlice.actions
