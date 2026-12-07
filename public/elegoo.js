// Ranges come from the ELEGOO product pages listed in README.md.
const elegoo = [
    {label: 'PLA Plus', type: 'PLA', variant: 'Plus', nozzle: [200, 230], bed: [35, 65]},
    {label: 'Rapid PLA Plus', type: 'PLA', variant: 'Rapid Plus', nozzle: [200, 230], bed: [40, 60]},
    {label: 'PLA Matte', type: 'PLA', variant: 'Matte', nozzle: [190, 230], bed: [50, 65]},
    {label: 'Rapid PETG', type: 'PETG', variant: 'Rapid', nozzle: [240, 270], bed: [65, 75]},
    {label: 'PETG Pro', type: 'PETG', variant: 'Pro', nozzle: [230, 260], bed: [65, 75]},
    {label: 'ABS', type: 'ABS', variant: 'Basic', nozzle: [240, 280], bed: [90, 100]},
    {label: 'ASA', type: 'ASA', variant: 'Basic', nozzle: [240, 270], bed: [90, 100]},
    {label: 'TPU 95A', type: 'TPU', variant: '95A', nozzle: [210, 230], bed: [35, 60]},
];

function applyElegooPreset(label, colorHex) {
    const preset = elegoo.find(item => item.label === label);
    if (!preset) return;
    app.populateForm({
        ...app.getFormData(),
        format: 'openspool_extended',
        brand: 'Elegoo',
        materialType: preset.type,
        extendedSubType: preset.variant,
        minTemp: preset.nozzle[0],
        maxTemp: preset.nozzle[1],
        bedTempMin: preset.bed[0],
        bedTempMax: preset.bed[1],
        colorHex: colorHex || app.getFormData().colorHex
    });
}

const picker = document.getElementById('elegooPreset');
for (const {label} of elegoo) picker.add(new Option(label, label));
picker.addEventListener('change', () => applyElegooPreset(picker.value));
for (const button of document.querySelectorAll('[data-rapid-petg]')) {
    button.addEventListener('click', () => {
        app.setMode('create');
        picker.value = 'Rapid PETG';
        applyElegooPreset(picker.value, button.dataset.rapidPetg);
        document.getElementById('colorHex1').scrollIntoView({block: 'center'});
    });
}
