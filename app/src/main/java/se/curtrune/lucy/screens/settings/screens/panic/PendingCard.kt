package se.curtrune.lucy.screens.settings.screens.panic

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import se.curtrune.lucy.classes.PanicOption

@Composable
fun PendingCard(state: PanicSettingState, onChecked: (Boolean)-> Unit){
    var checked by remember {
        mutableStateOf(state.panicOption == PanicOption.PENDING)
    }
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically)
        {
            Text(text = "Pending")
            Checkbox(checked = checked, onCheckedChange = {
                checked = it
                onChecked(it)
            })
        }
    }
}