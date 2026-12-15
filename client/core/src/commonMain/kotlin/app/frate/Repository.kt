package app.frate

interface FrateRepository {
    val viewerId: String
    val prompt: WeeklyPrompt

    fun feed(): List<PostView>

    fun post(id: String): PostView

    fun profile(userId: String): Profile

    fun search(query: String): List<Person>

    fun setFollowing(userId: String, following: Boolean)

    fun rate(postId: String, scores: Map<String, Float>)

    fun comment(postId: String, body: String, axisKey: String?)

    fun publish(draft: Draft): String

    fun skillTrend(): SkillTrend
}

class InMemoryFrateRepository(
    override val viewerId: String,
    users: List<User>,
    posts: List<Post>,
    ratings: List<Rating>,
    comments: List<Comment>,
    following: Set<String>,
    override val prompt: WeeklyPrompt,
) : FrateRepository {
    private val users = users.associateBy { it.id }.toMutableMap()
    private val posts = posts.toMutableList()
    private val ratings = ratings.toMutableList()
    private val notes = comments.toMutableList()
    private val following = following.toMutableSet()
    private var sequence = 1000

    override fun feed(): List<PostView> {
        val allowed = following + viewerId
        return posts
            .filter { it.authorId in allowed }
            .sortedByDescending { it.order }
            .map { present(it) }
    }

    override fun post(id: String): PostView = present(posts.first { it.id == id })

    override fun profile(userId: String): Profile {
        return Profile(
            person = person(userId),
            posts = posts.filter { it.authorId == userId }.sortedByDescending { it.order }.map { present(it) },
        )
    }

    override fun search(query: String): List<Person> {
        val prefix = query.trim()
        if (prefix.isEmpty()) return emptyList()
        return users.values
            .filter { it.id != viewerId && it.name.startsWith(prefix, ignoreCase = true) }
            .sortedBy { it.name }
            .map { person(it.id) }
    }

    override fun setFollowing(userId: String, following: Boolean) {
        if (userId == viewerId || userId !in users) return
        if (following) this.following.add(userId) else this.following.remove(userId)
    }

    override fun rate(postId: String, scores: Map<String, Float>) {
        val post = posts.first { it.id == postId }
        if (post.authorId == viewerId) error("This is your post")
        val normalized = normalizeScores(post.category, scores)
        ratings.removeAll { it.postId == postId && it.userId == viewerId }
        ratings.add(Rating(postId, viewerId, normalized))
    }

    override fun comment(postId: String, body: String, axisKey: String?) {
        val post = posts.first { it.id == postId }
        val text = body.trim()
        if (text.isEmpty()) error("Write a note first")
        val rated = ratings.any { it.postId == postId && it.userId == viewerId }
        if (post.authorId != viewerId && !rated) error("Rate first")
        if (axisKey != null && post.category.axes.none { it.key == axisKey }) error("That axis is not on this post")
        notes.add(Comment("c${sequence++}", postId, viewerId, text, axisKey))
    }

    override fun publish(draft: Draft): String {
        val upload = draft.artwork as? Artwork.Upload
        if (upload != null && upload.id.isBlank()) error("The photo is missing")
        if (draft.focusAxis != null && draft.category.axes.none { it.key == draft.focusAxis }) {
            error("That axis is not on this post")
        }
        val id = "p${sequence++}"
        val order = (posts.maxOfOrNull { it.order } ?: 0) + 1
        posts.add(
            Post(
                id = id,
                authorId = viewerId,
                caption = draft.caption.trim(),
                category = draft.category,
                focusAxis = draft.focusAxis,
                artwork = draft.artwork,
                exif = draft.exif?.takeUnless { it.isBlank() }?.takeIf { draft.category == Category.Photography },
                revisionOf = null,
                promptId = if (draft.inPrompt) prompt.id else null,
                createdLabel = "Now",
                order = order,
            ),
        )
        return id
    }

    override fun skillTrend(): SkillTrend = buildTrend(viewerId, posts, ratings)

    private fun present(post: Post): PostView = present(post, viewerId, users, ratings, notes)

    private fun person(userId: String): Person {
        val user = users.getValue(userId)
        return Person(user.id, user.name, user.id in following, user.id == viewerId)
    }
}
