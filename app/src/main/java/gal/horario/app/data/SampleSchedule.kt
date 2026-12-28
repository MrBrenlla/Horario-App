package gal.horario.app

import android.content.Context

/** Horario de exemplo: para a vista previa e para o primeiro uso. */
object SampleSchedule {
    fun items(c: Context, words: Terms): List<Item> = listOf(
        Item(0, 510, 560, c.getString(words.id(R.string.sample_subject_a)), c.getString(words.id(R.string.sample_group_1)), "12"), Item(0, 570, 620, c.getString(words.id(R.string.sample_subject_b)), c.getString(words.id(R.string.sample_group_2)), ""),
        Item(0, 640, 690, c.getString(words.id(R.string.sample_subject_c)), "", "Lab 2"), Item(0, 700, 750, c.getString(R.string.sample_duty), "", "", true),
        Item(1, 510, 560, c.getString(words.id(R.string.sample_subject_b)), c.getString(words.id(R.string.sample_group_2)), ""), Item(1, 570, 620, c.getString(words.id(R.string.sample_subject_a)), c.getString(words.id(R.string.sample_group_1)), "12"),
        Item(2, 640, 690, c.getString(words.id(R.string.sample_subject_c)), "", "Lab 2"), Item(2, 700, 750, c.getString(words.id(R.string.sample_subject_a)), c.getString(words.id(R.string.sample_group_1)), "12"))
}
