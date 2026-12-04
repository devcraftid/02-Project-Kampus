package id.nusapay.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.nusapay.core.designsystem.theme.NusaPayTheme
import com.nusapay.feature.auth.presentation.login.LoginScreen
import com.nusapay.feature.auth.presentation.register.RegisterScreen
import com.nusapay.feature.dashboard.presentation.DashboardScreen
import com.nusapay.feature.transaction.presentation.transfer.TransferScreen
import com.nusapay.feature.transaction.presentation.exchange.ExchangeScreen
import com.nusapay.feature.transaction.presentation.deposit.DepositScreen
import com.nusapay.feature.wallet.presentation.WalletScreen
import com.nusapay.feature.dashboard.presentation.promo.PromoScreen
import com.nusapay.feature.dashboard.presentation.cashback.CashbackScreen
import com.nusapay.feature.dashboard.presentation.voucher.VoucherScreen
import com.nusapay.feature.dashboard.presentation.reward.RewardScreen
import com.nusapay.feature.profile.presentation.myprofile.MyProfileScreen
import com.nusapay.feature.profile.presentation.myinfo.MyInfoScreen
import com.nusapay.feature.profile.presentation.beneficiary.BeneficiaryScreen
import com.nusapay.feature.profile.presentation.language.LanguageScreen
import com.nusapay.feature.profile.presentation.help.HelpCenterScreen
import com.nusapay.feature.profile.presentation.privacy.PrivacyPolicyScreen
import com.nusapay.feature.profile.presentation.terms.TermsConditionsScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NusaPayTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NusaPayApp()
                }
            }
        }
    }
}

@Composable
fun NusaPayApp() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                onNavigateToRegister = { navController.navigate("register") },
                onLoginSuccess = { 
                    navController.navigate("dashboard") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onAdminLoginSuccess = {
                    navController.navigate("admin_dashboard") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable("register") {
            RegisterScreen(
                onNavigateToLogin = { navController.navigate("login") },
                onRegisterSuccess = {
                    navController.navigate("dashboard") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable("dashboard") {
            MainScreen(parentNavController = navController)
        }
        composable("transfer") {
            TransferScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable("exchange") {
            ExchangeScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable("deposit") {
            DepositScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable("wallets") {
            WalletScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable("history") {
            com.nusapay.feature.transaction.presentation.history.HistoryScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("profile") {
            com.nusapay.feature.profile.presentation.ProfileScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToLogin = { 
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToSecurity = { navController.navigate("security") },
                onNavigateToKyc = { navController.navigate("kyc") },
                onNavigateToReferral = { navController.navigate("referral") },
                onNavigateToWallets = { navController.navigate("wallets") },
                onNavigateToMyProfile = { navController.navigate("myprofile") },
                onNavigateToMyInfo = { navController.navigate("myinfo") },
                onNavigateToBeneficiary = { navController.navigate("beneficiary") },
                onNavigateToRewards = { navController.navigate("reward") },
                onNavigateToLanguage = { navController.navigate("language") },
                onNavigateToHelp = { navController.navigate("help") },
                onNavigateToPrivacy = { navController.navigate("privacy") },
                onNavigateToTerms = { navController.navigate("terms") }
            )
        }
        composable("security") {
            com.nusapay.feature.profile.presentation.security.SecurityScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("kyc") {
            com.nusapay.feature.profile.presentation.kyc.KycScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("withdraw") {
            com.nusapay.feature.transaction.presentation.withdraw.WithdrawScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("referral") {
            com.nusapay.feature.profile.presentation.referral.ReferralScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("notification") {
            com.nusapay.feature.dashboard.presentation.notification.NotificationScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        // New Features
        composable("promo") {
            PromoScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable("cashback") {
            CashbackScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable("voucher") {
            VoucherScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable("reward") {
            RewardScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable("myprofile") {
            MyProfileScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable("myinfo") {
            MyInfoScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToCategory = { category -> navController.navigate("myinfo_detail/$category") }
            )
        }
        composable("myinfo_detail/{category}") { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category") ?: ""
            when (category) {
                "mutasi_rekening" -> com.nusapay.feature.profile.presentation.myinfo.financial.MutasiRekeningScreen(onNavigateBack = { navController.popBackStack() })
                "statement_akun" -> com.nusapay.feature.profile.presentation.myinfo.financial.StatementAkunScreen(onNavigateBack = { navController.popBackStack() })
                "ringkasan_keuangan" -> com.nusapay.feature.profile.presentation.myinfo.financial.RingkasanKeuanganScreen(onNavigateBack = { navController.popBackStack() })
                "riwayat_login" -> com.nusapay.feature.profile.presentation.myinfo.security.RiwayatLoginScreen(onNavigateBack = { navController.popBackStack() })
                "riwayat_perangkat" -> com.nusapay.feature.profile.presentation.myinfo.security.RiwayatPerangkatScreen(onNavigateBack = { navController.popBackStack() })
                "riwayat_keamanan" -> com.nusapay.feature.profile.presentation.myinfo.security.RiwayatKeamananScreen(onNavigateBack = { navController.popBackStack() })
                "riwayat_kyc" -> com.nusapay.feature.profile.presentation.myinfo.account.RiwayatKycScreen(onNavigateBack = { navController.popBackStack() })
                "riwayat_referral" -> com.nusapay.feature.profile.presentation.myinfo.account.RiwayatReferralScreen(onNavigateBack = { navController.popBackStack() })
                "riwayat_reward" -> com.nusapay.feature.profile.presentation.myinfo.account.RiwayatRewardScreen(onNavigateBack = { navController.popBackStack() })
                else -> {
                    androidx.compose.foundation.layout.Box(modifier = androidx.compose.ui.Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        androidx.compose.material3.Text("Not Found")
                    }
                }
            }
        }
        composable("beneficiary") {
            BeneficiaryScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable("language") {
            LanguageScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable("help") {
            HelpCenterScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable("privacy") {
            PrivacyPolicyScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable("terms") {
            TermsConditionsScreen(onNavigateBack = { navController.popBackStack() })
        }
        
        // Admin Routes
        composable("admin_dashboard") {
            com.nusapay.feature.admin.presentation.dashboard.AdminDashboardScreen(
                onNavigateToUserManagement = { navController.navigate("admin_users") },
                onNavigateToKycManagement = { navController.navigate("admin_kyc") },
                onNavigateToWalletManagement = { navController.navigate("admin_wallet") },
                onNavigateToReports = { navController.navigate("admin_reports") },
                onNavigateToSettings = { navController.navigate("admin_settings") }
            )
        }
        composable("admin_users") {
            com.nusapay.feature.admin.presentation.users.UserManagementScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("admin_kyc") {
            com.nusapay.feature.admin.presentation.kyc.KycManagementScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("admin_wallet") {
            com.nusapay.feature.admin.presentation.wallet.WalletManagementScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("admin_reports") {
            com.nusapay.feature.admin.presentation.reports.ReportsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("admin_settings") {
            com.nusapay.feature.admin.presentation.settings.AdminSettingsScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToLogin = { 
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}