package app.frate

object Fixture {
    const val ME = "mina"
    const val JULES = "jules"
    const val NOOR = "noor"
    const val ASH = "ash"
    const val WEEK = "p-week"
    const val BLIND = "p-blind"
    const val THIN = "p-thin"
    const val M1 = "p-m1"
    const val M2 = "p-m2"
    const val M3 = "p-m3"
    const val OLD = "p-old"
    const val NEW = "p-new"
    const val PROMPT = "hard-shadows"

    fun repository(): InMemoryFrateRepository {
        val ivo = "ivo"
        val lea = "lea"
        val sol = "sol"
        val wren = "wren"
        val otto = "otto"
        val users = listOf(
            User(ME, "Mina"),
            User(JULES, "Jules"),
            User(NOOR, "Noor"),
            User(ASH, "Ash"),
            User(otto, "Otto"),
            User(ivo, "Ivo"),
            User(lea, "Lea"),
            User(sol, "Sol"),
            User(wren, "Wren"),
        )
        val photo = Category.Photography
        val posts = listOf(
            post(M1, ME, "Lower horizon.", photo, null, dusk, null, null, "2 Dec", 1),
            post(OLD, JULES, "First frame.", photo, null, studio, Exif("35mm", "f/4", "1/125", "ISO 200"), null, "4 Dec", 2),
            post(THIN, NOOR, "Chair, for scale.", Category.Design, "form", fog, null, null, "6 Dec", 3),
            post(M3, ME, "Color is unsettled.", photo, "color", redWall, null, null, "7 Dec", 4),
            post(BLIND, NOOR, "Pigment test.", Category.Art, "mood", redWall, null, null, "8 Dec", 5),
            post(M2, ME, "Harder light.", photo, "lighting", night, Exif("50mm", "f/1.8", "1/80", "ISO 800"), PROMPT, "10 Dec", 6),
            post(NEW, JULES, "Moved the frame left.", photo, "framing", studio, null, OLD, "11 Dec", 7),
            post(WEEK, JULES, "Window, late.", photo, "lighting", dusk, Exif("50mm", "f/2", "1/200", "ISO 400"), PROMPT, "12 Dec", 8),
            post(ASH, ASH, "Not in your feed.", photo, null, fog, null, null, "9 Dec", 9),
        )
        val ratings = buildList {
            addAll(flat(M1, photo, listOf(JULES, NOOR, otto, ivo, lea), 5f))
            addAll(flat(M2, photo, listOf(JULES, NOOR, otto, ivo, lea), 3f))
            addAll(flat(M3, photo, listOf(ivo, lea), 4f))
            addAll(hands(WEEK, photo, ME, listOf(4.2f, 3.4f, 4.0f, 3.8f)))
            addAll(hands(WEEK, photo, NOOR, listOf(4.6f, 3.0f, 4.2f, 4.0f)))
            addAll(hands(WEEK, photo, otto, listOf(3.8f, 2.8f, 3.6f, 3.4f)))
            addAll(hands(WEEK, photo, ivo, listOf(4.4f, 3.8f, 4.4f, 4.2f)))
            addAll(hands(WEEK, photo, lea, listOf(4.0f, 3.2f, 3.8f, 3.6f)))
            addAll(hands(WEEK, photo, sol, listOf(3.6f, 4.0f, 4.0f, 3.2f)))
            addAll(hands(OLD, photo, ME, listOf(3.4f, 3.0f, 3.6f, 3.2f)))
            addAll(hands(OLD, photo, NOOR, listOf(3.8f, 3.2f, 3.4f, 3.0f)))
            addAll(hands(OLD, photo, otto, listOf(3.2f, 2.8f, 3.8f, 3.4f)))
            addAll(hands(OLD, photo, ivo, listOf(3.6f, 3.4f, 3.2f, 2.8f)))
            addAll(hands(OLD, photo, lea, listOf(3.0f, 3.6f, 3.4f, 3.6f)))
            addAll(hands(NEW, photo, ME, listOf(4.4f, 3.6f, 4.0f, 3.8f)))
            addAll(hands(NEW, photo, NOOR, listOf(4.2f, 3.4f, 3.8f, 4.0f)))
            addAll(hands(NEW, photo, otto, listOf(4.0f, 3.2f, 4.2f, 3.6f)))
            addAll(hands(NEW, photo, ivo, listOf(4.6f, 3.8f, 3.6f, 4.2f)))
            addAll(hands(NEW, photo, lea, listOf(4.2f, 4.0f, 4.0f, 3.4f)))
            addAll(hands(BLIND, Category.Art, NOOR, listOf(4.0f, 3.5f, 4.2f, 3.2f)))
            addAll(hands(BLIND, Category.Art, JULES, listOf(3.6f, 4.0f, 3.8f, 2.8f)))
            addAll(hands(BLIND, Category.Art, otto, listOf(4.2f, 3.8f, 4.4f, 3.6f)))
            addAll(hands(BLIND, Category.Art, ivo, listOf(3.8f, 3.4f, 4.0f, 3.0f)))
            addAll(hands(BLIND, Category.Art, lea, listOf(4.4f, 4.2f, 3.6f, 3.4f)))
            addAll(hands(BLIND, Category.Art, sol, listOf(3.4f, 3.6f, 4.2f, 4.0f)))
            addAll(hands(THIN, Category.Design, ivo, listOf(3.0f, 3.5f, 4.0f, 2.5f)))
            addAll(hands(THIN, Category.Design, lea, listOf(3.5f, 3.0f, 3.5f, 3.0f)))
        }
        val comments = listOf(
            Comment("c1", WEEK, NOOR, "The shadow edge is doing the work.", "lighting"),
            Comment("c2", WEEK, otto, "The sill line is slightly tilted.", null),
            Comment("c3", BLIND, JULES, "The red is sitting on top of the drawing.", "mood"),
            Comment("c4", NEW, NOOR, "The left edge finally has room.", "framing"),
        )
        return InMemoryFrateRepository(
            viewerId = ME,
            users = users,
            posts = posts,
            ratings = ratings,
            comments = comments,
            following = setOf(JULES, NOOR),
            prompt = WeeklyPrompt(PROMPT, "This week", "Hard shadows"),
        )
    }

    private fun post(
        id: String,
        authorId: String,
        caption: String,
        category: Category,
        focus: String?,
        artwork: Artwork,
        exif: Exif?,
        revisionOrPrompt: String?,
        created: String,
        order: Int,
    ): Post {
        val revision = revisionOrPrompt?.takeIf { it.startsWith("p-") }
        val prompt = revisionOrPrompt?.takeIf { it == PROMPT }
        return Post(id, authorId, caption, category, focus, artwork, exif, revision, prompt, created, order)
    }

    private fun flat(postId: String, category: Category, raters: List<String>, score: Float): List<Rating> {
        return raters.map { user ->
            Rating(postId, user, category.axes.associate { it.key to score })
        }
    }

    private fun hands(postId: String, category: Category, user: String, scores: List<Float>): List<Rating> {
        return listOf(Rating(postId, user, category.axes.mapIndexed { index, axis -> axis.key to scores[index] }.toMap()))
    }

    private val dusk = Artwork.Study(0xFF1E2430, 0xFFC46A45, 0.62f, 0xFF0E1218)
    private val studio = Artwork.Study(0xFFE7E1D6, 0xFFB7C3C9, 0.72f, 0xFF1A1916)
    private val redWall = Artwork.Study(0xFF7A2E24, 0xFF1A1916, 0.78f, 0xFFE6D7C3)
    private val fog = Artwork.Study(0xFFD5D8DC, 0xFF8E9794, 0.55f, 0xFFF4F1EC)
    private val night = Artwork.Study(0xFF0E1218, 0xFF243044, 0.70f, 0xFFD7B15E)
}
