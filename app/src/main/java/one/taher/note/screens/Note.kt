package one.taher.note.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.DocumentSnapshot
import one.taher.note.AddNote
import one.taher.note.GetNote
import one.taher.note.GetNotes
import one.taher.note.Notes
import one.taher.note.UpdateNote

private val MutableMap<String, Any>?.title: String
    get() = this?.get("title") as? String ?: "Untitled"

private val MutableMap<String, Any>?.content: String
    get() = this?.get("content") as? String ?: ""


fun onSaveClick(title:String,content:String,id:String?,onSuccess:()->Unit,onError:()-> Unit){
    if(id == null){
        AddNote(title,content,onSuccess, onError)
    }else{
        UpdateNote(
            noteId = id,
            title = title,
            content = content,
            onSuccess,
            onError
        )

    }
}

fun showToast(context: Context, message: String) {
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteScreen(
    noteId: String?,
    onBackClick: () -> Unit,
//    onSaveClick: () -> Unit
) {
    val context = LocalContext.current
    var titleState = remember {
        mutableStateOf("")
    }

    var contentState = remember {
        mutableStateOf("")
    }

    var isLoading = remember {
        mutableStateOf(false)
    }


    fun onGetNote(notes: DocumentSnapshot){
        titleState.value = notes.data.title ?: ""
        contentState.value = notes.data.content ?:""
    }

    fun toggleLoading(loading:Boolean){
        isLoading.value = loading
    }
    LaunchedEffect(noteId) {
        if (noteId != null) {
            GetNote(
                onGetNote = { onGetNote(it) },
                toggleLoading = { toggleLoading(it) },
                noteId = noteId
            )
        }
    }

    val isNewNote = noteId == null

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                title = {
                    Text(
                        if (isNewNote) "New Note"
                        else "Edit Note",
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },

        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    onSaveClick(title=titleState.value,content=contentState.value,id=noteId,
                        onSuccess = {
                        showToast(context, "Note saved!")
                        onBackClick()
                    },
                        onError = {
                            showToast(context, "Failed to save note")
                        }
                    )
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Save"
                )
            }
        }

    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(16.dp)
        ) {

            if(isLoading.value == false){
                TextField(
                    value = titleState.value,
                    onValueChange = {
                        titleState.value = it
                    },
                    placeholder = {
                        Text("Title")
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )

                TextField(
                    value = contentState.value,
                    onValueChange = {
                        contentState.value = it
                    },
                    placeholder = {
                        Text("Start writing...")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
            }else{
                Box(
                    Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(50.dp),
                        strokeWidth = 5.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}