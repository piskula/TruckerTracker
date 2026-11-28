package sk.momosilabs.truckTrack.checklist.persistence.repository

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import sk.momosilabs.truckTrack.account.entity.AccountRole
import sk.momosilabs.truckTrack.checklist.entity.ChecklistResponseEntity
import java.time.LocalDate
import java.util.UUID

interface ChecklistResponseRepository : JpaRepository<ChecklistResponseEntity, Long> {

    fun existsByAnsweredByIdAndPeriodStartDate(answeredById: UUID, periodStartDate: LocalDate): Boolean

    fun findByAnsweredByIdAndPeriodStartDate(answeredById: UUID, periodStartDate: LocalDate): ChecklistResponseEntity?

    @Query(
        """
        select a.id from account a
        where exists (
            select 1 from account_role ar
            where ar.account = a and ar.role = :requiredRole
          )
          and not exists (
            select 1 from account_role ar
            where ar.account = a and ar.role = :excludedRole
          )
          and not exists (
            select 1 from checklist_response r
            where r.answeredBy = a and r.periodStartDate = :periodStartDate
          )
        order by a.id
        """
    )
    fun findAccountIdsWithoutResponse(
        requiredRole: AccountRole,
        excludedRole: AccountRole,
        periodStartDate: LocalDate,
    ): List<UUID>
}
