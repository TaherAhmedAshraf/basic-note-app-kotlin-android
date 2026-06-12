package one.taher.note

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.firestore
import com.google.firebase.messaging.FirebaseMessaging

val db = Firebase.firestore
val NOTE_COLLECTION = "notes"
val USER_COLLECTION = "users"

fun GetUserData(): FirebaseUser? {
    return FirebaseAuth.getInstance().currentUser
}

fun getFCMToken() {
    FirebaseMessaging.getInstance().token
        .addOnSuccessListener { token ->
            Log.d("FCM", "Token: $token")
            // use token to send notifications from your server
        }
        .addOnFailureListener {
            Log.e("FCM", "Failed to get token", it)
        }
}


fun AddNote(title:String,content:String,onSuccess: () -> Unit = {}, onError: () -> Unit = {}){
    val user = GetUserData()
    val uid = user?.uid

    val data = hashMapOf(
        "title" to title,
        "content" to content
    )

    if(uid != null){
        try {
            db.collection("/$USER_COLLECTION/$uid/$NOTE_COLLECTION").add(data)
                .addOnSuccessListener {
                    Log.d("RES", "Note Added")
                    onSuccess()
                }
                .addOnFailureListener {
                    Log.e("RES", "Add failed", it)
                    onError()
                }
        }catch (e: Error){
            Log.d("ERROR",e.toString())
        }
    }
}

fun UpdateNote(noteId: String, title: String, content: String, onSuccess: () -> Unit = {}, onError: () -> Unit = {}) {
    val user = GetUserData()
    val uid = user?.uid
    if (uid != null) {
        db.collection("/$USER_COLLECTION/$uid/$NOTE_COLLECTION")
            .document(noteId)
            .update(
                mapOf(
                    "title" to title,
                    "content" to content,
                    "updatedAt" to System.currentTimeMillis()
                )
            )
            .addOnSuccessListener {
                Log.d("RES", "Note updated")
                onSuccess()
            }
            .addOnFailureListener {
                Log.e("RES", "Update failed", it)
                onError()
            }
    } else {
        onError()
    }
}

fun GetNotes(onGetNotes: (note: QuerySnapshot) -> Unit, toggleLoading: (loading: Boolean) -> Unit) {
    toggleLoading(true)
    val user = GetUserData()
    val uid = user?.uid
    if(uid !=null){
        db.collection("/$USER_COLLECTION/$uid/$NOTE_COLLECTION").get().addOnSuccessListener { result ->
            onGetNotes(result)
            for (document in result) {
                Log.d("RES", "${document.id} => ${document.data}")
            }
            toggleLoading(false)
        }
            .addOnFailureListener { exception ->
                Log.w("RES", "Error getting documents.", exception)
                toggleLoading(false)
            }
    }else{
        toggleLoading(false)
    }
}

fun GetNote(noteId: String, onGetNote: (note: DocumentSnapshot) -> Unit, toggleLoading: (loading: Boolean) -> Unit) {
    toggleLoading(true)
    val user = GetUserData()
    val uid = user?.uid
    if (uid != null) {
        db.collection("/$USER_COLLECTION/$uid/$NOTE_COLLECTION")
            .document(noteId)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    onGetNote(document)
                } else {
                    Log.w("RES", "Note not found")
                }
                toggleLoading(false)
            }
            .addOnFailureListener { exception ->
                Log.w("RES", "Error getting note.", exception)
                toggleLoading(false)
            }
    } else {
        toggleLoading(false)
    }
}