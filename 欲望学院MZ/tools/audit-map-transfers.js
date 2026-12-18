#!/usr/bin/env node
/**
 * Static audit for RPG Maker MZ map transfer events.
 * Run from the project root: node tools/audit-map-transfers.js
 */
const fs = require("node:fs");
const path = require("node:path");
const dataDir = path.join(__dirname, "..", "data");
const files = fs.readdirSync(dataDir)
  .filter((name) => /^Map\d+\.json$/i.test(name))
  .sort((a, b) => Number(a.match(/\d+/)[0]) - Number(b.match(/\d+/)[0]));
const maps = new Map();
const errors = [];
let transferPages = 0;

for (const file of files) {
  const id = Number(file.match(/\d+/)[0]);
  try {
    const map = JSON.parse(fs.readFileSync(path.join(dataDir, file), "utf8"));
    maps.set(id, { file, map });
    if (!Number.isInteger(map.width) || !Number.isInteger(map.height) ||
        !Array.isArray(map.data) || map.data.length !== map.width * map.height * 6) {
      errors.push(`${file}: invalid dimensions or six-layer data length`);
    }
  } catch (error) {
    errors.push(`${file}: JSON parse failed: ${error.message}`);
  }
}

for (const [sourceId, entry] of maps) {
  const { file, map } = entry;
  for (const event of (map.events || []).filter(Boolean)) {
    for (let pageIndex = 0; pageIndex < (event.pages || []).length; pageIndex++) {
      const page = event.pages[pageIndex];
      if (!(page.list || []).some((command) => command.code === 201)) continue;
      transferPages++;
      if (page.trigger !== 0) errors.push(`${file}: event ${event.id} page ${pageIndex + 1}: trigger=${page.trigger}, expected 0`);
      if (event.priorityType !== 1) errors.push(`${file}: event ${event.id}: priorityType=${event.priorityType}, expected 1`);
      for (const command of page.list) {
        if (command.code !== 201) continue;
        const params = command.parameters || [];
        const targetId = Number(params[1]), x = Number(params[2]), y = Number(params[3]);
        const target = maps.get(targetId);
        if (!target) {
          errors.push(`${file}: event ${event.id}: destination map ${targetId} does not exist`);
          continue;
        }
        if (!Number.isInteger(x) || !Number.isInteger(y) || x < 0 || y < 0 ||
            x >= target.map.width || y >= target.map.height) {
          errors.push(`${file}: event ${event.id}: destination (${x},${y}) is outside Map${String(targetId).padStart(3, "0")}`);
        }
      }
    }
  }
}
console.log(`Maps checked: ${maps.size}`);
console.log(`Transfer pages checked: ${transferPages}`);
if (errors.length) {
  console.error(`FAIL: ${errors.length} issue(s)`);
  for (const error of errors) console.error(`- ${error}`);
  process.exitCode = 1;
} else {
  console.log("PASS: transfer triggers, priorities, destination maps, and destination coordinates are valid.");
}
