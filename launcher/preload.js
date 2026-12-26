const { contextBridge, ipcRenderer } = require("electron");
contextBridge.exposeInMainWorld("muhaUpdater", {
  check: () => ipcRenderer.invoke("updater:check"),
  install: () => ipcRenderer.invoke("updater:install"),
  onStatus: callback => { if (typeof callback === "function") ipcRenderer.on("updater:status", (_event, message) => callback(message)); }
});
contextBridge.exposeInMainWorld("muhaGame", {
  getVersions: () => ipcRenderer.invoke("game:versions"),
  login: () => ipcRenderer.invoke("game:login"),
  launch: version => ipcRenderer.invoke("game:launch", version),
  onStatus: callback => { if (typeof callback === "function") ipcRenderer.on("game:status", (_event, message) => callback(message)); },
  onLog: callback => { if (typeof callback === "function") ipcRenderer.on("game:log", (_event, message) => callback(message)); }
});