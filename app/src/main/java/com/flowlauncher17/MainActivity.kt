// В полях класса MainActivity:
private var gridConfigState by mutableStateOf(GridConfig())

// В onCreate (после enableEdgeToEdge()):
gridConfigState = GridPrefs.load(this)

// В setContent:
HomeScreen(
    apps = appsState,
    gridConfig = gridConfigState,
    lockServiceEnabled = lockServiceEnabled,
    hasOverlayPermission = hasOverlayPermission,
    onGridConfigChange = { updated ->
        gridConfigState = updated
        GridPrefs.save(this, updated)
    },
    onAppClick = ::launchApp,
    // ... остальные коллбэки без изменений
)
