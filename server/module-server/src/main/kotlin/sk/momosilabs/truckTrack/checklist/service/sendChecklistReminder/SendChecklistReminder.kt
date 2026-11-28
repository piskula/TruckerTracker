package sk.momosilabs.truckTrack.checklist.service.sendChecklistReminder

import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import sk.momosilabs.truckTrack.checklist.model.ChecklistPeriod
import sk.momosilabs.truckTrack.checklist.model.ChecklistReminderStage
import sk.momosilabs.truckTrack.checklist.service.ChecklistPersistence
import sk.momosilabs.truckTrack.checklist.service.ChecklistReminderDueEvent
import java.time.Clock
import java.time.OffsetDateTime

@Service
class SendChecklistReminder(
    private val checklistPersistence: ChecklistPersistence,
    private val eventPublisher: ApplicationEventPublisher,
    private val clock: Clock,
) : SendChecklistReminderUseCase {

    @Transactional(readOnly = true)
    override fun send(stage: ChecklistReminderStage): Int {
        val periodStartDate = ChecklistPeriod.startDateOf(OffsetDateTime.now(clock))
        val driverIds = checklistPersistence.findDriverIdsDueForReminder(periodStartDate)
        driverIds.forEach { driverId ->
            eventPublisher.publishEvent(ChecklistReminderDueEvent(accountId = driverId, stage = stage))
        }
        return driverIds.size
    }
}
