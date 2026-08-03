package com.example.data.model

enum class TapasyaLevel(
    val title: String,
    val minXp: Int,
    val icon: String,
    val description: String
) {
    DISCIPLE("Disciple", 0, "🌱", "Beginning the sacred path of daily focus."),
    WARRIOR("Warrior", 300, "⚔️", "Conquering distractions and building discipline."),
    MONK("Monk", 800, "🧘", "Unshakable consistency and deep concentration."),
    TAPASYA_MASTER("Tapasya Master", 1500, "🔥", "Supreme mastery of study, time, and mind.");

    companion object {
        fun fromXp(xp: Int): TapasyaLevel {
            return entries.lastOrNull { xp >= it.minXp } ?: DISCIPLE
        }

        fun getNextLevel(currentLevel: TapasyaLevel): TapasyaLevel? {
            val all = entries
            val idx = all.indexOf(currentLevel)
            return if (idx < all.size - 1) all[idx + 1] else null
        }
    }
}

data class Badge(
    val id: String,
    val title: String,
    val icon: String,
    val description: String,
    val unlocked: Boolean,
    val progressText: String = ""
)

data class TapasyaScoreDetail(
    val score: Int, // 0-100
    val grade: String, // A+, A, B, C...
    val disciplineStars: Int, // 1-5
    val consistencyStars: Int, // 1-5
    val focusStars: Int, // 1-5
    val rankText: String // e.g. "TOP 12% compared to your last 30 days"
)
