package com.nusapay.feature.profile.presentation.myinfo.financial

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.nusapay.feature.profile.presentation.myinfo.MyInfoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatementAkunScreen(
    onNavigateBack: () -> Unit,
    viewModel: MyInfoViewModel = hiltViewModel()
) {
    val statements by viewModel.statementAkun.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Statement Akun", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0F172A),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = Color(0xFF0F172A)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Text(
                text = "Pilih bulan untuk mengunduh e-Statement (PDF). Dokumen ini dilindungi kata sandi menggunakan tanggal lahir Anda (DDMMYYYY).",
                color = Color.Gray,
                fontSize = 14.sp,
                modifier = Modifier.padding(16.dp),
                lineHeight = 20.sp
            )

            if (statements.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada statement yang tersedia",
                        color = Color.Gray,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Empty list, nothing to show
                }
            }
        }
    }
}
