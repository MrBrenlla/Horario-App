package gal.horario.app

import android.content.Context

/** Linguaxe dun horario: educativa (textos por defecto) ou xenérica (recursos `_gen`). */
class Terms(private val generic: Boolean) {
    /** O recurso que toca segundo a linguaxe. */
    fun id(res: Int): Int = if (generic) variants[res] ?: res else res

    companion object {
        fun of(c: Context, sid: String) = Terms(Profiles.isGeneric(c, sid))

        private val variants by lazy { mapOf(
            R.string.no_classes_day to R.string.no_classes_day_gen,
            R.string.add_class to R.string.add_class_gen,
            R.string.empty_schedule to R.string.empty_schedule_gen,
            R.string.room_format to R.string.room_format_gen,
            R.string.show_rooms to R.string.show_rooms_gen,
            R.string.show_groups to R.string.show_groups_gen,
            R.string.sample_subject_a to R.string.sample_subject_a_gen,
            R.string.sample_subject_b to R.string.sample_subject_b_gen,
            R.string.sample_subject_c to R.string.sample_subject_c_gen,
            R.string.sample_group_1 to R.string.sample_group_1_gen,
            R.string.sample_group_2 to R.string.sample_group_2_gen,
            R.string.session_room_hint to R.string.session_room_hint_gen,
            R.string.used_subjects to R.string.used_subjects_gen,
            R.string.details_hint to R.string.details_hint_gen,
            R.string.subject_type to R.string.subject_type_gen,
            R.string.type_class to R.string.type_class_gen,
            R.string.subject_color to R.string.subject_color_gen,
            R.string.sessions_label to R.string.sessions_label_gen,
            R.string.new_subject to R.string.new_subject_gen,
            R.string.edit_subject to R.string.edit_subject_gen,
            R.string.delete_subject to R.string.delete_subject_gen,
            R.string.subject_deleted to R.string.subject_deleted_gen,
            R.string.need_name to R.string.need_name_gen,
            R.string.subject to R.string.subject_gen,
            R.string.nothing_to_export to R.string.nothing_to_export_gen,
            R.string.import_question to R.string.import_question_gen,
            R.string.no_valid_classes to R.string.no_valid_classes_gen,
            R.string.days_note to R.string.days_note_gen,
            R.string.classes_section to R.string.classes_section_gen,
            R.string.clear_question to R.string.clear_question_gen,
            R.string.classes_cleared to R.string.classes_cleared_gen,
            R.string.delete_question to R.string.delete_question_gen,
            R.string.day_empty to R.string.day_empty_gen,
            R.string.before_class to R.string.before_class_gen,
            R.string.no_more_today to R.string.no_more_today_gen,
            R.string.no_classes to R.string.no_classes_gen,
            R.string.a11y_no_class to R.string.a11y_no_class_gen,
            R.string.no_class_day to R.string.no_class_day_gen,
            R.string.other_room to R.string.other_room_gen,
            R.string.exam to R.string.exam_gen,
            R.string.sec_exams to R.string.sec_exams_gen,
            R.string.sec_cancelled to R.string.sec_cancelled_gen,
            R.string.sec_moved to R.string.sec_moved_gen,
            R.string.sec_rooms to R.string.sec_rooms_gen,
            R.string.tour_exams to R.string.tour_exams_gen,
            R.string.welcome_create_note to R.string.welcome_create_note_gen,
            R.string.edit_detail to R.string.edit_detail_gen,
            R.string.exams_detail to R.string.exams_detail_gen,
            R.string.tour_add_title to R.string.tour_add_title_gen,
            R.string.tour_add to R.string.tour_add_gen,
            R.string.tour_session_title to R.string.tour_session_title_gen,
            R.string.tour_session to R.string.tour_session_gen,
            R.string.tour_pending to R.string.tour_pending_gen,
            R.string.add_exam to R.string.add_exam_gen,
            R.string.based_on to R.string.based_on_gen,
            R.string.pending_exams to R.string.pending_exams_gen,
            R.plurals.import_classes to R.plurals.import_classes_gen,
            R.plurals.imported_classes to R.plurals.imported_classes_gen,
            R.plurals.classes to R.plurals.classes_gen,
            R.plurals.subjects to R.plurals.subjects_gen,
        ) }
    }
}
