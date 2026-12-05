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
import com.example.birbank_app.domain.model.TransferType
import com.example.birbank_app.presentation.screen.auth.biometric.BiometricRoute
import com.example.birbank_app.presentation.screen.auth.login.LoginRoute
import com.example.birbank_app.presentation.screen.auth.otp.OtpRoute
import com.example.birbank_app.presentation.screen.auth.pin.CreatePinRoute
import com.example.birbank_app.presentation.screen.auth.pin.PinLoginRoute
import com.example.birbank_app.presentation.screen.benefits.BenefitsRoute
import com.example.birbank_app.presentation.screen.cards.CardAction
import com.example.birbank_app.presentation.screen.cards.CardDetailsRoute
import com.example.birbank_app.presentation.screen.cards.LinkCardRoute
import com.example.birbank_app.presentation.screen.currency.CurrencyRatesRoute
import com.example.birbank_app.presentation.screen.edv.EdvHistoryRoute
import com.example.birbank_app.presentation.screen.edv.EdvRoute
import com.example.birbank_app.presentation.screen.history.HistoryRoute
import com.example.birbank_app.presentation.screen.home.HomeQuickAction
import com.example.birbank_app.presentation.screen.home.HomeRoute
import com.example.birbank_app.presentation.screen.home.HomeService
import com.example.birbank_app.presentation.screen.loan.CashLoanRoute
import com.example.birbank_app.presentation.screen.loan.LoanSuccessScreen
import com.example.birbank_app.presentation.screen.mobile.MobilePaymentRoute
import com.example.birbank_app.presentation.screen.mobilenumbers.AddMobileNumberRoute
import com.example.birbank_app.presentation.screen.more.MoreAction
import com.example.birbank_app.presentation.screen.more.MoreRoute
import com.example.birbank_app.presentation.screen.partners.PartnersRoute
import com.example.birbank_app.presentation.screen.payments.PaymentsAction
import com.example.birbank_app.presentation.screen.payments.PaymentsCategoryType
import com.example.birbank_app.presentation.screen.payments.PaymentsRoute
import com.example.birbank_app.presentation.screen.profile.ProfileAction
import com.example.birbank_app.presentation.screen.profile.ProfileRoute
import com.example.birbank_app.presentation.screen.qr.BirPayQrRoute
import com.example.birbank_app.presentation.screen.queue.QueueRoute
import com.example.birbank_app.presentation.screen.settings.AppSettingsAction
import com.example.birbank_app.presentation.screen.settings.AppSettingsRoute
import com.example.birbank_app.presentation.screen.settings.MoreSettingsAction
import com.example.birbank_app.presentation.screen.settings.MoreSettingsRoute
import com.example.birbank_app.presentation.screen.settings.SecurityAction
import com.example.birbank_app.presentation.screen.settings.SecurityRoute
import com.example.birbank_app.presentation.screen.splash.SplashDestination
import com.example.birbank_app.presentation.screen.splash.SplashRoute
import com.example.birbank_app.presentation.screen.transfers.TransferAmountRoute
import com.example.birbank_app.presentation.screen.transfers.TransferRecipientRoute
import com.example.birbank_app.presentation.screen.transfers.TransferSuccessRoute

private val phoneArgs = listOf(navArgument(Routes.ARG_PHONE) { type = NavType.StringType })
val linkCardArgs = listOf(
    navArgument(Routes.ARG_PHONE) { type = NavType.StringType },
    navArgument(Routes.ARG_CARD_MODE) { type = NavType.StringType }
)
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
                onLinkCardClick = { mode ->
                    navController.navigate(Routes.linkCard(phone, mode.name))
                },
                onProfileClick = {
                    navController.navigate(Routes.profile(phone)) { launchSingleTop = true }
                },
                onEdvClick = {
                    navController.navigate(Routes.edv(phone)) { launchSingleTop = true }
                },
                onAddProductClick = { },
                onCardClick = { cardId -> navController.navigate(Routes.cardDetails(phone, cardId)) },
                onServiceClick = { service ->
                    when (service) {
                        HomeService.CURRENCY_EXCHANGE ->
                            navController.navigate(Routes.currencyRates(phone))

                        else -> Unit
                    }
                },
                onAddMobileNumberClick = { navController.navigate(Routes.addMobileNumber(phone)) },
                onCashLoanClick = { navController.navigate(Routes.cashLoan(phone)) },
                onQuickActionClick = { action ->
                    when (action) {
                        HomeQuickAction.TRANSFERS -> navController.navigate(Routes.transferRecipient(phone))
                        HomeQuickAction.PAYMENTS -> navController.navigate(Routes.payments(phone))
                        HomeQuickAction.HISTORY -> navController.navigate(Routes.history(phone))
                    }
                }
            )
        }

        composable(Routes.ADD_MOBILE_NUMBER, arguments = phoneArgs) {
            AddMobileNumberRoute(
                onBackClick = { navController.popBackStack() },
                onAdded = { navController.popBackStack() }
            )
        }

        composable(Routes.CURRENCY_RATES, arguments = phoneArgs) {
            CurrencyRatesRoute(
                onBackClick = { navController.popBackStack() },
                onExchangeOfficesClick = { }
            )
        }

        composable(Routes.ONLINE_QUEUE, arguments = phoneArgs) {
            QueueRoute(
                onBackClick = { navController.popBackStack() }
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
                onCategoryClick = { paymentType ->
                    when(paymentType) {
                        PaymentsCategoryType.MOBILE_OPERATORS ->
                            navController.navigate(Routes.mobilePayment(phone))
                        else -> Unit
                    }
                }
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
                        MoreAction.ONLINE_QUEUE ->
                            navController.navigate(Routes.onlineQueue(phone))
                        MoreAction.EXCHANGE_MONEY ->
                            navController.navigate(Routes.currencyRates(phone))
                        MoreAction.SETTINGS -> {
                            navController.navigate(Routes.moreSettings(phone))
                        }
                        MoreAction.CASH_LOAN -> {
                            navController.navigate(Routes.cashLoan(phone))
                        }
                        else -> Unit
                    }
                },
                onLinkCardClick = { mode ->
                    navController.navigate(Routes.linkCard(phone, mode.name))
                }
            )
        }
        composable(Routes.MORE_SETTINGS, arguments = phoneArgs) { entry ->
            val phone = entry.phone()
            MoreSettingsRoute(
                onBackClick = { navController.popBackStack() },
                onActionClick = { action ->
                    when (action) {
                        MoreSettingsAction.CHANGE_PASSCODE ->
                            navController.navigate(Routes.createPin(phone))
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
                        CardAction.TRANSFER, CardAction.SEND -> {
                            navController.navigate(Routes.transferRecipient(phone))
                        }
                        CardAction.PAYMENTS -> {
                            navController.navigate(Routes.payments(phone))
                        }
                        CardAction.CHANGE_PIN -> {
                            navController.navigate(Routes.createPin(phone))
                        }
                        else -> Unit
                    }
                }
            )
        }
        composable(Routes.LINK_CARD, arguments = linkCardArgs) { entry ->
            val phone = entry.phone()
            LinkCardRoute(
                onBackClick = { navController.popBackStack() },
                onCardAdded = {
                    if (!navController.popBackStack(Routes.HOME, inclusive = false)) {
                        navController.navigateAndClear(Routes.home(phone))
                    }
                }
            )
        }
        composable(Routes.HISTORY, arguments = phoneArgs) {
            HistoryRoute(onBackClick = { navController.popBackStack() })
        }
        composable(Routes.BENEFITS, arguments = phoneArgs) { entry ->
            val phone = entry.phone()
            BenefitsRoute(
                onBannerClick = { },
                onSeeAllClick = { navController.navigate(Routes.partners(phone)) },
                onCategoryClick = { category ->
                    navController.navigate(Routes.partners(phone, category.icon.name))
                },
                onPartnerClick = { },
                onPremiumClick = { }
            )
        }
        composable(
            route = Routes.PARTNERS,
            arguments = listOf(
                navArgument(Routes.ARG_PHONE) { type = NavType.StringType },
                navArgument(Routes.ARG_CATEGORY) {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) {
            PartnersRoute(onBackClick = { navController.popBackStack() })
        }
        composable(
            route = Routes.PROFILE,
            arguments = listOf(navArgument(Routes.ARG_PHONE) { type = NavType.StringType })
        ) {
            ProfileRoute(
                onBackClick = { navController.popBackStack() },
                onActionClick = { action ->
                    when (action) {
                        ProfileAction.BIR_ID -> { }
                        ProfileAction.TRIPS -> { }
                        ProfileAction.DOCUMENTS_DELIVERY -> { }
                        ProfileAction.CONTRACTS -> { }
                        ProfileAction.DELEGATIONS -> { }
                        ProfileAction.OPEN_BANKING -> { }
                        ProfileAction.APP_SETTINGS ->
                            navController.navigate(Routes.APP_SETTINGS)
                        ProfileAction.SECURITY ->
                            navController.navigate(Routes.SECURITY)
                    }
                },
                onSignedOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.APP_SETTINGS) {
            AppSettingsRoute(
                onBackClick = { navController.popBackStack() },
                onActionClick = { action ->
                    when (action) {
                        AppSettingsAction.GOOGLE_PAY -> Unit
                        AppSettingsAction.TERMS -> Unit
                    }
                }
            )
        }

        composable(Routes.SECURITY) {
            SecurityRoute(
                onBackClick = { navController.popBackStack() },
                onActionClick = { action ->
                    when (action) {
                        SecurityAction.CHANGE_PASSCODE,
                        SecurityAction.ALLOWED_DEVICES,
                        SecurityAction.REMOTE_ACCOUNT_RESTRICTION,
                        SecurityAction.SECURE_TRANSFERS,
                        SecurityAction.RESTRICT_MONEY_REQUESTS,
                        SecurityAction.DELETE_PROFILE -> Unit
                    }
                }
            )
        }

        composable(Routes.MOBILE_PAYMENT, arguments = phoneArgs) { entry ->
            val phone = entry.phone()
            MobilePaymentRoute(
                onBackClick = { navController.popBackStack() },
                onProceedToPayment = { targetPhone ->
                    navController.navigate(
                        Routes.transferAmount(phone, targetPhone, TransferType.BY_PHONE.name)
                    )
                }
            )
        }
        composable(Routes.EDV, arguments = phoneArgs) { entry ->
            val phone = entry.phone()
            EdvRoute(
                onBackClick = { navController.popBackStack() },
                onTransfersClick = { navController.navigate(Routes.transferRecipient(phone)) },
                onPaymentsClick = { navController.navigate(Routes.payments(phone)) },
                onAddReceiptClick = { navController.navigate(Routes.qrPay(phone)) },
                onHistoryClick = { navController.navigate(Routes.edvHistory(phone)) }
            )
        }
        composable(Routes.EDV_HISTORY, arguments = phoneArgs) {
            EdvHistoryRoute(onBackClick = { navController.popBackStack() })
        }
        composable(Routes.CASH_LOAN, arguments = phoneArgs) {
            CashLoanRoute(
                onBackClick = { navController.popBackStack() },
                onSuccess = {
                    navController.navigate(Routes.LOAN_SUCCESS) {
                        popUpTo(Routes.CASH_LOAN) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.LOAN_SUCCESS) {
            LoanSuccessScreen(
                onDoneClick = { navController.popBackStack(Routes.HOME, inclusive = false) }
            )
        }
    }
}