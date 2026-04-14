package ni.edu.uam.materialdesing

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

val Primary = Color(0xFFFF5722)
val OnPrimary = Color(0xFFFDFDFD)
val SurfaceColor = Color(0xFFF9F5FF)
val SurfaceContainerLow = Color(0xFFF2EFFF)
val SurfaceContainerHigh = Color(0xFFE2DFFF)
val OnSurfaceVariant = Color(0xFF595781)

enum class TaskStatus(val label: String) {
    EN_ESPERA("En espera"),
    EN_PROCESO("En proceso"),
    FINALIZADA("Finalizada")
}

data class TaskItem(
    val id: Int,
    val title: String,
    val description: String,
    val status: TaskStatus
)

enum class AppSection(val label: String, val icon: ImageVector) {
    HOME("HOME", Icons.Default.Home),
    WAITING("ESPERA", Icons.Default.Info),
    IN_PROGRESS("PROCESO", Icons.Default.PlayArrow),
    DONE("FIN", Icons.Default.CheckCircle)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                CuratorHubScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CuratorHubScreen() {
    var currentSection by remember { mutableStateOf(AppSection.HOME) }
    val tasks = remember { mutableStateListOf<TaskItem>() }
    var nextTaskId by remember { mutableIntStateOf(1) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun addTask(title: String, description: String) {
        tasks.add(
            TaskItem(
                id = nextTaskId,
                title = title,
                description = description,
                status = TaskStatus.EN_ESPERA
            )
        )
        nextTaskId += 1
        scope.launch { snackbarHostState.showSnackbar("Tarea guardada correctamente") }
    }

    fun updateTaskStatus(taskId: Int, newStatus: TaskStatus) {
        val index = tasks.indexOfFirst { it.id == taskId }
        if (index >= 0) {
            tasks[index] = tasks[index].copy(status = newStatus)
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Task Hub",
                        style = TextStyle(fontWeight = FontWeight.Black, fontSize = 20.sp),
                        color = Primary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Menu, contentDescription = null, tint = Primary)
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.AccountCircle, contentDescription = null, tint = Primary)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.White.copy(alpha = 0.7f)
                )
            )
        },
        bottomBar = {
            BottomNavigationBar(
                selectedSection = currentSection,
                onSectionSelected = { currentSection = it }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        when (currentSection) {
            AppSection.HOME -> HomeSection(
                paddingValues = paddingValues,
                tasks = tasks,
                onAddTask = ::addTask,
                onUpdateStatus = ::updateTaskStatus
            )

            AppSection.WAITING -> TaskStatusSection(
                title = "Tareas en espera",
                emptyMessage = "No hay tareas pendientes en espera.",
                status = TaskStatus.EN_ESPERA,
                tasks = tasks,
                paddingValues = paddingValues,
                onUpdateStatus = ::updateTaskStatus
            )

            AppSection.IN_PROGRESS -> TaskStatusSection(
                title = "Tareas en proceso",
                emptyMessage = "No hay tareas en proceso actualmente.",
                status = TaskStatus.EN_PROCESO,
                tasks = tasks,
                paddingValues = paddingValues,
                onUpdateStatus = ::updateTaskStatus
            )

            AppSection.DONE -> TaskStatusSection(
                title = "Tareas finalizadas",
                emptyMessage = "Aun no tienes tareas finalizadas.",
                status = TaskStatus.FINALIZADA,
                tasks = tasks,
                paddingValues = paddingValues,
                onUpdateStatus = ::updateTaskStatus
            )
        }
    }
}

@Composable
fun HomeSection(
    paddingValues: PaddingValues,
    tasks: List<TaskItem>,
    onAddTask: (String, String) -> Unit,
    onUpdateStatus: (Int, TaskStatus) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var titleError by remember { mutableStateOf<String?>(null) }
    var descriptionError by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceColor)
            .padding(paddingValues)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 20.dp, bottom = 100.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.LightGray.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Nueva tarea", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            titleError = null
                        },
                        label = { Text("Titulo") },
                        isError = titleError != null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (titleError != null) {
                        Text(titleError!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = description,
                        onValueChange = {
                            description = it
                            descriptionError = null
                        },
                        label = { Text("Descripcion") },
                        isError = descriptionError != null,
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (descriptionError != null) {
                        Text(descriptionError!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val cleanTitle = title.trim()
                            val cleanDescription = description.trim()

                            titleError = if (cleanTitle.length < 3) {
                                "El titulo debe tener al menos 3 caracteres."
                            } else {
                                null
                            }
                            descriptionError = if (cleanDescription.length < 5) {
                                "La descripcion debe tener al menos 5 caracteres."
                            } else {
                                null
                            }

                            if (titleError == null && descriptionError == null) {
                                onAddTask(cleanTitle, cleanDescription)
                                title = ""
                                description = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Primary,
                            contentColor = OnPrimary
                        )
                    ) {
                        Text("Guardar tarea")
                    }
                }
            }
        }

        item {
            Text(
                text = "Todas las tareas (${tasks.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color(0xFF2B2A51)
            )
        }

        if (tasks.isEmpty()) {
            item {
                EmptyListCard("Aun no has creado tareas. Agrega una desde el formulario.")
            }
        } else {
            items(tasks, key = { it.id }) { task ->
                TaskCard(task = task, onUpdateStatus = onUpdateStatus)
            }
        }
    }
}

@Composable
fun TaskStatusSection(
    title: String,
    emptyMessage: String,
    status: TaskStatus,
    tasks: List<TaskItem>,
    paddingValues: PaddingValues,
    onUpdateStatus: (Int, TaskStatus) -> Unit
) {
    val filteredTasks = tasks.filter { it.status == status }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceColor)
            .padding(paddingValues)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 20.dp, bottom = 100.dp)
    ) {
        item {
            Text(text = title, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, color = Color(0xFF2B2A51))
        }

        if (filteredTasks.isEmpty()) {
            item { EmptyListCard(emptyMessage) }
        } else {
            items(filteredTasks, key = { it.id }) { task ->
                TaskCard(task = task, onUpdateStatus = onUpdateStatus)
            }
        }
    }
}

@Composable
fun TaskCard(task: TaskItem, onUpdateStatus: (Int, TaskStatus) -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(task.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                AssistChip(
                    onClick = {},
                    label = { Text(task.status.label) },
                    leadingIcon = {
                        Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(task.description, color = OnSurfaceVariant)
            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                StatusButton("Espera", task.status == TaskStatus.EN_ESPERA) {
                    onUpdateStatus(task.id, TaskStatus.EN_ESPERA)
                }
                StatusButton("Proceso", task.status == TaskStatus.EN_PROCESO) {
                    onUpdateStatus(task.id, TaskStatus.EN_PROCESO)
                }
                StatusButton("Finalizada", task.status == TaskStatus.FINALIZADA) {
                    onUpdateStatus(task.id, TaskStatus.FINALIZADA)
                }
            }
        }
    }
}

@Composable
fun RowScope.StatusButton(text: String, selected: Boolean, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        enabled = !selected,
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) SurfaceContainerHigh else SurfaceContainerLow)
    ) {
        Text(text = text, color = if (selected) Primary else OnSurfaceVariant, fontSize = 12.sp)
    }
}

@Composable
fun EmptyListCard(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceContainerLow)
            .padding(18.dp)
    ) {
        Text(message, color = OnSurfaceVariant)
    }
}

@Composable
fun BottomNavigationBar(selectedSection: AppSection, onSectionSelected: (AppSection) -> Unit) {
    NavigationBar(
        containerColor = Color.White.copy(alpha = 0.95f),
        modifier = Modifier.clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
    ) {
        AppSection.entries.forEach { section ->
            val isSelected = selectedSection == section
            NavigationBarItem(
                selected = isSelected,
                onClick = { onSectionSelected(section) },
                icon = { Icon(section.icon, contentDescription = section.label) },
                label = { Text(section.label, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Primary,
                    selectedTextColor = Primary
                )
            )
        }
    }
}
