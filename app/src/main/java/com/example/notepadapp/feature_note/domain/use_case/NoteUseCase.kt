package com.example.notepadapp.feature_note.domain.use_case

data class NoteUseCase(
    val getNotes: GetNotes,
    val deleteNote: DeleteNotes,
    val addNote: AddNote,
    val getNote: GetNote
)