package ru.renattele.taxist.core.model

sealed class Sender {
    data class User(val name: String) : Sender()
    data object Assistant : Sender()
    data class System(val message: String) : Sender()
}

