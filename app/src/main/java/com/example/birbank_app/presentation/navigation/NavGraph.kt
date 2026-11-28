package com.example.birbank_app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.birbank_app.presentation.ui.components.CardAction
import com.example.birbank_app.presentation.ui.components.HomeQuickAction
import com.example.birbank_app.presentation.ui.components.HomeService
import com.example.birbank_app.presentation.ui.components.MoreAction
import com.example.birbank_app.presentation.ui.components.PaymentsAction
import com.example.birbank_app.presentation.ui.screen.BenefitsRoute
import com.example.birbank_app.presentation.ui.screen.BiometricRoute
import com.example.birbank_app.presentation.ui.screen.BirPayQrRoute
import com.example.birbank_app.presentation.ui.screen.CreatePinRoute
import com.example.birbank_app.presentation.ui.screen.HomeRoute
import com.example.birbank_app.presentation.ui.screen.LoginRoute
import com.example.birbank_app.presentation.ui.screen.MoreRoute
import com.example.birbank_app.presentation.ui.screen.OtpRoute
import com.example.birbank_app.presentation.ui.screen.PaymentsRoute
import com.example.birbank_app.presentation.ui.screen.PinLoginRoute
import com.example.birbank_app.presentation.ui.screen.SplashRoute
import com.example.birbank_app.presentation.ui.screen.TransferAmountRoute
import com.example.birbank_app.presentation.ui.screen.TransferRecipientRoute
import com.example.birbank_app.presentation.ui.screen.TransferSuccessRoute
import com.example.birbank_app.presentation.viewmodel.SplashDestination
import com.example.birbank_app.presentation.ui.screen.CardDetailsRoute
import com.example.birbank_app.presentation.ui.screen.HistoryRoute

private val phoneArgs = listOf(navArgument(Routes.ARG_PHONE) { type = NavType.StringType })
private val transferAmountArgs = phoneArgs + listOf(
    navArgument(Routes.ARG_TARGET) { type = NavType.StringType },
    navArgument(Routes.ARG_TYPE) { type = NavType.StringType }
)
private val transferSuccessArgs = transferAmountArgs + listOf(
    navArgument(Routes.ARG_AMOUNT) { type = NavType.StringType },
    navArgument(Routes.ARG_CURRENCY) { type = NavType.StringType }
)

private fun NavBackStackEntry.phone(): String =
    arguments?.getString(Routes.ARG_PHONE).orEmpty()
private fun NavHostController.navigateAndClear(route: String) {
    navigate(route) { popUpTo(graph.id) { inclusive = true } }
}

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        modifier = modifier
    ) {
        composable(Routes.SPLASH) {
            SplashRoute(
                onNavigate = { destination ->
                    val route = when (destination) {
                        SplashDestination.Login -> Routes.LOGIN
                        is SplashDestination.PinLogin -> Routes.pinLogin(destination.phone)
                    }
                    navController.navigateAndClear(route)
                }
            )
        }
        composable(Routes.LOGIN) {
            LoginRoute(
                onNavigateToOtp = { phone -> navController.navigate(Routes.otp(phone)) }
            )
        }
        composable(Routes.OTP, arguments = phoneArgs) { entry ->
            val phone = entry.phone()
            OtpRoute(
                onBackClick = { navController.popBackStack() },
                onSuccess = {
                    navController.navigate(Routes.createPin(phone)) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.CREATE_PIN, arguments = phoneArgs) { entry ->
            val phone = entry.phone()
            CreatePinRoute(
                onPinCreated = { navController.navigate(Routes.biometric(phone)) },
                onBackClick = { navController.navigateAndClear(Routes.LOGIN) }
            )
        }
        composable(Routes.BIOMETRIC, arguments = phoneArgs) { entry ->
            val phone = entry.phone()
            BiometricRoute(
                onFinished = { navController.navigateAndClear(Routes.home(phone)) }
            )
        }
        composable(Routes.PIN_LOGIN, arguments = phoneArgs) {
            PinLoginRoute(
                onSuccess = { phone -> navController.navigateAndClear(Routes.home(phone)) },
                onLoggedOut = { navController.navigateAndClear(Routes.LOGIN) }
            )
        }

        composable(Routes.HOME, arguments = phoneArgs) { entry ->
            val phone = entry.phone()
            HomeRoute(
                onAddProductClick = { },
                onOrderCardClick = { },
                onCardClick = { cardId -> navController.navigate(Routes.cardDetails(phone, cardId)) },
                onServiceClick = { service ->
                    when (service) {
                        HomeService.CURRENCY_EXCHANGE -> { }
                        else -> Unit
                    }
                },
                onQuickActionClick = { action ->
                    when (action) {
                        HomeQuickAction.TRANSFERS -> navController.navigate(Routes.transferRecipient(phone))
                        HomeQuickAction.PAYMENTS -> navController.navigate(Routes.payments(phone))
                        HomeQuickAction.HISTORY -> navController.navigate(Routes.history(phone))
                    }
                }
            )
        }

        composable(Routes.PAYMENTS, arguments = phoneArgs) { entry ->
            val phone = entry.phone()
            PaymentsRoute(
                onActionClick = { action ->
                    when (action) {
                        PaymentsAction.OPEN_TRANSFER ->
                            navController.navigate(Routes.transferRecipient(phone))
                        PaymentsAction.HISTORY -> navController.navigate(Routes.history(phone))
                        else -> Unit
                    }
                },
                onRecipientClick = { recipient ->
                    navController.navigate(
                        Routes.transferAmount(phone, recipient.target, recipient.type.name)
                    )
                },
                onCategoryClick = { _ -> }
            )
        }

        composable(Routes.TRANSFER_RECIPIENT, arguments = phoneArgs) { entry ->
            val phone = entry.phone()
            TransferRecipientRoute(
                onBackClick = { navController.popBackStack() },
                onTargetSelected = { target, type ->
                    navController.navigate(Routes.transferAmount(phone, target, type.name))
                }
            )
        }

        composable(Routes.TRANSFER_AMOUNT, arguments = transferAmountArgs) { entry ->
            val phone = entry.phone()
            TransferAmountRoute(
                onBackClick = { navController.popBackStack() },
                onTransferSaved = { target, type, amountMinor, currency ->
                    navController.navigate(
                        Routes.transferSuccess(phone, target, type.name, amountMinor, currency.name)
                    ) {
                        popUpTo(Routes.TRANSFER_AMOUNT) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.TRANSFER_SUCCESS, arguments = transferSuccessArgs) {
            TransferSuccessRoute(
                onDoneClick = {
                    navController.popBackStack()
                    navController.popBackStack(Routes.TRANSFER_RECIPIENT, inclusive = true)
                }
            )
        }

        composable(Routes.MORE, arguments = phoneArgs) { entry ->
            val phone = entry.phone()
            MoreRoute(
                onActionClick = { action ->
                    when (action) {
                        MoreAction.EXCHANGE_MONEY -> {  }
                        MoreAction.SETTINGS -> {  }
                        else -> Unit
                    }
                }
            )
        }
        composable(Routes.QR_PAY, arguments = phoneArgs) { entry ->
            val phone = entry.phone()
            BirPayQrRoute(
                onBackClick = { navController.popBackStack() },
                onImageSelected = { uri -> },
                onQrScanned = { scanner -> }
            )
        }
        composable(
            route = Routes.CARD_DETAILS,
            arguments = listOf(
                navArgument(Routes.ARG_PHONE) { type = NavType.StringType },
                navArgument(Routes.ARG_CARD_ID) { type = NavType.StringType }
            )
        ) { entry ->
            val phone = entry.phone()
            CardDetailsRoute(
                onBackClick = { navController.popBackStack() },
                onActionClick = { action ->
                    when (action) {
                        CardAction.TRANSFER, CardAction.SEND -> { }
                        else -> Unit
                    }
                }
            )
        }
        composable(Routes.HISTORY, arguments = phoneArgs) {
            HistoryRoute(onBackClick = { navController.popBackStack() })
        }
        composable(Routes.BENEFITS, arguments = phoneArgs) {
            BenefitsRoute(
                onBannerClick = {  },
                onSeeAllClick = {  },
                onCategoryClick = {  },
                onPartnerClick = {  },
                onPremiumClick = {  }
            )
        }
    }
}
