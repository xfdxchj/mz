#!/usr/bin/env node
/**
 * Static audit for RPG Maker MZ map transfer events.
 * Run from the project root:
 *   node tools/audit-map-transfers.js
 */
const fs = require("node:fs");
const path = require("node:path");

const dataDir = path.join(__dirname, "..", "data");
const files = fs.readdirSync(dataDir)
  .filter((name) => /^Map\d+\.json$/i.test(name))
  .sort((a, b) => Number(a.match(/\d+/)[0]) - Number(b.match(/\d+/)[0]));

let transferCount = 0;
const errors = [];

for (const file of files) {
  const map = JSON.parse(fs.readFileSync(path.join(dataDir, file), "utf8"));
  for (const event of (map.events || []).filter(Boolean)) {
    for (let pageIndex = 0; pageIndex < (event.pages || []).length; pageIndex++) {
      const page = event.pages[pageIndex];
      const hasTransfer = (page.list || []).some((command) => command.code === 201);
      if (!hasTransfer) continue;

      transferCount++;
      if (page.trigger !== 0) {
        errors.push(`${file}: event ${event.id} (${event.name}) page ${pageIndex + 1}: trigger=${page.trigger}, expected 0 (action button)`);
      }
      if (event.priorityType !== 1) {
        errors.push(`${file}: event ${event.id} (${event.name}): priorityType=${event.priorityType}, expected 1 (same as characters)`);
      }
    }
  }
}

console.log(`Maps checked: ${files.length}`);
console.log(`Transfer pages checked: ${transferCount}`);
if (errors.length) {
  console.error(`Transfer configuration errors: ${errors.length}`);
  for (const error of errors) console.error(`- ${error}`);
  process.exitCode = 1;
} else {
  console.log("PASS: all map transfer pages use action-button trigger and same-as-characters priority.");
}
