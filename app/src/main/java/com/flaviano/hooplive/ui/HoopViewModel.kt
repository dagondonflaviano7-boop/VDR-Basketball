package com.flaviano.hooplive.ui
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flaviano.hooplive.data.FirebaseRepository
import com.flaviano.hooplive.model.*
import com.google.firebase.auth.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class HoopViewModel:ViewModel(){
 private val auth=FirebaseAuth.getInstance();private val repo=FirebaseRepository(auth)
 val user = MutableStateFlow<UserProfile?>(null)
 val authError = MutableStateFlow<String?>(null)
 val authLoading = MutableStateFlow(false)
 val games = MutableStateFlow<List<GameSummary>>(emptyList())
 val teams = MutableStateFlow<List<Team>>(emptyList())
 val players = MutableStateFlow<List<Player>>(emptyList())
 val tournaments = MutableStateFlow<List<Tournament>>(emptyList())
 val live = MutableStateFlow<LiveGame?>(null)
 val events = MutableStateFlow<List<GameEvent>>(emptyList())
 val canEdit get()=user.value?.role in setOf("admin","scorer")
 private var gameJobs= mutableListOf<kotlinx.coroutines.Job>()
 init{auth.currentUser?.let{load()}}
 fun signIn(token: String) = viewModelScope.launch {
     authLoading.value = true
     authError.value = null

     try {
         auth.signInWithCredential(
             GoogleAuthProvider.getCredential(token, null)
         ).await()

         load()
     } catch (error: Exception) {
         authError.value =
             error.localizedMessage ?: "Google Sign-In failed."
     } finally {
         authLoading.value = false
     }
 }

 fun setAuthError(message: String) {
     authError.value = message
 }

 fun clearAuthError() {
     authError.value = null
 }
 private fun load() = viewModelScope.launch {
     val firebaseUser = auth.currentUser ?: return@launch

     user.value = UserProfile(
         uid = firebaseUser.uid,
         displayName = firebaseUser.displayName.orEmpty(),
         email = firebaseUser.email.orEmpty(),
         photoURL = firebaseUser.photoUrl?.toString().orEmpty(),
         role = "viewer"
     )

     launch {
         try {
             val savedProfile = repo.ensureProfile()
             user.value = savedProfile

             repo.profileFlow(firebaseUser.uid).collect { profile ->
                 if (profile != null) {
                     user.value = profile
                 }
             }
         } catch (error: Exception) {
             authError.value =
                 "Profile sync failed: " +
                     (
                         error.localizedMessage
                             ?: "Unknown database error"
                     )
         }
     }

     launch {
         try {
             repo.gamesFlow().collect { games.value = it }
         } catch (_: Exception) {
         }
     }

     launch {
         try {
             repo.teamsFlow().collect { teams.value = it }
         } catch (_: Exception) {
         }
     }

     launch {
         try {
             repo.playersFlow().collect { players.value = it }
         } catch (_: Exception) {
         }
     }

     launch {
         try {
             repo.tournamentsFlow().collect {
                 tournaments.value = it
             }
         } catch (_: Exception) {
         }
     }
 }
 fun watchGame(id:String){gameJobs.forEach{it.cancel()};gameJobs= mutableListOf(viewModelScope.launch{repo.liveGameFlow(id).collect{live.value=it}},viewModelScope.launch{repo.eventsFlow(id).collect{events.value=it}})}
 fun addScore(id:String,key:String,teamId:String,p:Player,n:Int)=viewModelScope.launch{repo.addScore(id,key,teamId,p,n)}
 fun updateLive(id:String,v:Map<String,Any>)=viewModelScope.launch{repo.updateLive(id,v)}
 fun quickCreate(type:String,name:String)=viewModelScope.launch{when(type){"Tournament"->repo.saveTournament(Tournament(name=name));"Team"->repo.saveTeam(Team(name=name));"Player"->repo.savePlayer(Player(name=name));else->repo.saveGame(GameSummary(teamAName=name,teamBName="Opponent"))}}
 fun signedOut(){user.value=null}
}
