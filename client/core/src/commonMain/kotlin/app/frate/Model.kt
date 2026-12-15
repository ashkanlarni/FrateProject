package app.frate

data class User(val id: String, val name: String)

data class Axis(val key: String, val label: String)

enum class Category(val title: String, val axes: List<Axis>) {
    Photography(
        "Photography",
        listOf(
            Axis("framing", "Framing"),
            Axis("lighting", "Lighting"),
            Axis("color", "Color"),
            Axis("story", "Story"),
        ),
    ),
    Art(
        "Art",
        listOf(
            Axis("composition", "Composition"),
            Axis("technique", "Technique"),
            Axis("originality", "Originality"),
            Axis("mood", "Mood"),
        ),
    ),
    Design(
        "Design",
        listOf(
            Axis("form", "Form"),
            Axis("balance", "Balance"),
            Axis("detail", "Detail"),
            Axis("function", "Function"),
        ),
    ),
}

data class Exif(
    val focal: String = "",
    val aperture: String = "",
    val shutter: String = "",
    val iso: String = "",
) {
    fun line(): String = listOf(focal, aperture, shutter, iso).filter { it.isNotBlank() }.joinToString(" · ")

    fun isBlank(): Boolean = line().isEmpty()
}

sealed interface Artwork {
    data class Study(
        val top: Long,
        val bottom: Long,
        val horizon: Float,
        val accent: Long,
    ) : Artwork

    data class Upload(val id: String) : Artwork
}

data class Post(
    val id: String,
    val authorId: String,
    val caption: String,
    val category: Category,
    val focusAxis: String?,
    val artwork: Artwork,
    val exif: Exif?,
    val revisionOf: String?,
    val promptId: String?,
    val createdLabel: String,
    val order: Int,
)

data class Rating(
    val postId: String,
    val userId: String,
    val scores: Map<String, Float>,
)

data class Comment(
    val id: String,
    val postId: String,
    val authorId: String,
    val body: String,
    val axisKey: String?,
)

data class WeeklyPrompt(val id: String, val kicker: String, val title: String)

data class Draft(
    val caption: String,
    val category: Category,
    val focusAxis: String?,
    val artwork: Artwork,
    val exif: Exif?,
    val inPrompt: Boolean,
)

data class AxisView(
    val key: String,
    val label: String,
    val mine: Float?,
    val average: Float?,
    val low: Float?,
    val high: Float?,
)

data class CommentView(
    val id: String,
    val authorName: String,
    val body: String,
    val axisLabel: String?,
)

data class PostView(
    val id: String,
    val authorId: String,
    val authorName: String,
    val mine: Boolean,
    val caption: String,
    val category: Category,
    val focusAxisLabel: String?,
    val artwork: Artwork,
    val exifLine: String?,
    val revisionOf: String?,
    val promptId: String?,
    val createdLabel: String,
    val order: Int,
    val ratingCount: Int,
    val viewerHasRated: Boolean,
    val groupVisible: Boolean,
    val canNote: Boolean,
    val axes: List<AxisView>,
    val comments: List<CommentView>,
)

data class Person(
    val id: String,
    val name: String,
    val following: Boolean,
    val isSelf: Boolean,
)

data class Profile(
    val person: Person,
    val posts: List<PostView>,
)

data class AxisTrend(
    val categoryTitle: String,
    val label: String,
    val points: List<Float>,
)

data class SkillTrend(val series: List<AxisTrend>)

const val REVEAL_AT = 5
const val TREND_LIMIT = 20
