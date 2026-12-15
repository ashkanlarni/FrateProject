package app.frate

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RepositoryTest {
    @Test
    fun feedIsYouAndPeopleYouFollow() {
        val repository = Fixture.repository()
        val authors = repository.feed().map { it.authorId }.toSet()
        assertEquals(setOf(Fixture.ME, Fixture.JULES, Fixture.NOOR), authors)
        repository.setFollowing(Fixture.ASH, true)
        assertTrue(repository.feed().any { it.authorId == Fixture.ASH })
        repository.setFollowing(Fixture.JULES, false)
        assertFalse(repository.feed().any { it.authorId == Fixture.JULES })
    }

    @Test
    fun youCannotFollowYourself() {
        val repository = Fixture.repository()
        repository.setFollowing(Fixture.ME, true)
        assertFalse(repository.profile(Fixture.ME).person.following)
    }

    @Test
    fun searchIsAPrefixAndSkipsYou() {
        val repository = Fixture.repository()
        assertTrue(repository.search("").isEmpty())
        assertTrue(repository.search("   ").isEmpty())
        assertEquals(listOf("Noor"), repository.search("no").map { it.name })
        assertTrue(repository.search("mina").isEmpty())
    }

    @Test
    fun ratingTwiceDoesNotDoubleTheCount() {
        val repository = Fixture.repository()
        val before = repository.post(Fixture.BLIND)
        assertFalse(before.groupVisible)
        assertFalse(before.canNote)
        repository.rate(Fixture.BLIND, sheet(Category.Art, 2f))
        repository.rate(Fixture.BLIND, sheet(Category.Art, 4.5f))
        val after = repository.post(Fixture.BLIND)
        assertEquals(before.ratingCount + 1, after.ratingCount)
        assertEquals(4.5f, after.axes.first().mine)
        assertTrue(after.groupVisible)
        assertTrue(after.canNote)
    }

    @Test
    fun aThinPostStaysClosedAfterYouRate() {
        val repository = Fixture.repository()
        repository.rate(Fixture.THIN, sheet(Category.Design, 1f))
        val view = repository.post(Fixture.THIN)
        assertEquals(1f, view.axes.first().mine)
        assertNull(view.axes.first().average)
        assertFalse(view.groupVisible)
    }

    @Test
    fun authorsDoNotRateThemselves() {
        val repository = Fixture.repository()
        assertFails { repository.rate(Fixture.M1, sheet(Category.Photography, 5f)) }
    }

    @Test
    fun notesWaitUntilYouHaveRated() {
        val repository = Fixture.repository()
        assertFails { repository.comment(Fixture.BLIND, "Too soon", "mood") }
        repository.rate(Fixture.BLIND, sheet(Category.Art, 3f))
        repository.comment(Fixture.BLIND, "  The red is heavier than it looks.  ", "mood")
        val note = repository.post(Fixture.BLIND).comments.last()
        assertEquals("Mina", note.authorName)
        assertEquals("The red is heavier than it looks.", note.body)
        assertEquals("Mood", note.axisLabel)
        assertFails { repository.comment(Fixture.BLIND, "   ", null) }
        assertFails { repository.comment(Fixture.BLIND, "Nope", "framing") }
    }

    @Test
    fun revealedWorkShowsYourScoreBesideTheGroup() {
        val week = Fixture.repository().post(Fixture.WEEK)
        assertTrue(week.groupVisible)
        assertEquals("Lighting", week.focusAxisLabel)
        assertEquals("50mm · f/2 · 1/200 · ISO 400", week.exifLine)
        assertTrue(week.viewerHasRated)
        val lighting = week.axes.first { it.key == "lighting" }
        assertEquals(3.4f, lighting.mine)
        assertTrue(lighting.average != null && lighting.low != null && lighting.high != null)
    }

    @Test
    fun revisionsPointAtTheEarlierPost() {
        val repository = Fixture.repository()
        assertEquals(Fixture.OLD, repository.post(Fixture.NEW).revisionOf)
        assertTrue(repository.post(Fixture.OLD).groupVisible)
        assertTrue(repository.post(Fixture.NEW).groupVisible)
    }

    @Test
    fun publishingLandsInYourFeed() {
        val repository = Fixture.repository()
        val id = repository.publish(
            Draft(
                caption = "One more.",
                category = Category.Art,
                focusAxis = "mood",
                artwork = Artwork.Study(0xFF111111, 0xFFEEEEEE, 0.4f, 0xFF999999),
                exif = Exif("50mm", "", "", ""),
                inPrompt = true,
            ),
        )
        val view = repository.post(id)
        assertEquals(id, repository.feed().first().id)
        assertEquals("One more.", view.caption)
        assertEquals("Mood", view.focusAxisLabel)
        assertNull(view.exifLine)
        assertEquals(Fixture.PROMPT, view.promptId)
        assertTrue(view.mine)
    }

    @Test
    fun privateTrendUsesOnlyRevealedPosts() {
        val framing = Fixture.repository().skillTrend().series.first { it.label == "Framing" }
        assertEquals(listOf(5.0f, 3.0f), framing.points)
    }

    private fun sheet(category: Category, score: Float): Map<String, Float> {
        return category.axes.associate { it.key to score }
    }
}
