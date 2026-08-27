package com.flaviano.hooplive.ui

import android.app.Activity
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.*
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.flaviano.hooplive.model.*
import com.google.android.libraries.identity.googleid.*
import com.google.firebase.auth.*
import kotlinx.coroutines.launch

@Composable fun HoopApp(vm:HoopViewModel= viewModel()){
 val user by vm.user.collectAsState(); val nav=rememberNavController()
 if(user==null){LoginScreen(vm)} else Scaffold(bottomBar={NavigationBar{
  listOf("home" to "Home","teams" to "Teams","standings" to "Standings","profile" to "Profile").forEach{(r,l)->NavigationBarItem(false,{nav.navigate(r){launchSingleTop=true}}, {Text(l.take(1))},label={Text(l)})}
 }}){p->NavHost(nav,"home",Modifier.padding(p)){composable("home"){HomeScreen(vm){nav.navigate("live/$it")}};composable("teams"){TeamsScreen(vm){nav.navigate("team/$it")}};composable("standings"){StandingsScreen(vm)};composable("profile"){ProfileScreen(vm){nav.navigate("admin")}};composable("team/{id}"){TeamDetail(vm,it.arguments?.getString("id").orEmpty()){id->nav.navigate("player/$id")}};composable("player/{id}"){PlayerDetail(vm,it.arguments?.getString("id").orEmpty())};composable("live/{id}"){LiveGameScreen(vm,it.arguments?.getString("id").orEmpty())};composable("admin"){AdminDashboard(vm)}}}
}
@Composable
fun LoginScreen(vm: HoopViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val credentialManager = remember {
        CredentialManager.create(context)
    }

    val authError by vm.authError.collectAsState()
    val authLoading by vm.authLoading.collectAsState()

    val courtBackground = Color(0xFF12151A)
    val courtLine = Color(0xFF27303A)
    val panelColor = Color(0xFF1D222B)
    val accentOrange = Color(0xFFFF4B2B)
    val basketballOrange = Color(0xFFE9822B)
    val titleColor = Color(0xFFFFFFFF)
    val mutedColor = Color(0xFF90A2BF)
    val footerColor = Color(0xFF596579)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(courtBackground)
    ) {
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val lineWidth = 2.dp.toPx()

            drawCircle(
                color = courtLine,
                radius = size.width * 0.48f,
                center = Offset(
                    x = size.width / 2f,
                    y = size.height * 0.90f
                ),
                style = Stroke(width = lineWidth)
            )

            drawCircle(
                color = courtLine,
                radius = size.width * 0.72f,
                center = Offset(
                    x = size.width / 2f,
                    y = size.height * 0.97f
                ),
                style = Stroke(width = lineWidth)
            )

            drawLine(
                color = courtLine,
                start = Offset(
                    x = 0f,
                    y = size.height * 0.65f
                ),
                end = Offset(
                    x = size.width * 0.18f,
                    y = size.height * 0.58f
                ),
                strokeWidth = lineWidth
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 22.dp,
                    end = 22.dp,
                    top = 28.dp,
                    bottom = 34.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(
                modifier = Modifier.weight(0.65f)
            )

            Canvas(
                modifier = Modifier.size(96.dp)
            ) {
                val strokeWidth = 2.dp.toPx()
                val radius = size.minDimension * 0.40f
                val centerPoint = center

                drawCircle(
                    color = basketballOrange,
                    radius = radius,
                    center = centerPoint,
                    style = Stroke(width = strokeWidth)
                )

                drawLine(
                    color = basketballOrange,
                    start = Offset(
                        x = centerPoint.x,
                        y = centerPoint.y - radius
                    ),
                    end = Offset(
                        x = centerPoint.x,
                        y = centerPoint.y + radius
                    ),
                    strokeWidth = strokeWidth
                )

                drawLine(
                    color = basketballOrange,
                    start = Offset(
                        x = centerPoint.x - radius,
                        y = centerPoint.y
                    ),
                    end = Offset(
                        x = centerPoint.x + radius,
                        y = centerPoint.y
                    ),
                    strokeWidth = strokeWidth
                )

                drawArc(
                    color = basketballOrange,
                    startAngle = -90f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(
                        x = centerPoint.x - radius,
                        y = centerPoint.y - radius
                    ),
                    size = androidx.compose.ui.geometry.Size(
                        width = radius,
                        height = radius * 2f
                    ),
                    style = Stroke(width = strokeWidth)
                )

                drawArc(
                    color = basketballOrange,
                    startAngle = 90f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(
                        x = centerPoint.x,
                        y = centerPoint.y - radius
                    ),
                    size = androidx.compose.ui.geometry.Size(
                        width = radius,
                        height = radius * 2f
                    ),
                    style = Stroke(width = strokeWidth)
                )
            }

            Spacer(
                modifier = Modifier.weight(0.60f)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = panelColor
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 10.dp
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 20.dp,
                            vertical = 28.dp
                        ),
                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "VDR Basketball Live",
                        color = titleColor,
                        style =
                            MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )

                    Box(
                        modifier = Modifier
                            .width(34.dp)
                            .height(2.dp)
                            .background(
                                color = accentOrange,
                                shape = RoundedCornerShape(2.dp)
                            )
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    Text(
                        text =
                            "Tournament management\nand live scores",
                        color = mutedColor,
                        style =
                            MaterialTheme.typography.bodyMedium,
                        textAlign =
                            androidx.compose.ui.text.style.TextAlign.Center,
                        lineHeight = 22.dp.value.sp
                    )

                    Spacer(
                        modifier = Modifier.height(26.dp)
                    )

                    Button(
                        onClick = {
                            scope.launch {
                                vm.clearAuthError()

                                try {
                                    val request =
                                        GetCredentialRequest.Builder()
                                            .addCredentialOption(
                                                GetGoogleIdOption
                                                    .Builder()
                                                    .setFilterByAuthorizedAccounts(
                                                        false
                                                    )
                                                    .setServerClientId(
                                                        context.getString(
                                                            com.flaviano
                                                                .hooplive
                                                                .R
                                                                .string
                                                                .default_web_client_id
                                                        )
                                                    )
                                                    .build()
                                            )
                                            .build()

                                    val result =
                                        credentialManager
                                            .getCredential(
                                                context = context,
                                                request = request
                                            )

                                    val googleCredential =
                                        GoogleIdTokenCredential
                                            .createFrom(
                                                result.credential.data
                                            )

                                    vm.signIn(
                                        googleCredential.idToken
                                    )
                                } catch (
                                    error:
                                        GetCredentialException
                                ) {
                                    vm.setAuthError(
                                        error.localizedMessage
                                            ?: error
                                                .javaClass
                                                .simpleName
                                    )
                                } catch (
                                    error: Exception
                                ) {
                                    vm.setAuthError(
                                        error.localizedMessage
                                            ?: "Unable to sign in."
                                    )
                                }
                            }
                        },
                        enabled = !authLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accentOrange,
                            contentColor = Color.White,
                            disabledContainerColor =
                                accentOrange.copy(
                                    alpha = 0.60f
                                ),
                            disabledContentColor =
                                Color.White.copy(
                                    alpha = 0.80f
                                )
                        ),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 2.dp
                        )
                    ) {
                        if (authLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(21.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )

                            Spacer(
                                modifier = Modifier.width(10.dp)
                            )

                            Text(
                                text = "Signing in...",
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Surface(
                                modifier = Modifier.size(23.dp),
                                color = Color.White,
                                shape = CircleShape
                            ) {
                                Box(
                                    contentAlignment =
                                        Alignment.Center
                                ) {
                                    Text(
                                        text = "G",
                                        color = accentOrange,
                                        fontWeight =
                                            FontWeight.Black,
                                        style =
                                            MaterialTheme
                                                .typography
                                                .labelLarge
                                    )
                                }
                            }

                            Spacer(
                                modifier = Modifier.width(11.dp)
                            )

                            Text(
                                text = "Continue with Google",
                                fontWeight = FontWeight.Bold,
                                style =
                                    MaterialTheme
                                        .typography
                                        .bodyLarge
                            )
                        }
                    }

                    if (!authError.isNullOrBlank()) {
                        Spacer(
                            modifier = Modifier.height(14.dp)
                        )

                        Text(
                            text = authError.orEmpty(),
                            color = Color(0xFFFF8A80),
                            style =
                                MaterialTheme.typography.bodySmall,
                            textAlign =
                                androidx.compose.ui.text.style
                                    .TextAlign.Center
                        )
                    }

                    Spacer(
                        modifier = Modifier.height(18.dp)
                    )

                    Text(
                        text =
                            "COURTSIDE ACCESS • LIVE TOURNAMENTS",
                        color = footerColor,
                        style =
                            MaterialTheme.typography.labelSmall,
                        textAlign =
                            androidx.compose.ui.text.style
                                .TextAlign.Center
                    )
                }
            }

            Spacer(
                modifier = Modifier.weight(0.35f)
            )
        }
    }
}

@Composable fun HomeScreen(vm:HoopViewModel,onGame:(String)->Unit){val games by vm.games.collectAsState(); val live=games.filter{it.status=="live"}; Page("Games"){if(live.isNotEmpty()){Text("LIVE NOW",color=Color.Red,fontWeight=FontWeight.Bold);live.forEach{GameCard(it,onGame)}};Text("Today's & upcoming",style=MaterialTheme.typography.titleLarge);games.filter{it.status!="live"}.forEach{GameCard(it,onGame)}}}
@Composable fun GameCard(g:GameSummary,onGame:(String)->Unit){Card(Modifier.fillMaxWidth().padding(vertical=6.dp).clickable{onGame(g.id)}){Column(Modifier.padding(16.dp)){Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text("${g.teamAName}  vs  ${g.teamBName}",fontWeight=FontWeight.Bold);Status(g.status)};Text("${g.date} ${g.time} • ${g.venue}",color=Color.Gray)}}}
@Composable fun Status(s:String){Surface(color=if(s=="live")Color.Red else Color(0xFFE5E7EB),shape=RoundedCornerShape(12.dp)){Text(s.uppercase(),Modifier.padding(horizontal=9.dp,vertical=3.dp),color=if(s=="live")Color.White else Color.DarkGray)} }
@Composable fun TeamsScreen(vm:HoopViewModel,onTeam:(String)->Unit){val teams by vm.teams.collectAsState();Page("Teams"){teams.forEach{Card(Modifier.fillMaxWidth().padding(5.dp).clickable{onTeam(it.id)}){Column(Modifier.padding(16.dp)){Text(it.name,fontWeight=FontWeight.Bold);Text("Coach: ${it.coachName} • ${it.division}")}}}}}
@Composable fun TeamDetail(vm:HoopViewModel,id:String,onPlayer:(String)->Unit){val t=vm.teams.collectAsState().value.firstOrNull{it.id==id};val ps=vm.players.collectAsState().value.filter{it.teamId==id};Page(t?.name?:"Team"){Text("Coach: ${t?.coachName.orEmpty()}");Text("Roster",style=MaterialTheme.typography.titleLarge);ps.forEach{ListItem(headlineContent={Text("#${it.jerseyNumber} ${it.name}")}, supportingContent={Text(it.position)}, modifier=Modifier.clickable{onPlayer(it.id)})}}}
@Composable fun PlayerDetail(vm:HoopViewModel,id:String){val p=vm.players.collectAsState().value.firstOrNull{it.id==id};Page(p?.name?:"Player"){Text("#${p?.jerseyNumber} • ${p?.position}");val s=p?.stats?:PlayerStats();StatGrid(listOf("PTS" to s.points,"REB" to s.rebounds,"AST" to s.assists,"STL" to s.steals,"BLK" to s.blocks,"GP" to s.gamesPlayed))}}
@Composable fun StatGrid(v:List<Pair<String,Int>>){v.chunked(3).forEach{r->Row(Modifier.fillMaxWidth()){r.forEach{(k,n)->Card(Modifier.weight(1f).padding(4.dp)){Column(Modifier.padding(14.dp),horizontalAlignment=Alignment.CenterHorizontally){Text("$n",style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold);Text(k)}}}}}}
@Composable
fun LiveGameScreen(
    vm: HoopViewModel,
    id: String
) {
    LaunchedEffect(id) {
        vm.watchGame(id)
    }

    val liveGame by vm.live.collectAsState()
    val gameEvents by vm.events.collectAsState()

    val gameSummary = vm.games
        .collectAsState()
        .value
        .firstOrNull { it.id == id }

    Page("Live Game") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Score(
                name = gameSummary?.teamAName ?: "Team A",
                n = liveGame?.teamAScore ?: 0
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Status(liveGame?.status ?: "scheduled")

                Text(
                    text = "Q${liveGame?.quarter ?: 1}"
                )

                Text(
                    text = clock(
                        liveGame?.clockSeconds ?: 600
                    ),
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            Score(
                name = gameSummary?.teamBName ?: "Team B",
                n = liveGame?.teamBScore ?: 0
            )
        }

        Spacer(
            modifier = Modifier.height(12.dp)
        )

        if (vm.canEdit) {
            ScorerPanel(
                vm = vm,
                id = id,
                g = gameSummary
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )
        }

        Text(
            text = "Play-by-play",
            style = MaterialTheme.typography.titleLarge
        )

        if (gameEvents.isEmpty()) {
            Text(
                text = "No game events yet.",
                color = Color.Gray,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        }

        gameEvents.forEach { event ->
            ListItem(
                headlineContent = {
                    Text(event.text)
                },
                supportingContent = {
                    Text(
                        "Q${event.quarter} • " +
                            clock(event.clockSeconds)
                    )
                }
            )
        }
    }
}

@Composable fun Score(name:String,n:Int){Column(horizontalAlignment=Alignment.CenterHorizontally){Text(name,fontWeight=FontWeight.Bold);Text("$n",style=MaterialTheme.typography.displayMedium,fontWeight=FontWeight.Black)}}
fun clock(s:Int)="%02d:%02d".format(s/60,s%60)
@Composable fun ScorerPanel(vm:HoopViewModel,id:String,g:GameSummary?){var tab by remember{mutableIntStateOf(0)};val players=vm.players.collectAsState().value.filter{it.teamId==(if(tab==0)g?.teamAId else g?.teamBId)};Card(Modifier.fillMaxWidth()){Column(Modifier.padding(12.dp)){Row{Button({tab=0}){Text(g?.teamAName?:"A")};Spacer(Modifier.width(8.dp));Button({tab=1}){Text(g?.teamBName?:"B")}};players.take(8).forEach{p->Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){Text("#${p.jerseyNumber} ${p.name}",Modifier.weight(1f));listOf(1,2,3).forEach{n->FilledTonalButton({vm.addScore(id,if(tab==0)"A" else "B",if(tab==0)g?.teamAId.orEmpty() else g?.teamBId.orEmpty(),p,n)},contentPadding=PaddingValues(10.dp)){Text("+$n")}}}};Row{listOf("live","halftime","finished").forEach{s->TextButton({vm.updateLive(id,mapOf("status" to s))}){Text(s)}}};Row{Button({vm.updateLive(id,mapOf("quarter" to ((vm.live.value?.quarter?:1)+1),"clockSeconds" to 600))}){Text("Next quarter")};Spacer(Modifier.width(8.dp));Button({vm.updateLive(id,mapOf("clockRunning" to !(vm.live.value?.clockRunning?:false)))}){Text(if(vm.live.value?.clockRunning==true)"Pause clock" else "Start clock")}}}}}
@Composable fun StandingsScreen(vm:HoopViewModel){val ts by vm.teams.collectAsState();Page("Standings & Leaders"){ts.sortedByDescending{it.wins}.forEachIndexed{i,t->ListItem(headlineContent={Text("${i+1}. ${t.name}")}, supportingContent={Text("${t.wins}-${t.losses}  DIFF ${t.pointsFor-t.pointsAgainst}")})};Text("Top Scorers",style=MaterialTheme.typography.titleLarge);vm.players.collectAsState().value.sortedByDescending{it.stats.points}.take(10).forEachIndexed{i,p->ListItem(headlineContent={Text("${i+1}. ${p.name}")}, supportingContent={Text("${p.stats.points} PTS")})}}}
@Composable fun ProfileScreen(vm:HoopViewModel,onAdmin:()->Unit){val u=vm.user.collectAsState().value;Page("Profile"){Text(u?.displayName.orEmpty(),style=MaterialTheme.typography.headlineSmall);Text(u?.email.orEmpty());Text("Role: ${u?.role}");if(vm.canEdit)Button(onAdmin){Text("Open Admin Dashboard")};OutlinedButton({FirebaseAuth.getInstance().signOut();vm.signedOut()}){Text("Sign out")}}}
@Composable fun AdminDashboard(vm:HoopViewModel){var name by remember{mutableStateOf("")};var type by remember{mutableStateOf("Team")};Page("Admin Dashboard"){Row{listOf("Tournament","Team","Player","Game").forEach{FilterChip(type==it,{type=it},{Text(it)},Modifier.padding(2.dp))}};OutlinedTextField(name,{name=it},label={Text("$type name / title")},modifier=Modifier.fillMaxWidth());Button({vm.quickCreate(type,name);name=""},enabled=name.isNotBlank()){Text("Create $type")};Text("For complete fields, extend the form using the included models and repository save methods.",color=Color.Gray)}}
@Composable fun Page(title:String,content:@Composable ColumnScope.()->Unit){LazyColumn(Modifier.fillMaxSize().padding(horizontal=16.dp),contentPadding=PaddingValues(vertical=18.dp)){item{Text(title,style=MaterialTheme.typography.headlineMedium,fontWeight=FontWeight.Black);Spacer(Modifier.height(12.dp));Column(content=content)}}}
