const { app, BrowserWindow, ipcMain, Menu } = require("electron");
const path = require("node:path");
const { autoUpdater } = require("electron-updater");
let mainWindow;
let updateState = "Проверяем обновления…";
function sendStatus(message) {
  updateState = message;
  if (mainWindow && !mainWindow.isDestroyed()) mainWindow.webContents.send("updater:status", message);
}
function createWindow() {
  Menu.setApplicationMenu(null);
  mainWindow = new BrowserWindow({
    width: 1220, height: 780, minWidth: 980, minHeight: 650,
    backgroundColor: "#090b12", autoHideMenuBar: true, title: "Muha Client",
    webPreferences: { preload: path.join(__dirname, "preload.js"), contextIsolation: true, nodeIntegration: false, sandbox: true }
  });
  mainWindow.removeMenu();
  mainWindow.loadFile(path.join(__dirname, "index.html"));
  mainWindow.webContents.on("did-finish-load", () => sendStatus(updateState));
}
autoUpdater.autoDownload = true;
autoUpdater.autoInstallOnAppQuit = true;
autoUpdater.on("checking-for-update", () => sendStatus("Проверяем наличие новой версии…"));
autoUpdater.on("update-available", info => sendStatus("Найдена версия " + info.version + ". Загружаем обновление…"));
autoUpdater.on("update-not-available", () => sendStatus("Установлена последняя версия Muha Client."));
autoUpdater.on("download-progress", p => sendStatus("Загрузка обновления: " + Math.round(p.percent) + "%"));
autoUpdater.on("update-downloaded", info => sendStatus("Обновление " + info.version + " загружено. Нажми «Перезапустить и обновить»."));
autoUpdater.on("error", () => sendStatus("Не удалось проверить обновления. Попробуй ещё раз позже."));
ipcMain.handle("updater:check", async () => {
  try { await autoUpdater.checkForUpdates(); return updateState; }
  catch { sendStatus("Проверка обновлений временно недоступна."); return updateState; }
});
ipcMain.handle("updater:install", () => { if (updateState.includes("загружено")) autoUpdater.quitAndInstall(); });
app.whenReady().then(() => {
  createWindow();
  autoUpdater.checkForUpdates().catch(() => sendStatus("Не удалось проверить обновления. Попробуй ещё раз позже."));
  app.on("activate", () => { if (BrowserWindow.getAllWindows().length === 0) createWindow(); });
});
app.on("window-all-closed", () => { if (process.platform !== "darwin") app.quit(); });
