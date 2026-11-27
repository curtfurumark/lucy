package se.curtrune.lucy.screens.projects.composables

import android.widget.Toast
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import se.curtrune.lucy.app.LucindaApplication
import se.curtrune.lucy.classes.item.Item
import se.curtrune.lucy.composables.AddItemFab
import se.curtrune.lucy.composables.add_item.AddItemBottomSheet
import se.curtrune.lucy.composables.dialogs.ConfirmDeleteDialog
import se.curtrune.lucy.screens.top_appbar.FlexibleTopBar
import se.curtrune.lucy.screens.top_appbar.LucindaTopAppBar
import se.curtrune.lucy.screens.top_appbar.TopAppbarModule
import se.curtrune.lucy.screens.navigation.Route.ItemEditorNavKey
import se.curtrune.lucy.screens.projects.ProjectsChannel
import se.curtrune.lucy.screens.projects.ProjectsEvent
import se.curtrune.lucy.screens.projects.ProjectsViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectsScreen(onNavigate: (NavKey)->Unit){
    println("ProjectsScreen()")
    val viewModel: ProjectsViewModel = viewModel{
        ProjectsViewModel(LucindaApplication.appModule.repository)
    }
    val state by viewModel.state.collectAsState()
    var itemToDelete: Item? by remember {
        mutableStateOf(null)
    }
    var defaultItem by remember {
        mutableStateOf(Item())
    }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val topAppBarState = TopAppbarModule.topAppBarState.collectAsStateWithLifecycle()
    var showAddItemBottomSheet by remember { mutableStateOf(false) }
    var showConfirmDeleteDialog by remember { mutableStateOf(false) }
    var showAddChildDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    Scaffold(
        topBar = {
            FlexibleTopBar(
                scrollBehavior = scrollBehavior,
                content = {
                    LucindaTopAppBar(
                        state = topAppBarState.value,
                        onEvent = { appBarEvent ->
                            println("appBarEvent $appBarEvent")
                        })
                }, onEvent = { event ->
                    println("onEvent $event")
                }
            )
        }, floatingActionButton = {
            AddItemFab(onAddClick = {
                viewModel.onEvent(ProjectsEvent.ShowAddItemDialog)
            })
        }

    ) {padding->
        ProjectsList(state = state, onEvent = viewModel::onEvent, modifier = Modifier.padding(padding))
    }
    LaunchedEffect(viewModel) {
        viewModel.channel.collect { event ->
            when (event) {
                is ProjectsChannel.Edit -> {
                    onNavigate(ItemEditorNavKey(event.item))
                }

                ProjectsChannel.ShowAddItemDialog -> {
                    showAddItemBottomSheet = true
                }
                is ProjectsChannel.ShowMessage -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }

                is ProjectsChannel.Navigate -> {
                    onNavigate(event.key)
                }

                is ProjectsChannel.ConfirmDelete -> {
                    itemToDelete = event.item
                    showConfirmDeleteDialog = true
                }

                is ProjectsChannel.ShowAddChildDialog -> {
                    defaultItem = event.defaultItem
                    showAddChildDialog = true
                }
            }
        }
    }
    if( showAddItemBottomSheet){
        AddItemBottomSheet(
            defaultItemSettings = state.defaultItemSettings,
            onDismiss = {
                showAddItemBottomSheet = false
            },
            onSave = {
                viewModel.onEvent(ProjectsEvent.InsertItem(it))
                showAddItemBottomSheet = false
            }
        )
    }
    if( showConfirmDeleteDialog){
        println("showConfirmDeleteDialog")
        itemToDelete?.let {
            ConfirmDeleteDialog(item = it, onDismiss = {
                showConfirmDeleteDialog = false
            }, onConfirm = {
                showConfirmDeleteDialog = false
                viewModel.onEvent(ProjectsEvent.Delete(
                    item = it
                ))
            })
        }
    }
    if(showAddChildDialog){
        AddChildDialog(
            defaultItem = defaultItem,
            onDismiss = {
            showAddChildDialog = false
        }) {
            viewModel.onEvent(ProjectsEvent.AddChild(it))
            showAddChildDialog = false
        }
    }
}





