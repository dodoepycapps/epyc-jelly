// Photographs layers.html frame by frame in headless Chrome: back/NNNN.png (background + words) and
// front/NNNN.png (chips, transparent). Usage: node render-layers.mjs <out dir> [first frame] [last frame] [step]
import { spawn } from "node:child_process";
import { mkdirSync, writeFileSync, readFileSync } from "node:fs";
import { join, dirname } from "node:path";
import { fileURLToPath, pathToFileURL } from "node:url";

const here = dirname(fileURLToPath(import.meta.url));
const story = JSON.parse(/\{[\s\S]*\}/.exec(readFileSync(join(here, "story.js"), "utf8"))[0]);
const out = process.argv[2];
const total = Math.round(story.duration * story.fps);
const first = +(process.argv[3] ?? 0), last = +(process.argv[4] ?? total - 1), step = +(process.argv[5] ?? 1);
for (const l of ["back", "front"]) mkdirSync(join(out, l), { recursive: true });

const chrome = process.env.CHROME ?? "C:/Program Files/Google/Chrome/Application/chrome.exe";
const port = 9333;
const vertical = process.env.VERTICAL === "1"; // the 1080 x 1920 cut
const [W, H] = vertical ? [story.height, story.width] : [story.width, story.height];
const scale = +(process.env.SCALE ?? 1); // 2 = 4K pictures of the same 1920 x 1080 layout
const proc = spawn(chrome, ["--headless=new", `--remote-debugging-port=${port}`, `--user-data-dir=${join(out, ".chrome")}`,
	"--allow-file-access-from-files", "--hide-scrollbars", "--force-device-scale-factor=1", `--window-size=${W},${H}`,
	"--disable-gpu-vsync", pathToFileURL(join(here, "layers.html")).href + (vertical ? "?v=1" : "")], { stdio: "ignore" });

const sleep = ms => new Promise(r => setTimeout(r, ms));
let page;
for (let i = 0; i < 50 && !page; i++) {
	await sleep(200);
	try { page = (await (await fetch(`http://127.0.0.1:${port}/json/list`)).json()).find(p => p.type === "page"); } catch {}
}
const ws = new WebSocket(page.webSocketDebuggerUrl);
await new Promise(r => ws.addEventListener("open", r));
let id = 0; const waiting = new Map();
ws.addEventListener("message", e => { const m = JSON.parse(e.data); if (m.id && waiting.has(m.id)) { waiting.get(m.id)(m); waiting.delete(m.id); } });
const send = (method, params = {}) => new Promise(r => { const i = ++id; waiting.set(i, r); ws.send(JSON.stringify({ id: i, method, params })); });
const run = async expr => { const m = await send("Runtime.evaluate", { expression: expr, awaitPromise: true, returnByValue: true }); if (m.result?.exceptionDetails) throw new Error(JSON.stringify(m.result.exceptionDetails)); return m.result?.result?.value; };

await send("Emulation.setDeviceMetricsOverride", { width: W, height: H, deviceScaleFactor: scale, mobile: false });
await send("Emulation.setDefaultBackgroundColorOverride", { color: { r: 0, g: 0, b: 0, a: 0 } });
await run("document.fonts.ready.then(() => Promise.all([...document.images].map(i => i.decode().catch(() => 0)))).then(() => 1)");

for (let f = first; f <= last; f += step) {
	for (const layer of ["back", "front"]) {
		await run(`draw(${f / story.fps}, "${layer}"); new Promise(r => requestAnimationFrame(() => requestAnimationFrame(r)))`);
		const shot = await send("Page.captureScreenshot", { format: "png", fromSurface: true });
		writeFileSync(join(out, layer, `${String(f).padStart(4, "0")}.png`), Buffer.from(shot.result.data, "base64"));
	}
	if (f % 60 === 0) console.log(`frame ${f}/${total}`);
}
ws.close(); proc.kill();
console.log("layers done");
