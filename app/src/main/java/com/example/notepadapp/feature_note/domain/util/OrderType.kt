package com.example.notepadapp.feature_note.domain.util

sealed class OrderType {

    object Ascending : OrderType()
    object Descending : OrderType()
}