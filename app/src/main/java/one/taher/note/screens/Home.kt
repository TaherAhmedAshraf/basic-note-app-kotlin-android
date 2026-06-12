package one.taher.note.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.onPreInterceptKeyBeforeSoftKeyboard
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.QuerySnapshot
import one.taher.note.GetNotes

private val MutableMap<String, Any>?.title: String
    get() = this?.get("title") as? String ?: "Untitled"

private val MutableMap<String, Any>?.content: String
    get() = this?.get("content") as? String ?: ""

fun signOut(onSignOut : ()-> Unit) {
    FirebaseAuth.getInstance().signOut()
    onSignOut()
}
@Composable
fun NoteCard(note: DocumentSnapshot?, onClick: () -> Unit) {
    Card (
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = true, onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = note?.data?.title ?: "",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color=Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = note?.data?.content ?:"",
                fontSize = 14.sp,
                color = Color.LightGray,
                maxLines = 8,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}


@Composable
fun HomeScreen(onCreateNote: () -> Unit, onNoteClick: (id: String) -> Unit, onSignOut: () -> Unit,) {
    var notes = remember { mutableStateOf<QuerySnapshot?>(null) }
    var isLoading = rememberSaveable { mutableStateOf(false)}
    if(FirebaseAuth.getInstance().currentUser == null){
        onSignOut()
    }

    fun onGetNotes(result: QuerySnapshot){
        notes.value = result
    }

    fun toggleLoading(loading:Boolean){
        isLoading.value = loading
    }

    GetNotes(onGetNotes= { onGetNotes(it) },toggleLoading={toggleLoading(it)})

    Scaffold (
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onCreateNote() }
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Note"
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.primary,

    ) { padding ->
    Column(
        modifier = Modifier
            .fillMaxSize()
            .fillMaxHeight()
            .safeDrawingPadding()
            .background(color = MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {

        Text(
            text = "My Notes",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp),
            color=MaterialTheme.colorScheme.primary
        )
        if (isLoading.value) {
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
        } else {
            LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(2),
                verticalItemSpacing = 8.dp,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(notes.value?.documents ?: emptyList()) { note ->
                    NoteCard(note, onClick = { onNoteClick(note.id) })
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Button(onClick = { signOut(onSignOut) },       modifier = Modifier
            .fillMaxWidth()
            .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.error
            )) {
            Text("Sign Out")
        }
    }
}
}