package one.taher.note

data class Note (
    val id: String,
    val title: String,
    val content:String
)

val Notes = listOf<Note>(
    Note("1","Hello World","Hello to the world."),
    Note("2","Hello Heven","Hello to the heven."),
    Note("3","Hello Earth","Hello to the earth."),
)

