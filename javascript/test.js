const assert = require('assert');
const path = require('path');

const day1 = require('./day1');
const day2 = require('./day2');
const day3 = require('./day3');

const resourcesPath = path.join(__dirname, '..', 'resources');

console.log('Testing Day 1...');
const day1Input = day1.parseInput(path.join(resourcesPath, 'day1-input.txt'));
assert.strictEqual(day1.solvePart1(day1Input), 1150, 'Day 1 Part 1');
assert.strictEqual(day1.solvePart2(day1Input), 6738, 'Day 1 Part 2');
console.log('Day 1: PASSED');

console.log('Testing Day 2...');
const day2Input = day2.parseInput(path.join(resourcesPath, 'day2-input.txt'));
assert.strictEqual(day2.solvePart1(day2Input), 19219508902n, 'Day 2 Part 1');
assert.strictEqual(day2.solvePart2(day2Input), 27180728081n, 'Day 2 Part 2');
console.log('Day 2: PASSED');

console.log('Testing Day 3...');
const day3Input = day3.parseInput(path.join(resourcesPath, 'day3-input.txt'));
assert.strictEqual(day3.solvePart1(day3Input), 17092, 'Day 3 Part 1');
assert.strictEqual(day3.solvePart2(day3Input), 170147128753455n, 'Day 3 Part 2');
console.log('Day 3: PASSED');

console.log('\nAll tests passed!');
