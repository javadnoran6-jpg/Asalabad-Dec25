package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.example.ui.components.BackdropStyle
import com.example.ui.components.DiamondGem3D
import com.example.ui.components.FantasyBackdrop
import com.example.ui.components.GlossyButton
import com.example.ui.components.RoyalCrown3D
import com.example.ui.components.toPersianDigits
import com.example.ui.theme.BerryPink
import com.example.ui.theme.GoldHighlight
import com.example.ui.theme.HotPinkGlow
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.NebulaDeep
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.SakuraPink
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Normalizes Persian/English digits and local Iranian numbers (09xxxxxxxxx) to E.164 (+989xxxxxxxxx).
 */
private fun normalizePhoneToE164(raw: String): String? {
    val latin = raw.trim().map { ch ->
        when (ch) {
            in '۰'..'۹' -> ('0' + (ch - '۰'))
            in '٠'..'٩' -> ('0' + (ch - '٠'))
            else -> ch
        }
    }.joinToString("").replace(" ", "").replace("-", "")

    return when {
        latin.startsWith("+") && latin.drop(1).all(Char::isDigit) && latin.length in 10..15 -> latin
        latin.startsWith("00") && latin.drop(2).all(Char::isDigit) -> "+${latin.drop(2)}"
        latin.startsWith("09") && latin.length == 11 && latin.all(Char::isDigit) -> "+98${latin.drop(1)}"
        latin.startsWith("9") && latin.length == 10 && latin.all(Char::isDigit) -> "+98$latin"
        else -> null
    }
}

private fun translatePhoneAuthError(e: Exception): String = when (e) {
    is FirebaseAuthInvalidCredentialsException -> "شماره تلفن یا کد واردشده معتبر نیست."
    is FirebaseTooManyRequestsException -> "تعداد درخواست پیامک زیاد شده است. کمی بعد دوباره امتحان کنید."
    is FirebaseAuthException -> {
        if (e.errorCode.contains("OPERATION_NOT_ALLOWED", ignoreCase = true)) {
            "ورود با شماره تلفن هنوز در پنل Firebase فعال نشده است. در کنسول Firebase بخش Authentication → Sign-in method گزینه Phone را فعال کنید."
        } else {
            e.localizedMessage ?: "خطا در ارسال یا بررسی کد تأیید پیامکی."
        }
    }
    else -> {
        val msg = e.message.orEmpty()
        if (msg.contains("BILLING", ignoreCase = true)) {
            "ارسال پیامک در Firebase نیازمند فعال‌سازی سرویس SMS / طرح Blaze در کنسول Firebase است."
        } else if (msg.contains("OPERATION_NOT_ALLOWED", ignoreCase = true)) {
            "ورود با شماره تلفن هنوز در کنسول Firebase فعال نشده است."
        } else {
            e.localizedMessage ?: "امکان ارسال کد پیامکی وجود ندارد. اتصال اینترنت و تنظیمات Firebase را بررسی کنید."
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val activity = context.findActivity() ?: run {
        onAuthError("امکان باز کردن ورود جایگزین وجود ندارد.")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("تنظیمات ورود در پروژه یافت نشد.")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()
    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("نوع حساب انتخاب‌شده پشتیبانی نمی‌شود.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "خطا در ورود. لطفاً دوباره تلاش کنید.")
        }
    }
}

fun signOutFromAsalabad(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val scope = rememberCoroutineScope()
    val auth = remember { Firebase.auth }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var phoneInput by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var formattedPhone by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var resendCooldown by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (auth.currentUser != null) onAuthSuccess()
    }

    LaunchedEffect(resendCooldown) {
        if (resendCooldown > 0) {
            delay(1000L)
            resendCooldown--
        }
    }

    fun signInWithPhoneCredential(credential: PhoneAuthCredential) {
        isLoading = true
        errorMessage = null
        scope.launch {
            try {
                auth.signInWithCredential(credential).await()
                isLoading = false
                onAuthSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                isLoading = false
                errorMessage = translatePhoneAuthError(e)
            }
        }
    }

    fun sendVerificationCode(e164Phone: String, isResend: Boolean = false) {
        val hostActivity = activity ?: run {
            errorMessage = "امکان شروع تأیید پیامکی وجود ندارد."
            return
        }
        isLoading = true
        errorMessage = null
        statusMessage = if (isResend) "در حال ارسال مجدد کد تأیید..." else "در حال ارسال کد تأیید پیامکی..."

        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                Log.d("Auth", "Phone auto-verification completed")
                statusMessage = "کد به‌صورت خودکار تأیید شد! در حال ورود..."
                signInWithPhoneCredential(credential)
            }

            override fun onVerificationFailed(e: FirebaseException) {
                Log.e("Auth", "Phone verification failed", e)
                isLoading = false
                statusMessage = null
                errorMessage = translatePhoneAuthError(e)
            }

            override fun onCodeSent(
                vId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                Log.d("Auth", "Phone OTP code sent")
                verificationId = vId
                resendToken = token
                formattedPhone = e164Phone
                resendCooldown = 60
                isLoading = false
                statusMessage = "کد ۶ رقمی به شماره $e164Phone پیامک شد."
            }
        }

        val optionsBuilder = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(e164Phone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(hostActivity)
            .setCallbacks(callbacks)
        if (isResend && resendToken != null) {
            optionsBuilder.setForceResendingToken(resendToken!!)
        }
        PhoneAuthProvider.verifyPhoneNumber(optionsBuilder.build())
    }

    FantasyBackdrop(
        style = BackdropStyle.GAMES_NEBULA,
        scrimColor = Color(0x4512032A)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(16.dp, RoundedCornerShape(32.dp), ambientColor = HotPinkGlow)
                    .clip(RoundedCornerShape(32.dp))
                    .background(Brush.verticalGradient(listOf(Color(0xEE4A167E), Color(0xEE1F0742))))
                    .border(
                        2.dp,
                        Brush.horizontalGradient(listOf(RoyalGold, HotPinkGlow, SakuraPink)),
                        RoundedCornerShape(32.dp)
                    )
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    DiamondGem3D(modifier = Modifier.size(64.dp))
                    RoyalCrown3D(crownStyle = "gold", modifier = Modifier.size(54.dp))
                }
                Text(
                    text = "عسل‌آباد",
                    fontFamily = LalezarFontFamily,
                    fontSize = 38.sp,
                    color = GoldHighlight
                )
                Text(
                    text = "ورود سریع با شماره تلفن (بدون نیاز به ایمیل)",
                    color = Color.White,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                if (verificationId == null) {
                    Text(
                        text = "شماره موبایل خود را وارد کن تا کد تأیید پیامکی برایت ارسال شود.",
                        color = Color.White.copy(0.86f),
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )

                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { raw ->
                            if (raw.length <= 15) {
                                phoneInput = raw.filter { it.isDigit() || it == '+' || it in '۰'..'۹' }
                            }
                        },
                        label = { Text("شماره موبایل (مثال: 09123456789)", color = SakuraPink) },
                        leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = GoldHighlight) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = Color.White.copy(0.6f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("phone_number_input")
                    )

                    if (isLoading) {
                        CircularProgressIndicator(color = RoyalGold, strokeWidth = 3.dp)
                    } else {
                        GlossyButton(
                            text = "ارسال کد تأیید پیامکی",
                            icon = Icons.Filled.Sms,
                            onClick = {
                                val e164 = normalizePhoneToE164(phoneInput)
                                if (e164 == null) {
                                    errorMessage = "لطفاً شماره موبایل معتبر وارد کنید (مثلاً 09123456789 یا +989...)"
                                } else {
                                    sendVerificationCode(e164, isResend = false)
                                }
                            },
                            colors = listOf(GoldHighlight, RoyalGold, Color(0xFFFF9800)),
                            textColor = NebulaDeep,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "send_otp_button"
                        )
                    }
                } else {
                    Text(
                        text = "کد ۶ رقمی ارسال‌شده به $formattedPhone را وارد کن:",
                        color = NeonCyan,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = { raw ->
                            val clean = raw.map { ch ->
                                when (ch) {
                                    in '۰'..'۹' -> ('0' + (ch - '۰'))
                                    else -> ch
                                }
                            }.joinToString("").filter(Char::isDigit).take(6)
                            otpInput = clean
                        },
                        label = { Text("کد تأیید ۶ رقمی", color = SakuraPink) },
                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = GoldHighlight) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = RoyalGold,
                            unfocusedBorderColor = Color.White.copy(0.6f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("otp_code_input")
                    )

                    if (isLoading) {
                        CircularProgressIndicator(color = RoyalGold, strokeWidth = 3.dp)
                    } else {
                        GlossyButton(
                            text = "تأیید و ورود به عسل‌آباد",
                            icon = Icons.Filled.Lock,
                            onClick = {
                                val vId = verificationId ?: return@GlossyButton
                                if (otpInput.length < 6) {
                                    errorMessage = "کد تأیید باید ۶ رقم باشد."
                                } else {
                                    signInWithPhoneCredential(PhoneAuthProvider.getCredential(vId, otpInput))
                                }
                            },
                            colors = listOf(HotPinkGlow, BerryPink),
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "verify_otp_button"
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                verificationId = null
                                otpInput = ""
                                statusMessage = null
                                errorMessage = null
                            }
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, tint = SakuraPink, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(4.dp))
                            Text("تغییر شماره", color = SakuraPink, fontWeight = FontWeight.Bold)
                        }

                        TextButton(
                            enabled = resendCooldown == 0 && !isLoading,
                            onClick = { sendVerificationCode(formattedPhone, isResend = true) }
                        ) {
                            Text(
                                text = if (resendCooldown > 0) "ارسال مجدد (${resendCooldown.toPersianDigits()})" else "ارسال مجدد کد",
                                color = if (resendCooldown == 0) GoldHighlight else Color.White.copy(0.45f),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (!statusMessage.isNullOrBlank()) {
                    Text(
                        text = statusMessage!!,
                        color = NeonCyan,
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center
                    )
                }

                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage!!,
                        color = Color(0xFFFF8A80),
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center
                    )
                }

                // Compact secondary fallback option for environments where Phone SMS provider is not yet enabled
                TextButton(
                    enabled = !isLoading,
                    onClick = {
                        errorMessage = null
                        statusMessage = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            scope = scope,
                            onAuthCancelled = { isLoading = false }
                        )
                    },
                    modifier = Modifier.testTag("google_sign_in_button")
                ) {
                    Icon(Icons.Filled.AccountCircle, contentDescription = null, tint = Color.White.copy(0.7f), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.size(6.dp))
                    Text(
                        text = "روش ورود جایگزین",
                        color = Color.White.copy(0.72f),
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Text(
                    text = "سازنده: پریا چشم رنگی",
                    color = SakuraPink,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
