const assert = require('node:assert/strict');
const fs = require('node:fs');
const vm = require('node:vm');

const callbacks = [];
const palette = {value: '', add() {}, addEventListener() {}};
let form;
const context = vm.createContext({
    TextEncoder, TextDecoder, Option: class {},
    document: {
        getElementById: () => palette,
        querySelectorAll: () => ['FFFFFF', '000000'].map(color => ({
            dataset: {rapidPetg: color},
            addEventListener: (_, callback) => callbacks.push(callback)
        }))
    },
    app: {
        getFormData: () => ({}),
        populateForm: data => { form = data; },
        setMode() {}
    }
});
palette.scrollIntoView = () => {};
for (const file of ['openspool.js', 'elegoo.js']) {
    vm.runInContext(fs.readFileSync('public/' + file, 'utf8'), context);
}
const encode = vm.runInContext('form => OpenSpool.generateData(form)', context);
for (const [index, color] of ['FFFFFF', '000000'].entries()) {
    callbacks[index]();
    assert.equal(form.format, 'openspool_extended');
    const tag = encode(form);
    assert.equal(tag.protocol, 'openspool');
    assert.equal(tag.brand, 'Elegoo');
    assert.equal(tag.type, 'PETG');
    assert.equal(tag.subtype, 'Rapid');
    assert.equal(tag.color_hex, color);
    assert.equal(tag.min_temp, 240);
    assert.equal(tag.bed_max_temp, 75);
}
console.log('Both Rapid PETG shortcuts produce the expected OpenSpool payload.');
