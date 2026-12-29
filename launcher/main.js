const { app, BrowserWindow, ipcMain, Menu, shell } = require("electron");
const path = require("node:path");
const fs = require("node:fs/promises");
const crypto = require("node:crypto");
const https = require("node:https");
const { autoUpdater } = require("electron-updater");
let mainWindow;
let updateState = "Проверяем обновления…";
let account = null;
let gameLauncher = null;
let manualInstallerPath = null;

function downloadJson(url, redirects = 0) {
  return new Promise((resolve, reject) => {
    if (redirects > 5) return reject(new Error("Слишком много перенаправлений."));
    const request = https.get(url, { headers: { "User-Agent": "MuhaClient/1.0", "Accept": "application/json" }, timeout: 20000 }, response => {
      if ([301, 302, 307, 308].includes(response.statusCode) && response.headers.location) {
        response.resume();
        return resolve(downloadJson(new URL(response.headers.location, url).toString(), redirects + 1));
      }
      if (response.statusCode !== 200) {
        response.resume();
        return reject(new Error("HTTP " + response.statusCode));
      }
      let body = "";
      response.setEncoding("utf8");
      response.on("data", chunk => { body += chunk; if (body.length > 8 * 1024 * 1024) request.destroy(new Error("Слишком большой ответ сервера.")); });
      response.on("end", () => { try { resolve(JSON.parse(body)); } catch { reject(new Error("Сервер прислал некорректный JSON.")); } });
    });
    request.on("timeout", () => request.destroy(new Error("Тайм-аут соединения с Mojang.")));
    request.on("error", reject);
  });
}

function downloadText(url, redirects = 0) {
  return new Promise((resolve, reject) => {
    if (redirects > 5) return reject(new Error("Слишком много перенаправлений."));
    const request = https.get(url, { headers: { "User-Agent": "MuhaClient/1.0" }, timeout: 30000 }, response => {
      if ([301, 302, 307, 308].includes(response.statusCode) && response.headers.location) {
        response.resume();
        return resolve(downloadText(new URL(response.headers.location, url).toString(), redirects + 1));
      }
      if (response.statusCode !== 200) { response.resume(); return reject(new Error("HTTP " + response.statusCode)); }
      let body = "";
      response.setEncoding("utf8");
      response.on("data", chunk => { body += chunk; if (body.length > 1024 * 1024) request.destroy(new Error("Слишком большой файл обновления.")); });
      response.on("end", () => resolve(body));
    });
    request.on("timeout", () => request.destroy(new Error("Тайм-аут загрузки метаданных обновления.")));
    request.on("error", reject);
  });
}
async function downloadManualInstaller(metadata) {
  const name = path.basename(metadata.path || "");
  if (!name.endsWith(".exe") || !/^[a-f0-9+/=]{40,100}$/i.test(metadata.sha512 || "")) throw new Error("Метаданные установщика некорректны.");
  const url = "https://raw.githubusercontent.com/muhammedtopleks-stack/Onyx-visual/main/downloads/" + encodeURIComponent(name);
  const buffer = await new Promise((resolve, reject) => {
    const request = https.get(url, { headers: { "User-Agent": "MuhaClient/1.0" }, timeout: 120000 }, response => {
      if ([301,302,307,308].includes(response.statusCode) && response.headers.location) {
        response.resume();
        const redirected = new URL(response.headers.location, url).toString();
        return https.get(redirected, { headers: { "User-Agent": "MuhaClient/1.0" }, timeout: 120000 }, res => {
          if (res.statusCode !== 200) { res.resume(); return reject(new Error("HTTP " + res.statusCode)); }
          const chunks=[]; let size=0;
          res.on("data", chunk => { chunks.push(chunk); size+=chunk.length; if(size>250*1024*1024) request.destroy(new Error("Установщик слишком большой.")); });
          res.on("end",()=>resolve(Buffer.concat(chunks)));
        }).on("error",reject);
      }
      if (response.statusCode !== 200) { response.resume(); return reject(new Error("HTTP " + response.statusCode)); }
      const chunks=[]; let size=0;
      response.on("data", chunk => { chunks.push(chunk); size+=chunk.length; if(size>250*1024*1024) request.destroy(new Error("Установщик слишком большой.")); });
      response.on("end",()=>resolve(Buffer.concat(chunks)));
    });
    request.on("timeout",()=>request.destroy(new Error("Тайм-аут загрузки установщика.")));
    request.on("error",reject);
  });
  const digest = crypto.createHash("sha512").update(buffer).digest("base64");
  if (digest !== metadata.sha512) throw new Error("Контрольная сумма установщика не совпала.");
  manualInstallerPath = path.join(app.getPath("temp"), name);
  await fs.writeFile(manualInstallerPath, buffer);
  return manualInstallerPath;
}
async function fallbackUpdateCheck() {
  const body = await downloadText("https://raw.githubusercontent.com/muhammedtopleks-stack/Onyx-visual/main/downloads/latest.yml");
  const version = (body.match(/^version:\s*['"]?([^\r\n'"]+)/m) || [])[1]?.trim();
  const installer = (body.match(/^path:\s*['"]?([^\r\n'"]+)/m) || [])[1]?.trim();
  const sha512 = (body.match(/^sha512:\s*['"]?([^\r\n'"]+)/m) || [])[1]?.trim();
  if (!version || !installer || !sha512) throw new Error("Не удалось прочитать latest.yml.");
  if (version === app.getVersion()) return "Установлена последняя версия Muha Client.";
  sendUpdate("Найдена версия " + version + ". Загружаем установщик…");
  await downloadManualInstaller({ path: installer, sha512 });
  sendUpdate("Установщик " + version + " загружен и проверен. Нажми «Перезапустить и обновить».");
  return updateState;
}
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
autoUpdater.autoInstallOnAppQuit = false;
autoUpdater.on("checking-for-update", () => sendUpdate("Проверяем наличие новой версии…"));
autoUpdater.on("update-available", info => sendUpdate("Найдена версия " + info.version + ". Загружаем обновление…"));
autoUpdater.on("update-not-available", () => sendUpdate("Установлена последняя версия Muha Client."));
autoUpdater.on("download-progress", p => sendUpdate("Загрузка обновления: " + Math.round(p.percent) + "%"));
autoUpdater.on("update-downloaded", info => {
  sendUpdate("Обновление " + info.version + " загружено. Muha Client перезапускается для установки…");
  setTimeout(() => autoUpdater.quitAndInstall(true, true), 1200);
});
autoUpdater.on("error", error => { console.error("[Muha updater]", error); sendUpdate("Ошибка обновления: " + String(error?.message || error).slice(0, 240)); });
let updateCheckRunning = false;
ipcMain.handle("updater:check", async () => {
  if (updateCheckRunning) return "Проверка обновлений уже выполняется…";
  updateCheckRunning = true;
  try {
    if (!app.isPackaged) return "Обновления доступны только в установленной версии Muha Client.";
    // Use our verified static metadata endpoint directly instead of relying on the updater service.
    return await fallbackUpdateCheck();
  } catch (error) {
    console.error("[Muha updater check]", error);
    try {
      return await fallbackUpdateCheck();
    } catch (fallbackError) {
      sendUpdate("Не удалось проверить обновления: " + String(fallbackError?.message || error?.message || error).slice(0, 240));
      return updateState;
    }
  } finally {
    updateCheckRunning = false;
  }
});
ipcMain.handle("updater:install", async () => {
  if (manualInstallerPath) {
    await shell.openPath(manualInstallerPath);
    setTimeout(() => app.quit(), 800);
    return;
  }
  if (updateState.includes("загружено")) autoUpdater.quitAndInstall(true, true);
});

const profilesFile = () => path.join(app.getPath("userData"), "profiles.json");
const instancesDir = () => path.join(app.getPath("userData"), "instances");
async function loadProfiles(){try{return JSON.parse(await fs.readFile(profilesFile(),"utf8"));}catch{return {profiles:[]};}}
async function saveProfiles(data){await fs.mkdir(app.getPath("userData"),{recursive:true});await fs.writeFile(profilesFile(),JSON.stringify(data,null,2));}
function profileIdOk(id){return typeof id==="string" && /^[a-f0-9-]{36}$/.test(id);}
async function profileDirs(id){if(!profileIdOk(id))throw new Error("Некорректный профиль");const dir=path.join(instancesDir(),id);await fs.mkdir(path.join(dir,"mods"),{recursive:true});await fs.mkdir(path.join(dir,"config"),{recursive:true});return dir;}
ipcMain.handle("builds:list",async()=>{const data=await loadProfiles();for(const p of data.profiles){try{p.modCount=(await fs.readdir(path.join(instancesDir(),p.id,"mods"))).filter(x=>x.endsWith(".jar")).length;}catch{p.modCount=0;}}return {ok:true,profiles:data.profiles};});
ipcMain.handle("builds:create",async(_e,name,version)=>{if(typeof name!=="string"||!name.trim()||name.length>48||typeof version!=="string"||!/^[0-9]+(\.[0-9]+){1,2}$/.test(version))return {ok:false,message:"Укажи название и версию."};const data=await loadProfiles();const p={id:crypto.randomUUID(),name:name.trim(),version};data.profiles.push(p);await profileDirs(p.id);await saveProfiles(data);return {ok:true,message:"Сборка создана."};});
ipcMain.handle("builds:rename",async(_e,id,name)=>{if(!profileIdOk(id)||typeof name!=="string"||!name.trim()||name.length>48)return {ok:false};const data=await loadProfiles();const p=data.profiles.find(x=>x.id===id);if(!p)return {ok:false};p.name=name.trim();await saveProfiles(data);return {ok:true};});
ipcMain.handle("builds:duplicate",async(_e,id,name)=>{const data=await loadProfiles();const p=data.profiles.find(x=>x.id===id);if(!p||typeof name!=="string"||!name.trim())return {ok:false,message:"Сборка не найдена."};const copy={...p,id:crypto.randomUUID(),name:name.trim()};await fs.cp(await profileDirs(id),await profileDirs(copy.id),{recursive:true});data.profiles.push(copy);await saveProfiles(data);return {ok:true,message:"Копия создана."};});
ipcMain.handle("builds:remove",async(_e,id)=>{if(!profileIdOk(id))return {ok:false};const data=await loadProfiles();data.profiles=data.profiles.filter(x=>x.id!==id);await fs.rm(path.join(instancesDir(),id),{recursive:true,force:true});await saveProfiles(data);return {ok:true};});
ipcMain.handle("builds:openMods",async(_e,id)=>{try{const dir=await profileDirs(id);await shell.openPath(path.join(dir,"mods"));return {ok:true};}catch(e){return {ok:false,message:e.message};}});

function validModId(id){return typeof id==="string"&&/^[a-zA-Z0-9_-]{2,64}$/.test(id);}
function modrinthJson(url){return downloadJson(url);}
function downloadModFile(url,destination,expectedHash){
 return new Promise((resolve,reject)=>{
  const parsed=new URL(url);if(parsed.protocol!=="https:"||parsed.hostname!=="cdn.modrinth.com")return reject(new Error("Недоверенный адрес загрузки."));
  const req=https.get(parsed,{headers:{"User-Agent":"MuhaClient/1.0"},timeout:45000},res=>{
   if(res.statusCode!==200){res.resume();return reject(new Error("Ошибка загрузки файла: HTTP "+res.statusCode));}
   const chunks=[];let bytes=0;res.on("data",c=>{chunks.push(c);bytes+=c.length;if(bytes>150*1024*1024)req.destroy(new Error("Файл слишком большой."));});
   res.on("end",async()=>{try{const data=Buffer.concat(chunks);const hash=crypto.createHash("sha512").update(data).digest("hex");if(hash!==expectedHash)throw new Error("Проверка целостности файла не пройдена.");await fs.writeFile(destination,data,{flag:"wx"});resolve(bytes);}catch(e){reject(e);}});
  });req.on("timeout",()=>req.destroy(new Error("Тайм-аут загрузки.")));req.on("error",reject);
 });
}
ipcMain.handle("builds:listMods",async(_e,id)=>{try{const dir=await profileDirs(id),files=await fs.readdir(path.join(dir,"mods"));const mods=[];for(const name of files.filter(x=>x.toLowerCase().endsWith(".jar"))){const st=await fs.stat(path.join(dir,"mods",name));mods.push({name,sizeText:(st.size/1024/1024).toFixed(1)+" МБ"});}return {ok:true,mods};}catch(e){return {ok:false,message:e.message};}});
ipcMain.handle("builds:removeMod",async(_e,id,name)=>{try{if(!profileIdOk(id)||typeof name!=="string"||!name.toLowerCase().endsWith(".jar")||path.basename(name)!==name)throw new Error("Некорректное имя файла.");const dir=await profileDirs(id);await fs.rm(path.join(dir,"mods",name),{force:true});return {ok:true,message:"Мод удалён из сборки."};}catch(e){return {ok:false,message:e.message};}});
ipcMain.handle("builds:searchMods",async(_e,query,gameVersion,loader)=>{
 try{
  if(typeof query!=="string"||query.trim().length<2||query.length>100)throw new Error("Введи не менее двух символов.");
  if(typeof gameVersion!=="string"||!/^[0-9]+(\.[0-9]+){1,2}$/.test(gameVersion)||!["fabric","forge","neoforge"].includes(loader))throw new Error("Проверь версию и загрузчик.");
  const facets=encodeURIComponent(JSON.stringify([["project_type:mod"],["versions:"+gameVersion],["categories:"+loader]]));
  const data=await modrinthJson("https://api.modrinth.com/v2/search?query="+encodeURIComponent(query.trim())+"&facets="+facets+"&limit=12");
  return {ok:true,mods:(data.hits||[]).map(x=>({projectId:x.project_id,title:x.title,description:x.description}))};
 }catch(e){return {ok:false,message:"Не удалось найти моды: "+e.message};}
});
ipcMain.handle("builds:installMod",async(_e,id,projectId,loader)=>{
 try{
  if(!profileIdOk(id)||!validModId(projectId)||!["fabric","forge","neoforge"].includes(loader))throw new Error("Некорректные параметры.");
  const data=await loadProfiles(),profile=data.profiles.find(x=>x.id===id);if(!profile)throw new Error("Сборка не найдена.");
  const url="https://api.modrinth.com/v2/project/"+encodeURIComponent(projectId)+"/version?game_versions="+encodeURIComponent(JSON.stringify([profile.version]))+"&loaders="+encodeURIComponent(JSON.stringify([loader]));
  const versions=await modrinthJson(url);if(!Array.isArray(versions)||!versions.length)throw new Error("Для этой версии Minecraft и загрузчика совместимая версия мода не найдена.");
  const file=versions[0].files?.find(f=>f.primary)||versions[0].files?.[0];if(!file||!file.filename?.toLowerCase().endsWith(".jar")||!file.hashes?.sha512)throw new Error("У мода нет подходящего проверяемого .jar-файла.");
  const dir=await profileDirs(id),target=path.join(dir,"mods",path.basename(file.filename));
  try{await fs.access(target);return {ok:false,message:"Этот мод уже установлен."};}catch{}
  await downloadModFile(file.url,target,file.hashes.sha512);
  return {ok:true,message:"Мод установлен в сборку «"+profile.name+"»."};
 }catch(e){return {ok:false,message:"Не удалось установить мод: "+e.message};}
});

ipcMain.handle("game:versions", async () => {
  const fs = require("node:fs/promises");
  const cacheFile = path.join(app.getPath("userData"), "version-manifest-cache.json");
  const sources = [
    // Prefer the published mirror so the version list still loads when Mojang is unreachable.
    "https://raw.githubusercontent.com/muhammedtopleks-stack/Onyx-visual/main/downloads/version-manifest.json",
    "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json",
    "https://launchermeta.mojang.com/mc/game/version_manifest_v2.json",
    "https://muhammedtopleks-stack.github.io/Onyx-visual/downloads/version-manifest.json"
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
  // Load the catalog bundled with the installer first; startup must not depend on network access.
  try {
    const bundledPath = path.join(__dirname, "version-manifest.json");
    const bundled = JSON.parse(await fs.readFile(bundledPath, "utf8"));
    const bundledResult = formatManifest(bundled);
    try { await fs.writeFile(cacheFile, JSON.stringify(bundled), "utf8"); } catch {}
    sendStatus("game:status", "Список версий загружен из встроенного каталога. Доступно релизов: " + bundledResult.versions.length + ".");
    return bundledResult;
  } catch (error) {
    console.warn("[Muha versions] Bundled catalog unavailable:", error?.message || error);
  }
  for (const url of sources) {
    for (let attempt = 1; attempt <= 2; attempt++) {
      try {
        sendStatus("game:status", attempt === 1
          ? "Подключаемся к серверам Minecraft…"
          : "Повторная попытка загрузки списка версий…");
        const manifest = await downloadJson(url);
        const result = formatManifest(manifest);
        try { await fs.writeFile(cacheFile, JSON.stringify(manifest), "utf8"); } catch {}
        sendStatus("game:status", "Список версий загружен. Доступно релизов: " + result.versions.length + ".");
        return result;
      } catch (error) {
        lastError = error?.message || "Ошибка соединения с серверами Minecraft.";
      }
    }
  }
  try {
    const tags = await downloadJson("https://api.modrinth.com/v2/tag/game_version");
    const versions = tags
      .filter(v => v.version_type === "release" && typeof v.version === "string" && v.version.split(".").length >= 2 && v.version.split(".").length <= 3 && v.version.split(".").every(part => part !== "" && Number.isInteger(Number(part))) && compare(v.version, minimum) >= 0)
      .sort((a,b) => new Date(b.date) - new Date(a.date))
      .map(v => ({ id: v.version, releaseTime: v.date }));
    if (versions.length) {
      const result = { ok: true, versions, latest: versions[0].id };
      try { await fs.writeFile(cacheFile, JSON.stringify({ versions: versions.map(v => ({ id:v.id, type:"release", releaseTime:v.releaseTime })), latest:{ release: result.latest } }), "utf8"); } catch {}
      sendStatus("game:status", "Список релизов загружен через резервный каталог. Доступно: " + versions.length + ".");
      return result;
    }
  } catch (error) {
    lastError += " Резервный каталог: " + (error?.message || "недоступен");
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
  const versionParts = typeof version === "string" ? version.split(".").map(Number) : [];
  const minimumParts = [1, 16, 5];
  let versionCompare = 0;
  for (let i = 0; i < Math.max(versionParts.length, minimumParts.length); i++) {
    const a = versionParts[i] || 0, b = minimumParts[i] || 0;
    if (a !== b) { versionCompare = a - b; break; }
  }
  if (versionParts.length < 2 || versionParts.length > 3 ||
      versionParts.some(n => !Number.isSafeInteger(n) || n < 0) || versionCompare < 0) {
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
