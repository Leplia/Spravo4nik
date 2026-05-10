package com.cars

import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import android.graphics.BitmapFactory
import com.cars.ui.theme.Lab_5Theme
import com.cars.utils.DrawerEvents
import com.cars.utils.ListItem
import com.cars.utils.MainDb
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = MainDb.createDataBase(this)

        setContent {
            Lab_5Theme {
                val navController = rememberNavController()
                val drawerState = rememberDrawerState(DrawerValue.Closed)
                val scope = rememberCoroutineScope()

                // Храним текущую выбранную категорию (по умолчанию первая из списка)
                var topBarTitle by remember { mutableStateOf("Автомобили") }

                // Получаем данные из БД на основе выбранной категории
                val mainList by db.getDao().getItemsByCategory(topBarTitle)
                    .collectAsState(initial = emptyList())

                NavHost(navController = navController, startDestination = "main_screen") {
                    composable("main_screen") {
                        ModalNavigationDrawer(
                            drawerState = drawerState,
                            drawerContent = {
                                ModalDrawerSheet {
                                    DrawerMenu { event ->
                                        when (event) {
                                            is DrawerEvents.OnItemClick -> {
                                                topBarTitle = event.title
                                            }
                                        }
                                        scope.launch { drawerState.close() }
                                    }
                                }
                            },
                            content = {
                                Scaffold(
                                    topBar = {
                                        MainTopBar(title = topBarTitle, drawerState = drawerState)
                                    }
                                ) { innerPadding ->
                                    LazyColumn(
                                        modifier = Modifier
                                            .padding(innerPadding)
                                            .fillMaxSize()
                                    ) {
                                        items(mainList) { item ->
                                            MainListItem(item = item, navController = navController)
                                        }
                                    }
                                }
                            }
                        )
                    }

                    composable(
                        route = "info_screen/{htmlName}",
                        arguments = listOf(navArgument("htmlName") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val htmlName = backStackEntry.arguments?.getString("htmlName") ?: ""
                        HtmlLoader(htmlName = htmlName, navController = navController)
                    }

                    composable(
                        route = "detail_screen/{imageName}/{htmlName}",
                        arguments = listOf(
                            navArgument("imageName") { type = NavType.StringType },
                            navArgument("htmlName") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val imageName = backStackEntry.arguments?.getString("imageName") ?: ""
                        val htmlName = backStackEntry.arguments?.getString("htmlName") ?: ""
                        DetailScreen(imageName = imageName, htmlName = htmlName, navController = navController)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainTopBar(title: String, drawerState: DrawerState) {
    val coroutine = rememberCoroutineScope()
    TopAppBar(
        title = { Text(text = title) },
        navigationIcon = {
            IconButton(onClick = {
                coroutine.launch { drawerState.open() }
            }) {
                Icon(imageVector = Icons.Default.Menu, contentDescription = "Menu")
            }
        }
    )
}

@Composable
fun MainListItem(item: ListItem, navController: NavController) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable {
                navController.navigate("detail_screen/${item.imageName}/${item.htmlName}")
            },
        shape = RoundedCornerShape(15.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            AssetImage(
                imageName = item.imageName,
                contentDescription = item.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(topStart = 15.dp, topEnd = 15.dp))
            )

            Text(
                text = item.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.Black,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun AssetImage(imageName: String, contentDescription: String, modifier: Modifier) {
    val context = LocalContext.current
    val assetManager = context.assets

    val bitMap = remember(imageName) {
        try {
            val inputStream = assetManager.open(imageName)
            BitmapFactory.decodeStream(inputStream)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    if (bitMap != null) {
        Image(
            bitmap = bitMap.asImageBitmap(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(Color.LightGray),
            contentAlignment = Alignment.Center
        ) {
            Text("Изображение не найдено", color = Color.DarkGray, fontSize = 12.sp)
        }
    }
}

@Composable
fun DrawerMenu(onEvent: (DrawerEvents) -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        Header(imageName = "ts.png")
        Body { event -> onEvent(event) }
    }
}

@Composable
fun Header(imageName: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp),
        shape = RoundedCornerShape(0.dp),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            AssetImage(
                imageName = imageName,
                contentDescription = "Фон хедера",
                modifier = Modifier.fillMaxSize()
            )

            Text(
                text = "Средства передвижения",
                fontSize = 24.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x66000000))
                    .padding(10.dp)
            )
        }
    }
}

@Composable
fun Body(onEvent: (DrawerEvents) -> Unit) {
    val list = stringArrayResource(id = R.array.drawer_list)
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        itemsIndexed(list) { _, title ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
                    .clickable {
                        onEvent(DrawerEvents.OnItemClick(title, 0))
                    },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color.LightGray)
            ) {
                Text(
                    text = title,
                    modifier = Modifier.padding(15.dp),
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
            }
        }
    }
}

@Composable
fun HtmlLoader(htmlName: String, navController: NavController) {
    val context = LocalContext.current
    var webView: WebView? by remember { mutableStateOf(null) }

    val htmlString = remember(htmlName) {
        try {
            val assetManager = context.assets
            val inputStream = assetManager.open("html/$htmlName")
            val size = inputStream.available()
            val buffer = ByteArray(size)
            inputStream.read(buffer)
            String(buffer)
        } catch (e: Exception) {
            "<html><body>Ошибка загрузки контента</body></html>"
        }
    }

    BackHandler {
        if (webView?.canGoBack() == true) {
            webView?.goBack()
        } else {
            navController.popBackStack()
        }
    }

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { ctx ->
            WebView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                settings.javaScriptEnabled = true
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true

                loadDataWithBaseURL("file:///android_asset/html/", htmlString, "text/html", "utf-8", null)
                webView = this
            }
        },
        update = { it.loadDataWithBaseURL("file:///android_asset/html/", htmlString, "text/html", "utf-8", null) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(imageName: String, htmlName: String, navController: NavController) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isPortrait = configuration.orientation == android.content.res.Configuration.ORIENTATION_PORTRAIT

    val htmlString = remember(htmlName) {
        try {
            val assetManager = context.assets
            val inputStream = assetManager.open("html/$htmlName")
            val size = inputStream.available()
            val buffer = ByteArray(size)
            inputStream.read(buffer)
            String(buffer)
        } catch (e: Exception) {
            "<html><body>Ошибка загрузки контента</body></html>"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Детальная информация") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (isPortrait) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AssetImage(
                    imageName = imageName,
                    contentDescription = "Изображение",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(12.dp))
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .padding(8.dp)
                ) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                loadDataWithBaseURL("file:///android_asset/html/", htmlString, "text/html", "utf-8", null)
                            }
                        }
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(0.4f)
                        .padding(8.dp)
                ) {
                    AssetImage(
                        imageName = imageName,
                        contentDescription = "Изображение",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(12.dp))
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(0.6f)
                        .padding(8.dp)
                ) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                loadDataWithBaseURL("file:///android_asset/html/", htmlString, "text/html", "utf-8", null)
                            }
                        }
                    )
                }
            }
        }
    }
}