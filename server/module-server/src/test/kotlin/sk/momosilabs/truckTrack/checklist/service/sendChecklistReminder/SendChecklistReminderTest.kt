package sk.momosilabs.truckTrack.checklist.service.sendChecklistReminder

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.context.ApplicationEventPublisher
import sk.momosilabs.truckTrack.checklist.model.ChecklistQuestionModel
import sk.momosilabs.truckTrack.checklist.model.ChecklistReminderStage
import sk.momosilabs.truckTrack.checklist.model.ChecklistResponseModel
import sk.momosilabs.truckTrack.checklist.service.ChecklistPersistence
import sk.momosilabs.truckTrack.checklist.service.ChecklistReminderDueEvent
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.UUID

class SendChecklistReminderTest {

    private val publishedEvents = mutableListOf<Any>()
    private val eventPublisher = ApplicationEventPublisher { publishedEvents += it }

    @Test
    fun `every driver without a response this week is published for sending after commit`() {
        val persistence = FakeChecklistPersistence(dueDriverIds = listOf(FIRST_DRIVER_ID, SECOND_DRIVER_ID))

        val reminded = SendChecklistReminder(persistence, eventPublisher, WEDNESDAY_MORNING).send(ChecklistReminderStage.TWO_DAYS_LEFT)

        assertThat(reminded).isEqualTo(2)
        assertThat(persistence.queries).containsExactly(LocalDate.of(2026, 11, 23))
        assertThat(publishedEvents).containsExactly(
            ChecklistReminderDueEvent(accountId = FIRST_DRIVER_ID, stage = ChecklistReminderStage.TWO_DAYS_LEFT),
            ChecklistReminderDueEvent(accountId = SECOND_DRIVER_ID, stage = ChecklistReminderStage.TWO_DAYS_LEFT),
        )
    }

    @Test
    fun `no due driver publishes nothing`() {
        val persistence = FakeChecklistPersistence(dueDriverIds = emptyList())

        val reminded = SendChecklistReminder(persistence, eventPublisher, WEDNESDAY_MORNING).send(ChecklistReminderStage.WEEK_START)

        assertThat(reminded).isZero()
        assertThat(publishedEvents).isEmpty()
    }

    private class FakeChecklistPersistence(private val dueDriverIds: List<UUID>) : ChecklistPersistence {
        val queries = mutableListOf<LocalDate>()

        override fun findDriverIdsDueForReminder(periodStartDate: LocalDate): List<UUID> =
            dueDriverIds.also { queries += periodStartDate }

        override fun findAllQuestions(): List<ChecklistQuestionModel> = throw UnsupportedOperationException()

        override fun lockAccount(accountId: UUID) = throw UnsupportedOperationException()

        override fun existsResponse(answeredById: UUID, periodStartDate: LocalDate): Boolean = throw UnsupportedOperationException()

        override fun findResponse(answeredById: UUID, periodStartDate: LocalDate): ChecklistResponseModel? = throw UnsupportedOperationException()

        override fun createResponse(model: ChecklistResponseModel): ChecklistResponseModel = throw UnsupportedOperationException()
    }

    private companion object {
        val FIRST_DRIVER_ID: UUID = UUID.fromString("11111111-1111-1111-1111-111111111111")
        val SECOND_DRIVER_ID: UUID = UUID.fromString("22222222-2222-2222-2222-222222222222")
        val WEDNESDAY_MORNING: Clock = Clock.fixed(Instant.parse("2026-11-25T07:00:00Z"), ZoneOffset.UTC)
    }
}
