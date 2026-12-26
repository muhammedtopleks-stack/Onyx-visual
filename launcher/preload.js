const { contextBridge, ipcRenderer } = require("electron");
contextBridge.exposeInMainWorld("muhaUpdater", {
  check: () => ipcRenderer.invoke("updater:check"),
  install: () => ipcRenderer.invoke("updater:install"),
  onStatus: callback => {
    if (typeof callback !== "function") return;
    ipcRenderer.on("updater:status", (_event, message) => callback(message));
  }
});