package com.pixel.callreminderprototype

import com.pixel.callreminderprototype.domain.model.AutomationCategory
import com.pixel.callreminderprototype.domain.model.AutomationItem
import com.pixel.callreminderprototype.domain.model.AutomationType
import com.pixel.callreminderprototype.domain.model.RepeatMode
import com.pixel.callreminderprototype.domain.usecase.OccurrenceCalculator
import com.pixel.callreminderprototype.domain.usecase.RemindoValidation
import com.pixel.callreminderprototype.domain.usecase.SpokenMessageBuilder
import com.pixel.callreminderprototype.domain.usecase.ValidationResult
import com.pixel.callreminderprototype.feature.todo.MotivationQuotes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class ValidationUseCasesTest {

    @Test
    fun accountValidation_enforcesAllRules() {
        assertTrue(
            RemindoValidation.validateAccount("Arun", "9876543210", "arun@gmail.com", "Bengaluru") is ValidationResult.Valid
        )
        assertTrue(
            RemindoValidation.validateAccount("Ali", "9876543210", "ali@gmail.com", "Delhi") is ValidationResult.Invalid
        )
        assertTrue(
            RemindoValidation.validateAccount("VeryLongNameHere", "9876543210", "a@gmail.com", "Delhi") is ValidationResult.Invalid
        )
        assertTrue(
            RemindoValidation.validateAccount("Arjun", "12345", "a@gmail.com", "Delhi") is ValidationResult.Invalid
        )
        assertTrue(
            RemindoValidation.validateAccount("Arjun", "9876543210", "not-an-email", "Delhi") is ValidationResult.Invalid
        )
        assertTrue(
            RemindoValidation.validateAccount("Arjun", "9876543210", "a@gmail.com", "   ") is ValidationResult.Invalid
        )
    }

    @Test
    fun reminderValidation_requiresTitle4LettersDesc9LettersAndNextMinuteOrLater() {
        val now = 1_700_000_000_000L
        val validFuture = RemindoValidation.nextMinuteMillis(now) + 60_000L

        assertTrue(
            RemindoValidation.validateReminder("Call", "Speak to doctor now", validFuture, now) is ValidationResult.Valid
        )
        assertTrue(
            RemindoValidation.validateReminder("Hi", "Speak to doctor now", validFuture, now) is ValidationResult.Invalid
        )
        assertTrue(
            RemindoValidation.validateReminder("Meeting", "Short", validFuture, now) is ValidationResult.Invalid
        )
        assertTrue(
            RemindoValidation.validateReminder("Meeting", "Prepare project slides", now - 5_000L, now) is ValidationResult.Invalid
        )
    }

    @Test
    fun tabletMealOptions_dependOnMealHours() {
        assertEquals(listOf("Before Breakfast", "After Breakfast"), RemindoValidation.getTabletMealOptions(8))
        assertEquals(listOf("Before Lunch", "After Lunch"), RemindoValidation.getTabletMealOptions(13))
        assertEquals(listOf("Before Dinner", "After Dinner"), RemindoValidation.getTabletMealOptions(20))
        assertEquals(emptyList<String>(), RemindoValidation.getTabletMealOptions(16))

        val now = Calendar.getInstance().apply {
            set(2026, Calendar.MAY, 10, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        assertTrue(
            RemindoValidation.validateAutomationItem(
                category = AutomationCategory.TABLETS,
                title = "Dolo650",
                note = "",
                hour = 8,
                minute = 30,
                mealTiming = "After Breakfast",
                nowMillis = now
            ) is ValidationResult.Valid
        )

        assertTrue(
            RemindoValidation.validateAutomationItem(
                category = AutomationCategory.TABLETS,
                title = "Dolo650",
                note = "",
                hour = 8,
                minute = 30,
                mealTiming = "",
                nowMillis = now
            ) is ValidationResult.Invalid
        )
    }

    @Test
    fun extractFirstHttpUrl_handlesShareMessagesAndPunctuation() {
        val share = "Check out this product on Myntra! https://www.myntra.com/shoes/nike/12345/buy) amazing offer"
        assertEquals(
            "https://www.myntra.com/shoes/nike/12345/buy",
            RemindoValidation.extractFirstHttpUrl(share)
        )
        assertNull(RemindoValidation.extractFirstHttpUrl("No link in this text"))
    }

    @Test
    fun spokenMessageBuilder_generatesGreetingAndAutomationScripts() {
        val morning = SpokenMessageBuilder.buildAnnouncementText("Pay bills", "Pay electricity bill", "Kiran", hour24 = 9)
        assertEquals("Hello Kiran. Good morning! Pay electricity bill", morning)

        val tablet = AutomationItem(
            id = "t1",
            startAt = 1L,
            type = AutomationType.REMINDER,
            category = AutomationCategory.TABLETS,
            title = "Vitamin D",
            mealTiming = "After Breakfast",
            hour = 9,
            minute = 0
        )
        val spokenTablet = SpokenMessageBuilder.buildAutomationSpokenMessage(tablet)
        assertTrue(spokenTablet.contains("After Breakfast take Vitamin D do not forget"))

        val water = AutomationItem(
            id = "h1",
            startAt = 1L,
            type = AutomationType.REMINDER,
            category = AutomationCategory.HYDRATION,
            title = "250 mL",
            subtitle = "250 mL",
            hour = 11,
            minute = 0
        )
        assertTrue(SpokenMessageBuilder.buildAutomationSpokenMessage(water).contains("250 mL of water"))
    }

    @Test
    fun occurrenceCalculator_advancesRepeatingRemindersAndFormatsDays() {
        val start = 1_700_000_000_000L
        val advanced = OccurrenceCalculator.advanceOccurrence(start, RepeatMode.DAILY, start + 100_000L)
        assertTrue(advanced > start + 100_000L)
        assertEquals("Every day", OccurrenceCalculator.formatAutomationDaysLabel(emptyList()))
        assertEquals("Weekdays", OccurrenceCalculator.formatAutomationDaysLabel(listOf(1, 2, 3, 4, 5)))
        assertEquals("Weekends", OccurrenceCalculator.formatAutomationDaysLabel(listOf(0, 6)))
        assertEquals("Flipkart", OccurrenceCalculator.inferStoreName("https://www.flipkart.com/item/p/123"))
    }

    @Test
    fun motivationQuotes_has50QuotesAndNeverRepeatsImmediately() {
        assertEquals(50, MotivationQuotes.quotes.size)
        var prev = MotivationQuotes.pickNextQuoteIndex()
        repeat(20) {
            val next = MotivationQuotes.pickNextQuoteIndex(prev)
            assertNotEquals(prev, next)
            prev = next
        }
    }
}
