// GlobeHop's landmark editor (D37): the page's state, its panels and landmark_editor.py's API. It edits
// app/src/main/assets/landmarks/landmarks.json; the rules live in the server (mirroring :core's LandmarkCodec), which
// checks every change. The 3D preview (preview.js) loads on its own, so the numbers stay editable without it.

const DEFAULT_HEIGHT_M = 2.0;
const VALIDATE_DELAY_MS = 250;
const SEARCH_DELAY_MS = 150;
const FLASH_MS = 4000;
const IATA = /^[A-Z]{3}$/;
// Where a new landmark starts: the first of these floor spots (x, z) at least SLOT_GAP_M from the others. The server's
// values (/api/info, which the add command shares) win; these only stand in until it answers.
const SLOTS = [[0.9, -3.0], [-0.9, -3.0], [2.1, -2.4], [-2.1, -2.4], [0.0, -4.2], [2.9, -1.2], [-2.9, -1.2]];
const SLOT_GAP_M = 1.0;
const FIELD_OF = { id: 'f-id', name: 'f-name', model: 'f-model', heightM: 'f-height', scale: 'f-height', position: 'f-position', yawDeg: 'f-yaw' };
const FIELD_NAMES = { heightM: 'height', yawDeg: 'turn' };

const $ = (id) => document.getElementById(id);

const state = {
  info: { manifest: 'landmarks.json', models: 'landmarks/models', maxPerDestination: 6, maxModelBytes: 20 * 1024 * 1024 },
  manifest: { version: 1, destinations: {} },
  shelf: null, // shelf.json (D43): the cities a save keeps in line with the manifest; null without one
  savedText: '',
  models: new Map(),
  airports: new Map(),
  iata: null,
  selected: -1,
  errors: [],
  saving: false,
  justSaved: false,
  flash: null,
};
let preview = null;
let flashTimer = 0;
let validateTimer = 0;
let validateSeq = 0;
let searchTimer = 0;
let searchSeq = 0;
let uploadThenAdd = false;

// ---------------------------------------------------------------------------------------------------------------------
// Helpers

function h(tag, props = {}, ...children) {
  const node = document.createElement(tag);
  for (const [key, value] of Object.entries(props)) {
    if (value === null || value === undefined || value === false) continue;
    if (key === 'class') node.className = value;
    else if (key.startsWith('on')) node.addEventListener(key.slice(2), value);
    else node.setAttribute(key, value === true ? '' : value);
  }
  for (const child of children.flat()) if (child !== null && child !== undefined && child !== false) node.append(child);
  return node;
}

class ApiError extends Error {
  constructor(status, errors) {
    super(errors.join(' '));
    this.status = status;
    this.errors = errors;
  }
}

async function api(method, path, body, type = 'application/json') {
  const init = { method, headers: {} };
  if (body !== undefined) {
    init.body = type === 'application/json' ? JSON.stringify(body) : body;
    init.headers['Content-Type'] = type;
  }
  let response;
  try {
    response = await fetch(path, init);
  } catch {
    throw new ApiError(0, ["The editor's server isn't answering. Is landmark_editor.py still running?"]);
  }
  const payload = await response.json().catch(() => ({}));
  if (!response.ok) throw new ApiError(response.status, payload.errors ?? [`HTTP ${response.status}`]);
  return payload;
}

const modelFile = (model) => String(model ?? '').replace(/^models\//, '');
const factsOf = (landmark) => state.models.get(modelFile(landmark?.model));
const landmarksOf = (iata) => state.manifest.destinations[iata] ?? [];
const current = () => landmarksOf(state.iata);
const selectedLandmark = () => current()[state.selected] ?? null;
const allLandmarks = () => Object.values(state.manifest.destinations).flat();
const positionOf = (lm) => (Array.isArray(lm.position) && lm.position.length === 3 ? lm.position : [0, 0, 0]);
const nameOf = (lm, fallback = 'Unnamed') => (typeof lm?.name === 'string' && lm.name.trim()) || fallback;
const round = (value, digits) => Number(value.toFixed(digits)) + 0; // + 0 turns -0 into 0
const fmtInt = (n) => Number(n ?? 0).toLocaleString('en-US');
const fmtBytes = (b) => (b >= 1048576 ? `${(b / 1048576).toFixed(1)} MB` : `${Math.max(1, Math.round(b / 1024))} KB`);
const sentence = (text) => text.charAt(0).toUpperCase() + text.slice(1);
const plural = (n, one, many = `${one}s`) => `${n} ${n === 1 ? one : many}`;

function scaleFor(heightM, facts) {
  return facts?.height > 0 ? Number((heightM / facts.height).toPrecision(6)) : 1;
}

function normalizeYaw(deg) {
  const d = ((((deg + 180) % 360) + 360) % 360) - 180;
  return d === -180 ? 180 : d;
}

function slugify(text) {
  const slug = String(text)
    .normalize('NFKD')
    .replace(/[̀-ͯ]/g, '')
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/^-+|-+$/g, '');
  return slug || 'landmark';
}

function uniqueId(base, list, except = null) {
  const taken = new Set(list.filter((lm) => lm !== except).map((lm) => lm.id));
  if (!taken.has(base)) return base;
  for (let n = 2; ; n++) if (!taken.has(`${base}-${n}`)) return `${base}-${n}`;
}

function titleFromFile(file) {
  const title = file
    .replace(/\.glb$/i, '')
    .replace(/[_-]+/g, ' ')
    .replace(/([a-z])([A-Z])/g, '$1 $2')
    .replace(/\s+/g, ' ')
    .trim()
    .replace(/\b\w/g, (c) => c.toUpperCase());
  return title || 'Landmark';
}

function safeModelName(fileName) {
  const match = /^(.*)\.glb$/i.exec(fileName.trim());
  if (!match) return null;
  const base = match[1]
    .normalize('NFKD')
    .replace(/[̀-ͯ]/g, '')
    .replace(/[^A-Za-z0-9_.-]+/g, '_')
    .replace(/^[_.]+|[_.]+$/g, '');
  return base ? `${base}.glb` : null;
}

function describeBearing(deg) {
  const side = Math.abs(deg) < 0.5 ? 'straight ahead' : `${Math.abs(deg).toFixed(0)}° ${deg > 0 ? 'right' : 'left'}`;
  return Math.abs(deg) > 90 ? `${side}, behind you` : side;
}

/** A manifest as the server takes it: destinations sorted and empty ones dropped, names trimmed. */
function shape(manifest) {
  const destinations = {};
  for (const iata of Object.keys(manifest.destinations ?? {}).sort()) {
    const list = manifest.destinations[iata];
    if (!Array.isArray(list) || !list.length) continue;
    destinations[iata] = list.map((lm) => ({
      id: lm.id,
      name: typeof lm.name === 'string' ? lm.name.trim() : lm.name,
      model: lm.model,
      heightM: lm.heightM,
      scale: lm.scale,
      position: Array.isArray(lm.position) ? [...lm.position] : lm.position,
      yawDeg: lm.yawDeg ?? 0,
    }));
  }
  return { version: manifest.version, destinations };
}

const outgoing = () => shape(state.manifest);
const isDirty = () => JSON.stringify(outgoing()) !== state.savedText;

// ---------------------------------------------------------------------------------------------------------------------
// Loading

function adopt(raw) {
  const destinations = {};
  let skipped = 0;
  for (const [iata, list] of Object.entries(raw?.destinations ?? {})) {
    if (!Array.isArray(list)) {
      skipped++;
      continue;
    }
    const kept = list.filter((lm) => lm && typeof lm === 'object' && !Array.isArray(lm));
    skipped += list.length - kept.length;
    destinations[iata] = kept.map((lm) => ({ ...lm, position: Array.isArray(lm.position) ? [...lm.position] : lm.position }));
  }
  state.manifest = { version: raw?.version ?? 1, destinations };
  state.savedText = JSON.stringify(outgoing());
  if (skipped) flash(`Skipped ${plural(skipped, 'entry', 'entries')} in landmarks.json that aren't landmarks.`, 'error');
}

function setModels(list) {
  state.models = new Map(list.map((m) => [m.name, m]));
}

async function lookUpAirports(codes) {
  const missing = codes.filter((c) => IATA.test(c) && !state.airports.has(c));
  if (!missing.length) return;
  const rows = await api('GET', `/api/airports?iata=${missing.join(',')}`).catch(() => []);
  for (const airport of rows) state.airports.set(airport.iata, airport);
}

async function init() {
  wire();
  const previewReady = startPreview();
  try {
    const [info, manifest, models, shelf] = await Promise.all([
      api('GET', '/api/info'),
      api('GET', '/api/manifest'),
      api('GET', '/api/models'),
      api('GET', '/api/shelf'),
    ]);
    state.info = info;
    state.shelf = shelf;
    adopt(manifest);
    setModels(models);
    await lookUpAirports(Object.keys(state.manifest.destinations));
  } catch (e) {
    state.flash = { text: e.errors ? e.errors.join(' ') : String(e), kind: 'error' };
    renderStatus();
    return;
  }
  const [iata, id] = decodeURIComponent(location.hash.slice(1)).split('/');
  const codes = Object.keys(state.manifest.destinations).filter((c) => landmarksOf(c).length).sort();
  await choose(IATA.test(iata ?? '') ? iata : (codes[0] ?? null), id, { fit: false });
  validateSoon(0);
  await previewReady;
  preview?.refresh();
  preview?.fit();
}

async function startPreview() {
  try {
    const { createPreview } = await import('./preview.js');
    preview = createPreview($('viewport'), {
      landmarks: () => current(),
      selected: () => state.selected,
      facts: factsOf,
      onSelect: (index) => select(index),
      onMove: (landmark, { position, yawDeg }) => {
        if (position) landmark.position = position.map((v) => round(v, 3));
        if (yawDeg !== undefined) landmark.yawDeg = round(normalizeYaw(yawDeg), 1);
        state.justSaved = false;
        fillInspector();
        renderFacts();
        renderStatus();
      },
      onMoveEnd: () => validateSoon(),
    });
    preview.setMode($('mode-turn').classList.contains('on') ? 'turn' : 'move');
    preview.setSnap($('snap').checked);
    preview.showWindows($('show-windows').checked);
  } catch (e) {
    console.error(e);
    $('viewport-message').textContent =
      "The 3D preview didn't start: it loads three.js from cdn.jsdelivr.net and needs WebGL. Every number can still be edited.";
    $('viewport-message').hidden = false;
    for (const id of ['mode-move', 'mode-turn', 'snap', 'show-windows', 'view-overview', 'view-eyes', 'view-frame']) $(id).disabled = true;
  }
}

// ---------------------------------------------------------------------------------------------------------------------
// Choosing

async function choose(iata, id, { fit = true } = {}) {
  state.iata = iata;
  const list = current();
  const index = id ? list.findIndex((lm) => lm.id === id) : -1;
  state.selected = index >= 0 ? index : list.length ? 0 : -1;
  writeHash();
  renderAll();
  preview?.refresh();
  if (fit) preview?.fit();
  if (iata && !state.airports.has(iata)) {
    await lookUpAirports([iata]);
    renderDestinations();
    renderHeader();
  }
}

function select(index) {
  state.selected = index;
  writeHash();
  renderLandmarks();
  renderInspector();
  renderFieldErrors();
  preview?.refresh();
}

function writeHash() {
  const lm = selectedLandmark();
  const hash = state.iata ? `#${state.iata}${lm?.id ? `/${encodeURIComponent(lm.id)}` : ''}` : '';
  if (location.hash !== hash) history.replaceState(null, '', hash || location.pathname);
}

/** After an edit: every panel that shows it, the preview and a validation. */
function changed() {
  state.justSaved = false;
  renderHeader();
  renderLandmarks();
  renderDestinations();
  renderModels();
  renderFacts();
  renderStatus();
  preview?.refresh();
  validateSoon();
}

function validateSoon(delay = VALIDATE_DELAY_MS) {
  clearTimeout(validateTimer);
  validateTimer = setTimeout(async () => {
    const seq = ++validateSeq;
    let errors;
    try {
      ({ errors } = await api('POST', '/api/validate', outgoing()));
    } catch (e) {
      errors = e.errors ?? [String(e)];
    }
    if (seq !== validateSeq) return;
    state.errors = errors;
    renderProblems();
    renderLandmarks();
    renderFieldErrors();
    renderStatus();
  }, delay);
}

function flash(text, kind = '') {
  state.flash = { text, kind };
  renderStatus();
  clearTimeout(flashTimer);
  flashTimer = setTimeout(() => {
    state.flash = null;
    renderStatus();
  }, FLASH_MS);
}

// ---------------------------------------------------------------------------------------------------------------------
// Editing

function addLandmark(file) {
  if (!state.iata) return;
  const list = (state.manifest.destinations[state.iata] ??= []);
  if (list.length >= state.info.maxPerDestination) {
    flash(`${state.iata} already has ${list.length} landmarks, the most it can have.`, 'error');
    return;
  }
  const title = titleFromFile(file);
  const slots = state.info.slots ?? SLOTS;
  const gap = state.info.slotGapM ?? SLOT_GAP_M;
  const height = state.info.defaultHeightM ?? DEFAULT_HEIGHT_M;
  const taken = list.map(positionOf);
  const [x, z] = slots.find(([sx, sz]) => taken.every(([tx, , tz]) => Math.hypot(tx - sx, tz - sz) >= gap)) ?? slots[0];
  list.push({
    id: uniqueId(slugify(title), list),
    name: title,
    model: `models/${file}`,
    heightM: height,
    scale: scaleFor(height, state.models.get(file)),
    position: [x, 0, z],
    yawDeg: 0,
  });
  state.selected = list.length - 1;
  writeHash();
  changed();
  renderInspector();
}

async function removeLandmark(index) {
  const list = current();
  const lm = list[index];
  if (!lm) return;
  const sure = await ask(`Remove ${nameOf(lm, 'this landmark')} from ${state.iata}?`, 'Remove', 'Its model stays in the app until you delete it.');
  if (!sure) return;
  list.splice(index, 1);
  state.selected = list.length ? Math.min(index, list.length - 1) : -1;
  writeHash();
  changed();
  renderInspector();
  renderFieldErrors();
}

function moveLandmark(index, delta) {
  const list = current();
  const to = index + delta;
  if (to < 0 || to >= list.length) return;
  [list[index], list[to]] = [list[to], list[index]];
  if (state.selected === index) state.selected = to;
  else if (state.selected === to) state.selected = index;
  changed();
}

async function uploadFile(file, addAfter) {
  const name = safeModelName(file.name);
  if (!name) return flash(`${file.name} isn't a .glb file.`, 'error');
  if (file.size > state.info.maxModelBytes) return flash(`${file.name} is over ${fmtBytes(state.info.maxModelBytes)}.`, 'error');
  let replace = false;
  if (state.models.has(name)) {
    const users = allLandmarks().filter((lm) => modelFile(lm.model) === name).length;
    const detail = users
      ? `${plural(users, 'landmark')} use${users === 1 ? 's' : ''} it. Their heights stay, and their scales follow the new model.`
      : 'No landmark uses it yet.';
    replace = await ask(`Replace ${name}?`, 'Replace', detail);
    if (!replace) return;
  }
  flash(`Uploading ${name}…`, 'busy');
  try {
    const query = replace ? '?replace=1' : '';
    const facts = await api('PUT', `/api/models/${encodeURIComponent(name)}${query}`, await file.arrayBuffer(), 'model/gltf-binary');
    state.models.set(name, facts);
    for (const lm of allLandmarks()) if (modelFile(lm.model) === name) lm.scale = scaleFor(lm.heightM, facts);
    preview?.forget(name);
    const notes = facts.warnings?.length ?? 0;
    flash(`Uploaded ${name}${notes ? `, with ${plural(notes, 'note')}` : ''}.`, notes ? 'dirty' : 'ok');
    if (addAfter) addLandmark(name);
    else changed();
  } catch (e) {
    flash(`Couldn't upload ${name}: ${(e.errors ?? [String(e)]).join(' ')}`, 'error');
  }
}

async function deleteModel(name) {
  if (!(await ask(`Delete ${name}?`, 'Delete', `It goes from ${state.info.models}. No landmark uses it.`))) return;
  try {
    await api('DELETE', `/api/models/${encodeURIComponent(name)}`);
    state.models.delete(name);
    preview?.forget(name);
    flash(`Deleted ${name}.`, 'ok');
    renderModels();
  } catch (e) {
    flash(`Couldn't delete ${name}: ${(e.errors ?? [String(e)]).join(' ')}`, 'error');
  }
}

async function save() {
  if (state.saving || !isDirty() || state.errors.length) return;
  state.saving = true;
  renderStatus();
  try {
    const saved = await api('PUT', '/api/manifest', outgoing());
    state.savedText = JSON.stringify(shape(saved));
    state.errors = [];
    state.justSaved = true;
    setModels(await api('GET', '/api/models'));
    state.shelf = await api('GET', '/api/shelf').catch(() => state.shelf);
  } catch (e) {
    state.errors = e.errors ?? [String(e)];
    if (e.status !== 400) flash(`Not saved: ${state.errors.join(' ')}`, 'error');
  } finally {
    state.saving = false;
  }
  renderAll();
}

async function revert() {
  if (!isDirty()) return;
  if (!(await ask('Discard your unsaved changes?', 'Discard', `landmarks.json goes back to what's saved in ${state.info.manifest}.`))) return;
  const keep = selectedLandmark()?.id;
  try {
    const [manifest, models] = await Promise.all([api('GET', '/api/manifest'), api('GET', '/api/models')]);
    adopt(manifest);
    setModels(models);
  } catch (e) {
    flash(`Couldn't revert: ${(e.errors ?? [String(e)]).join(' ')}`, 'error');
    return;
  }
  state.justSaved = false;
  await choose(state.iata, keep, { fit: false });
  validateSoon(0);
}

function ask(title, confirmLabel, detail = '') {
  const dialog = $('ask-dialog');
  $('ask-title').textContent = title;
  $('ask-detail').textContent = detail;
  $('ask-detail').hidden = !detail;
  $('ask-confirm').textContent = confirmLabel;
  dialog.returnValue = '';
  dialog.showModal();
  return new Promise((resolve) => dialog.addEventListener('close', () => resolve(dialog.returnValue === 'confirm'), { once: true }));
}

function openAdd() {
  if (!state.iata) return;
  $('add-dest').textContent = state.airports.get(state.iata)?.city || state.iata;
  const names = [...state.models.keys()].sort();
  $('add-models').replaceChildren(
    ...(names.length
      ? names.map((name) => {
          const m = state.models.get(name);
          const notes = m.warnings?.length ?? 0;
          return h(
            'li',
            {},
            h(
              'button',
              {
                type: 'button',
                class: 'row',
                disabled: Boolean(m.error),
                onclick: () => {
                  $('add-dialog').close();
                  addLandmark(name);
                },
              },
              h('span', { class: 'grow' }, h('span', { class: 'name' }, titleFromFile(name)), h('span', { class: 'meta' }, modelMeta(name, m))),
              notes ? h('span', { class: 'badge', title: m.warnings.join('\n') }, plural(notes, 'note')) : null,
            ),
          );
        })
      : [h('li', { class: 'empty' }, 'No models yet. Upload a GLB.')]),
  );
  $('add-dialog').showModal();
}

function modelMeta(name, m) {
  if (m.error) return `${name} can't be read: ${m.error}`;
  const height = m.height ? ` · ${m.height.toFixed(1)} m as modeled` : ' · no height';
  return `${name} · ${fmtBytes(m.bytes)} · ${fmtInt(m.triangles)} triangles${height}`;
}

// ---------------------------------------------------------------------------------------------------------------------
// Rendering

function renderAll() {
  renderHeader();
  renderDestinations();
  renderModels();
  renderLandmarks();
  renderInspector();
  renderProblems();
  renderFieldErrors();
  renderStatus();
}

function renderStatus() {
  const dirty = isDirty();
  const problems = state.errors.length;
  let text;
  let kind;
  if (state.flash) ({ text, kind } = state.flash);
  else if (state.saving) [text, kind] = ['Saving…', 'busy'];
  else if (problems) [text, kind] = [`${plural(problems, 'problem')} to fix${dirty ? ' before saving' : ' in landmarks.json'}`, 'error'];
  else if (dirty) [text, kind] = ['Unsaved changes', 'dirty'];
  else if (state.justSaved) [text, kind] = [`Saved to ${state.info.manifest}. Rebuild the app to see it.`, 'ok'];
  else [text, kind] = [state.info.manifest, ''];
  const status = $('status');
  status.dataset.kind = kind;
  status.replaceChildren(h('span', {}, text));
  status.title = text;
  $('save').disabled = !dirty || problems > 0 || state.saving;
  $('revert').disabled = !dirty || state.saving;
  document.title = `${dirty ? '• ' : ''}GlobeHop Landmarks`;
}

function renderHeader() {
  const airport = state.airports.get(state.iata);
  const list = current();
  $('dest-code').textContent = state.iata ?? '';
  $('dest-code').hidden = !state.iata;
  $('dest-title').textContent = state.iata ? airport?.city || state.iata : 'Pick a destination';
  $('dest-sub').textContent = state.iata
    ? airport
      ? `${airport.name}, ${airport.country_name}`
      : "Not in GlobeHop's airports, so no trip goes there"
    : 'Find an airport on the left to add its landmarks.';
  const triangles = list.reduce((sum, lm) => sum + (factsOf(lm)?.triangles ?? 0), 0);
  $('dest-stats').textContent = state.iata
    ? `${list.length} of ${state.info.maxPerDestination} landmarks${list.length ? ` · ${fmtInt(triangles)} triangles` : ''}`
    : '';
  $('add').disabled = !state.iata || list.length >= state.info.maxPerDestination;
}

function renderDestinations() {
  const codes = Object.keys(state.manifest.destinations).filter((c) => landmarksOf(c).length);
  if (state.iata && !codes.includes(state.iata)) codes.push(state.iata);
  codes.sort();
  $('no-destinations').hidden = codes.length > 0;
  $('destinations').replaceChildren(
    ...codes.map((code) => {
      const airport = state.airports.get(code);
      const n = landmarksOf(code).length;
      return h(
        'li',
        {},
        h(
          'button',
          { type: 'button', class: `row${code === state.iata ? ' selected' : ''}`, 'aria-current': code === state.iata ? 'true' : null, onclick: () => choose(code) },
          h('span', { class: 'code' }, code),
          h('span', { class: 'grow' }, h('span', { class: 'name' }, airport?.city || code), h('span', { class: 'meta' }, airport?.name || "Not in GlobeHop's airports")),
          h('span', { class: 'count', title: plural(n, 'landmark') }, n ? String(n) : 'new'),
        ),
      );
    }),
  );
}

function renderModels() {
  const inUse = new Set(allLandmarks().map((lm) => modelFile(lm.model)));
  const names = [...state.models.keys()].sort();
  $('no-models').hidden = names.length > 0;
  $('models').replaceChildren(
    ...names.map((name) => {
      const m = state.models.get(name);
      const used = inUse.has(name);
      const meta = m.error ? `Can't be read: ${m.error}` : `${fmtBytes(m.bytes)} · ${fmtInt(m.triangles)} triangles${m.height ? ` · ${m.height.toFixed(1)} m` : ''}`;
      return h(
        'li',
        { class: 'model' },
        h(
          'div',
          { class: 'grow' },
          h('span', { class: 'name mono', title: name }, name),
          h('span', { class: 'meta', title: meta }, meta),
          used ? null : h('span', { class: 'meta warn' }, m.used ? 'Unused once you save' : 'Unused, but it still ships in the APK'),
        ),
        !used && !m.used
          ? h('button', { type: 'button', class: 'icon danger', title: `Delete ${name}`, 'aria-label': `Delete ${name}`, onclick: () => deleteModel(name) }, '✕')
          : null,
      );
    }),
  );
}

function errorsFor(iata, index) {
  const prefix = `destinations.${iata}[${index}]`;
  return state.errors.filter((e) => e.startsWith(`${prefix}.`) || e.startsWith(`${prefix}:`));
}

function renderLandmarks() {
  const list = current();
  $('no-landmarks').hidden = !state.iata || list.length > 0;
  $('landmarks').replaceChildren(
    ...list.map((lm, i) => {
      const problems = errorsFor(state.iata, i);
      return h(
        'li',
        { class: i === state.selected ? 'selected' : '' },
        h(
          'button',
          { type: 'button', class: 'row', 'aria-current': i === state.selected ? 'true' : null, onclick: () => select(i) },
          h(
            'span',
            { class: 'grow' },
            h('span', { class: 'name' }, nameOf(lm), problems.length ? h('span', { class: 'dot', title: problems.join('\n') }) : null),
            h('span', { class: 'meta mono' }, `${lm.id} · ${modelFile(lm.model)}`),
          ),
        ),
        h(
          'span',
          { class: 'row-actions' },
          h('button', { type: 'button', class: 'icon', title: 'Move up', 'aria-label': `Move ${nameOf(lm)} up`, disabled: i === 0, onclick: () => moveLandmark(i, -1) }, '↑'),
          h('button', { type: 'button', class: 'icon', title: 'Move down', 'aria-label': `Move ${nameOf(lm)} down`, disabled: i === list.length - 1, onclick: () => moveLandmark(i, 1) }, '↓'),
          h('button', { type: 'button', class: 'icon danger', title: 'Remove', 'aria-label': `Remove ${nameOf(lm)}`, onclick: () => removeLandmark(i) }, '✕'),
        ),
      );
    }),
  );
}

function renderInspector() {
  const lm = selectedLandmark();
  $('inspector').hidden = !lm;
  if (!lm) return;
  fillInspector();
  renderFacts();
}

function setValue(id, value) {
  const input = $(id);
  if (document.activeElement !== input) input.value = value;
}

function setNumber(id, value) {
  const input = $(id);
  if (document.activeElement === input) return;
  input.value = Number.isFinite(Number(value)) ? String(value) : '';
  input.classList.remove('invalid');
}

function fillInspector() {
  const lm = selectedLandmark();
  if (!lm) return;
  setValue('f-name', lm.name ?? '');
  setValue('f-id', lm.id ?? '');
  const select = $('f-model');
  const names = [...state.models.keys()].sort();
  const file = modelFile(lm.model);
  if (!names.includes(file)) names.unshift(file);
  select.replaceChildren(...names.map((name) => h('option', { value: name }, state.models.has(name) ? name : `${name} (missing)`)));
  select.value = file;
  setNumber('f-height', lm.heightM);
  const [x, y, z] = positionOf(lm);
  setNumber('f-x', x);
  setNumber('f-y', y);
  setNumber('f-z', z);
  setNumber('f-yaw', lm.yawDeg ?? 0);
}

function renderFacts() {
  const lm = selectedLandmark();
  if (!lm) return;
  const facts = factsOf(lm);
  const [x, , z] = positionOf(lm).map(Number);
  const bearing = (Math.atan2(x, -z) * 180) / Math.PI;
  const rows = [
    ['Scale', String(lm.scale)],
    ['From you', `${Math.hypot(x, z).toFixed(2)} m, ${describeBearing(bearing)}`],
  ];
  if (facts && !facts.error) {
    const scale = Number(lm.scale) || 0;
    if (facts.bounds) {
      const [lo, hi] = [facts.bounds.min, facts.bounds.max];
      rows.push(['Footprint', `${((hi[0] - lo[0]) * scale).toFixed(2)} × ${((hi[2] - lo[2]) * scale).toFixed(2)} m`]);
    }
    rows.push(['As modeled', facts.height ? `${facts.height.toFixed(2)} m tall` : 'no height']);
    rows.push(['Triangles', fmtInt(facts.triangles)]);
    rows.push(['Draw calls', String(facts.primitives)]);
    rows.push(['Materials', String(facts.materials)]);
    rows.push(['File', `${fmtBytes(facts.bytes)}`]);
    if (facts.extensions?.length) rows.push(['Extensions', facts.extensions.join(', ')]);
  }
  $('facts').replaceChildren(...rows.flatMap(([key, value]) => [h('dt', {}, key), h('dd', {}, value)]));
  const notes = [];
  if (!facts) notes.push(['error', `${modelFile(lm.model)} isn't in ${state.info.models}.`]);
  else if (facts.error) notes.push(['error', `${modelFile(lm.model)} can't be read: ${facts.error}`]);
  else for (const warning of facts.warnings ?? []) notes.push(['warn', warning]);
  $('notes').replaceChildren(...notes.map(([kind, text]) => h('li', { class: kind === 'error' ? 'error' : '' }, text)));
  $('notes').hidden = !notes.length;
}

function renderFieldErrors() {
  for (const node of document.querySelectorAll('[data-problem]')) node.textContent = '';
  for (const input of document.querySelectorAll('#inspector input, #inspector select')) input.classList.remove('invalid');
  if (!selectedLandmark()) return;
  for (const error of errorsFor(state.iata, state.selected)) {
    const match = /^destinations\.[^[]+\[\d+\]\.(\w+): (.*)$/.exec(error);
    const field = match && FIELD_OF[match[1]];
    if (!field) continue;
    const node = document.querySelector(`[data-problem="${field}"]`);
    if (node) node.textContent = sentence(match[2]);
    const inputs = field === 'f-position' ? ['f-x', 'f-y', 'f-z'] : [field];
    for (const id of inputs) $(id).classList.add('invalid');
  }
}

// A shelf rule (D43), "shelf.json: cities[0].airports[1]: …", named after its city, with how to fix the two a save can
// break: a city's airports share their landmarks, and a new destination needs a city.
function readableShelf(error) {
  const match = /^shelf\.json: cities\[(\d+)\][^:]*: (.*)$/.exec(error);
  const loose = /^shelf\.json: cities: (.*) is in no city$/.exec(error);
  if (loose) return `${loose[1]} is in no city of shelf.json: start one with the add command's --city, --place and --region, or in shelf.json.`;
  if (!match) return sentence(error.replace(/^shelf\.json: /, 'shelf.json · '));
  const city = state.shelf?.cities?.[Number(match[1])];
  const name = city?.name ?? `City ${Number(match[1]) + 1}`;
  const hint = match[2].endsWith("aren't the city's")
    ? ` ${(city?.airports ?? []).map((a) => a.iata).join(', ')} share their landmarks: give each of them the same ones.`
    : '';
  return `${name} (shelf.json): ${match[2]}.${hint}`;
}

function readable(error) {
  if (error.startsWith('shelf.json: ')) return readableShelf(error);
  const match = /^destinations\.([^.[]+)(?:\[(\d+)\])?(?:\.(\w+))?: (.*)$/.exec(error);
  if (!match) return sentence(error);
  const [, iata, index, field, message] = match;
  const lm = index !== undefined ? landmarksOf(iata)[Number(index)] : null;
  const where = [iata, lm ? nameOf(lm, `landmark ${Number(index) + 1}`) : null, field ? FIELD_NAMES[field] ?? field : null].filter(Boolean).join(' · ');
  return `${where}: ${message}`;
}

function renderProblems() {
  $('problems').hidden = !state.errors.length;
  $('errors').replaceChildren(
    ...state.errors.map((error) => {
      const match = /^destinations\.([A-Z]{3})(?:\[(\d+)\])?/.exec(error);
      const go = match
        ? async () => {
            await choose(match[1], null, { fit: false });
            if (match[2] !== undefined) select(Number(match[2]));
          }
        : null;
      return h('li', {}, h('button', { type: 'button', onclick: go, disabled: !go }, readable(error)));
    }),
  );
}

// ---------------------------------------------------------------------------------------------------------------------
// Search

async function runSearch() {
  const q = $('search').value.trim();
  const seq = ++searchSeq;
  if (!q) {
    $('results').hidden = true;
    return;
  }
  const rows = await api('GET', `/api/airports?q=${encodeURIComponent(q)}`).catch(() => []);
  if (seq !== searchSeq) return;
  for (const airport of rows) state.airports.set(airport.iata, airport);
  $('results').replaceChildren(
    ...(rows.length
      ? rows.map((a) => {
          const n = landmarksOf(a.iata).length;
          return h(
            'li',
            {},
            h(
              'button',
              {
                type: 'button',
                class: 'row',
                onclick: () => {
                  clearSearch();
                  choose(a.iata);
                },
              },
              h('span', { class: 'code' }, a.iata),
              h('span', { class: 'grow' }, h('span', { class: 'name' }, a.city || a.name), h('span', { class: 'meta' }, `${a.name}, ${a.country_name}`)),
              n ? h('span', { class: 'count', title: plural(n, 'landmark') }, String(n)) : null,
            ),
          );
        })
      : [h('li', { class: 'empty' }, 'No airport matches.')]),
  );
  $('results').hidden = false;
}

function clearSearch() {
  $('search').value = '';
  searchSeq++;
  $('results').hidden = true;
}

// ---------------------------------------------------------------------------------------------------------------------
// Wiring

function bindNumber(id, apply, commit) {
  const input = $(id);
  // Each number as it's typed applies; a half-typed one ("-", "3.") waits, and is only marked if it's left that way.
  input.addEventListener('input', () => {
    const lm = selectedLandmark();
    const value = input.valueAsNumber;
    if (!lm || !Number.isFinite(value)) return;
    input.classList.remove('invalid');
    apply(lm, value);
    changed();
  });
  input.addEventListener('change', () => {
    const lm = selectedLandmark();
    if (!lm) return;
    if (!Number.isFinite(input.valueAsNumber)) {
      input.classList.add('invalid');
      return;
    }
    if (commit) commit(lm);
    // The field keeps its text while it has focus; the committed value shows once it's let go.
    requestAnimationFrame(() => {
      if (document.activeElement !== input) fillInspector();
    });
  });
}

function setMode(mode) {
  for (const [id, on] of [['mode-move', mode === 'move'], ['mode-turn', mode === 'turn']]) {
    $(id).classList.toggle('on', on);
    $(id).setAttribute('aria-pressed', String(on));
  }
  preview?.setMode(mode);
}

function wire() {
  $('save').addEventListener('click', save);
  $('revert').addEventListener('click', revert);
  $('add').addEventListener('click', openAdd);
  $('upload').addEventListener('click', () => {
    uploadThenAdd = false;
    $('file').click();
  });
  $('add-upload').addEventListener('click', () => {
    uploadThenAdd = true;
    $('add-dialog').close();
    $('file').click();
  });
  $('file').addEventListener('change', () => {
    const file = $('file').files[0];
    $('file').value = '';
    if (file) uploadFile(file, uploadThenAdd);
  });

  $('search').addEventListener('input', () => {
    clearTimeout(searchTimer);
    searchTimer = setTimeout(runSearch, SEARCH_DELAY_MS);
  });
  $('search').addEventListener('keydown', (e) => {
    if (e.key === 'Enter') {
      e.preventDefault();
      $('results').querySelector('button')?.click();
    } else if (e.key === 'Escape') clearSearch();
    else if (e.key === 'ArrowDown') {
      e.preventDefault();
      $('results').querySelector('button')?.focus();
    }
  });
  $('results').addEventListener('keydown', (e) => {
    const buttons = [...$('results').querySelectorAll('button')];
    const i = buttons.indexOf(document.activeElement);
    if (e.key === 'ArrowDown') {
      e.preventDefault();
      buttons[Math.min(i + 1, buttons.length - 1)]?.focus();
    } else if (e.key === 'ArrowUp') {
      e.preventDefault();
      (i <= 0 ? $('search') : buttons[i - 1]).focus();
    } else if (e.key === 'Escape') {
      clearSearch();
      $('search').focus();
    }
  });

  $('f-name').addEventListener('input', () => {
    const lm = selectedLandmark();
    if (!lm) return;
    const list = current();
    const followsName = lm.id === uniqueId(slugify(lm.name ?? ''), list, lm);
    lm.name = $('f-name').value;
    if (followsName) {
      lm.id = uniqueId(slugify(lm.name), list, lm);
      $('f-id').value = lm.id;
      writeHash();
    }
    changed();
  });
  $('f-id').addEventListener('input', () => {
    const lm = selectedLandmark();
    if (!lm) return;
    lm.id = $('f-id').value.trim();
    writeHash();
    changed();
  });
  $('f-model').addEventListener('change', () => {
    const lm = selectedLandmark();
    if (!lm) return;
    lm.model = `models/${$('f-model').value}`;
    lm.scale = scaleFor(lm.heightM, factsOf(lm));
    changed();
    fillInspector();
  });
  bindNumber('f-height', (lm, v) => {
    lm.heightM = v;
    lm.scale = scaleFor(v, factsOf(lm));
  });
  const axis = (k) => (lm, v) => {
    const p = [...positionOf(lm)];
    p[k] = v;
    lm.position = p;
  };
  bindNumber('f-x', axis(0));
  bindNumber('f-y', axis(1));
  bindNumber('f-z', axis(2));
  bindNumber(
    'f-yaw',
    (lm, v) => {
      lm.yawDeg = v;
    },
    (lm) => {
      lm.yawDeg = round(normalizeYaw(Number(lm.yawDeg) || 0), 1);
      changed();
    },
  );

  $('mode-move').addEventListener('click', () => setMode('move'));
  $('mode-turn').addEventListener('click', () => setMode('turn'));
  $('snap').addEventListener('change', () => preview?.setSnap($('snap').checked));
  $('show-windows').addEventListener('change', () => preview?.showWindows($('show-windows').checked));
  $('view-overview').addEventListener('click', () => preview?.view('overview'));
  $('view-eyes').addEventListener('click', () => preview?.view('eyes'));
  $('view-frame').addEventListener('click', () => preview?.frame());

  window.addEventListener('keydown', (e) => {
    if ((e.metaKey || e.ctrlKey) && e.key.toLowerCase() === 's') {
      e.preventDefault();
      save();
      return;
    }
    if (e.metaKey || e.ctrlKey || e.altKey || e.target.closest?.('input, select, textarea, dialog')) return;
    const key = e.key.toLowerCase();
    if (key === 'w') setMode('move');
    else if (key === 'e') setMode('turn');
    else if (key === 'f') preview?.frame();
  });
  window.addEventListener('beforeunload', (e) => {
    if (!isDirty()) return;
    e.preventDefault();
    e.returnValue = '';
  });

  // A .glb dropped anywhere on the page goes into the app's models.
  window.addEventListener('dragover', (e) => {
    if (![...(e.dataTransfer?.types ?? [])].includes('Files')) return;
    e.preventDefault();
    document.body.classList.add('dropping');
  });
  window.addEventListener('dragleave', (e) => {
    if (!e.relatedTarget) document.body.classList.remove('dropping');
  });
  window.addEventListener('drop', (e) => {
    e.preventDefault();
    document.body.classList.remove('dropping');
    const files = [...(e.dataTransfer?.files ?? [])];
    const file = files.find((f) => /\.glb$/i.test(f.name));
    if (file) uploadFile(file, false);
    else if (files.length) flash('Only .glb files can be dropped here.', 'error');
  });
}

init();
