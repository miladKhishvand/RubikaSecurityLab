
package com.milad.rubikalab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Teal = Color(0xFF168C83)
private val Pale = Color(0xFFEAF6F4)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                RubikaLabApp()
            }
        }
    }
}

private data class Chat(
    val name: String,
    val message: String,
    val time: String
)

@Composable
fun RubikaLabApp() {
    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var page by remember { mutableStateOf("phone") }
    var selectedChat by remember { mutableStateOf<Chat?>(null) }
    var notice by remember { mutableStateOf("") }

    val chats = remember {
        listOf(
            Chat("گروه آزمایشگاه", "به آزمایشگاه امنیت خوش آمدید", "۲۰:۱۰"),
            Chat("علی", "سلام، پیام آزمایشی", "۱۹:۴۵"),
            Chat("پشتیبانی Lab", "این یک حساب ساختگی است", "دیروز")
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF7FAFA)
    ) {
        when (page) {
            "phone" -> LoginScreen(
                phone = phone,
                onPhone = { phone = it },
                onContinue = {
                    if (phone.length == 10 && phone.all(Char::isDigit)) {
                        page = "otp"
                        notice = ""
                    } else {
                        notice = "شماره را بدون صفر و با ۱۰ رقم وارد کن."
                    }
                },
                notice = notice
            )

            "otp" -> OtpScreen(
                otp = otp,
                onOtp = { otp = it },
                onBack = { page = "phone" },
                onVerify = {
                    if (otp == "123456") {
                        page = "home"
                        notice = ""
                    } else {
                        notice = "کد آزمایشی نادرست است."
                    }
                },
                notice = notice
            )

            "home" -> HomeScreen(
                chats = chats,
                onChat = {
                    selectedChat = it
                    page = "chat"
                },
                onProfile = { page = "profile" }
            )

            "chat" -> selectedChat?.let {
                ChatScreen(
                    chat = it,
                    onBack = { page = "home" }
                )
            }

            "profile" -> ProfileScreen(
                phone = "+98 $phone",
                onBack = { page = "home" },
                onLogout = {
                    phone = ""
                    otp = ""
                    page = "phone"
                    notice = ""
                }
            )
        }
    }
}

@Composable
private fun LoginScreen(
    phone: String,
    onPhone: (String) -> Unit,
    onContinue: () -> Unit,
    notice: String
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Logo()

        Spacer(Modifier.height(24.dp))

        Text(
            "به پیام‌رسان آزمایشگاهی خوش آمدی",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "برای شروع شماره موبایل خودت را وارد کن",
            color = Color.Gray
        )

        Spacer(Modifier.height(28.dp))

        OutlinedTextField(
            value = phone,
            onValueChange = {
                if (it.length <= 10 && it.all(Char::isDigit)) {
                    onPhone(it)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("شماره موبایل") },
            prefix = { Text("+98  ") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone
            ),
            singleLine = true
        )

        if (notice.isNotBlank()) {
            Text(notice, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(18.dp))

        Button(
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Teal
            )
        ) {
            Text("دریافت کد آزمایشی")
        }

        Spacer(Modifier.height(16.dp))

        Text(
            "نسخه آموزشی؛ پیامک واقعی ارسال نمی‌شود.",
            color = Color.Gray,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun OtpScreen(
    otp: String,
    onOtp: (String) -> Unit,
    onBack: () -> Unit,
    onVerify: () -> Unit,
    notice: String
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.Start)
        ) {
            Icon(Icons.Default.ArrowBack, "بازگشت")
        }

        Logo()

        Spacer(Modifier.height(20.dp))

        Text(
            "تأیید شماره موبایل",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            "کد آزمایشی را وارد کن: 123456",
            color = Color.Gray
        )

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = otp,
            onValueChange = {
                if (it.length <= 6 && it.all(Char::isDigit)) {
                    onOtp(it)
                }
            },
            label = { Text("کد شش‌رقمی") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            )
        )

        if (notice.isNotBlank()) {
            Text(notice, color = MaterialTheme.colorScheme.error)
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onVerify,
            colors = ButtonDefaults.buttonColors(
                containerColor = Teal
            )
        ) {
            Text("تأیید و ورود")
        }
    }
}

@Composable
private fun HomeScreen(
    chats: List<Chat>,
    onChat: (Chat) -> Unit,
    onProfile: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {

        Row(
            Modifier
                .fillMaxWidth()
                .background(Teal)
                .padding(horizontal = 18.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "پیام‌رسان آزمایشگاهی",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "Rubika Security Lab",
                    color = Color.White.copy(alpha = .8f),
                    fontSize = 12.sp
                )
            }

            IconButton(onClick = onProfile) {
                Icon(
                    Icons.Default.Person,
                    "پروفایل",
                    tint = Color.White
                )
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("💬", fontSize = 20.sp)

            Spacer(Modifier.width(8.dp))

            Text(
                "گفت‌وگوها",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }

        LazyColumn {
            items(chats) { chat ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onChat(chat) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(48.dp)
                            .background(Pale, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            chat.name.take(1),
                            color = Teal,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(Modifier.weight(1f)) {
                        Text(
                            chat.name,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            chat.message,
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }

                    Text(
                        chat.time,
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }

                HorizontalDivider(color = Color(0xFFE8EEEE))
            }
        }

        Spacer(Modifier.weight(1f))

        Text(
            "محیط تمرینی محلی — اطلاعات واقعی ارسال نمی‌شود",
            Modifier
                .align(Alignment.CenterHorizontally)
                .padding(12.dp),
            color = Color.Gray,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun ChatScreen(
    chat: Chat,
    onBack: () -> Unit
) {
    var message by remember { mutableStateOf("") }

    val messages = remember {
        mutableStateListOf(
            "سلام! این گفت‌وگوی آزمایشی است.",
            "برای تست امنیت اپلیکیشن آماده‌ای؟"
        )
    }

    Column(Modifier.fillMaxSize()) {

        Row(
            Modifier
                .fillMaxWidth()
                .background(Teal)
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    "بازگشت",
                    tint = Color.White
                )
            }

            Text(
                chat.name,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }

        LazyColumn(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { msg ->
                Box(
                    Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        msg,
                        Modifier
                            .background(
                                Pale,
                                RoundedCornerShape(14.dp)
                            )
                            .padding(12.dp)
                    )
                }
            }
        }

        Row(
            Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("پیام آزمایشی...") }
            )

            IconButton(
                onClick = {
                    if (message.isNotBlank()) {
                        messages.add(message)
                        message = ""
                    }
                }
            ) {
                Icon(
                    Icons.Default.Send,
                    "ارسال",
                    tint = Teal
                )
            }
        }
    }
}

@Composable
private fun ProfileScreen(
    phone: String,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, "بازگشت")
            }

            Text(
                "پروفایل",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        }

        Spacer(Modifier.height(32.dp))

        Box(
            Modifier
                .size(82.dp)
                .background(Pale, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Person,
                null,
                tint = Teal,
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        Text(
            "کاربر آزمایشگاه",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )

        Text(phone, color = Color.Gray)

        Spacer(Modifier.height(30.dp))

        Text("شناسه برنامه: com.milad.rubikalab")

        Spacer(Modifier.height(24.dp))

        OutlinedButton(onClick = onLogout) {
            Text("خروج از حساب")
        }
    }
}

@Composable
private fun Logo() {
    Box(
        Modifier
            .size(76.dp)
            .background(Teal, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            "💬",
            fontSize = 38.sp
        )
    }
}
