package navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import data.lokal.SessionManager
import data.remote.RetrofitClient
import data.repositori.AuthRepository
import data.repositori.EquipmentRepository
import data.repositori.LoanRepository
import data.repositori.ReturnRepository
import ui.screen.DetailEquipmentScreen
import ui.screen.DetailLoanScreen
import ui.screen.FormEquipmentScreen
import ui.screen.FormLoanScreen
import ui.screen.FormReturnScreen
import ui.screen.HomeScreen
import ui.screen.LoanListScreen
import ui.screen.LoginScreen
import ui.screen.RegisterScreen
import ui.screen.ReturnHistoryScreen
import ui.viewmodel.AuthViewModel
import ui.viewmodel.EquipmentViewModel
import ui.viewmodel.LoanViewModel
import ui.viewmodel.ReturnViewModel

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val DETAIL_EQUIPMENT = "detail_equipment/{equipmentId}"
    const val FORM_EQUIPMENT = "form_equipment?equipmentId={equipmentId}"
    const val FORM_LOAN = "form_loan/{equipmentId}"
    const val LOAN_LIST = "loan_list"
    const val DETAIL_LOAN = "detail_loan/{loanId}"
    const val FORM_RETURN = "form_return/{loanId}"
    const val RETURN_HISTORY = "return_history"

    fun detailEquipment(id: String) = "detail_equipment/$id"
    fun formEquipment(id: String? = null) =
        if (id.isNullOrBlank()) "form_equipment" else "form_equipment?equipmentId=$id"
    fun formLoan(equipmentId: String) = "form_loan/$equipmentId"
    fun detailLoan(loanId: String) = "detail_loan/$loanId"
    fun formReturn(loanId: String) = "form_return/$loanId"
}

@Composable
fun AppNavigation(sessionManager: SessionManager) {
    val navController = rememberNavController()
    val apiService = remember { RetrofitClient.instance }

    val authRepository = remember { AuthRepository(apiService, sessionManager) }
    val equipmentRepository = remember { EquipmentRepository(apiService, sessionManager) }
    val loanRepository = remember { LoanRepository(apiService, sessionManager) }
    val returnRepository = remember { ReturnRepository(apiService, sessionManager) }

    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.provideFactory(authRepository))
    val equipmentViewModel: EquipmentViewModel = viewModel(factory = EquipmentViewModel.provideFactory(equipmentRepository))
    val loanViewModel: LoanViewModel = viewModel(factory = LoanViewModel.provideFactory(loanRepository))
    val returnViewModel: ReturnViewModel = viewModel(factory = ReturnViewModel.provideFactory(returnRepository))

    // State untuk Admin berpindah ke mode Pinjam (Panitia) sementara tanpa logout
    var isBorrowMode by remember { mutableStateOf(false) }

    val startDestination = if (!sessionManager.getToken().isNullOrBlank()) Routes.HOME else Routes.LOGIN

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    isBorrowMode = false
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER)
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    isBorrowMode = false
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.HOME) {
            val isRealAdmin = sessionManager.getUserRole().equals("ADMIN", ignoreCase = true)
            val effectiveIsAdmin = isRealAdmin && !isBorrowMode
            val userName = sessionManager.getUserName() ?: "Pengguna"

            HomeScreen(
                userName = userName,
                isAdmin = effectiveIsAdmin,
                canSwitchMode = isRealAdmin,
                onSwitchModeClick = { isBorrowMode = !isBorrowMode },
                viewModel = equipmentViewModel,
                onEquipmentClick = { id -> navController.navigate(Routes.detailEquipment(id)) },
                onAddEquipmentClick = { navController.navigate(Routes.formEquipment()) },
                onNavigateToLoans = { navController.navigate(Routes.LOAN_LIST) },
                onNavigateToReturns = { navController.navigate(Routes.RETURN_HISTORY) },
                onLogout = {
                    isBorrowMode = false
                    sessionManager.clearSession()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.DETAIL_EQUIPMENT,
            arguments = listOf(navArgument("equipmentId") { type = NavType.StringType })
        ) { backStackEntry ->
            val equipmentId = backStackEntry.arguments?.getString("equipmentId") ?: return@composable
            val isRealAdmin = sessionManager.getUserRole().equals("ADMIN", ignoreCase = true)
            val effectiveIsAdmin = isRealAdmin && !isBorrowMode

            DetailEquipmentScreen(
                equipmentId = equipmentId,
                isAdmin = effectiveIsAdmin,
                viewModel = equipmentViewModel,
                onNavigateBack = { navController.popBackStack() },
                onEditClick = { id -> navController.navigate(Routes.formEquipment(id)) },
                onBorrowClick = { id -> navController.navigate(Routes.formLoan(id)) }
            )
        }

        composable(
            route = Routes.FORM_EQUIPMENT,
            arguments = listOf(
                navArgument("equipmentId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val equipmentId = backStackEntry.arguments?.getString("equipmentId")
            FormEquipmentScreen(
                equipmentId = equipmentId,
                viewModel = equipmentViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.FORM_LOAN,
            arguments = listOf(navArgument("equipmentId") { type = NavType.StringType })
        ) { backStackEntry ->
            val equipmentId = backStackEntry.arguments?.getString("equipmentId") ?: return@composable
            FormLoanScreen(
                equipmentId = equipmentId,
                equipmentViewModel = equipmentViewModel,
                loanViewModel = loanViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.LOAN_LIST) {
            val isRealAdmin = sessionManager.getUserRole().equals("ADMIN", ignoreCase = true)
            val effectiveIsAdmin = isRealAdmin && !isBorrowMode
            LoanListScreen(
                isAdmin = effectiveIsAdmin,
                loanViewModel = loanViewModel,
                onNavigateBack = { navController.popBackStack() },
                onLoanClick = { loanId -> navController.navigate(Routes.detailLoan(loanId)) }
            )
        }

        composable(
            route = Routes.DETAIL_LOAN,
            arguments = listOf(navArgument("loanId") { type = NavType.StringType })
        ) { backStackEntry ->
            val loanId = backStackEntry.arguments?.getString("loanId") ?: return@composable
            val isRealAdmin = sessionManager.getUserRole().equals("ADMIN", ignoreCase = true)
            val effectiveIsAdmin = isRealAdmin && !isBorrowMode
            DetailLoanScreen(
                loanId = loanId,
                isAdmin = effectiveIsAdmin,
                loanViewModel = loanViewModel,
                onNavigateBack = { navController.popBackStack() },
                onVerifyReturnClick = { id -> navController.navigate(Routes.formReturn(id)) }
            )
        }

        composable(
            route = Routes.FORM_RETURN,
            arguments = listOf(navArgument("loanId") { type = NavType.StringType })
        ) { backStackEntry ->
            val loanId = backStackEntry.arguments?.getString("loanId") ?: return@composable
            FormReturnScreen(
                loanId = loanId,
                returnViewModel = returnViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.RETURN_HISTORY) {
            ReturnHistoryScreen(
                returnViewModel = returnViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}