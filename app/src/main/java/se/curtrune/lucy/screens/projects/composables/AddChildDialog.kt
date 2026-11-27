package se.curtrune.lucy.screens.projects.composables

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import se.curtrune.lucy.classes.item.Item

@Composable
fun AddChildDialog(defaultItem: Item, onDismiss: ()->Unit, onAdd: (Item)->Unit){
    val item by remember {
        mutableStateOf(defaultItem)
    }
    var heading by remember {
        mutableStateOf("")
    }
    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth()){
            Text(text = "add child to ${defaultItem.parentId}")
            defaultItem.parent?.let {
                Text(text = "add child to ${defaultItem.parent!!.heading}")
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = heading,
                onValueChange = {
                    heading = it
                    item.heading = it
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Button(onClick = {
                    onDismiss()
                }) {
                    Text(text = "cancel")
                }
                Spacer(modifier = Modifier.weight(1f))
                Button(onClick = {
                    onAdd(item)
                }) {
                    Text(text = "add")
                }
            }
        }
    }

}