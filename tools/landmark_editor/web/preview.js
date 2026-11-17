// The landmark editor's 3D preview (D37): the landmarks Stage's floor frame, where GlobeHop places each landmark.
// The Stage's origin is on the floor under you when it opens, with +y up, -z ahead and +x right, in meters. That is
// three.js's own frame, so positions and yaws (about +y, counterclockwise seen from above) carry over unchanged.

import * as THREE from 'three';
import { OrbitControls } from 'three/addons/controls/OrbitControls.js';
import { TransformControls } from 'three/addons/controls/TransformControls.js';
import { GLTFLoader } from 'three/addons/loaders/GLTFLoader.js';
import { DRACOLoader } from 'three/addons/loaders/DRACOLoader.js';
import { KTX2Loader } from 'three/addons/loaders/KTX2Loader.js';
import { MeshoptDecoder } from 'three/addons/libs/meshopt_decoder.module.js';
import { RoomEnvironment } from 'three/addons/environments/RoomEnvironment.js';
import { CSS2DRenderer, CSS2DObject } from 'three/addons/renderers/CSS2DRenderer.js';

const LIBS = 'https://cdn.jsdelivr.net/npm/three@0.160.0/examples/jsm/libs/';
const COLOR = {
  background: 0x101216,
  floor: 0x15171c,
  grid: 0x4a505c,
  gridFine: 0x30343c,
  accent: 0x5a98f2,
  indigo: 0x1d3e8e,
  person: 0x9aa3b8,
  missing: 0xff7a7a,
};
const PERSON_HEIGHT_M = 1.7;
const EYE_HEIGHT_M = 1.6;
// Roughly where the app opens (D41): the globe's 1.42 m volume, its center 1.75 m ahead just under eye height, with the
// search dock and the controls column in front of it. Windows draw over the Stage, so a landmark behind it is hidden.
const WINDOWS = { center: [0, 1.54, -1.75], size: [1.42, 1.42, 1.42] };
const SNAP_M = 0.05;
const SNAP_DEG = 5;
const LABEL_GAP_M = 0.12;
const FLOOR_M = 640;
const FAR_M = 5000;
const EYES_HIDE_M = 0.45;
// The overview looks from behind your right shoulder, about 31° down at the floor ahead; "your eyes" looks ahead
// from them.
const OVERVIEW = new THREE.Vector3(3.0, 3.2, 4.4).normalize();
const EYES_TARGET = [0, 1.25, -3];
const VIEW_FOV = 40;
const EYES_FOV = 75; // closer to a headset's field of view than VIEW_FOV
const FRAME_MARGIN = 1.04;
const UP = new THREE.Vector3(0, 1, 0);
const FRONT = new THREE.Vector3(0, 0, 1);
const EYE = new THREE.Vector3(0, EYE_HEIGHT_M, 0);

const modelFile = (model) => String(model ?? '').replace(/^models\//, '');
const positionOf = (lm) => (Array.isArray(lm.position) && lm.position.length === 3 ? lm.position.map(Number) : [0, 0, 0]);
const heightText = (h) => (Number.isFinite(Number(h)) ? `${Number(h).toFixed(Number(h) >= 10 ? 0 : 1)} m` : '');

/**
 * Builds the preview in [host]. [source] gives the shown destination's landmarks (`landmarks()`), the selected index
 * (`selected()`) and a landmark's model facts (`facts(landmark)`), and hears `onSelect(index)`, `onMove(landmark,
 * {position} | {yawDeg})` while a gizmo drags and `onMoveEnd()` after it.
 */
export function createPreview(host, source) {
  const renderer = new THREE.WebGLRenderer({ antialias: true });
  renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2));
  renderer.toneMapping = THREE.ACESFilmicToneMapping;
  host.prepend(renderer.domElement);

  const labels = new CSS2DRenderer();
  labels.domElement.className = 'labels';
  renderer.domElement.after(labels.domElement);

  const scene = new THREE.Scene();
  scene.background = new THREE.Color(COLOR.background);
  const pmrem = new THREE.PMREMGenerator(renderer);
  scene.environment = pmrem.fromScene(new RoomEnvironment(renderer), 0.04).texture;
  scene.add(new THREE.HemisphereLight(0xffffff, 0x30343c, 0.8));
  const sun = new THREE.DirectionalLight(0xffffff, 1.4);
  sun.position.set(4, 8, 3);
  scene.add(sun);

  // The floor: a 1 m grid near you, a 10 m one out to the farthest a landmark may stand. Helpers keep their exact
  // colors (toneMapped = false); only the models are tone-mapped.
  const floor = new THREE.Mesh(new THREE.PlaneGeometry(FLOOR_M, FLOOR_M), new THREE.MeshBasicMaterial({ color: COLOR.floor, toneMapped: false }));
  floor.rotation.x = -Math.PI / 2;
  floor.position.y = -0.002;
  const fine = new THREE.GridHelper(30, 30, COLOR.grid, COLOR.gridFine);
  const coarse = new THREE.GridHelper(FLOOR_M, FLOOR_M / 10, COLOR.grid, COLOR.grid);
  coarse.position.y = -0.001;
  coarse.material.transparent = true;
  coarse.material.opacity = 0.45;
  fine.material.toneMapped = false;
  coarse.material.toneMapped = false;
  scene.add(floor, fine, coarse);

  // You, at the origin, facing -z.
  const person = new THREE.Group();
  const body = new THREE.Mesh(
    new THREE.CapsuleGeometry(0.2, PERSON_HEIGHT_M - 0.4, 6, 18),
    new THREE.MeshStandardMaterial({ color: COLOR.person, roughness: 0.7 }),
  );
  body.position.y = PERSON_HEIGHT_M / 2;
  const visor = new THREE.Mesh(
    new THREE.BoxGeometry(0.26, 0.09, 0.12),
    new THREE.MeshStandardMaterial({ color: 0x0b0d12, emissive: COLOR.indigo, emissiveIntensity: 0.8, roughness: 0.3 }),
  );
  visor.position.set(0, EYE_HEIGHT_M, -0.15);
  const ahead = new THREE.ArrowHelper(new THREE.Vector3(0, 0, -1), new THREE.Vector3(0, 0.01, -0.3), 1.0, COLOR.accent, 0.22, 0.14);
  person.add(body, visor, ahead);
  const you = label('You · 1.7 m');
  you.position.set(0, PERSON_HEIGHT_M + LABEL_GAP_M, 0);
  const aheadLabel = label('ahead (−z)', 'quiet');
  aheadLabel.position.set(0, 0.02, -1.42);
  aheadLabel.center.set(0.5, 0.5);
  scene.add(person, you, aheadLabel);

  // Where World Hop's globe opens, roughly (D41).
  const windows = new THREE.Group();
  const windowBox = new THREE.BoxGeometry(...WINDOWS.size);
  windows.add(
    new THREE.Mesh(windowBox, new THREE.MeshBasicMaterial({ color: COLOR.accent, transparent: true, opacity: 0.08, depthWrite: false, toneMapped: false })),
    new THREE.LineSegments(
      new THREE.EdgesGeometry(windowBox),
      new THREE.LineBasicMaterial({ color: COLOR.accent, transparent: true, opacity: 0.45, toneMapped: false }),
    ),
  );
  windows.position.set(...WINDOWS.center);
  const windowsLabel = label("World Hop's globe, about here", 'quiet');
  windowsLabel.position.set(WINDOWS.center[0], WINDOWS.center[1] + WINDOWS.size[1] / 2 + 0.08, WINDOWS.center[2]);
  scene.add(windows, windowsLabel);

  const camera = new THREE.PerspectiveCamera(VIEW_FOV, 1, 0.02, FAR_M);
  const orbit = new OrbitControls(camera, renderer.domElement);
  orbit.maxPolarAngle = Math.PI * 0.495;
  orbit.addEventListener('change', render);

  // The landmarks: one group per landmark (its base at its position, turned and scaled), its model inside.
  const loader = new GLTFLoader();
  loader.setDRACOLoader(new DRACOLoader().setDecoderPath(`${LIBS}draco/gltf/`));
  loader.setKTX2Loader(new KTX2Loader().setTranscoderPath(`${LIBS}basis/`).detectSupport(renderer));
  loader.setMeshoptDecoder(MeshoptDecoder);
  const templates = new Map();
  const groups = new Map();
  const placeholderGeometry = new THREE.EdgesGeometry(new THREE.BoxGeometry(1, 1, 1).translate(0, 0.5, 0));
  const loadingMaterial = new THREE.LineBasicMaterial({ color: COLOR.accent, transparent: true, opacity: 0.6, toneMapped: false });
  const missingMaterial = new THREE.LineBasicMaterial({ color: COLOR.missing, toneMapped: false });
  const selection = new THREE.BoxHelper(undefined, COLOR.accent);
  selection.material.toneMapped = false;
  selection.material.depthTest = false;
  selection.material.transparent = true;
  selection.material.opacity = 0.7;
  selection.renderOrder = 10;
  selection.visible = false;
  scene.add(selection);

  let snap = true;
  const transform = new TransformControls(camera, renderer.domElement);
  transform.size = 0.85;
  transform.setSpace('world');
  transform.addEventListener('change', render);
  transform.addEventListener('dragging-changed', (event) => {
    orbit.enabled = !event.value;
    if (!event.value) source.onMoveEnd?.();
  });
  transform.addEventListener('objectChange', () => {
    const group = transform.object;
    if (!group) return;
    const landmark = group.userData.landmark;
    if (transform.getMode() === 'translate') {
      const step = (v) => (snap ? Math.round(v / SNAP_M) * SNAP_M : v);
      source.onMove(landmark, { position: [step(group.position.x), positionOf(landmark)[1], step(group.position.z)] });
    } else {
      const facing = FRONT.clone().applyQuaternion(group.quaternion);
      const yaw = THREE.MathUtils.radToDeg(Math.atan2(facing.x, facing.z));
      source.onMove(landmark, { yawDeg: snap ? Math.round(yaw / SNAP_DEG) * SNAP_DEG : yaw });
    }
    place(group);
  });
  scene.add(transform);

  function label(text, kind = '') {
    const element = document.createElement('div');
    element.className = `label3d ${kind}`.trim();
    element.textContent = text;
    const object = new CSS2DObject(element);
    object.center.set(0.5, 1);
    return object;
  }

  function loadTemplate(file) {
    if (!templates.has(file)) {
      templates.set(file, loader.loadAsync(`/models/${encodeURIComponent(file)}`).then((gltf) => gltf.scene));
    }
    return templates.get(file);
  }

  function createGroup(landmark) {
    const group = new THREE.Group();
    const placeholder = new THREE.LineSegments(placeholderGeometry, loadingMaterial);
    group.userData = { landmark, model: landmark.model, placeholder, tag: label('') };
    group.add(placeholder);
    scene.add(group, group.userData.tag);
    const file = modelFile(landmark.model);
    loadTemplate(file).then(
      (template) => {
        if (groups.get(landmark) !== group) return;
        group.remove(placeholder);
        group.userData.placeholder = null;
        group.add(template.clone(true));
        place(group);
        render();
      },
      (error) => {
        console.warn(`${file} didn't load`, error);
        if (groups.get(landmark) !== group) return;
        placeholder.material = missingMaterial;
        group.userData.tag.element.classList.add('failed');
        render();
      },
    );
    return group;
  }

  function dropGroup(landmark) {
    const group = groups.get(landmark);
    if (!group) return;
    if (transform.object === group) transform.detach();
    scene.remove(group, group.userData.tag);
    groups.delete(landmark);
  }

  function place(group) {
    const { landmark, placeholder, tag } = group.userData;
    const [x, y, z] = positionOf(landmark);
    const scale = Number(landmark.scale) > 0 ? Number(landmark.scale) : 1;
    group.position.set(x, y, z);
    group.quaternion.setFromAxisAngle(UP, THREE.MathUtils.degToRad(Number(landmark.yawDeg) || 0));
    group.scale.setScalar(scale);
    const facts = source.facts(landmark);
    const bounds = facts?.bounds;
    if (placeholder) {
      if (bounds) {
        const [lo, hi] = [bounds.min, bounds.max];
        placeholder.position.set((lo[0] + hi[0]) / 2, lo[1], (lo[2] + hi[2]) / 2);
        placeholder.scale.set(Math.max(hi[0] - lo[0], 1e-4), Math.max(hi[1] - lo[1], 1e-4), Math.max(hi[2] - lo[2], 1e-4));
      } else {
        const height = Number(landmark.heightM) || 1;
        placeholder.position.set(0, 0, 0);
        placeholder.scale.set(0.6 / scale, height / scale, 0.6 / scale);
      }
    }
    const top = bounds ? bounds.max[1] * scale : Number(landmark.heightM) || 1;
    tag.position.set(x, y + top + LABEL_GAP_M, z);
    const name = (typeof landmark.name === 'string' && landmark.name.trim()) || 'Unnamed';
    tag.element.textContent = `${name} · ${heightText(landmark.heightM)}`;
  }

  /** Brings the scene in line with source: the shown landmarks, their transforms and the selected one. */
  function refresh() {
    const list = source.landmarks();
    const wanted = new Set(list);
    for (const landmark of [...groups.keys()]) if (!wanted.has(landmark)) dropGroup(landmark);
    for (const landmark of list) {
      let group = groups.get(landmark);
      if (group && group.userData.model !== landmark.model) {
        dropGroup(landmark);
        group = null;
      }
      if (!group) {
        group = createGroup(landmark);
        groups.set(landmark, group);
      }
      place(group);
    }
    const chosen = list[source.selected()];
    for (const [landmark, group] of groups) group.userData.tag.element.classList.toggle('selected', landmark === chosen);
    const group = chosen ? groups.get(chosen) : null;
    if (group && transform.object !== group) transform.attach(group);
    if (!group && transform.object) transform.detach();
    render();
  }

  // A click that isn't a drag picks the landmark under it, or none.
  const raycaster = new THREE.Raycaster();
  raycaster.params.Line.threshold = 0.02;
  const pointer = new THREE.Vector2();
  let down = null;
  renderer.domElement.addEventListener('pointerdown', (e) => {
    down = { x: e.clientX, y: e.clientY };
  });
  renderer.domElement.addEventListener('pointerup', (e) => {
    if (!down) return;
    const moved = Math.hypot(e.clientX - down.x, e.clientY - down.y);
    down = null;
    if (moved > 4 || transform.dragging || transform.axis) return;
    const rect = renderer.domElement.getBoundingClientRect();
    pointer.set(((e.clientX - rect.left) / rect.width) * 2 - 1, -((e.clientY - rect.top) / rect.height) * 2 + 1);
    raycaster.setFromCamera(pointer, camera);
    let object = raycaster.intersectObjects([...groups.values()], true)[0]?.object;
    while (object && !object.userData?.landmark) object = object.parent;
    source.onSelect(object ? source.landmarks().indexOf(object.userData.landmark) : -1);
  });

  function shownBox() {
    const box = new THREE.Box3();
    for (const group of groups.values()) box.expandByObject(group);
    return box;
  }

  /** Looks at [box] along [direction] (from it toward the camera), from just far enough to see all of it. */
  function frameBox(box, direction) {
    camera.fov = VIEW_FOV;
    const sphere = box.getBoundingSphere(new THREE.Sphere());
    const halfV = THREE.MathUtils.degToRad(camera.fov / 2);
    const half = Math.min(halfV, Math.atan(Math.tan(halfV) * camera.aspect));
    const distance = Math.max((sphere.radius / Math.sin(half)) * FRAME_MARGIN, 0.5);
    orbit.target.copy(sphere.center);
    camera.position.copy(sphere.center).addScaledVector(direction, distance);
    camera.near = Math.max(0.02, distance / 2000);
    camera.far = Math.max(FAR_M, distance * 10);
    camera.updateProjectionMatrix();
    orbit.update();
    render();
  }

  /** You, the windows (when shown) and the landmarks, from the overview's angle. */
  function overview() {
    const box = shownBox().expandByObject(person);
    if (windows.visible) box.expandByObject(windows);
    frameBox(box, OVERVIEW);
  }

  /** The landmarks and you, from where the camera looks now. */
  function frame() {
    const box = shownBox();
    if (box.isEmpty()) return overview();
    const direction = camera.position.clone().sub(orbit.target);
    frameBox(box.expandByObject(person), direction.lengthSq() < 1e-6 ? OVERVIEW : direction.normalize());
  }

  function view(name) {
    if (name !== 'eyes') return overview();
    camera.fov = EYES_FOV;
    camera.near = 0.02;
    camera.far = FAR_M;
    camera.updateProjectionMatrix();
    camera.position.copy(EYE);
    orbit.target.set(...EYES_TARGET);
    orbit.update();
    render();
  }

  let queued = false;
  function render() {
    if (queued) return;
    queued = true;
    requestAnimationFrame(draw);
  }

  function draw() {
    queued = false;
    person.visible = camera.position.distanceTo(EYE) > EYES_HIDE_M;
    you.visible = person.visible;
    selection.visible = Boolean(transform.object);
    if (transform.object) selection.setFromObject(transform.object);
    renderer.render(scene, camera);
    labels.render(scene, camera);
  }

  function resize() {
    const width = host.clientWidth;
    const height = host.clientHeight;
    if (!width || !height) return;
    renderer.setSize(width, height, false);
    labels.setSize(width, height);
    camera.aspect = width / height;
    camera.updateProjectionMatrix();
    render();
  }

  new ResizeObserver(resize).observe(host);
  resize();
  overview();

  return {
    refresh,
    view,
    frame,
    fit: overview,
    setMode(mode) {
      const turn = mode === 'turn';
      transform.setMode(turn ? 'rotate' : 'translate');
      transform.showX = !turn;
      transform.showY = turn;
      transform.showZ = !turn;
      render();
    },
    setSnap(on) {
      snap = on;
    },
    showWindows(on) {
      windows.visible = on;
      windowsLabel.visible = on;
      render();
    },
    /** Drops [file]'s loaded model, after an upload replaced it. */
    forget(file) {
      templates.delete(file);
      for (const landmark of [...groups.keys()]) if (modelFile(landmark.model) === file) dropGroup(landmark);
      refresh();
    },
  };
}
