package sk.momosilabs.truckTrack.checklist.service.sendChecklistReminder

import sk.momosilabs.truckTrack.checklist.model.ChecklistReminderStage

interface SendChecklistReminderUseCase {

    fun send(stage: ChecklistReminderStage): Int
}
