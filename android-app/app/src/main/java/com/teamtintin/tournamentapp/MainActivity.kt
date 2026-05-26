package com.teamtintin.tournamentapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import androidx.compose.ui.text.input.PasswordVisualTransformation
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TournamentTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun TournamentTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF00897B),
            secondary = Color(0xFF00C853),
            surfaceVariant = Color(0xFFF5F5F5)
        ),
        content = content
    )
}

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Tournaments : Screen("tournaments", "Tournois", Icons.Default.EmojiEvents)
    object Matches : Screen("matches", "Matchs", Icons.Default.CalendarMonth)
    object Profile : Screen("profile", "Mon Équipe", Icons.Default.PersonOutline)
    object Standings : Screen("standings", "Classement", Icons.Default.Leaderboard)
    object TournamentDetail : Screen("tournament_detail/{id}", "Détail", Icons.Default.Info)
}

@Composable
fun MainApp() {
    var isLoggedIn by remember { mutableStateOf(AuthManager.isLogged()) }
    var isRegistering by remember { mutableStateOf(false) }
    
    if (!isLoggedIn) {
        if (isRegistering) {
            RegisterScreen(
                onRegisterSuccess = { isLoggedIn = true },
                onBackToLogin = { isRegistering = false }
            )
        } else {
            LoginScreen(
                onLoginSuccess = { isLoggedIn = true },
                onNavigateToRegister = { isRegistering = true }
            )
        }
        return
    }

    val navController = rememberNavController()
    
    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                
                val items = listOf(Screen.Tournaments, Screen.Standings, Screen.Matches, Screen.Profile)
                items.forEach { screen ->
                    val isSelected = currentRoute == screen.route
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = null, tint = if (isSelected) Color(0xFF00897B) else Color.Gray) },
                        label = { Text(screen.title, color = if (isSelected) Color(0xFF00897B) else Color.Gray) },
                        selected = isSelected,
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(indicatorColor = Color(0xFFE0F2F1))
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(navController, startDestination = Screen.Tournaments.route, Modifier.padding(innerPadding)) {
            composable(Screen.Tournaments.route) { 
                TournamentListScreen { id -> 
                    navController.navigate("tournament_detail/$id")
                } 
            }
            composable(Screen.Standings.route) { StandingsScreen() }
            composable(Screen.Matches.route) { MatchesScreen() }
            composable(Screen.Profile.route) { ProfileScreen() }
            composable(
                route = Screen.TournamentDetail.route,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getLong("id") ?: 0L
                TournamentDetailScreen(id) { navController.popBackStack() }
            }
        }
    }
}

@Composable
fun ZestSportHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF004D40), Color(0xFF00897B))
                )
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("ZestSport", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text("Gérez vos tournois", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                }
            }
            Row {
                IconButton(onClick = {}) {
                    Icon(Icons.Outlined.Notifications, contentDescription = null, tint = Color.White)
                }
                IconButton(onClick = {}) {
                    Icon(Icons.Outlined.PersonOutline, contentDescription = null, tint = Color.White)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.2f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Rechercher...", color = Color.White.copy(alpha = 0.7f))
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.2f)
            ) {
                IconButton(onClick = {}) {
                    Icon(Icons.Default.Tune, contentDescription = null, tint = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentListScreen(onTournamentClick: (Long) -> Unit) {
    var tournaments by remember { mutableStateOf<List<TournamentDto>>(emptyList()) }

    LaunchedEffect(Unit) {
        tournaments = try {
            RetrofitClient.apiService.getTournaments()
        } catch (_: Exception) {
            listOf(
                TournamentDto(1, "Tournoi Football Amateur", "Football", "Round Robin", "Ouvert", 8, "15 Juin 2025", "50€"),
                TournamentDto(2, "Championnat Basket 3x3", "Basketball", "Élimination", "Ouvert", 16, "22 Juin 2025", "40€"),
                TournamentDto(3, "Coupe Volleyball Été", "Volleyball", "Round Robin", "Complet", 12, "5 Juillet 2025", "35€")
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA))) {
        ZestSportHeader()
        
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Tournois disponibles", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Inscrivez-vous maintenant", color = Color.Gray, fontSize = 14.sp)
                }
                if (AuthManager.user?.role == "organisateur") {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF00897B),
                        modifier = Modifier.size(40.dp)
                    ) {
                        IconButton(onClick = {}) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(tournaments) { tournament ->
                    TournamentCard(tournament) { onTournamentClick(tournament.id) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentCard(tournament: TournamentDto, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val sportIcon = when (tournament.sport.lowercase()) {
                "football" -> "⚽"
                "basketball" -> "🏀"
                "volleyball" -> "🏐"
                else -> "🏆"
            }
            
            Surface(
                modifier = Modifier.size(60.dp),
                shape = CircleShape,
                color = Color.White,
                border = boxShadow(Color.LightGray.copy(alpha = 0.2f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(sportIcon, fontSize = 32.sp)
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tournament.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                    
                    val statusColor = if (tournament.status == "Ouvert") Color(0xFFE8F5E9) else Color(0xFFF5F5F5)
                    val statusTextColor = if (tournament.status == "Ouvert") Color(0xFF2E7D32) else Color.Gray
                    
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = statusColor
                    ) {
                        Text(
                            text = tournament.status,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 12.sp,
                            color = statusTextColor
                        )
                    }
                }
                
                Text("${tournament.sport} • ${tournament.format}", color = Color(0xFF90A4AE), fontSize = 14.sp)
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Groups, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                    Text(" ${tournament.participantsCount} équipes", color = Color.Gray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                    Text(" ${tournament.date}", color = Color.Gray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("$ ", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(tournament.price, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

// Helper for border simulation
fun boxShadow(color: Color) = androidx.compose.foundation.BorderStroke(1.dp, color)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentDetailScreen(id: Long, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Détails du Tournoi") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).padding(16.dp)) {
            Text("Détails de la compétition", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    ProfileItem("Identifiant", "#$id")
                    ProfileItem("Nom du Tournoi", "Tournoi Football Amateur")
                    ProfileItem("Sport", "Football")
                    ProfileItem("Format", "Round Robin")
                    ProfileItem("Statut", "Ouvert")
                    ProfileItem("Équipes inscrites", "8 / 12")
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { /* Action inscription */ }, 
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B))
            ) {
                Text("S'inscrire au tournoi")
            }
        }
    }
}

@Composable
fun StandingsScreen() {
    val standings = listOf(
        TeamStanding(1, "Titans FC", 12, 4, 4, 0, 0),
        TeamStanding(2, "Spartans", 9, 4, 3, 0, 1),
        TeamStanding(3, "Phoenix", 6, 4, 2, 0, 2),
        TeamStanding(4, "Dragons", 3, 4, 1, 0, 3),
        TeamStanding(5, "Eagles", 0, 4, 0, 0, 4)
    )

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFF8F9FA))) {
        ZestSportHeader()
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Classement Général", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Pos", modifier = Modifier.weight(0.12f), fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 12.sp)
                        Text("Équipe", modifier = Modifier.weight(0.40f), fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 12.sp)
                        Text("MJ", modifier = Modifier.weight(0.08f), fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 12.sp)
                        Text("G", modifier = Modifier.weight(0.08f), fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 12.sp)
                        Text("N", modifier = Modifier.weight(0.08f), fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 12.sp)
                        Text("P", modifier = Modifier.weight(0.08f), fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 12.sp)
                        Text("Pts", modifier = Modifier.weight(0.16f), fontWeight = FontWeight.Bold, color = Color.Gray, fontSize = 12.sp)
                    }
                    
                    HorizontalDivider(color = Color(0xFFEEEEEE), thickness = 1.dp)
                    
                    LazyColumn {
                        items(standings) { team ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${team.rank}", modifier = Modifier.weight(0.12f), fontWeight = FontWeight.Bold)
                                Text(team.name, modifier = Modifier.weight(0.40f), fontWeight = FontWeight.Medium)
                                Text("${team.played}", modifier = Modifier.weight(0.08f), fontSize = 13.sp)
                                Text("${team.won}", modifier = Modifier.weight(0.08f), fontSize = 13.sp)
                                Text("${team.drawn}", modifier = Modifier.weight(0.08f), fontSize = 13.sp)
                                Text("${team.lost}", modifier = Modifier.weight(0.08f), fontSize = 13.sp)
                                Text("${team.points}", modifier = Modifier.weight(0.16f), fontWeight = FontWeight.Bold, color = Color(0xFF00897B))
                            }
                            if (team.rank < standings.size) {
                                HorizontalDivider(color = Color(0xFFF5F5F5), thickness = 1.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MatchesScreen() {
    Column(modifier = Modifier.fillMaxSize()) {
        ZestSportHeader()
        Column(modifier = Modifier.padding(16.dp)) {
            Text("⚽ Matchs Récents", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            repeat(3) {
                MatchCard()
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun MatchCard() {
    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("FINI", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(40.dp).background(Color(0xFFF5F5F5), CircleShape), contentAlignment = Alignment.Center) {
                        Text("A")
                    }
                    Text("Équipe A", fontWeight = FontWeight.Bold)
                }
                Text("2 - 1", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(40.dp).background(Color(0xFFF5F5F5), CircleShape), contentAlignment = Alignment.Center) {
                        Text("B")
                    }
                    Text("Équipe B", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ProfileScreen() {
    val user = AuthManager.user
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        ZestSportHeader()
        Spacer(modifier = Modifier.height(24.dp))
        Box(modifier = Modifier.size(100.dp).background(Color(0xFF00897B), CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Group, contentDescription = null, modifier = Modifier.size(50.dp), tint = Color.White)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(user?.name ?: "Équipe des Titans", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Rôle : ${user?.role ?: "Joueur"} • ID #${user?.id ?: 2024}", color = Color.Gray)
        
        Spacer(modifier = Modifier.height(32.dp))
        
        OutlinedCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Détails de l'équipe", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                ProfileItem("Email", user?.email ?: "jean.dupont@test.com")
                ProfileItem("Capitaine", "Jean Dupont")
                ProfileItem("Membres", "12 joueurs")
                ProfileItem("Tournois rejoints", "3")
            }
        }
    }
}

@Composable
fun LoginScreen(onLoginSuccess: () -> Unit, onNavigateToRegister: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.EmojiEvents,
            contentDescription = null,
            tint = Color(0xFF00897B),
            modifier = Modifier.size(80.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("ZestSport", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Connectez-vous pour continuer", color = Color.Gray)
        
        Spacer(modifier = Modifier.height(32.dp))
        
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Mot de passe") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        
        if (errorMessage != null) {
            Text(errorMessage!!, color = Color.Red, modifier = Modifier.padding(top = 8.dp))
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = {
                isLoading = true
                errorMessage = null
                scope.launch {
                    try {
                        val response = RetrofitClient.apiService.login(LoginRequest(email, password))
                        AuthManager.token = response.token
                        AuthManager.user = response.user
                        onLoginSuccess()
                    } catch (e: Exception) {
                        println(e.message)
                        errorMessage = "Échec de connexion : Vérifiez vos identifiants"
                    } finally {
                        isLoading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B)),
            enabled = !isLoading
        ) {
            if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            else Text("Se connecter")
        }

        Spacer(modifier = Modifier.height(16.dp))
        
        TextButton(onClick = onNavigateToRegister) {
            Text("Pas encore de compte ? S'inscrire", color = Color(0xFF00897B))
        }
    }
}

@Composable
fun RegisterScreen(onRegisterSuccess: () -> Unit, onBackToLogin: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("joueur") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val roles = listOf("joueur", "organisateur", "arbitre")
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Créer un compte", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Rejoignez la communauté ZestSport", color = Color.Gray)
        
        Spacer(modifier = Modifier.height(32.dp))
        
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nom complet / Équipe") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Mot de passe") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = role.replaceFirstChar { it.uppercase() },
                onValueChange = { },
                readOnly = true,
                label = { Text("Rôle") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    IconButton(onClick = { expanded = true }) {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                }
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.fillMaxWidth(0.8f)
            ) {
                roles.forEach { r ->
                    DropdownMenuItem(
                        text = { Text(r.replaceFirstChar { it.uppercase() }) },
                        onClick = {
                            role = r
                            expanded = false
                        }
                    )
                }
            }
        }
        
        if (errorMessage != null) {
            Text(errorMessage!!, color = Color.Red, modifier = Modifier.padding(top = 8.dp))
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = {
                isLoading = true
                errorMessage = null
                scope.launch {
                    try {
                        val response = RetrofitClient.apiService.register(
                            RegisterRequest(name, email, password, role)
                        )
                        AuthManager.token = response.token
                        AuthManager.user = response.user
                        onRegisterSuccess()
                    } catch (e: Exception) {
                        println(e.message)
                        errorMessage = "Échec de l'inscription : Erreur réseau ou email déjà utilisé"
                    } finally {
                        isLoading = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B)),
            enabled = !isLoading
        ) {
            if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            else Text("S'inscrire")
        }

        Spacer(modifier = Modifier.height(16.dp))
        
        TextButton(onClick = onBackToLogin) {
            Text("Déjà un compte ? Se connecter", color = Color(0xFF00897B))
        }
    }
}

@Composable
fun ProfileItem(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray)
        Text(value, fontWeight = FontWeight.Medium)
    }
}
