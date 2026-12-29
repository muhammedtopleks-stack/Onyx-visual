const { app, BrowserWindow, ipcMain, Menu } = require("electron");
const path = require("node:path");
const { autoUpdater } = require("electron-updater");
let mainWindow;
let updateState = "Проверяем обновления…";
let account = null;
let gameLauncher = null;
function sendStatus(channel, message) {
  if (mainWindow && !mainWindow.isDestroyed()) mainWindow.webContents.send(channel, message);
}
function sendUpdate(message) {
  updateState = message;
  sendStatus("updater:status", message);
}
function createWindow() {
  Menu.setApplicationMenu(null);
  mainWindow = new BrowserWindow({
    width: 1220, height: 780, minWidth: 980, minHeight: 650,
    backgroundColor: "#090b12", autoHideMenuBar: true, title: "Muha Client",
    webPreferences: { preload: path.join(__dirname, "preload.js"), contextIsolation: true, nodeIntegration: false, sandbox: true }
  });
  mainWindow.setMenu(null);
  mainWindow.removeMenu();
  mainWindow.setMenuBarVisibility(false);
  mainWindow.setAutoHideMenuBar(true);
  mainWindow.loadFile(path.join(__dirname, "index.html"));
  mainWindow.webContents.on("did-finish-load", () => sendUpdate(updateState));
}
autoUpdater.autoDownload = true;
autoUpdater.autoInstallOnAppQuit = true;
autoUpdater.on("checking-for-update", () => sendUpdate("Проверяем наличие новой версии…"));
autoUpdater.on("update-available", info => sendUpdate("Найдена версия " + info.version + ". Загружаем обновление…"));
autoUpdater.on("update-not-available", () => sendUpdate("Установлена последняя версия Muha Client."));
autoUpdater.on("download-progress", p => sendUpdate("Загрузка обновления: " + Math.round(p.percent) + "%"));
autoUpdater.on("update-downloaded", info => sendUpdate("Обновление " + info.version + " загружено. Нажми «Перезапустить и обновить»."));
autoUpdater.on("error", () => sendUpdate("Не удалось проверить обновления. Попробуй ещё раз позже."));
ipcMain.handle("updater:check", async () => {
  try { await autoUpdater.checkForUpdates(); return updateState; }
  catch { sendUpdate("Проверка обновлений временно недоступна."); return updateState; }
});
ipcMain.handle("updater:install", () => { if (updateState.includes("загружено")) autoUpdater.quitAndInstall(); });

ipcMain.handle("game:versions", async () => {
  const fs = require("node:fs/promises");
  const cacheFile = path.join(app.getPath("userData"), "version-manifest-cache.json");
  const sources = [
    "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json",
    "https://launchermeta.mojang.com/mc/game/version_manifest_v2.json"
  ];
  const minimum = [1, 16, 5];
  const compare = (a, b) => {
    const aa = a.split(".").map(Number), bb = b;
    for (let i = 0; i < Math.max(aa.length, bb.length); i++) {
      const x = aa[i] || 0, y = bb[i] || 0;
      if (x !== y) return x - y;
    }
    return 0;
  };
  const formatManifest = manifest => {
    if (!Array.isArray(manifest?.versions) || !manifest.versions.length) {
      throw new Error("Сервер вернул пустой список версий.");
    }
    const versions = manifest.versions
      .filter(v => v.type === "release" && /^\d+(?:\.\d+){1,2}$/.test(v.id) && compare(v.id, minimum) >= 0)
      .map(v => ({ id: v.id, releaseTime: v.releaseTime }));
    if (!versions.length) throw new Error("Не найдены стабильные релизы от 1.16.5.");
    return { ok: true, versions, latest: manifest.latest?.release || versions[0].id };
  };
  let lastError = "Нет ответа от серверов Minecraft.";
  for (const url of sources) {
    for (let attempt = 1; attempt <= 2; attempt++) {
      try {
        sendStatus("game:status", attempt === 1
          ? "Подключаемся к серверам Minecraft…"
          : "Повторная попытка загрузки списка версий…");
        const response = await fetch(url, {
          signal: AbortSignal.timeout(45000),
          headers: { "User-Agent": "MuhaClient/1.0", "Accept": "application/json" },
          cache: "no-store"
        });
        if (!response.ok) throw new Error("HTTP " + response.status);
        const manifest = await response.json();
        const result = formatManifest(manifest);
        try { await fs.writeFile(cacheFile, JSON.stringify(manifest), "utf8"); } catch {}
        sendStatus("game:status", "Список версий загружен. Доступно релизов: " + result.versions.length + ".");
        return result;
      } catch (error) {
        lastError = error?.name === "TimeoutError"
          ? "Сервер не ответил за 45 секунд."
          : (error?.message || "Ошибка соединения.");
      }
    }
  }
  try {
    const cached = JSON.parse(await fs.readFile(cacheFile, "utf8"));
    const result = formatManifest(cached);
    sendStatus("game:status", "Нет соединения с Mojang. Загружен сохранённый список версий.");
    return result;
  } catch {}
  sendStatus("game:status", "Не удалось получить список версий. Проверь интернет и попробуй ещё раз.");
  return { ok: false, message: "Не удалось загрузить версии с серверов Minecraft. " + lastError };
});
ipcMain.handle("game:login", async () => {
  try {
    const { MicrosoftAuth } = await import("eml-lib");
    const auth = new MicrosoftAuth(mainWindow);
    account = await auth.auth();
    const player = account.name || account.username || "игрок";
    sendStatus("game:status", "Вход выполнен: " + player);
    return { ok: true, player };
  } catch (error) {
    sendStatus("game:status", "Вход отменён или не удался. Попробуй ещё раз.");
    return { ok: false, message: "Не удалось войти через Microsoft. Проверь интернет и попробуй снова." };
  }
});
ipcMain.handle("game:launch", async (_event, version) => {
  if (!account) return { ok: false, message: "Сначала войди через Microsoft." };
  if (typeof version !== "string" || !/^1\.(1[6-9]|[2-9][0-9])\.\d+$/.test(version)) {
    return { ok: false, message: "Выбери стабильную версию Minecraft от 1.16.5." };
  }
  try {
    const { Launcher } = await import("eml-lib");
    gameLauncher = new Launcher({
      root: "MuhaClient",
      account,
      minecraft: { version, loader: { loader: "vanilla" } },
      java: { install: "auto" },
      storage: "isolated",
      cleaning: { enabled: false },
      memory: { min: 1024, max: 4096 }
    });
    const events = {
      launch_compute_download: "Подготовка файлов Minecraft…",
      launch_install_loader: "Подготовка загрузчика…",
      launch_check_java: "Проверка Java…",
      launch_launch: "Запускаем Minecraft…",
      launch_close: "Minecraft завершил работу.",
      launch_crash: "Minecraft завершился с ошибкой."
    };
    for (const [event, message] of Object.entries(events)) {
      gameLauncher.on(event, data => sendStatus("game:status", event === "launch_install_loader" ? message : event === "launch_launch" ? "Запускаем Minecraft " + version + "…" : message));
    }
    gameLauncher.on("launch_download", data => {
      const total = data?.total?.amount || 0;
      const done = data?.downloaded?.amount || 0;
      const percent = total ? Math.round(done / total * 100) : 0;
      sendStatus("game:status", "Загрузка Minecraft: " + percent + "%");
    });
    gameLauncher.on("launch_data", line => sendStatus("game:log", String(line).slice(0, 500)));
    gameLauncher.on("launch_crash", () => sendStatus("game:status", "Minecraft завершился с ошибкой. Проверь последние сообщения."));
    await gameLauncher.launch();
    return { ok: true, message: "Команда запуска передана." };
  } catch (error) {
    const detail = error && (error.stack || error.message) ? String(error.stack || error.message).slice(0, 1800) : "Неизвестная ошибка";
    console.error("[Muha Client launch error]", detail);
    sendStatus("game:log", detail);
    sendStatus("game:status", "Запуск не удался. Подробности ошибки показаны в журнале.");
    return { ok: false, message: "Не удалось запустить Minecraft. Открой журнал ошибок и проверь подключение, Java и выбранную версию. " + detail.slice(0, 500) };
  }
});

app.whenReady().then(() => {
  createWindow();
  autoUpdater.checkForUpdates().catch(() => sendUpdate("Не удалось проверить обновления. Попробуй ещё раз позже."));
  app.on("activate", () => { if (BrowserWindow.getAllWindows().length === 0) createWindow(); });
});
app.on("window-all-closed", () => { if (process.platform !== "darwin") app.quit(); });
