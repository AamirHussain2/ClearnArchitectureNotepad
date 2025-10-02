package com.example.notepadapp.feature_note.domain.use_case

import com.example.notepadapp.feature_note.domain.model.Note
import com.example.notepadapp.feature_note.domain.repository.NoteRepository
import javax.inject.Inject

class DeleteNotes @Inject constructor(
    private val repository: NoteRepository
) {

    suspend operator fun invoke(note: Note) {
        repository.deleteNote(note)
    }

}