// The shelf's pictures (D43): each landmark model drawn three-quarters on from the front right, lit like the editor's
// preview (RoomEnvironment) with a soft contact shadow, on a transparent background, then sent to the editor (PUT
// /api/thumbs/<model>.png), which stamps it with the model's hash. landmark_editor.py thumbs opens this page in
// headless Chrome with ?models=A.glb,B.glb&w=…&h=… and waits for POST /api/thumbs-finished.

import * as THREE from 'three';
import { GLTFLoader } from 'three/addons/loaders/GLTFLoader.js';
import { DRACOLoader } from 'three/addons/loaders/DRACOLoader.js';
import { KTX2Loader } from 'three/addons/loaders/KTX2Loader.js';
import { MeshoptDecoder } from 'three/addons/libs/meshopt_decoder.module.js';
import { RoomEnvironment } from 'three/addons/environments/RoomEnvironment.js';

const LIBS = 'https://cdn.jsdelivr.net/npm/three@0.160.0/examples/jsm/libs/';
const params = new URLSearchParams(location.search);
const MODELS = (params.get('models') ?? '').split(',').filter(Boolean);
const W = Number(params.get('w') ?? 264);
const H = Number(params.get('h') ?? 176);
const SUPERSAMPLE = 2; // drawn at twice the size, then halved, for smooth edges
const FOV_DEG = 24;
const AZIMUTH_DEG = 32; // from the model's front (+z) toward its right (+x)
const ELEVATION_DEG = 12;
const MARGIN = 1.06; // the model fills 1 / MARGIN of the picture's width or height
const MAX_FIT_POINTS = 200000; // vertices the fit projects; a heavier model is sampled
const FIT_PASSES = 6;
const SHADOW_OPACITY = 0.34;
const SHADOW_MAP = 2048;
const SUN = new THREE.Vector3(-0.8, 2.4, 1.4); // above, in front and to the left, so the shadow falls behind right
const ENV_BLUR = 0.04;
const EXPOSURE = 1.05;

const log = (text) => {
  document.getElementById('log').textContent += `${text}\n`;
};

const renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true, preserveDrawingBuffer: true });
renderer.setPixelRatio(1);
renderer.setSize(W * SUPERSAMPLE, H * SUPERSAMPLE);
renderer.setClearColor(0x000000, 0);
renderer.toneMapping = THREE.ACESFilmicToneMapping;
renderer.toneMappingExposure = EXPOSURE;
renderer.shadowMap.enabled = true;
renderer.shadowMap.type = THREE.PCFSoftShadowMap;
document.body.append(renderer.domElement);

const scene = new THREE.Scene();
scene.environment = new THREE.PMREMGenerator(renderer).fromScene(new RoomEnvironment(), ENV_BLUR).texture;
const sun = new THREE.DirectionalLight(0xffffff, 1.4);
sun.castShadow = true;
sun.shadow.mapSize.set(SHADOW_MAP, SHADOW_MAP);
sun.shadow.radius = 6;
scene.add(sun, sun.target);
const ground = new THREE.Mesh(new THREE.PlaneGeometry(6, 6), new THREE.ShadowMaterial({ opacity: SHADOW_OPACITY }));
ground.rotation.x = -Math.PI / 2;
ground.receiveShadow = true;
scene.add(ground);

const camera = new THREE.PerspectiveCamera(FOV_DEG, W / H, 0.01, 100);
const loader = new GLTFLoader();
loader.setDRACOLoader(new DRACOLoader().setDecoderPath(`${LIBS}draco/gltf/`));
loader.setKTX2Loader(new KTX2Loader().setTranscoderPath(`${LIBS}basis/`).detectSupport(renderer));
loader.setMeshoptDecoder(MeshoptDecoder);

const out = document.createElement('canvas');
out.width = W;
out.height = H;
const context = out.getContext('2d');
context.imageSmoothingQuality = 'high';

const direction = new THREE.Vector3().setFromSphericalCoords(
  1,
  THREE.MathUtils.degToRad(90 - ELEVATION_DEG),
  THREE.MathUtils.degToRad(AZIMUTH_DEG),
);

/** [object]'s vertices in world space, at most MAX_FIT_POINTS of them (evenly sampled), as one flat array. */
function worldPoints(object) {
  const meshes = [];
  let total = 0;
  object.traverse((o) => {
    if (o.isMesh && o.geometry?.attributes?.position) {
      meshes.push(o);
      total += o.geometry.attributes.position.count;
    }
  });
  const stride = Math.max(1, Math.ceil(total / MAX_FIT_POINTS));
  const points = [];
  const v = new THREE.Vector3();
  for (const mesh of meshes) {
    const position = mesh.geometry.attributes.position;
    for (let i = 0; i < position.count; i += stride) {
      v.fromBufferAttribute(position, i).applyMatrix4(mesh.matrixWorld);
      points.push(v.x, v.y, v.z);
    }
  }
  return points;
}

/**
 * Points the camera at [box] from [direction], as close as fits [points] (the model's own vertices, so a low, wide
 * model isn't framed by its bounding box's empty corners) in the picture with MARGIN.
 */
function fit(box, points) {
  const target = box.getCenter(new THREE.Vector3());
  const p = new THREE.Vector3();
  let distance = box.getSize(new THREE.Vector3()).length() * 2;
  const right = new THREE.Vector3();
  const up = new THREE.Vector3();
  for (let pass = 0; pass < FIT_PASSES; pass++) {
    camera.position.copy(target).addScaledVector(direction, distance);
    camera.lookAt(target);
    camera.updateMatrixWorld();
    let minX = Infinity, maxX = -Infinity, minY = Infinity, maxY = -Infinity;
    for (let i = 0; i < points.length; i += 3) {
      p.set(points[i], points[i + 1], points[i + 2]).project(camera);
      minX = Math.min(minX, p.x); maxX = Math.max(maxX, p.x);
      minY = Math.min(minY, p.y); maxY = Math.max(maxY, p.y);
    }
    // Centre the corners in the picture, then step in or out so the larger span fills 2 / MARGIN.
    const halfHeight = Math.tan(THREE.MathUtils.degToRad(FOV_DEG / 2)) * distance;
    right.setFromMatrixColumn(camera.matrixWorld, 0);
    up.setFromMatrixColumn(camera.matrixWorld, 1);
    target.addScaledVector(right, ((minX + maxX) / 2) * halfHeight * camera.aspect);
    target.addScaledVector(up, ((minY + maxY) / 2) * halfHeight);
    distance *= (Math.max(maxX - minX, maxY - minY) / 2) * MARGIN;
  }
  camera.position.copy(target).addScaledVector(direction, distance);
  camera.lookAt(target);
}

function dispose(object) {
  object.traverse((o) => {
    if (!o.isMesh) return;
    o.geometry?.dispose();
    for (const material of [o.material].flat()) {
      for (const value of Object.values(material)) if (value?.isTexture) value.dispose();
      material.dispose();
    }
  });
}

async function draw(name) {
  const gltf = await loader.loadAsync(`/models/${encodeURIComponent(name)}`);
  const model = gltf.scene;
  model.traverse((o) => {
    if (o.isMesh) o.castShadow = true;
  });
  // Its base centre at the origin and its largest side 1, so the light and its shadow fit every model.
  const raw = new THREE.Box3().setFromObject(model);
  const size = raw.getSize(new THREE.Vector3());
  const centre = raw.getCenter(new THREE.Vector3());
  model.position.set(-centre.x, -raw.min.y, -centre.z);
  const holder = new THREE.Group();
  holder.add(model);
  holder.scale.setScalar(1 / Math.max(size.x, size.y, size.z, 1e-6));
  scene.add(holder);
  holder.updateMatrixWorld(true);
  const box = new THREE.Box3().setFromObject(holder);
  sun.position.copy(SUN);
  sun.target.position.set(0, box.max.y / 2, 0);
  Object.assign(sun.shadow.camera, { left: -1.5, right: 1.5, top: 1.5, bottom: -1.5, near: 0.1, far: 8 });
  sun.shadow.camera.updateProjectionMatrix();
  fit(box, worldPoints(holder));
  renderer.render(scene, camera);
  context.clearRect(0, 0, W, H);
  context.drawImage(renderer.domElement, 0, 0, W, H);
  const png = await new Promise((resolve) => out.toBlob(resolve, 'image/png'));
  scene.remove(holder);
  dispose(holder);
  const thumb = name.replace(/\.glb$/i, '.png');
  const response = await fetch(`/api/thumbs/${encodeURIComponent(thumb)}`, { method: 'PUT', body: png });
  if (!response.ok) throw new Error(`${response.status} ${await response.text()}`);
}

const failed = [];
for (const name of MODELS) {
  try {
    await draw(name);
    log(`drew ${name}`);
  } catch (e) {
    failed.push(name);
    log(`failed ${name}: ${e}`);
  }
}
await fetch('/api/thumbs-finished', { method: 'POST', body: JSON.stringify({ failed }) });
document.title = 'done';
