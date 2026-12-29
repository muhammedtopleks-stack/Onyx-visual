const { contextBridge, ipcRenderer } = require("electron");
contextBridge.exposeInMainWorld("muhaUpdater", {
  check: () => ipcRenderer.invoke("updater:check"),
  install: () => ipcRenderer.invoke("updater:install"),
  onStatus: callback => { if (typeof callback === "function") ipcRenderer.on("updater:status", (_event, message) => callback(message)); }
});
contextBridge.exposeInMainWorld("muhaBuilds", {
  list: () => ipcRenderer.invoke("builds:list"),
  create: (name, version) => ipcRenderer.invoke("builds:create", name, version),
  rename: (id, name) => ipcRenderer.invoke("builds:rename", id, name),
  duplicate: (id, name) => ipcRenderer.invoke("builds:duplicate", id, name),
  remove: id => ipcRenderer.invoke("builds:remove", id),
  openMods: id => ipcRenderer.invoke("builds:openMods", id),
  listMods: id => ipcRenderer.invoke("builds:listMods", id),
  removeMod: (id, name) => ipcRenderer.invoke("builds:removeMod", id, name),
  searchMods: (query, version, loader) => ipcRenderer.invoke("builds:searchMods", query, version, loader),
  installMod: (id, projectId, loader) => ipcRenderer.invoke("builds:installMod", id, projectId, loader)
});
contextBridge.exposeInMainWorld("muhaGame", {
  getVersions: () => ipcRenderer.invoke("game:versions"),
  login: () => ipcRenderer.invoke("game:login"),
  launch: version => ipcRenderer.invoke("game:launch", version),
  onStatus: callback => { if (typeof callback === "function") ipcRenderer.on("game:status", (_event, message) => callback(message)); },
  onLog: callback => { if (typeof callback === "function") ipcRenderer.on("game:log", (_event, message) => callback(message)); }
});