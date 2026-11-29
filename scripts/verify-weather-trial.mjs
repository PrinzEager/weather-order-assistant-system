/**
 * 教學試算門檻測試，Node.js 18 以上可直接執行：
 * node scripts/verify-weather-trial.mjs
 * 不需要啟動 Spring Boot 或連線 MySQL。
 */
import assert from 'node:assert/strict';
import { readFile } from 'node:fs/promises';
import { fileURLToPath } from 'node:url';

// 原檔是瀏覽器模組；只替純計算函式提供必要的 DOM 初始化替身。
globalThis.document = { readyState: 'loading', addEventListener() {} };
const jsPath = new URL('../src/main/resources/static/js/help-dialogs.js', import.meta.url);
const source = await readFile(fileURLToPath(jsPath), 'utf8');
const url = `data:text/javascript;base64,${Buffer.from(source).toString('base64')}`;
const { calculateWeatherTrial } = await import(url);

const sample = { temp: 34, humidity: 70, rain: 20,
    sales: 80, safety: 20, current: 35, outstanding: 10 };
const result = calculateWeatherTrial(sample);
assert.deepEqual(
    [result.tempPercent, result.humidityPercent, result.rainPercent,
        result.factorHundredths, result.normal, result.weather, result.difference],
    [20, 5, 0, 125, 55, 75, 20]);

for (const [temp, expected] of [
    [24, 0], [25, 5], [29, 5], [30, 10],
    [31, 10], [32, 15], [33, 15], [34, 20]
]) {
    assert.equal(calculateWeatherTrial({ ...sample, temp, humidity: 0 }).tempPercent, expected);
}
assert.equal(calculateWeatherTrial({ ...sample, temp: 29 }).humidityPercent, 0);
assert.equal(calculateWeatherTrial({ ...sample, temp: 30, humidity: 60 }).humidityPercent, 5);
assert.equal(calculateWeatherTrial({ ...sample, rain: 60 }).rainPercent, -5);
assert.equal(calculateWeatherTrial({ ...sample, temp: null, humidity: null, rain: null }).factorHundredths, 100);
assert.equal(calculateWeatherTrial({ ...sample, sales: 0, safety: 0, current: 100 }).weather, 0);
assert.equal(calculateWeatherTrial({ ...sample, sales: 1, temp: 25, humidity: 0, rain: 0,
    safety: 0, current: 0, outstanding: 0 }).expectedSales, 2);
console.log('PASS：天氣條件 15 組、數量進位及不小於 0 的測試');
