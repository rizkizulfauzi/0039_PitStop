package com.example.pitstop.app.navigation
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.example.pitstop.data.local.TokenStorage
import com.example.pitstop.ui.screens.auth.*
import com.example.pitstop.ui.screens.customer.CustomerFormScreen
import com.example.pitstop.ui.screens.service.ServiceDetailScreen
import com.example.pitstop.ui.screens.profile.RoleManagementScreen
import com.example.pitstop.ui.screens.dashboard.NotificationScreen
import com.example.pitstop.ui.screens.dashboard.DashboardScreen
import com.example.pitstop.ui.screens.sparepart.SparepartScreen
import com.example.pitstop.ui.screens.sparepart.CategoryScreen
import com.example.pitstop.ui.screens.vehicle.VehicleDetailScreen
import com.example.pitstop.ui.screens.vehicle.VehicleListScreen
import com.example.pitstop.ui.screens.customer.CustomerScreen
import com.example.pitstop.ui.screens.service.ServiceScreen
import com.example.pitstop.ui.screens.service.ServiceForm
import com.example.pitstop.ui.screens.profile.ProfileScreen
import com.example.pitstop.ui.screens.supplier.SupplierScreen
import com.example.pitstop.ui.screens.supplier.SupplierFormScreen
import com.example.pitstop.ui.screens.sparepart.SparepartEditScreen
import com.example.pitstop.ui.screens.sparepart.CategoryFormScreen
import com.example.pitstop.ui.screens.vehicle.VehicleFormScreen
import com.example.pitstop.ui.screens.profile.EditProfileScreen
import com.example.pitstop.ui.screens.common.*
import com.example.pitstop.core.ui.theme.PitStopTheme
private enum class Route{Splash,Login,Register,Dashboard,Sparepart,Service,Customer,Profile,Category,VehicleDetail,VehicleList,ServiceForm,Supplier,ForgotPassword,CustomerForm,ServiceDetail,RoleManagement,Notifications,SparepartEdit,CategoryForm,SupplierForm,VehicleForm,EditProfile,StockMovement,JobAttributes,Report}
private fun tabRoute(tab:String,current:Route)=when(tab){"Beranda"->Route.Dashboard;"Sparepart"->Route.Sparepart;"Servis"->Route.Service;"Pelanggan"->Route.Customer;"Profil"->Route.Profile;"Kategori"->Route.Category;"VehicleDetail"->Route.VehicleDetail;"VehicleList"->Route.VehicleList;"ServiceForm"->Route.ServiceForm;"Supplier"->Route.Supplier;"ForgotPassword"->Route.ForgotPassword;"CustomerForm"->Route.CustomerForm;"ServiceDetail"->Route.ServiceDetail;"RoleManagement"->Route.RoleManagement;"Notifications"->Route.Notifications;"SparepartEdit"->Route.SparepartEdit;"CategoryForm"->Route.CategoryForm;"SupplierForm"->Route.SupplierForm;"VehicleForm"->Route.VehicleForm;"EditProfile"->Route.EditProfile;"StockMovement"->Route.StockMovement;"JobAttributes"->Route.JobAttributes;"Report"->Route.Report;else->current}
@Composable fun PitStopNavigation(){val context=LocalContext.current;var route by remember{mutableStateOf(Route.Splash)};PitStopTheme{when(route){Route.Splash->SplashScreen{route=if(TokenStorage(context).accessToken.isNullOrBlank()) Route.Login else Route.Dashboard};Route.Login->LoginScreen({route=Route.Dashboard},{route=Route.Register});Route.Register->RegisterScreen({route=Route.Dashboard},{route=Route.Login});Route.Dashboard->DashboardScreen{route=tabRoute(it,route)};Route.Sparepart->SparepartScreen{route=tabRoute(it,route)};Route.Service->ServiceScreen{route=tabRoute(it,route)};Route.Customer->CustomerScreen{route=tabRoute(it,route)};Route.Profile->ProfileScreen(onNavigate={route=tabRoute(it,route)},onLogout={TokenStorage(context).clear();route=Route.Login});Route.Category->CategoryScreen{route=Route.Sparepart};Route.VehicleDetail->VehicleDetailScreen{route=Route.Customer};Route.VehicleList->VehicleListScreen({route=Route.Customer},{route=Route.VehicleForm});Route.ServiceForm->ServiceForm{route=Route.Service};Route.Supplier->SupplierScreen{route=tabRoute(it,route)};Route.ForgotPassword->ForgotPasswordScreen{route=Route.Login};Route.CustomerForm->CustomerFormScreen{route=Route.Customer};Route.ServiceDetail->ServiceDetailScreen{route=Route.Service};Route.RoleManagement->RoleManagementScreen();Route.Notifications->NotificationScreen();Route.SparepartEdit->SparepartEditScreen{route=Route.Sparepart};Route.CategoryForm->CategoryFormScreen{route=Route.Category};Route.SupplierForm->SupplierFormScreen{route=Route.Supplier};Route.VehicleForm->VehicleFormScreen{route=Route.Customer};Route.EditProfile->EditProfileScreen();Route.StockMovement->StockMovementScreen();Route.JobAttributes->JobAttributesScreen();Route.Report->ReportScreen()}}}
