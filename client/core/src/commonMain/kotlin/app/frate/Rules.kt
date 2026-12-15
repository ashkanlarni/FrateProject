package app.frate

fun round1(value: Float): Float = kotlin.math.round(value * 10f) / 10f

fun snapScore(value: Float): Float = round1(value.coerceIn(0f, 5f))

fun normalizeScores(category: Category, scores: Map<String, Float>): Map<String, Float> {
    val expected = category.axes.map { it.key }.toSet()
    if (scores.keys != expected) error("A rating needs every axis")
    return scores.mapValues { (_, value) ->
        if (value.isNaN() || value < 0f || value > 5f) error("Scores stay between 0 and 5")
        round1(value)
    }
}

fun present(
    post: Post,
    viewerId: String,
    users: Map<String, User>,
    ratings: List<Rating>,
    comments: List<Comment>,
): PostView {
    val byUser = linkedMapOf<String, Rating>()
    ratings.filter { it.postId == post.id }.forEach { byUser[it.userId] = it }
    val count = byUser.size
    val viewerRating = byUser[viewerId]
    val isAuthor = post.authorId == viewerId
    val groupVisible = count >= REVEAL_AT && (isAuthor || viewerRating != null)
    val axes = post.category.axes.map { axis ->
        val values = byUser.values.mapNotNull { it.scores[axis.key] }
        AxisView(
            key = axis.key,
            label = axis.label,
            mine = viewerRating?.scores?.get(axis.key),
            average = if (groupVisible && values.isNotEmpty()) mean(values) else null,
            low = if (groupVisible && values.isNotEmpty()) round1(values.min()) else null,
            high = if (groupVisible && values.isNotEmpty()) round1(values.max()) else null,
        )
    }
    val canNote = isAuthor || viewerRating != null
    val visibleNotes = if (canNote) comments.filter { it.postId == post.id } else emptyList()
    return PostView(
        id = post.id,
        authorId = post.authorId,
        authorName = users.getValue(post.authorId).name,
        mine = isAuthor,
        caption = post.caption,
        category = post.category,
        focusAxisLabel = post.focusAxis?.let { key -> post.category.axes.find { it.key == key }?.label },
        artwork = post.artwork,
        exifLine = post.exif?.line()?.takeIf { it.isNotEmpty() },
        revisionOf = post.revisionOf,
        promptId = post.promptId,
        createdLabel = post.createdLabel,
        order = post.order,
        ratingCount = count,
        viewerHasRated = viewerRating != null,
        groupVisible = groupVisible,
        canNote = canNote,
        axes = axes,
        comments = visibleNotes.map { comment ->
            CommentView(
                id = comment.id,
                authorName = users.getValue(comment.authorId).name,
                body = comment.body,
                axisLabel = comment.axisKey?.let { key -> post.category.axes.find { it.key == key }?.label },
            )
        },
    )
}

fun buildTrend(viewerId: String, posts: List<Post>, ratings: List<Rating>): SkillTrend {
    val revealed = posts
        .filter { it.authorId == viewerId }
        .filter { post -> ratings.filter { it.postId == post.id }.map { it.userId }.distinct().size >= REVEAL_AT }
        .sortedBy { it.order }
        .takeLast(TREND_LIMIT)
    val series = Category.entries.flatMap { category ->
        val inCategory = revealed.filter { it.category == category }
        if (inCategory.isEmpty()) {
            emptyList()
        } else {
            category.axes.map { axis ->
                AxisTrend(
                    categoryTitle = category.title,
                    label = axis.label,
                    points = inCategory.map { post ->
                        val values = ratings
                            .filter { it.postId == post.id }
                            .mapNotNull { it.scores[axis.key] }
                        mean(values)
                    },
                )
            }
        }
    }
    return SkillTrend(series)
}

private fun mean(values: List<Float>): Float = round1(values.sum() / values.size.toFloat())
