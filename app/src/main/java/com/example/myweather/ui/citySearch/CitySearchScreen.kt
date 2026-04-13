package com.example.myweather.ui.citySearch

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.CancellationSignal
import android.widget.Toast.LENGTH_SHORT
import android.widget.Toast.makeText
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import android.provider.Settings
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myweather.R
import com.example.myweather.WeatherTopAppBar
import com.example.myweather.data.entity.Favorite
import com.example.myweather.data.model.LocationDetail
import androidx.core.util.Consumer
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberMultiplePermissionsState

private val locationPermissions = listOf(
    Manifest.permission.ACCESS_FINE_LOCATION,
    Manifest.permission.ACCESS_COARSE_LOCATION
)

internal const val CURRENT_LOCATION_FAILURE_MESSAGE = "当前位置获取失败，请稍后重试"

//权限请求状态分为：1.granted 2. denied -> denied又分为 (1)永久拒绝(2)尚未永久拒绝，请求中...
private enum class LocationPermissionRequestPhase {
    Idle,
    Requesting,
    ResultAvailable
}

internal enum class LocationPermissionOutcome {
    Granted,
    Denied,
    PermanentlyDenied
}
@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun CitySearchScreen(
    viewModel: SearchViewModel = viewModel(factory = SearchViewModel.Factory),
    modifier: Modifier = Modifier,
    navigateBack: () -> Unit,
    onFavoriteClick: (Int) -> Unit = {},
    canNavigateBack: Boolean = true
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    var locationPermissionRequestPhase by rememberSaveable {
        mutableStateOf(LocationPermissionRequestPhase.Idle)
    }
    // rememberMultiplePermissionState--Accompanist库中的方法
    // 既可以用于检查权限申请结果，也可以去申请权限，无需使用chechSelfPermission方法
    val locationPermissionState = rememberMultiplePermissionsState(
        permissions = locationPermissions,
        onPermissionsResult = {
            if (locationPermissionRequestPhase == LocationPermissionRequestPhase.Requesting) {
                locationPermissionRequestPhase = LocationPermissionRequestPhase.ResultAvailable
            }
        }
    )
    /* 注意：
    * locationPermissionState.launchMultiplePermissionRequest()方法只是发起请求
    * 返回请求结果后，应用应根据最新状态判断并执行后续逻辑
    * 方法：通过resolveLocationPermissionOutcome记录权限request后的返回状态LocationPermissionOutcome
    * 根据不同状态执行不同方法：Granted->fetch数据；Denied->makeToast提示；PermanentlyDenied-> 跳转设置页面；
    */
    val hasAnyLocationPermission = locationPermissionState.permissions.any { it.status.isGranted }
    LaunchedEffect(locationPermissionRequestPhase) {
        if (locationPermissionRequestPhase != LocationPermissionRequestPhase.ResultAvailable) {
            return@LaunchedEffect
        }
        locationPermissionRequestPhase = LocationPermissionRequestPhase.Idle
        when (
            resolveLocationPermissionOutcome(
                locationPermissionState.permissions.map { it.status }
            )
        ) {
            LocationPermissionOutcome.Granted -> {
                fetchAndSaveCurrentLocation(context, viewModel::insertCurrentLocation)
            }

            LocationPermissionOutcome.Denied -> {
                makeText(context, "需要定位权限后才能添加当前位置", LENGTH_SHORT).show()
            }

            LocationPermissionOutcome.PermanentlyDenied -> {
                makeText(
                    context,
                    "定位权限已被永久拒绝，请到系统设置中手动开启",
                    LENGTH_SHORT
                ).show()
                openAppPermissionSettings(context)
            }
        }
    }

    //toast提示错误message
    LaunchedEffect(uiState.favoriteErrorMessage) {
        if (uiState.favoriteErrorMessage != null) {
            makeText(context, uiState.favoriteErrorMessage, LENGTH_SHORT).show()
            viewModel.updateDeleteMessage()
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            WeatherTopAppBar(
                title = "选择城市",
                scrollBehavior = scrollBehavior,
                modifier = Modifier.fillMaxWidth(),
                onClick = navigateBack,
                canNavigateBack = canNavigateBack
            )
        }
    ) { innerPadding ->
        SearchBody(
            uiState = uiState,
            contentPadding = innerPadding,
            onSearchKeywordChange = viewModel::updateSearchKeyword,
            onCitySelected = { cityDetail ->
                viewModel.insertCityDetail(cityDetail)
            },
            onDeleteFavorite = viewModel::deleteFavorite,
            onFavoriteClick = onFavoriteClick,
            onCurrentLocationClick = {//定位card-当前定位信息存在：跳转。不存在：获取定位信息并写回数据库，跳转。
                val currentLocationFavoriteId = uiState.currentLocationFavorite?.id
                if (currentLocationFavoriteId != null) {
                    onFavoriteClick(currentLocationFavoriteId)
                } else {
                    if (hasAnyLocationPermission) {
                        fetchAndSaveCurrentLocation(context, viewModel::insertCurrentLocation)//todo:upsert
                    } else {
                        locationPermissionRequestPhase = LocationPermissionRequestPhase.Requesting
                        locationPermissionState.launchMultiplePermissionRequest()
                    }
                }
            }
        )
    }
}

//TODO：待优化
@Composable
fun SearchBody(
    uiState: SearchUiState,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    onSearchKeywordChange: (String) -> Unit,
    onCitySelected: (LocationDetail) -> Unit,
    onDeleteFavorite: (Favorite) -> Unit,
    onFavoriteClick: (Int) -> Unit,
    onCurrentLocationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier.padding(contentPadding)
    ) {
        //搜索框
        OutlinedTextField(
            value = uiState.searchKeyword,
            onValueChange = onSearchKeywordChange,
            label = { Text(stringResource(R.string.search_hint)) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            singleLine = true,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = stringResource(R.string.search)
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Search,
                autoCorrectEnabled = true
            ),
            keyboardActions = KeyboardActions(
                onSearch = {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                }
            )
        )
        //根据搜索框状态显示不同的ui列表
        if (uiState.isSearching) {
            Column {
                uiState.searchErrorMessage?.let { errorMessage ->
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
                PerhapsCitiesLazyColumn(
                    suggestedCities = uiState.suggestedCities,
                    onCitySelected = onCitySelected
                )
            }
        } else {
            Column {
                //当前定位城市
                val currentLocationFavorite = uiState.currentLocationFavorite
                Text(
                    text = stringResource(R.string.currentLocation),
                    modifier = Modifier.padding(5.dp)
                )
                Column(modifier = Modifier.padding(horizontal = 8.dp)) {
                    BodyCard(
                        favorite = currentLocationFavorite,
                        onDeleteFavorite = onDeleteFavorite,
                        onClick = onCurrentLocationClick
                    )
                }
                //收藏的城市
                Text(
                    text = stringResource(R.string.favorite),
                    modifier = Modifier.padding(5.dp)
                )
                FavoritesLazyColumn( //TODO：长按排序，待优化。长按事件与onclick事件重复了，可能要改一个
                    favoriteList = uiState.normalFavoriteList,
                    onDeleteFavorite = onDeleteFavorite,
                    onClick = { favorite ->
                        onFavoriteClick(favorite.id)
                    }
                )
            }
        }
    }
}

//建议的城市-lazyColumn
@Composable
fun PerhapsCitiesLazyColumn(
    suggestedCities: List<LocationDetail>,
    onCitySelected: (LocationDetail) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(suggestedCities) { city ->//KEY?
            CityCard(
                city = city,
                onCitySelected = onCitySelected
            )
        }
    }
}
//建议的城市-card
@Composable
fun CityCard(
    city: LocationDetail,
    onCitySelected: (LocationDetail) -> Unit,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    Card(
        onClick = {
            onCitySelected(city)
            keyboardController?.hide()
            focusManager.clearFocus()
        },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = city.name + " ",
                fontWeight = FontWeight.Bold
            )
            Text(
                text = city.adm2 + "," + city.adm1 + "," + city.country,
                maxLines = 1
            )
        }
    }
}

//收藏的城市-lazyColumn
@Composable
fun FavoritesLazyColumn(
    favoriteList: List<Favorite>,
    onDeleteFavorite: (Favorite) -> Unit,
    onClick: (Favorite) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        items(
            items = favoriteList,
            key = { item -> item.id }
        ) { item ->
            BodyCard(
                favorite = item,
                onDeleteFavorite = onDeleteFavorite,
                onClick = { onClick(item) }
            )
        }
    }
}

//实现card的左滑删除效果
//TODO：card会闪一下再消失，后续考虑使用draggable或swipeable
//https://developer.android.com/develop/ui/compose/touch-input/pointer-input/drag-swipe-fling?hl=zh-cn
@Composable
fun BodyCard(
    favorite: Favorite?,
    onDeleteFavorite: (Favorite) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { dismissValue ->
            if (favorite != null && dismissValue == SwipeToDismissBoxValue.EndToStart) {
                onDeleteFavorite(favorite)
            }
            false
        }
    )
    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = false,
        enableDismissFromEndToStart = favorite != null,
        backgroundContent = { DeleteFavoriteBackground() },
        modifier = modifier.fillMaxWidth()
    ) {
        LocationCard(
            favorite = favorite,
            onClick = onClick
        )
    }
}
//左滑删除背景组件
@Composable
private fun DeleteFavoriteBackground(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.CenterEnd
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(end = 20.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
            Text(
                text = "删除",
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

//收藏的城市-card
@Composable
fun LocationCard(
    favorite: Favorite?,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(topEnd = 20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .height(80.dp)
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        onClick = onClick
    ) {
        if (favorite != null) {
            Column(
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(15.dp)
            ) {
                Text(
                    text = favorite.name,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = favorite.adm2 + "," + favorite.adm1 + "," + favorite.country,
                    maxLines = 1
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(15.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "立即定位",
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Filled.Place,
                    contentDescription = null
                )
            }
        }
    }
}

//是否拥有定位权限
//private fun hasLocationPermission(context: Context): Boolean {
//    return ContextCompat.checkSelfPermission(
//        context,
//        Manifest.permission.ACCESS_FINE_LOCATION
//    ) == PackageManager.PERMISSION_GRANTED ||
//            ContextCompat.checkSelfPermission(
//                context,
//                Manifest.permission.ACCESS_COARSE_LOCATION
//            ) == PackageManager.PERMISSION_GRANTED
//}

//是否打开定位服务
private fun isLocationServiceEnabled(context: Context): Boolean {
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    return locationManager?.isProviderEnabled(LocationManager.GPS_PROVIDER) == true ||
            locationManager?.isProviderEnabled(LocationManager.NETWORK_PROVIDER) == true
}

@OptIn(ExperimentalPermissionsApi::class)
internal fun resolveLocationPermissionOutcome(
    permissions: List<PermissionStatus>
): LocationPermissionOutcome = when {
    permissions.any { it.isGranted } -> LocationPermissionOutcome.Granted
    permissions.any { permissionStatus ->
        permissionStatus is PermissionStatus.Denied && permissionStatus.shouldShowRationale
    } -> LocationPermissionOutcome.Denied
    else -> LocationPermissionOutcome.PermanentlyDenied
}

private fun openAppPermissionSettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null)
    ).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}
//请求定位权限
//@Composable
//private fun rememberLocationPermissionRequester(
//    permissions: Array<String>,
//    onGranted: () -> Unit,
//    onDenied: () -> Unit
//): () -> Unit {
//    val launcher = rememberLauncherForActivityResult(
//        ActivityResultContracts.RequestMultiplePermissions()
//    ) { result ->
//        if (result.values.any { it }) {
//            onGranted()
//        } else {
//            onDenied()
//        }
//    }
//
//    return {
//        launcher.launch(permissions)
//    }
//}

//处理定位权限
private fun fetchAndSaveCurrentLocation(
    context: Context,
    onSuccess: (lon: String, lat: String) -> Unit
) {
    if (!isLocationServiceEnabled(context)) {
        makeText(context, "请先开启定位服务", LENGTH_SHORT).show()
    } else {
        requestCurrentLocation(
            context = context,
            onSuccess = onSuccess,
            onFailure = { message ->
                makeText(context,message,LENGTH_SHORT).show()
            }
        )
    }
}

//国内没有GMS框架，无法使用google提供的FusedLocationProviderClient
//请求定位信息
@SuppressLint("MissingPermission")
private fun requestCurrentLocation(
    context: Context,
    onSuccess: (lon: String, lat: String) -> Unit,
    onFailure: (String) -> Unit,
//    onLoad: () -> Unit//TODO：可以加一个加载状态
) {
//    onLoad()
    val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    if (locationManager == null) {
        onFailure("LocationManager is null.")
        return
    }
    if (!LocationManagerCompat.isLocationEnabled(locationManager)) {
        onFailure("LocationManager is not available.")
        return
    }
    //是否拥有精准定位权限--关系到使用哪个定位服务
    val hasFineLocation = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED

    //选择provider
    val providers = buildLocationRequestPlan(
        hasFineLocation = hasFineLocation,
        isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER),
        isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    )
    if (providers.isEmpty()) {
        onFailure("没有可用的定位服务")
        return
    }

    //取缓存位置
    val lastKnownLocation = providers
        .mapNotNull { provider ->
            runCatching { locationManager.getLastKnownLocation(provider) }.getOrNull()
        }
        .maxByOrNull { it.time }
    if (lastKnownLocation != null) {
        onSuccess(lastKnownLocation.longitude.toString(), lastKnownLocation.latitude.toString())
        return
    }
    //取current位置
    requestCurrentLocationFromProviders(
        context = context,
        locationManager = locationManager,
        providers = providers,
        onSuccess = onSuccess,
        onFailure = onFailure
    )
}

internal fun buildLocationRequestPlan(
    hasFineLocation: Boolean,
    isGpsEnabled: Boolean,
    isNetworkEnabled: Boolean
): List<String> = buildList {
    if (isNetworkEnabled) {
        add(LocationManager.NETWORK_PROVIDER)
    }
    if (hasFineLocation && isGpsEnabled) {
        add(LocationManager.GPS_PROVIDER)
    }
}

@SuppressLint("MissingPermission")
private fun requestCurrentLocationFromProviders(
    context: Context,
    locationManager: LocationManager,
    providers: List<String>,
    onSuccess: (lon: String, lat: String) -> Unit,
    onFailure: (String) -> Unit,
    index: Int = 0
) {
    if (index >= providers.size) {
        onFailure(CURRENT_LOCATION_FAILURE_MESSAGE)
        return
    }

    LocationManagerCompat.getCurrentLocation(
        locationManager,
        providers[index],
        CancellationSignal(),
        ContextCompat.getMainExecutor(context),
        Consumer<Location?> { location ->
            if (location != null) {
                onSuccess(location.longitude.toString(), location.latitude.toString())
            } else {
                requestCurrentLocationFromProviders(
                    context = context,
                    locationManager = locationManager,
                    providers = providers,
                    onSuccess = onSuccess,
                    onFailure = onFailure,
                    index = index + 1
                )
            }
        }
    )
}