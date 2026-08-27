package com.flaviano.hooplive.data

import com.flaviano.hooplive.model.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseDatabase = FirebaseDatabase.getInstance(),
    private val fs: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    suspend fun ensureProfile(): UserProfile {
        val u = requireNotNull(auth.currentUser)
        val ref = db.getReference("users/${u.uid}")
        val current = ref.get().await().getValue(UserProfile::class.java)
        if (current != null) { fs.collection("users").document(u.uid).set(current).await(); return current }
        val profile = UserProfile(u.uid, u.displayName.orEmpty(), u.email.orEmpty(), u.photoUrl?.toString().orEmpty(), "viewer")
        ref.setValue(profile).await(); fs.collection("users").document(u.uid).set(profile).await(); return profile
    }
    fun profileFlow(uid:String):Flow<UserProfile?> = valueFlow(db.getReference("users/$uid"), UserProfile::class.java)
    fun liveGameFlow(gameId:String):Flow<LiveGame?> = valueFlow(db.getReference("games/$gameId/live"), LiveGame::class.java)
    fun eventsFlow(gameId:String):Flow<List<GameEvent>> = callbackFlow {
        val q = db.getReference("games/$gameId/events").orderByChild("createdAt").limitToLast(100)
        val l=object:ValueEventListener{
            override fun onDataChange(s:DataSnapshot){ trySend(s.children.mapNotNull{it.getValue(GameEvent::class.java)?.copy(id=it.key.orEmpty())}.reversed()) }
            override fun onCancelled(e:DatabaseError){ close(e.toException()) }
        }; q.addValueEventListener(l); awaitClose{q.removeEventListener(l)}
    }
    fun gamesFlow():Flow<List<GameSummary>> = firestoreList("games", GameSummary::class.java)
    fun teamsFlow():Flow<List<Team>> = firestoreList("teams", Team::class.java)
    fun playersFlow():Flow<List<Player>> = firestoreList("players", Player::class.java)
    fun tournamentsFlow():Flow<List<Tournament>> = firestoreList("tournaments", Tournament::class.java)

    suspend fun saveTournament(item:Tournament){ val d=if(item.id.isBlank()) fs.collection("tournaments").document() else fs.collection("tournaments").document(item.id); d.set(item.copy(id=d.id)).await() }
    suspend fun saveTeam(item:Team){ val d=if(item.id.isBlank()) fs.collection("teams").document() else fs.collection("teams").document(item.id); d.set(item.copy(id=d.id)).await() }
    suspend fun savePlayer(item:Player){ val d=if(item.id.isBlank()) fs.collection("players").document() else fs.collection("players").document(item.id); d.set(item.copy(id=d.id)).await() }
    suspend fun saveGame(item:GameSummary){ val d=if(item.id.isBlank()) fs.collection("games").document() else fs.collection("games").document(item.id); val v=item.copy(id=d.id); d.set(v).await(); db.getReference("games/${d.id}/live").setValue(LiveGame(status=v.status,lastUpdate=ServerValue.TIMESTAMP as? Long ?: 0)).await() }

    suspend fun addScore(gameId:String, teamKey:String, teamId:String, player:Player, points:Int){
        val live=db.getReference("games/$gameId/live")
        live.child(if(teamKey=="A") "teamAScore" else "teamBScore").runTransaction(object:Transaction.Handler{
            override fun doTransaction(d:MutableData):Transaction.Result { d.value=(d.getValue(Int::class.java)?:0)+points; return Transaction.success(d) }
            override fun onComplete(e:DatabaseError?, committed:Boolean, s:DataSnapshot?){}
        })
        live.updateChildren(mapOf("lastUpdate" to ServerValue.TIMESTAMP,"lastUpdatedBy" to auth.currentUser!!.uid))
        val eventRef=db.getReference("games/$gameId/events").push()
        val event=GameEvent(eventRef.key.orEmpty(),"score",teamId,player.id,player.name,points,"${player.name} scored $points point${if(points==1)"" else "s"}",createdAt=System.currentTimeMillis(),createdBy=auth.currentUser!!.uid)
        eventRef.setValue(event).await()
        db.getReference("games/$gameId/playerStats/${player.id}/points").runTransaction(counter(points))
    }
    suspend fun updateLive(gameId:String, values:Map<String,Any>){ db.getReference("games/$gameId/live").updateChildren(values + mapOf("lastUpdate" to ServerValue.TIMESTAMP,"lastUpdatedBy" to auth.currentUser!!.uid)).await() }
    private fun counter(delta:Int)=object:Transaction.Handler{ override fun doTransaction(d:MutableData):Transaction.Result{d.value=(d.getValue(Int::class.java)?:0)+delta;return Transaction.success(d)};override fun onComplete(e:DatabaseError?,c:Boolean,s:DataSnapshot?){} }
    private fun <T> valueFlow(ref:DatabaseReference, c:Class<T>):Flow<T?> = callbackFlow{ val l=object:ValueEventListener{override fun onDataChange(s:DataSnapshot){trySend(s.getValue(c))};override fun onCancelled(e:DatabaseError){close(e.toException())}};ref.addValueEventListener(l);awaitClose{ref.removeEventListener(l)}}
    private fun <T> firestoreList(collection:String,c:Class<T>):Flow<List<T>> = callbackFlow{ val r:ListenerRegistration=fs.collection(collection).addSnapshotListener{v,e->if(e!=null)close(e) else trySend(v?.documents?.mapNotNull{it.toObject(c)}?: emptyList())};awaitClose{r.remove()} }
}
