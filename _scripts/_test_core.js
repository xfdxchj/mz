const fs = require('fs');
const ce = JSON.parse(fs.readFileSync('D:/游戏/欲望学院MZ/data/CommonEvents.json', 'utf8'));
const store = {};
const sw = {};
global.$gameVariables = { value: (i) => store[i] ?? 0, setValue: (i, v) => { store[i] = v; } };
global.$gameSwitches = { value: (i) => !!sw[i], setValue: (i, v) => { sw[i] = v; } };

function runCE(id) {
  const c = ce.find((x) => x && x.id === id);
  const s = c.list.find((x) => x.code === 355).parameters[0];
  (new Function(s))();
}
const names = ['早上', '上课', '课间', '午餐', '上课', '晚上自由活动'];
runCE(5);
console.log('CE5 -> day', store[1], 'period', store[2], store[13], 'sw', Object.keys(sw).filter(k => sw[k]));
for (let n = 0; n < 7; n++) {
  runCE(6);
  console.log('CE6 -> day', store[1], 'period', store[2], names[store[2]],
    'sw13', !!sw[13], 'sw14', !!sw[14], 'sw10', !!sw[10], 'sw11', !!sw[11], 'sw12', !!sw[12]);
}
runCE(7);
console.log('CE7 -> day', store[1], 'period', store[2], 'sw13', !!sw[13]);
