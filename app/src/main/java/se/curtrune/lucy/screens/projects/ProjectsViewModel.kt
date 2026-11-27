package se.curtrune.lucy.screens.projects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import se.curtrune.lucy.classes.State
import se.curtrune.lucy.persist.SettingsStore
import se.curtrune.lucy.classes.item.Item
import se.curtrune.lucy.screens.top_appbar.TopAppBarEvent
import se.curtrune.lucy.persist.Repository
import se.curtrune.lucy.screens.navigation.Route
import se.curtrune.lucy.screens.projects.composables.DropDownItems
import java.time.LocalDate
import java.time.LocalTime

class ProjectsViewModel(private val repository: Repository) : ViewModel() {
    val _state = MutableStateFlow(ProjectsState())
    private val _channel = Channel<ProjectsChannel>()
    val channel = _channel.receiveAsFlow()
    val state = _state.asStateFlow()
    //private var items: List<Item> = emptyList()
    private var currentParent: Item? = null
    private var numberTabs = 0
    init {
        println("ProjectsViewModel() init{}")
        currentParent = repository.getRootItem(SettingsStore.Root.PROJECTS)
        if(currentParent== null){
            message("projects root not found")
        }
        //items = repository.selectChildren(currentParent)
        _state.update{
            it.copy(
                items = repository.selectChildren(currentParent),
                currentParent = currentParent,
                tabs = it.tabs + ProjectTab(parent = currentParent, index = numberTabs++)
            )
        }
    }

    fun filter(filter: String) {
    /**    val filteredItems = items.filter { item-> item.contains(filter) }
           _state.update {
            it.copy(
                items = filteredItems
            )
        }*/
    }

    fun onEvent(event: ProjectsEvent){
        when(event){
            is ProjectsEvent.Delete -> delete(event.item)
            is ProjectsEvent.ShowAddItemDialog -> {
                showAddItemDialog()
            }
            is ProjectsEvent.OnItemClick -> { onItemClick(event.item) }
            is ProjectsEvent.UpdateItem -> {updateItem(event.item)}
            is ProjectsEvent.OnLongItemClick -> { onLongItemClick(event.item)}
            is ProjectsEvent.OnTabClick -> { onTabClick(event.tab) }
            is ProjectsEvent.InsertItem -> {insertItem(event.item)}
            is ProjectsEvent.RequestDelete -> requestDelete(event.item)
            is ProjectsEvent.OnDropDownItemClicked -> onDropDownItemClicked(event.item,event.action)
            is ProjectsEvent.AddChild -> addChild(event.parent)
            is ProjectsEvent.OnAddChildClicked -> onAddChildClicked(event.item)
        }
    }
    fun onEvent(event: TopAppBarEvent){
        when(event){
            is TopAppBarEvent.OnSearch -> {filter(event.filter)}
            else -> {
                message("top bar event not implemented")
            }
        }
    }
    private fun addChild(child: Item){
        viewModelScope.launch {
            if( currentParent == null){
                _channel.send(ProjectsChannel.ShowMessage("currentParent is null"))
            }else {
                currentParent= child.parent
                currentParent?.let { repository.insertChild(it, child) }
                setParent(currentParent!!)
            }
        }
    }
    private fun delete(item: Item) {
        println("...delete(${item.heading})")
        val deleted = repository.delete(item)
        if( !deleted){
            println("error deleting item")
            viewModelScope.launch {
                _channel.send(ProjectsChannel.ShowMessage("error deleting item"))
            }
        }
    }

    private fun insertItem(item: Item) {
        if(currentParent == null){
            message("current parent is null...")
            return
        }
        item.parentId = currentParent!!.id
        println("...insertItem(${item.heading})")
        println(" parent id: ${item.parentId}")
        val itemWithID = repository.insertChild(currentParent!!, item)
        message("inserted ${item.heading}, parentID ${item.parentId}")
        _state.update {
            it.copy(
                items = selectChildren(currentParent!!)
            )
        }
    }
    private fun message(message: String){
        println("...message:(${message})")
        viewModelScope.launch {
            _channel.send(ProjectsChannel.ShowMessage(message))
        }
    }
    private fun onAddChildClicked(parent: Item){
        println("onAddChildClicked()")
        val defaultItem = Item()
        defaultItem.parentId = parent.id
        defaultItem.parent = parent
        viewModelScope.launch {
            _channel.send(ProjectsChannel.ShowAddChildDialog(defaultItem))
        }
    }
    private fun onDropDownItemClicked(item: Item ,action: DropDownItems){
        println("onDropDownItemClicked()")
        when(action){
            DropDownItems.ADD_CHILD -> {
                viewModelScope.launch {
                    _channel.send(ProjectsChannel.ShowMessage("not implemented"))
                }
            }
            DropDownItems.ADD_LIST -> {
                viewModelScope.launch {
                    _channel.send(ProjectsChannel.Navigate(
                        key = Route.EditListNavKey(item)
                    ))
                }
            }
        }
    }

    private fun requestDelete(item: Item){
        println("...requestDelete(${item.heading})")
        viewModelScope.launch {
            _channel.send(ProjectsChannel.ConfirmDelete(item))
        }

    }
    private fun selectChildren(parent: Item): List<Item>{
        return repository.selectChildren(parent)
    }

    private fun showAddItemDialog() {
        println("...showAddItemDialog()")
        _state.update {
            it.copy(
            defaultItemSettings = it.defaultItemSettings.copy(
                parent = currentParent,
                isEvent = false,
                item = Item().also { item->
                    item.targetDate = LocalDate.of(0, 1, 1)
                    item.targetTime = LocalTime.ofSecondOfDay(0)
                    item.parent = currentParent
                }
            ))}
        viewModelScope.launch {
            _channel.send(ProjectsChannel.ShowAddItemDialog)
        }
    }

    private fun onTabClick(tab: ProjectTab) {
        println("...onTabClick($tab,   ${tab.index})")
        val tabs = state.value.tabs.filter { it.index < tab.index +1 }
        numberTabs = tabs.size
        _state.update {
            it.copy(
                currentParent = tab.parent,
                items = repository.selectChildren(tab.parent),
                tabs = tabs
            )
        }
    }

    private fun onLongItemClick(item: Item) {
        println("...onLongItemClick(${item.heading})")
        viewModelScope.launch {
            _channel.send(ProjectsChannel.Edit(item))
        }
    }
    private fun setParent(parent: Item){
        currentParent = parent
        _state.update{
            it.copy(
                items = repository.selectChildren(parent),
                currentParent = parent,
                tabs = it.tabs + ProjectTab(parent = parent, index = numberTabs++))
        }
    }

    private fun updateItem(item: Item) {
        println("...updateItem(${item.heading})")
        val rowsAffected = repository.update(item)
        if( rowsAffected != 1){
            println("error updating item")
            message("error updating item")
        }else{
            message(" is done ${item.isDone}, ${item.heading}")
        }
        //refresh()
        val savedItem = repository.selectItem(item.id)
        message("saved item ${savedItem?.isDone}")
    }

    private fun onItemClick(item: Item){
        println("...onItemClick(${item.heading})")
        if(item.hasChild()){
            currentParent = item
            //items = repository.selectChildren(item)
            _state.update{
                it.copy(
                    items = repository.selectChildren(item),
                    currentParent = item,
                    tabs = it.tabs + ProjectTab(parent = item, index = numberTabs++))
            }
        }else{
            viewModelScope.launch {
                _channel.send(ProjectsChannel.Edit(item))
            }
        }
    }

    class Factory(private val repository: Repository) :
        ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ProjectsViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return ProjectsViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
