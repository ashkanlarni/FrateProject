package app.frate

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RulesTest {
    @Test
    fun authorSeesNothingUntilFiveRatings() {
        val view = present(post(), viewerId = "author", users(), ratings(4), emptyList())
        assertEquals(4, view.ratingCount)
        assertFalse(view.groupVisible)
        assertNull(view.axes.first().average)
    }

    @Test
    fun authorSeesAverageSpreadAtFive() {
        val framing = present(post(), viewerId = "author", users(), ratings(5), emptyList()).axes.first()
        assertEquals(4.0f, framing.average)
        assertEquals(3.0f, framing.low)
        assertEquals(5.0f, framing.high)
        assertNull(framing.mine)
    }

    @Test
    fun strangerStaysBlindAfterFive() {
        val view = present(post(), viewerId = "stranger", users(), ratings(5), emptyList())
        assertFalse(view.groupVisible)
        assertFalse(view.viewerHasRated)
        assertNull(view.axes.first().average)
        assertFalse(view.canNote)
    }

    @Test
    fun raterSeesTheGroupAndTheirOwnScore() {
        val view = present(post(), viewerId = "e", users(), ratings(5), notes())
        val framing = view.axes.first { it.key == "framing" }
        assertTrue(view.groupVisible)
        assertEquals(4.0f, framing.average)
        assertEquals(4.0f, framing.mine)
        assertTrue(view.canNote)
        assertEquals(1, view.comments.size)
        assertEquals("Lighting", view.comments.first().axisLabel)
    }

    @Test
    fun earlyRaterSeesOnlyTheirScore() {
        val view = present(post(), viewerId = "c", users(), ratings(3), notes())
        assertFalse(view.groupVisible)
        assertEquals(4.0f, view.axes.first().mine)
        assertNull(view.axes.first().average)
        assertTrue(view.canNote)
    }

    @Test
    fun laterRatingFromTheSamePersonReplacesTheEarlierOne() {
        val doubled = ratings(5) + ratings(5).map { it.copy(scores = it.scores.mapValues { 1f }) }
        val view = present(post(), viewerId = "e", users(), doubled, emptyList())
        assertEquals(5, view.ratingCount)
        assertEquals(1.0f, view.axes.first().mine)
    }

    @Test
    fun scoresMustMatchTheCategoryAndStayInRange() {
        val keys = Category.Photography.axes.associate { it.key to 3f }
        assertFails { normalizeScores(Category.Photography, keys - "story") }
        assertFails { normalizeScores(Category.Photography, keys + ("extra" to 1f)) }
        assertFails { normalizeScores(Category.Photography, keys + ("story" to 5.1f)) }
        assertFails { normalizeScores(Category.Photography, keys + ("story" to Float.NaN)) }
        val rounded = normalizeScores(Category.Photography, keys + ("story" to 3.44f))
        assertEquals(3.4f, rounded.getValue("story"))
    }

    @Test
    fun trendKeepsRevealedPostsInOrder() {
        val posts = listOf(
            samplePost("old", order = 1),
            samplePost("hidden", order = 2),
            samplePost("new", order = 3),
        )
        val ratings = flat("old", 5f, 5) + flat("hidden", 2f, 2) + flat("new", 3f, 5)
        val framing = buildTrend("author", posts, ratings).series.first { it.label == "Framing" }
        assertEquals(listOf(5.0f, 3.0f), framing.points)
    }

    private fun post() = samplePost("p", order = 1)

    private fun samplePost(id: String, order: Int) = Post(
        id = id,
        authorId = "author",
        caption = "Window.",
        category = Category.Photography,
        focusAxis = "lighting",
        artwork = Artwork.Study(0xFF000000, 0xFFFFFFFF, 0.5f, 0xFF888888),
        exif = null,
        revisionOf = null,
        promptId = null,
        createdLabel = "1 Dec",
        order = order,
    )

    private fun users() = listOf(
        User("author", "Mina"),
        User("a", "A"),
        User("b", "B"),
        User("c", "C"),
        User("d", "D"),
        User("e", "E"),
        User("note", "Noor"),
    ).associateBy { it.id }

    private fun ratings(count: Int): List<Rating> {
        val sheets = listOf(
            listOf(4f, 3f, 5f, 2f),
            listOf(5f, 3f, 4f, 2f),
            listOf(4f, 4f, 4f, 3f),
            listOf(3f, 2f, 5f, 4f),
            listOf(4f, 3f, 2f, 4f),
        )
        return sheets.take(count).mapIndexed { index, scores ->
            Rating(
                postId = "p",
                userId = ('a' + index).toString(),
                scores = Category.Photography.axes.mapIndexed { axis, item -> item.key to scores[axis] }.toMap(),
            )
        }
    }

    private fun notes() = listOf(Comment("c", "p", "note", "The shadow edge is doing the work.", "lighting"))

    private fun flat(postId: String, score: Float, count: Int): List<Rating> {
        return (1..count).map { index ->
            Rating(postId, "r$index", Category.Photography.axes.associate { it.key to score })
        }
    }
}
