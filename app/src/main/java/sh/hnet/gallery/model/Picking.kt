package sh.hnet.gallery.model

/**
 * What another app asks to pick (SPEC §17.4, LOGIKA §16.6): the types it takes – any image, `video/mp4`, several
 * through `EXTRA_MIME_TYPES` – and whether one item or several, and how many at most ([limit], 0 for no limit). Items of other types are shown dimmed.
 */
data class PickRequest(val types: List<String>, val multiple: Boolean, val limit: Int = 0) {
    /** What the title names (SPEC §17.4: photo(s), video(s), item(s)). */
    enum class Kind { PHOTOS, VIDEOS, ITEMS }

    val kind: Kind
        get() = when {
            types.isNotEmpty() && types.all { it.startsWith("image/") } -> Kind.PHOTOS
            types.isNotEmpty() && types.all { it.startsWith("video/") } -> Kind.VIDEOS
            else -> Kind.ITEMS
        }

    fun accepts(mime: String): Boolean = types.isEmpty() || types.any { matches(it, mime.lowercase()) }

    companion object {
        /** For the app itself (adding to an album): every photo and video, several. */
        val ALL = PickRequest(emptyList(), multiple = true)

        /**
         * From an intent's type and `EXTRA_MIME_TYPES` (the list wins when given); the old directory types of `PICK`
         * (`vnd.android.cursor.dir/image`) read as any image; anything else that is no photo or video type as all of them.
         * [max] is `MediaStore.EXTRA_PICK_IMAGES_MAX`, as the system's photo picker takes it (Messages passes how many still fit in
         * the message; the owner, 1 Dec 2026): a limit only when several are asked and it is above 1; none given means none; 1 makes it
         * a single pick, as the system's picker does.
         */
        fun of(type: String?, mimes: Array<String>?, multiple: Boolean, max: Int = 0): PickRequest {
            val given = mimes?.filter { it.isNotBlank() }?.takeIf { it.isNotEmpty() } ?: listOfNotNull(type)
            val types = given.map { normal(it.lowercase()) }
            val several = multiple && max != 1
            val limit = if (several && max > 1) max else 0
            return PickRequest(if (types.any { it == "*/*" } || types.isEmpty()) emptyList() else types.filter { it.startsWith("image/") || it.startsWith("video/") }.ifEmpty { emptyList() }, several, limit)
        }

        private fun normal(type: String): String = when (type) {
            "vnd.android.cursor.dir/image" -> "image/*"
            "vnd.android.cursor.dir/video" -> "video/*"
            else -> type
        }

        private fun matches(pattern: String, mime: String): Boolean = when {
            pattern == "*/*" -> true
            pattern.endsWith("/*") -> mime.startsWith(pattern.dropLast(1))
            else -> pattern == mime
        }
    }
}
