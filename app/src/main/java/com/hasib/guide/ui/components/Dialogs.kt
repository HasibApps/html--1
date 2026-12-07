package com.hasib.guide.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.hasib.guide.ui.theme.DangerRed
import com.hasib.guide.ui.theme.EmeraldBrand

/** রেফারেন্স অ্যাপের মতো অ্যাডমিন পাসওয়ার্ড ডায়ালগ */
@Composable
fun AdminPasswordDialog(
    actionName: String,
    onDismiss: () -> Unit,
    onUnlocked: () -> Unit
) {
    var input by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }

    fun submit() {
        if (input.trim() == "hasib99") onUnlocked() else error = true
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .background(DangerRed.copy(alpha = 0.13f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = DangerRed, modifier = Modifier.size(26.dp))
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "অ্যাডমিন পাসওয়ার্ড প্রয়োজন",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "\"$actionName\" ব্যবহারের জন্য অনুমোদিত অ্যাডমিন পাসওয়ার্ড দিন।",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it; error = false },
                    label = { Text("পাসওয়ার্ড") },
                    placeholder = { Text("পাসওয়ার্ড লিখুন") },
                    singleLine = true,
                    isError = error,
                    visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    trailingIcon = {
                        IconButton(onClick = { visible = !visible }) {
                            Icon(
                                imageVector = if (visible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = null
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (error) {
                    Spacer(Modifier.height(6.dp))
                    Text("ভুল পাসওয়ার্ড! আবার চেষ্টা করুন।", color = DangerRed, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Text("বাতিল", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.width(6.dp))
                    Button(
                        onClick = { submit() },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldBrand),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("আনলক করুন", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/** স্মার্ট লিংক / টাইটেল ম্যাপিং ডায়ালগ */
@Composable
fun MappingDialog(
    title: String,
    hint: String,
    initial: String,
    help: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var text by remember { mutableStateOf(initial) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(4.dp))
                Text(help, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 16.sp)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text(hint, fontSize = 11.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 150.dp, max = 300.dp),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp),
                    minLines = 6
                )
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("বাতিল") }
                    Spacer(Modifier.width(6.dp))
                    Button(
                        onClick = { onSave(text) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldBrand),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("সেভ", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/** সাধারণ টেক্সট ইনপুট ডায়ালগ (অধ্যায় যোগ / নাম পরিবর্তন / লেকচার টাইটেল) */
@Composable
fun TextInputDialog(
    title: String,
    label: String,
    initial: String,
    confirm: String = "সেভ",
    multiline: Boolean = false,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var value by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                label = { Text(label) },
                singleLine = !multiline,
                minLines = if (multiline) 5 else 1,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { if (value.isNotBlank()) onConfirm(value.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldBrand)
            ) { Text(confirm, color = Color.White) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}

/** PDF যোগ করার ডায়ালগ (টাইটেল + লিংক) */
@Composable
fun AddPdfDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, link: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var link by remember { mutableStateOf("") }
    var showHelp by remember { mutableStateOf(false) }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp).verticalScroll(rememberScrollState())) {
                Text("নতুন PDF যোগ করুন", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(4.dp))
                Text(
                    "PDF-এর নাম ও Google Drive / সরাসরি PDF লিংক দিন।",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("PDF-এর টাইটেল") },
                    placeholder = { Text("যেমন: অধ্যায় ১") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = link,
                    onValueChange = { link = it },
                    label = { Text("PDF লিংক (Drive / Direct)") },
                    placeholder = { Text("https://drive.google.com/file/d/…") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 12.sp)
                )
                if (showHelp) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = EmeraldBrand.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, EmeraldBrand.copy(alpha = 0.25f))
                    ) {
                        Text(
                            "Google Drive ফাইল অবশ্যই \"Anyone with the link\" শেয়ার করা থাকতে হবে। " +
                                "নাহলে ডাউনলোড ও প্রিভিউ কাজ করবে না।",
                            fontSize = 10.sp,
                            color = EmeraldBrand,
                            lineHeight = 15.sp,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { showHelp = !showHelp }) {
                        Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFF6B7A93), modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("সাহায্য", fontSize = 10.sp, color = Color(0xFF6B7A93))
                    }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text("বাতিল") }
                    Spacer(Modifier.width(6.dp))
                    Button(
                        onClick = { if (title.isNotBlank()) onConfirm(title.trim(), link.trim()) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldBrand),
                        shape = RoundedCornerShape(10.dp)
                    ) { Text("যোগ করুন", color = Color.White, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

/** নিশ্চিতকরণ ডায়ালগ */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String = "হ্যাঁ, মুছুন",
    danger: Boolean = true,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontSize = 15.sp, fontWeight = FontWeight.Bold) },
        text = { Text(message, fontSize = 12.sp, lineHeight = 18.sp) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = if (danger) DangerRed else EmeraldBrand)
            ) { Text(confirmText, color = Color.White) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}
