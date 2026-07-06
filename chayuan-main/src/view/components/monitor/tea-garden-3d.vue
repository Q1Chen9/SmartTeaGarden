<template>
  <div class="tea3d-wrapper" :class="{ raining: isRaining }">
    <div ref="canvasContainer" class="canvas-container"></div>
    <!-- 增强可视化：下雨时的屏幕雨幕覆盖层 -->
    <div v-if="isRaining" class="rain-overlay"></div>
    <div class="hud">
      <div class="legend">
        <span class="dot bush"></span> 茶丛
        <span class="dot sensor"></span> 传感器
        <span class="dot path"></span> 巡检路径
        <span class="dot water"></span> 喷灌
      </div>
      <div class="status">
        <div class="status-item">
          <span class="status-label">环境质量:</span>
          <span class="status-value good">优良</span>
        </div>
        <div class="status-item">
          <span class="status-label">温度:</span>
          <span class="status-value">{{ temperature }}°C</span>
        </div>
        <div v-if="isRaining" class="status-item">
          <span class="status-label">降雨强度:</span>
          <span class="status-value rain-intensity">中雨</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, onBeforeUnmount, ref, watch, computed } from 'vue'
import * as THREE from 'three'
import { OrbitControls } from 'three/examples/jsm/controls/OrbitControls.js'
import { EffectComposer } from 'three/examples/jsm/postprocessing/EffectComposer.js'
import { RenderPass } from 'three/examples/jsm/postprocessing/RenderPass.js'
import { UnrealBloomPass } from 'three/examples/jsm/postprocessing/UnrealBloomPass.js'
import { BokehPass } from 'three/examples/jsm/postprocessing/BokehPass.js'

const props = defineProps({
  isRaining: { type: Boolean, default: false }
})

const canvasContainer = ref(null)
const temperature = ref('22.5')
let renderer, scene, camera, controls, animationId
let particles, waterDroplets, butterflyGroup, ambientLight, sunLight
let composer, bloomPass, bokehPass
let grassInstances, mistParticles, ripples = []

// 创建地面法线贴图纹理
function createGroundTexture() {
  const canvas = document.createElement('canvas')
  canvas.width = canvas.height = 512
  const ctx = canvas.getContext('2d')
  
  // 基础土壤色
  const gradient = ctx.createRadialGradient(256, 256, 0, 256, 256, 256)
  gradient.addColorStop(0, '#8db36b')
  gradient.addColorStop(0.6, '#7ba05a')
  gradient.addColorStop(1, '#6a8f4a')
  ctx.fillStyle = gradient
  ctx.fillRect(0, 0, 512, 512)
  
  // 添加土壤颗粒细节
  for (let i = 0; i < 300; i++) {
    const x = Math.random() * 512
    const y = Math.random() * 512
    const size = Math.random() * 3 + 1
    ctx.fillStyle = `rgba(${100 + Math.random() * 50}, ${120 + Math.random() * 40}, ${80 + Math.random() * 30}, 0.3)`
    ctx.beginPath()
    ctx.arc(x, y, size, 0, Math.PI * 2)
    ctx.fill()
  }
  
  const texture = new THREE.CanvasTexture(canvas)
  texture.wrapS = texture.wrapT = THREE.RepeatWrapping
  texture.repeat.set(4, 4)
  return texture
}

// 创建法线贴图
function createNormalMap() {
  const canvas = document.createElement('canvas')
  canvas.width = canvas.height = 256
  const ctx = canvas.getContext('2d')
  
  // 生成法线贴图数据
  ctx.fillStyle = '#8080ff' // 默认法线向上
  ctx.fillRect(0, 0, 256, 256)
  
  for (let i = 0; i < 100; i++) {
    const x = Math.random() * 256
    const y = Math.random() * 256
    const size = Math.random() * 8 + 2
    const gradient = ctx.createRadialGradient(x, y, 0, x, y, size)
    gradient.addColorStop(0, '#9090ff')
    gradient.addColorStop(1, '#7070ff')
    ctx.fillStyle = gradient
    ctx.beginPath()
    ctx.arc(x, y, size, 0, Math.PI * 2)
    ctx.fill()
  }
  
  const texture = new THREE.CanvasTexture(canvas)
  texture.wrapS = texture.wrapT = THREE.RepeatWrapping
  texture.repeat.set(2, 2)
  return texture
}

// 创建实例化草丛
function createInstancedGrass(terraceSteps = null) {
  const grassGeometry = new THREE.PlaneGeometry(0.08, 0.3)
  const grassMaterial = new THREE.MeshLambertMaterial({
    color: new THREE.Color(0.2, 0.6, 0.3),
    transparent: true,
    opacity: 0.8,
    side: THREE.DoubleSide,
    alphaTest: 0.1
  })
  
  const grassCount = 2500
  const grassMesh = new THREE.InstancedMesh(grassGeometry, grassMaterial, grassCount)
  
  const matrix = new THREE.Matrix4()
  const rand = (min, max) => Math.random() * (max - min) + min
  let grassIndex = 0

  const pathPoints = [[-12, -8], [-6, -8], [0, -6], [8, -4], [10, 0], [6, 4], [0, 7], [-8, 8], [-12, 4]]
  const tooCloseToPath = (x, z) => {
    for (const [px, pz] of pathPoints) {
      if (Math.hypot(x - px, z - pz) < 1.5) return true
    }
    return false
  }
  
  if (terraceSteps && terraceSteps.length > 0) {
    // 分层聚簇分布：每层若干个簇，簇内高密度，层与层密度略不同
    terraceSteps.forEach((step, layerIdx) => {
      const clusters = 3 + Math.floor(Math.random() * 3) // 3-5 个簇
      const perLayer = Math.floor(grassCount / terraceSteps.length)
      const perCluster = Math.max(1, Math.floor(perLayer / clusters))
      const baseY = step.height + 0.12
      const layerDensityScale = 0.9 + (layerIdx / terraceSteps.length) * 0.3 // 近处稍稠
      
      for (let c = 0; c < clusters; c++) {
        const cx = rand(-(step.width - 2) / 2, (step.width - 2) / 2)
        const cz = step.z + rand(-(step.depth - 0.6) / 2, (step.depth - 0.6) / 2)
        const spreadX = rand(0.6, 1.2)
        const spreadZ = rand(0.3, 0.8)
        const countThisCluster = Math.floor(perCluster * layerDensityScale * rand(0.8, 1.2))
        
        for (let i = 0; i < countThisCluster && grassIndex < grassCount; i++) {
          // 高斯散布
          const x = cx + (Math.random() * 2 - 1) * (Math.random() * spreadX)
          const z = cz + (Math.random() * 2 - 1) * (Math.random() * spreadZ)
          if (Math.abs(x) > (step.width - 1.5) / 2) continue
          if (Math.abs(z - step.z) > (step.depth - 0.4) / 2) continue
          if (tooCloseToPath(x, z)) continue
          const y = baseY + Math.sin(x * 0.4 + z * 0.35) * 0.02 + Math.random() * 0.02
          const s = 0.75 + Math.random() * 0.5
          const ry = Math.random() * Math.PI * 2
          matrix.compose(
            new THREE.Vector3(x, y, z),
            new THREE.Quaternion().setFromAxisAngle(new THREE.Vector3(0, 1, 0), ry),
            new THREE.Vector3(s, s + Math.random() * 0.35, s)
          )
          grassMesh.setMatrixAt(grassIndex++, matrix)
        }
      }
    })
  } else {
    // 原有的平地分布方式（轻微聚簇）
    const clusters = 8
    const perCluster = Math.floor(grassCount / clusters)
    for (let c = 0; c < clusters; c++) {
      const cx = rand(-20, 20)
      const cz = rand(-9, 9)
      const spreadX = rand(1.0, 1.8)
      const spreadZ = rand(0.6, 1.2)
      for (let i = 0; i < perCluster; i++) {
        const x = cx + (Math.random() * 2 - 1) * (Math.random() * spreadX)
        const z = cz + (Math.random() * 2 - 1) * (Math.random() * spreadZ)
        if (tooCloseToPath(x, z)) continue
        const y = 0.15 + Math.sin(x * 0.3 + z * 0.25) * 0.01
        const s = 0.75 + Math.random() * 0.5
        const ry = Math.random() * Math.PI * 2
        matrix.compose(
          new THREE.Vector3(x, y, z),
          new THREE.Quaternion().setFromAxisAngle(new THREE.Vector3(0, 1, 0), ry),
          new THREE.Vector3(s, s + Math.random() * 0.35, s)
        )
        grassMesh.setMatrixAt(grassIndex++, matrix)
      }
    }
  }
  
  // 隐藏未使用的草丛实例
  for (let i = grassIndex; i < grassCount; i++) {
    matrix.compose(new THREE.Vector3(0, -100, 0), new THREE.Quaternion(), new THREE.Vector3(0, 0, 0))
    grassMesh.setMatrixAt(i, matrix)
  }
  
  grassMesh.castShadow = true
  grassMesh.receiveShadow = true
  const windPhases = new Float32Array(grassCount)
  for (let i = 0; i < grassCount; i++) windPhases[i] = Math.random() * Math.PI * 2
  grassMesh.userData.windPhases = windPhases
  
  return grassMesh
}

// 创建薄雾粒子系统（减少数量和透明度）
function createMistParticles() {
  const mistCount = 25  // 从 50 减少到 25
  const positions = new Float32Array(mistCount * 3)
  const velocities = new Float32Array(mistCount * 3)
  
  for (let i = 0; i < mistCount; i++) {
    positions[i * 3] = (Math.random() - 0.5) * 40
    positions[i * 3 + 1] = 0.2 + Math.random() * 1.5
    positions[i * 3 + 2] = (Math.random() - 0.5) * 20
    
    velocities[i * 3] = (Math.random() - 0.5) * 0.005
    velocities[i * 3 + 1] = Math.random() * 0.002
    velocities[i * 3 + 2] = (Math.random() - 0.5) * 0.005
  }
  
  const geometry = new THREE.BufferGeometry()
  geometry.setAttribute('position', new THREE.BufferAttribute(positions, 3))
  
  const material = new THREE.PointsMaterial({
    color: 0xffffff,
    size: 0.2,  // 从 0.3 减小到 0.2
    transparent: true,
    opacity: props.isRaining ? 0.08 : 0.03,  // 降低透明度
    sizeAttenuation: true,
    blending: THREE.AdditiveBlending
  })
  
  const mist = new THREE.Points(geometry, material)
  mist.userData.velocities = velocities
  mist.visible = props.isRaining
  
  return mist
}

// 创建雨落涟漪
function createRipple(x, z) {
  const rippleGeo = new THREE.RingGeometry(0, 0.5, 16)
  const rippleMat = new THREE.MeshBasicMaterial({
    color: 0x4dd0e1,
    transparent: true,
    opacity: 0.6,
    side: THREE.DoubleSide
  })
  const ripple = new THREE.Mesh(rippleGeo, rippleMat)
  ripple.position.set(x, 0.02, z)
  ripple.rotation.x = -Math.PI / 2
  ripple.scale.set(0.1, 0.1, 0.1)
  ripple.userData.startTime = Date.now()
  ripple.userData.duration = 2000
  
  return ripple
}

// 创建高质量茶丛模型（增加风摆效果）
function createEnhancedTeaBush() {
  const group = new THREE.Group()
  
  // 主茶丛体（更细致的形状）
  const mainGeometry = new THREE.ConeGeometry(0.3, 0.5, 12, 1, false, 0, Math.PI * 2)
  const mainMaterial = new THREE.MeshPhongMaterial({ 
    color: new THREE.Color(0.15, 0.45, 0.2),
    shininess: 30,
    specular: 0x111111
  })
  const mainBush = new THREE.Mesh(mainGeometry, mainMaterial)
  mainBush.position.y = 0.25
  mainBush.castShadow = true
  mainBush.receiveShadow = true
  group.add(mainBush)
  
  // 茶叶细节层
  for (let i = 0; i < 12; i++) {
    const leafGeo = new THREE.SphereGeometry(0.08, 8, 8)
    const leafMat = new THREE.MeshPhongMaterial({ 
      color: new THREE.Color(0.1 + Math.random() * 0.1, 0.4 + Math.random() * 0.1, 0.15 + Math.random() * 0.05),
      shininess: 20
    })
    const leaf = new THREE.Mesh(leafGeo, leafMat)
    leaf.position.set(
      (Math.random() - 0.5) * 0.4,
      0.1 + Math.random() * 0.3,
      (Math.random() - 0.5) * 0.4
    )
    leaf.scale.setScalar(0.8 + Math.random() * 0.4)
    leaf.castShadow = true
    leaf.receiveShadow = true
    group.add(leaf)
  }
  
  // 添加风摆数据
  group.userData.windPhase = Math.random() * Math.PI * 2
  group.userData.windStrength = 0.5 + Math.random() * 0.5
  group.userData.originalRotation = { x: 0, y: Math.random() * Math.PI * 2, z: 0 }
  
  return group
}

// 创建阶梯式梯田地形 - 增加高度差，添加曲线化边界
function createTerraceGround() {
  const terraceGroup = new THREE.Group()
  
  // 梯田参数：增大层高差，从远到近逐步降低
  const terraceSteps = [
    { z: -10, height: 1.8, width: 50, depth: 4 },   // 最远层（最高）
    { z: -6, height: 1.3, width: 50, depth: 4 },    
    { z: -2, height: 0.9, width: 50, depth: 4 },    
    { z: 2, height: 0.5, width: 50, depth: 4 },     
    { z: 6, height: 0.2, width: 50, depth: 4 },     
    { z: 10, height: 0.0, width: 50, depth: 4 }     // 最近层（平地）
  ]
  
  const groundTexture = createGroundTexture()
  const normalMap = createNormalMap()
  
  terraceSteps.forEach((step, index) => {
    // 创建曲线化的梯田平台
    const platformGeo = new THREE.PlaneGeometry(step.width, step.depth, 32, 16)
    const platformMat = new THREE.MeshPhongMaterial({ 
      map: groundTexture,
      normalMap: normalMap,
      normalScale: new THREE.Vector2(0.3, 0.3),
      color: props.isRaining ? 0xb5c8b8 : 0xd2e8d4,
      shininess: props.isRaining ? 35 : 15,
      specular: props.isRaining ? 0x334444 : 0x222222,
      transparent: true,
      opacity: 0.95
    })
    
    const platform = new THREE.Mesh(platformGeo, platformMat)
    platform.rotation.x = -Math.PI / 2
    platform.position.set(0, step.height, step.z)
    platform.receiveShadow = true
    
    // 为每个平台添加细微起伏和曲线化边界
    const positionAttribute = platform.geometry.attributes.position
    for (let i = 0; i < positionAttribute.count; i++) {
      const x = positionAttribute.getX(i)
      const z = positionAttribute.getZ(i)
      
      // 添加自然的曲线边界效果
      const edgeDistance = Math.min(
        Math.abs(x - step.width/2), 
        Math.abs(x + step.width/2),
        Math.abs(z - step.depth/2), 
        Math.abs(z + step.depth/2)
      )
      const curveInfluence = Math.max(0, 1 - edgeDistance / 3) * 0.1
      
      // 基础地形起伏 + 曲线化边界
      const y = Math.sin(x * 0.1) * Math.cos(z * 0.15) * 0.05 + 
                Math.random() * 0.02 + 
                Math.sin(x * 0.3 + z * 0.2) * curveInfluence
      positionAttribute.setZ(i, y)
    }
    positionAttribute.needsUpdate = true
    platform.geometry.computeVertexNormals()
    
    terraceGroup.add(platform)
    
    // 创建梯田挡土墙（石质墙面）
    if (index < terraceSteps.length - 1) {
      const nextStep = terraceSteps[index + 1]
      const wallHeight = step.height - nextStep.height
      
      if (wallHeight > 0.05) {
        const wallGeo = new THREE.PlaneGeometry(step.width, wallHeight, 16, 8)
        const wallMat = new THREE.MeshPhongMaterial({
          color: 0x8a7969,  // 石头色
          roughness: 0.8,
          shininess: 5,
          normalMap: normalMap,
          normalScale: new THREE.Vector2(0.2, 0.2)
        })
        
        const wall = new THREE.Mesh(wallGeo, wallMat)
        wall.position.set(0, (step.height + nextStep.height) / 2, step.z + step.depth / 2)
        wall.receiveShadow = true
        wall.castShadow = true
        
        // 为墙面添加石头纹理细节和轻微弯曲
        const wallPositions = wall.geometry.attributes.position
        for (let i = 0; i < wallPositions.count; i++) {
          const x = wallPositions.getX(i)
          const y = wallPositions.getY(i)
          const offset = Math.sin(x * 0.5) * Math.cos(y * 0.8) * 0.02 + 
                        Math.sin(x * 0.2) * 0.015 // 添加弯曲效果
          wallPositions.setZ(i, offset)
        }
        wallPositions.needsUpdate = true
        wall.geometry.computeVertexNormals()
        
        terraceGroup.add(wall)
      }
    }
  })
  
  return { terraceGroup, terraceSteps }
}

function createTeaBushRow({ count = 20, spacing = 1.2, rowZ = 0, terraceHeight = 0 }) {
  const group = new THREE.Group()
  
  for (let i = 0; i < count; i++) {
    const bush = createEnhancedTeaBush()
    const x = (i - count / 2) * spacing
    const y = terraceHeight + Math.random() * 0.05  // 基于梯田高度定位
    const z = rowZ + (Math.random() - 0.5) * 0.15
    
    bush.position.set(x, y, z)
    const s = 0.8 + Math.random() * 0.4
    bush.scale.set(s, s, s)
    group.add(bush)
  }
  
  return group
}

// 增强传感器节点 - 支持多种传感器类型
function addEnhancedSensorNode(x, z, sensorType = 'default') {
  const group = new THREE.Group()
  
  // 传感器主体
  const bodyGeo = new THREE.CylinderGeometry(0.08, 0.08, 0.3, 8)
  const bodyMat = new THREE.MeshPhongMaterial({ 
    color: 0x2a2a2a,
    shininess: 100,
    specular: 0x666666
  })
  const body = new THREE.Mesh(bodyGeo, bodyMat)
  body.position.y = 0.15
  body.castShadow = true
  body.receiveShadow = true
  group.add(body)
  
  // 根据传感器类型设置不同的头部颜色和形状
  let headGeo, headMat, headColor, emissiveColor
  
  switch(sensorType) {
    case 'temperature':
      headGeo = new THREE.SphereGeometry(0.12, 16, 16)
      headColor = 0xff6b35  // 橙红色
      emissiveColor = 0x331100
      break
    case 'humidity':
      headGeo = new THREE.SphereGeometry(0.12, 16, 16)
      headColor = 0x4dd0e1  // 蓝色
      emissiveColor = 0x001133
      break
    case 'ph':
      headGeo = new THREE.ConeGeometry(0.12, 0.15, 8)
      headColor = 0x9c27b0  // 紫色
      emissiveColor = 0x220033
      break
    case 'light':
      headGeo = new THREE.OctahedronGeometry(0.12)
      headColor = 0xffeb3b  // 黄色
      emissiveColor = 0x333300
      break
    default:
      headGeo = new THREE.SphereGeometry(0.12, 16, 16)
      headColor = 0x00d1ff  // 默认青色
      emissiveColor = 0x004466
  }
  
  headMat = new THREE.MeshPhongMaterial({ 
    color: headColor, 
    emissive: emissiveColor, 
    emissiveIntensity: 0.6,
    shininess: 200,
    specular: 0xffffff
  })
  
  const head = new THREE.Mesh(headGeo, headMat)
  head.position.y = 0.35
  head.castShadow = true
  group.add(head)
  
  // 天线
  const antennaGeo = new THREE.CylinderGeometry(0.02, 0.02, 0.15, 4)
  const antennaMat = new THREE.MeshPhongMaterial({ 
    color: 0x444444,
    shininess: 50
  })
  const antenna = new THREE.Mesh(antennaGeo, antennaMat)
  antenna.position.y = 0.5
  antenna.castShadow = true
  group.add(antenna)
  
  group.position.set(x, 0, z)
  group.userData.pulse = true
  group.userData.sensorHead = head
  group.userData.sensorType = sensorType
  
  return group
}

// 创建粒子系统（模拟花粉、水汽等）
function createParticleSystem() {
  const particleCount = 150  // 从 300 减少到 150
  const positions = new Float32Array(particleCount * 3)
  const velocities = new Float32Array(particleCount * 3)
  
  for (let i = 0; i < particleCount; i++) {
    positions[i * 3] = (Math.random() - 0.5) * 50
    positions[i * 3 + 1] = Math.random() * 10
    positions[i * 3 + 2] = (Math.random() - 0.5) * 25
    
    velocities[i * 3] = (Math.random() - 0.5) * 0.005
    velocities[i * 3 + 1] = -0.01 - Math.random() * 0.02
    velocities[i * 3 + 2] = (Math.random() - 0.5) * 0.005
  }
  
  const geometry = new THREE.BufferGeometry()
  geometry.setAttribute('position', new THREE.BufferAttribute(positions, 3))
  
  const material = new THREE.PointsMaterial({
    color: 0xdddddd,
    size: 0.04,  // 从 0.08 减小到 0.04
    transparent: true,
    opacity: 0.5,  // 从 0.8 降低到 0.5
    sizeAttenuation: true
  })
  
  const particles = new THREE.Points(geometry, material)
  particles.userData.velocities = velocities
  
  return particles
}

// 创建蝴蝶群（装饰性动画）
function createButterflies() {
  const group = new THREE.Group()
  
  for (let i = 0; i < 8; i++) {
    const butterflyGeo = new THREE.PlaneGeometry(0.2, 0.15)
    const butterflyMat = new THREE.MeshLambertMaterial({ 
      color: new THREE.Color().setHSL(Math.random(), 0.7, 0.6),
      transparent: true,
      opacity: 0.8,
      side: THREE.DoubleSide
    })
    const butterfly = new THREE.Mesh(butterflyGeo, butterflyMat)
    butterfly.position.set(
      (Math.random() - 0.5) * 20,
      1 + Math.random() * 3,
      (Math.random() - 0.5) * 15
    )
    butterfly.userData.speed = 0.5 + Math.random() * 0.5
    butterfly.userData.phase = Math.random() * Math.PI * 2
    group.add(butterfly)
  }
  
  return group
}

// 创建水滴效果（预分配大容量，按需显示）
function createWaterDroplets(maxCount = 1200) {
  const positions = new Float32Array(maxCount * 3)
  
  for (let i = 0; i < maxCount; i++) {
    positions[i * 3] = (Math.random() - 0.5) * 30
    positions[i * 3 + 1] = Math.random() * 12
    positions[i * 3 + 2] = (Math.random() - 0.5) * 15
  }
  
  const geometry = new THREE.BufferGeometry()
  geometry.setAttribute('position', new THREE.BufferAttribute(positions, 3))
  
  const material = new THREE.PointsMaterial({
    color: 0x4dd0e1,
    size: 0.08,  // 从 0.1 减小到 0.08
    transparent: true,
    opacity: 0.6  // 从 0.8 降低到 0.6
  })
  
  const points = new THREE.Points(geometry, material)
  points.userData.maxCount = maxCount
  points.userData.activeCount = props.isRaining ? 800 : 120  // 减少活动数量
  geometry.setDrawRange(0, points.userData.activeCount)
  return points
}

onMounted(() => {
  // 初始化场景
  scene = new THREE.Scene()
  
  // 根据是否下雨设置天空颜色与雾化强度
  scene.background = new THREE.Color(props.isRaining ? 0x5f7c8a : 0x87ceeb)
  scene.fog = new THREE.Fog(props.isRaining ? 0x9fb3bb : 0xeaf7f0, props.isRaining ? 9 : 15, 45)

  const width = canvasContainer.value.clientWidth
  const height = canvasContainer.value.clientHeight

  camera = new THREE.PerspectiveCamera(55, width / height, 0.1, 200)
  camera.position.set(8, 12, 15)

  renderer = new THREE.WebGLRenderer({ antialias: true, alpha: true })
  renderer.setPixelRatio(Math.min(window.devicePixelRatio, 2))
  renderer.setSize(width, height)
  renderer.shadowMap.enabled = true
  renderer.shadowMap.type = THREE.PCFSoftShadowMap
  renderer.outputEncoding = THREE.sRGBEncoding
  renderer.toneMapping = THREE.ACESFilmicToneMapping
  renderer.toneMappingExposure = props.isRaining ? 1.0 : 1.2
  canvasContainer.value.appendChild(renderer.domElement)

  // 后期处理效果
  composer = new EffectComposer(renderer)
  const renderPass = new RenderPass(scene, camera)
  composer.addPass(renderPass)

  // 泛光效果
  bloomPass = new UnrealBloomPass(
    new THREE.Vector2(width, height),
    props.isRaining ? 0.15 : 0.35,    // 泛光强度
    props.isRaining ? 0.6 : 0.4,    // 泛光半径
    props.isRaining ? 0.95 : 0.92    // 泛光阈值
  )
  composer.addPass(bloomPass)

  // 景深效果
  bokehPass = new BokehPass(scene, camera, {
    focus: 15.0,
    aperture: props.isRaining ? 0.005 : 0.003,
    maxblur: props.isRaining ? 0.006 : 0.003,
    width: width,
    height: height
  })
  composer.addPass(bokehPass)

  controls = new OrbitControls(camera, renderer.domElement)
  controls.target.set(0, 1, 0)
  controls.enableDamping = true
  controls.dampingFactor = 0.05
  controls.maxPolarAngle = Math.PI * 0.45

  // 创建阶梯式梯田地形（替换原有平地）
  const { terraceGroup, terraceSteps } = createTerraceGround()
  scene.add(terraceGroup)

  // 美化的畦沟（调整至梯田平台间）
  const laneMat = new THREE.MeshPhongMaterial({ 
    color: 0xa9d4ad,
    transparent: true,
    opacity: 0.8,
    shininess: 30
  })
  
  // 在每个梯田平台上创建畦沟
  terraceSteps.forEach(step => {
    for (let i = -1; i <= 1; i += 2) {
      const lane = new THREE.Mesh(new THREE.PlaneGeometry(step.width, 0.2), laneMat)
      lane.rotation.x = -Math.PI / 2
      lane.position.set(0, step.height + 0.01, step.z + i * (step.depth / 3))
      lane.receiveShadow = true
      scene.add(lane)
    }
  })

  // 在梯田平台上种植茶丛行
  terraceSteps.forEach(step => {
    // 每个梯田平台种植2-3行茶丛
    for (let rowOffset = -0.8; rowOffset <= 0.8; rowOffset += 0.8) {
      const rowMesh = createTeaBushRow({ 
        count: 20, 
        spacing: 1.8, 
        rowZ: step.z + rowOffset, 
        terraceHeight: step.height 
      })
      scene.add(rowMesh)
    }
  })

  // 梯田适配的实例化草丛
  grassInstances = createInstancedGrass(terraceSteps)
  scene.add(grassInstances)

  // 增强版传感器节点（多类型）
  const sensors = [
    addEnhancedSensorNode(-8, -6, 'temperature'),
    addEnhancedSensorNode(0, 0, 'humidity'),
    addEnhancedSensorNode(7, 4, 'ph'),
    addEnhancedSensorNode(-3, 6, 'light'),
    addEnhancedSensorNode(5, -3, 'default'),
    addEnhancedSensorNode(-6, 3, 'temperature')
  ]
  sensors.forEach(s => scene.add(s))

  // 更精美的巡检路径
  const pathPoints = [
    [-12, -8], [-6, -8], [0, -6], [8, -4], [10, 0], [6, 4], [0, 7], [-8, 8], [-12, 4]
  ]
  const curve = new THREE.CatmullRomCurve3(pathPoints.map(p => new THREE.Vector3(p[0], 0.05, p[1])))
  const pathGeo = new THREE.TubeGeometry(curve, 150, 0.08, 12, false)
  const pathMat = new THREE.MeshPhongMaterial({ 
    color: 0xffcc00,
    emissive: 0x332200,
    emissiveIntensity: 0.3,
    shininess: 150,
    specular: 0xffffaa
  })
  const pathTube = new THREE.Mesh(pathGeo, pathMat)
  pathTube.castShadow = true
  pathTube.receiveShadow = true
  scene.add(pathTube)

  // 空中粒子效果已取消（花粉、薄雾、蝴蝶）
  particles = null
  butterflyGroup = null
  mistParticles = null

  // 添加水滴效果（预分配大容量，按需显示）
  waterDroplets = createWaterDroplets(1200)
  waterDroplets.userData.activeCount = props.isRaining ? 800 : 200
  waterDroplets.geometry.setDrawRange(0, waterDroplets.userData.activeCount)
  waterDroplets.material.opacity = props.isRaining ? 1.0 : 0.6
  waterDroplets.material.size = props.isRaining ? 0.14 : 0.08
  scene.add(waterDroplets)

  // 增强光照系统
  ambientLight = new THREE.AmbientLight(0xffffff, props.isRaining ? 0.6 : 0.8)
  scene.add(ambientLight)
  
  // 主光源（太阳）
  sunLight = new THREE.DirectionalLight(0xfff0e0, props.isRaining ? 0.9 : 1.1)
  sunLight.position.set(15, 20, 10)
  sunLight.castShadow = true
  sunLight.shadow.mapSize.set(4096, 4096)
  sunLight.shadow.camera.near = 1
  sunLight.shadow.camera.far = 60
  sunLight.shadow.camera.left = -30
  sunLight.shadow.camera.right = 30
  sunLight.shadow.camera.top = 30
  sunLight.shadow.camera.bottom = -30
  sunLight.shadow.bias = -0.0001
  scene.add(sunLight)

  // 填充光
  const fillLight = new THREE.DirectionalLight(0x87ceeb, 0.5)
  fillLight.position.set(-15, 15, -15)
  scene.add(fillLight)

  // 美化的太阳
  const sunGeo = new THREE.SphereGeometry(1.5, 32, 32)
  const sunMat = new THREE.MeshBasicMaterial({ 
    color: 0xfff1a6,
    transparent: true,
    opacity: 0.9
  })
  const sun = new THREE.Mesh(sunGeo, sunMat)
  sun.position.copy(sunLight.position)
  scene.add(sun)

  // 减弱材质镜面反射，避免反光过强（针对茶树与叶片材质）
  scene.traverse((obj) => {
    if (obj.material && (obj.material instanceof THREE.MeshPhongMaterial || obj.material instanceof THREE.MeshStandardMaterial)) {
      if (obj.material.shininess !== undefined) obj.material.shininess = Math.min(30, obj.material.shininess)
      if (obj.material.specular) obj.material.specular.multiplyScalar(0.8)
      if (obj.material.roughness !== undefined) obj.material.roughness = Math.min(0.85, (obj.material.roughness ?? 0.6) + 0.1)
      if (obj.material.metalness !== undefined) obj.material.metalness = Math.max(0.0, (obj.material.metalness ?? 0.05) - 0.03)
      obj.material.needsUpdate = true
    }
  })

  const clock = new THREE.Clock()

  const animate = () => {
    const t = clock.getElapsedTime()
    const windStrength = props.isRaining ? 1.5 : 1.0
    
    // 传感器脉动和旋转
    sensors.forEach((sensorGroup, i) => {
      const scale = 1 + Math.sin(t * 2 + i) * 0.08
      sensorGroup.scale.set(scale, scale, scale)
      
      // 传感器头部发光效果
      const head = sensorGroup.userData.sensorHead
      if (head) {
        head.material.emissiveIntensity = 0.4 + Math.sin(t * 3 + i) * 0.3
      }
      
      sensorGroup.rotation.y += 0.005
    })

    // 茶丛风摆动画
    scene.traverse((obj) => {
      if (obj.userData.windPhase !== undefined) {
        const { windPhase, windStrength: bushWind, originalRotation } = obj.userData
        const windX = Math.sin(t * 0.8 + windPhase) * 0.05 * windStrength * bushWind
        const windZ = Math.cos(t * 0.6 + windPhase) * 0.03 * windStrength * bushWind
        obj.rotation.x = originalRotation.x + windX
        obj.rotation.z = originalRotation.z + windZ
      }
    })

    // 草丛风摆动画
    if (grassInstances) {
      const matrix = new THREE.Matrix4()
      const windPhases = grassInstances.userData.windPhases
      for (let i = 0; i < grassInstances.count; i++) {
        grassInstances.getMatrixAt(i, matrix)
        const position = new THREE.Vector3()
        const quaternion = new THREE.Quaternion()
        const scale = new THREE.Vector3()
        matrix.decompose(position, quaternion, scale)
        
        const windOffset = Math.sin(t * 1.2 + windPhases[i]) * 0.08 * windStrength
        const newQuaternion = new THREE.Quaternion().setFromAxisAngle(
          new THREE.Vector3(1, 0, 0),
          windOffset
        ).multiply(quaternion)
        
        matrix.compose(position, newQuaternion, scale)
        grassInstances.setMatrixAt(i, matrix)
      }
      grassInstances.instanceMatrix.needsUpdate = true
    }

    // 太阳移动模拟昼夜
    const sunAngle = t * 0.03
    sunLight.position.x = Math.cos(sunAngle) * 25
    sunLight.position.y = 18 + Math.sin(sunAngle) * 10
    sunLight.position.z = Math.sin(sunAngle) * 20
    sun.position.copy(sunLight.position)

    // 粒子动画已移除 - 无空中粒子效果

    // 水滴效果动画
    if (waterDroplets) {
      const positions = waterDroplets.geometry.attributes.position.array
      const activeCount = waterDroplets.userData.activeCount || (positions.length / 3)
      
      for (let i = 0; i < activeCount * 3; i += 3) {
        const yi = i + 1
        
        positions[yi] -= props.isRaining ? 0.2 : 0.08
        
        if (positions[yi] < -1) {
          positions[yi] = props.isRaining ? 14 : 10
          positions[i] = (Math.random() - 0.5) * 40
          positions[i + 2] = (Math.random() - 0.5) * 20
        }
        
        if (props.isRaining && Math.random() < 0.05) {
          const ripple = createRipple(positions[i], positions[i + 2])
          scene.add(ripple)
          ripples.push(ripple)
        }
      }
      
      waterDroplets.geometry.attributes.position.needsUpdate = true
    }

    // 涟漪动画
    ripples = ripples.filter(ripple => {
      const elapsed = Date.now() - ripple.userData.startTime
      const progress = elapsed / ripple.userData.duration
      
      if (progress >= 1) {
        scene.remove(ripple)
        return false
      }
      
      const scale = progress * 3
      const opacity = (1 - progress) * 0.6
      ripple.scale.set(scale, scale, scale)
      ripple.material.opacity = opacity
      
      return true
    })

    // 动态更新温度显示
    temperature.value = (22 + Math.sin(t * 0.08) * 2.8).toFixed(1)

    controls.update()
    
    // 使用后期处理渲染
    composer.render()
    
    animationId = requestAnimationFrame(animate)
  }
  animate()

  // 响应尺寸
  const handleResize = () => {
    if (!canvasContainer.value) return
    const w = canvasContainer.value.clientWidth
    const h = canvasContainer.value.clientHeight
    camera.aspect = w / h
    camera.updateProjectionMatrix()
    renderer.setSize(w, h)
    composer.setSize(w, h)
  }
  window.addEventListener('resize', handleResize)

  onBeforeUnmount(() => {
    cancelAnimationFrame(animationId)
    window.removeEventListener('resize', handleResize)
    controls?.dispose?.()
    renderer?.dispose?.()
    composer?.dispose?.()
    scene.traverse(obj => {
      if (obj.geometry) obj.geometry.dispose?.()
      if (obj.material) {
        if (Array.isArray(obj.material)) obj.material.forEach(m => m.dispose?.())
        else obj.material.dispose?.()
      }
    })
  })
})

// 监听 isRaining 动态改变天空、雾化、光照与雨滴密度
watch(() => props.isRaining, (val) => {
  if (!scene) return
  scene.background = new THREE.Color(val ? 0x5f7c8a : 0x87ceeb)
  scene.fog = new THREE.Fog(val ? 0x9fb3bb : 0xeaf7f0, val ? 8 : 15, val ? 40 : 50)
  
  if (waterDroplets) {
    waterDroplets.userData.activeCount = val ? 1000 : 200
    waterDroplets.geometry.setDrawRange(0, waterDroplets.userData.activeCount)
    waterDroplets.material.opacity = val ? 1.0 : 0.6
    waterDroplets.material.size = val ? 0.14 : 0.08
  }
  
  if (mistParticles) {
    mistParticles.visible = val
    mistParticles.material.opacity = val ? 0.15 : 0.05
  }
  
  if (renderer) renderer.toneMappingExposure = val ? 1.0 : 1.2
  if (ambientLight) ambientLight.intensity = val ? 0.6 : 0.8
  if (sunLight) sunLight.intensity = val ? 0.9 : 1.1
  if (butterflyGroup) butterflyGroup.visible = !val
  
  // 更新后期效果
  if (bloomPass) {
    bloomPass.strength = val ? 0.15 : 0.35
    bloomPass.radius = val ? 0.6 : 0.4
    bloomPass.threshold = val ? 0.95 : 0.92
  }
  
  if (bokehPass) {
    bokehPass.uniforms.aperture.value = val ? 0.005 : 0.003
    bokehPass.uniforms.maxblur.value = val ? 0.006 : 0.003
  }
  
  // 更新地面材质
  scene.traverse((obj) => {
    if (obj.geometry && obj.geometry.type === 'PlaneGeometry' && obj.position.y < 0.1) {
      if (obj.material.map) { // 是地面
        obj.material.color.setHex(val ? 0xa0b8a8 : 0xc7e6c9)
        obj.material.shininess = val ? 60 : 20
        obj.material.specular.setHex(val ? 0x224444 : 0x111111)
      }
    }
  })
   // 响应尺寸
  const handleResize = () => {
    if (!canvasContainer.value) return
    const w = canvasContainer.value.clientWidth
    const h = canvasContainer.value.clientHeight
    camera.aspect = w / h
    camera.updateProjectionMatrix()
    renderer.setSize(w, h)
    composer.setSize(w, h)
  }
  window.addEventListener('resize', handleResize)

  onBeforeUnmount(() => {
    cancelAnimationFrame(animationId)
    window.removeEventListener('resize', handleResize)
    controls?.dispose?.()
    renderer?.dispose?.()
    composer?.dispose?.()
    scene.traverse(obj => {
      if (obj.geometry) obj.geometry.dispose?.()
      if (obj.material) {
        if (Array.isArray(obj.material)) obj.material.forEach(m => m.dispose?.())
        else obj.material.dispose?.()
      }
    })
  })
})

// 监听 isRaining 动态改变天空、雾化、光照与雨滴密度
watch(() => props.isRaining, (val) => {
  if (!scene) return
  scene.background = new THREE.Color(val ? 0x5f7c8a : 0x87ceeb)
  scene.fog = new THREE.Fog(val ? 0x9fb3bb : 0xeaf7f0, val ? 8 : 15, val ? 40 : 50)
  
  if (waterDroplets) {
    waterDroplets.userData.activeCount = val ? 1000 : 200
    waterDroplets.geometry.setDrawRange(0, waterDroplets.userData.activeCount)
    waterDroplets.material.opacity = val ? 1.0 : 0.6
    waterDroplets.material.size = val ? 0.14 : 0.08
  }
  
  if (mistParticles) {
    mistParticles.visible = val
    mistParticles.material.opacity = val ? 0.15 : 0.05
  }
  
  if (renderer) renderer.toneMappingExposure = val ? 1.0 : 1.2
  if (ambientLight) ambientLight.intensity = val ? 0.6 : 0.8
  if (sunLight) sunLight.intensity = val ? 0.9 : 1.1
  if (butterflyGroup) butterflyGroup.visible = !val
  
  // 更新后期效果
  if (bloomPass) {
    bloomPass.strength = val ? 0.15 : 0.35
    bloomPass.radius = val ? 0.6 : 0.4
    bloomPass.threshold = val ? 0.95 : 0.92
  }
  
  if (bokehPass) {
    bokehPass.uniforms.aperture.value = val ? 0.005 : 0.003
    bokehPass.uniforms.maxblur.value = val ? 0.006 : 0.003
  }
  
  // 更新地面材质
  scene.traverse((obj) => {
    if (obj.geometry && obj.geometry.type === 'PlaneGeometry' && obj.position.y < 0.1) {
      if (obj.material.map) { // 是地面
        obj.material.color.setHex(val ? 0xa0b8a8 : 0xc7e6c9)
        obj.material.shininess = val ? 60 : 20
        obj.material.specular.setHex(val ? 0x224444 : 0x111111)
      }
    }
  })
})


</script>

<style scoped>
.tea3d-wrapper {
  position: relative;
  width: 100%;
  height: 100%;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

/* 下雨时的 Three 背景加深 */
.tea3d-wrapper.raining .canvas-container {
  /* 使用更灰蓝的背景以暗示阴雨 */
  background: linear-gradient(135deg, #4b6470 0%, #7f98a1 100%);
}

.tea3d-wrapper.raining .hud {
  background: linear-gradient(135deg, rgba(13, 42, 82, 0.9), rgba(13, 42, 82, 0.75));
  border-color: rgba(71, 200, 255, 0.8);
}

/* 屏幕雨幕覆盖层（显著增强下雨视觉） */
.rain-overlay {
  position: absolute;
  inset: 0;
  z-index: 1;
  pointer-events: none;
  background-image:
    repeating-linear-gradient(120deg, rgba(255,255,255,0.08) 0px, rgba(255,255,255,0.08) 2px, rgba(255,255,255,0) 2px, rgba(255,255,255,0) 10px),
    repeating-linear-gradient(120deg, rgba(77,208,225,0.12) 0px, rgba(77,208,225,0.12) 1px, rgba(77,208,225,0) 1px, rgba(77,208,225,0) 6px);
  background-size: 200% 200%;
  animation: rainMove 1.2s linear infinite;
  opacity: 0.9;
  mix-blend-mode: screen;
}

@keyframes rainMove {
  0% { background-position: 0% -100%; }
  100% { background-position: -50% 100%; }
}

.canvas-container {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, #87ceeb 0%, #eaf7f0 100%);
}

.hud {
  position: absolute;
  right: 16px;
  top: 16px;
  z-index: 2;
  background: linear-gradient(135deg, rgba(13, 42, 82, 0.8), rgba(13, 42, 82, 0.6));
  border: 1px solid rgba(71, 200, 255, 0.6);
  color: #d5f1f8;
  border-radius: 12px;
  padding: 12px 16px;
  font-size: 13px;
  user-select: none;
  backdrop-filter: blur(10px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
}

.legend { 
  display: flex; 
  align-items: center; 
  gap: 12px; 
  margin-bottom: 8px;
  flex-wrap: wrap;
}

.dot { 
  display: inline-block; 
  width: 12px; 
  height: 12px; 
  border-radius: 50%; 
  margin-right: 4px;
  box-shadow: 0 0 6px rgba(255, 255, 255, 0.3);
}

.dot.bush { background: linear-gradient(45deg, #2c7a3b, #4caf50); }
.dot.sensor { background: linear-gradient(45deg, #00d1ff, #0099cc); animation: pulse 2s infinite; }
.dot.path { background: linear-gradient(45deg, #ffcc00, #ff9800); border-radius: 3px; width: 16px; height: 8px; }
.dot.water { background: linear-gradient(45deg, #4dd0e1, #26c6da); }
.dot.rain { background: linear-gradient(45deg, #9ae6f3, #4dd0e1); animation: rainPulse 1.5s infinite; }

@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.7; transform: scale(0.9); }
}

@keyframes rainPulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.6; transform: scale(1.1); }
}

.status {
  border-top: 1px solid rgba(71, 200, 255, 0.3);
  padding-top: 8px;
}

.status-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.status-label {
  font-size: 11px;
  opacity: 0.8;
}

.status-value {
  font-weight: bold;
  font-size: 12px;
}

.status-value.good {
  color: #4caf50;
  text-shadow: 0 0 4px rgba(76, 175, 80, 0.5);
}

.status-value.rain-intensity {
  color: #4dd0e1;
  text-shadow: 0 0 4px rgba(77, 208, 225, 0.5);
}
</style>


 