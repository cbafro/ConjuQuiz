package com.example.conjuquiz.data

const val PASS_PERCENT = 100

data class QuestionTemplate(val pronoun: String, val sentence: String)

data class QuizLevel(val number: Int, val verb: String, val questions: List<QuestionTemplate>)

object QuizLevels {

    val all = listOf(
        QuizLevel(
            1, "avoir", listOf(
                QuestionTemplate("je", "Je/j' ____ des allergies au pollen."),
                QuestionTemplate("tu", "Tu ____ un chat."),
                QuestionTemplate("nous", "Nous ____ faim."),
                QuestionTemplate("vous", "Vous ____ raison."),
                QuestionTemplate("ils", "Ils ____ deux frères.")
            )
        ),
        QuizLevel(
            2, "aller", listOf(
                QuestionTemplate("je", "Je ____ à l'école."),
                QuestionTemplate("tu", "Tu ____ au cinéma ce soir ?"),
                QuestionTemplate("elle", "Elle ____ chez sa grand-mère."),
                QuestionTemplate("nous", "Nous ____ à la plage."),
                QuestionTemplate("ils", "Ils ____ au marché.")
            )
        ),
        QuizLevel(
            3, "dire", listOf(
                QuestionTemplate("je", "Je ____ toujours la vérité."),
                QuestionTemplate("tu", "Tu ____ bonjour au professeur."),
                QuestionTemplate("il", "Il ____ merci."),
                QuestionTemplate("vous", "Vous ____ des bêtises !"),
                QuestionTemplate("elles", "Elles ____ au revoir.")
            )
        ),
        QuizLevel(
            4, "être", listOf(
                QuestionTemplate("je", "Je ____ fatigué."),
                QuestionTemplate("tu", "Tu ____ en retard."),
                QuestionTemplate("on", "On ____ prêts."),
                QuestionTemplate("nous", "Nous ____ amis."),
                QuestionTemplate("vous", "Vous ____ très gentils.")
            )
        )
    )

    fun forLevel(number: Int): QuizLevel = all.firstOrNull { it.number == number } ?: all.first()
}

fun stripPronoun(form: String, pronoun: String): String {
    val trimmed = form.trim()
    return when {
        trimmed.startsWith("$pronoun ") -> trimmed.removePrefix("$pronoun ")
        trimmed.startsWith("j'") -> trimmed.removePrefix("j'")
        else -> trimmed
    }
}

// looks through available levels to see if there is a next level
fun hasNextLevel(level: Int): Boolean = QuizLevels.all.any { it.number == level + 1 }

fun normalizeAnswer(text: String): String =
    text.trim().lowercase().replace('’', '\'').replace(Regex("\\s+"), " ")