package com.example.notepadapp.feature_note.domain.use_case

import javax.inject.Inject

class NoteUseCase @Inject constructor(
    val getNotes: GetNotes,
    val deleteNote: DeleteNotes
) {
}