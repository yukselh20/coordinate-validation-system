<template>
  <div>
    <div class="header" style="position: relative; justify-content: flex-end;">
      <div style="position: absolute; left: 50%; transform: translateX(-50%); text-align: center;">
        <h1>Student Name: Hamza Yuksel</h1>
        <h2>Group: P3232</h2>
      </div>
      <div class="user-info" style="display: flex; align-items: center; gap: 15px; z-index: 1;">
        <span style="color: white; font-weight: bold;">Welcome, {{ username }}</span>
        <button @click="logout" style="background: #ff4444; color: white; border: none; padding: 8px 12px; border-radius: 4px; cursor: pointer;">Logout</button>
      </div>
    </div>

    <div class="container">
      <div id="left-panel" class="panel">
        <h3>Coordinates</h3>
        <form @submit.prevent="checkPoint">
          <div class="form-group">
            <label>X Value:</label>
            <div class="button-group">
              <button 
                v-for="val in [-5,-4,-3,-2,-1,0,1,2,3]" 
                :key="val"
                type="button"
                :class="{ active: x === val }"
                @click="x = val"
              >{{ val }}</button>
            </div>
          </div>

          <div class="form-group">
            <label>Y Value (-3 to 3):</label>
            <input 
              v-model="y" 
              type="text" 
              @input="handleYInput" 
              placeholder="Enter Y value"
              :style="{ borderColor: yError ? 'red' : '#ccc' }"
            />
            <span v-if="yError" style="color: red; font-size: 0.9em; display: block; margin-top: 5px;">{{ yError }}</span>
          </div>

          <div class="form-group">
            <label>R Value:</label>
            <div class="button-group">
              <button 
                v-for="val in [-5,-4,-3,-2,-1,0,1,2,3]" 
                :key="val"
                type="button"
                :class="{ active: r === val }"
                @click="setR(val)"
              >{{ val }}</button>
            </div>
            <span v-if="rError" style="color: red; font-size: 0.9em; display: block; margin-top: 5px;">{{ rError }}</span>
          </div>

          <div class="form-buttons">
            <button type="submit" :disabled="!!yError || !!rError">Check Point</button>
            <button type="button" @click="clearPoints" style="background-color: #ff9800;">Clear History</button>
          </div>
          <div class="graph-controls" style="margin-top: 15px; display: flex; gap: 10px; flex-wrap: wrap;">
            <button 
              type="button" 
              @click="graphMode = 'page'" 
              :style="{ background: graphMode === 'page' ? '#4CAF50' : '#ccc', flex: 1 }"
            >Show Page</button>
            <button 
              type="button" 
              @click="graphMode = 'all'" 
              :style="{ background: graphMode === 'all' ? '#2196F3' : '#ccc', flex: 1 }"
            >Show All</button>
            <button 
              type="button" 
              @click="graphMode = 'none'" 
              :style="{ background: graphMode === 'none' ? '#607D8B' : '#ccc', flex: 1 }"
            >Hide All</button>
          </div>
        </form>
      </div>

      <div id="right-panel" class="panel">
        <h3>Graph</h3>
        <div id="graph">
          <svg 
            ref="svgGraph" 
            width="600" 
            height="600" 
            @click="handleGraphClick" 
            style="display: block; margin: 0 auto; background-color: white;"
          >
            <!-- Grid Lines -->
            <defs>
              <pattern id="grid" width="50" height="50" patternUnits="userSpaceOnUse">
                <path d="M 50 0 L 0 0 0 50" fill="none" stroke="lightgray" stroke-width="1"/>
              </pattern>
            </defs>
            <rect width="600" height="600" fill="url(#grid)" />

            <line x1="300" y1="0" x2="300" y2="600" stroke="black" stroke-width="2" />
            <line x1="0" y1="300" x2="600" y2="300" stroke="black" stroke-width="2" />
            
            <polygon points="300,0 295,10 305,10" fill="black" />
            <polygon points="600,300 590,295 590,305" fill="black" />

            <!-- Rotatable Group -->
            <g :transform="r < 0 ? 'rotate(180, 300, 300)' : ''">
              <template v-if="absR > 0">
                <path :d="`M 300 300 L 300 ${300 - scale*absR} A ${scale*absR} ${scale*absR} 0 0 1 ${300 + scale*absR} 300 Z`" fill="rgba(0, 0, 255, 0.3)" />
                
                <polygon :points="`300,300 300,${300 - scale*absR/2} ${300 - scale*absR},300`" fill="rgba(0, 0, 255, 0.3)" />
                
                <rect :x="300 - scale*absR/2" :y="300" :width="scale*absR/2" :height="scale*absR" fill="rgba(0, 0, 255, 0.3)" />
              </template>

              <circle
                v-for="point in graphPoints" 
                :key="point.id"
                :cx="300 + point.x * scale" 
                :cy="300 - point.y * scale" 
                r="4" 
                :fill="point.hit ? 'green' : 'red'" 
              />
            </g>

            <text x="310" y="15" font-size="14">Y</text>
            <text x="585" y="290" font-size="14">X</text>

            <template v-if="absR > 0">
               <!-- Positive X -->
              <text :x="300 + scale*absR" y="315" font-size="12" text-anchor="middle">{{ r < 0 ? -r : r }}</text>
              <text :x="300 + scale*absR/2" y="315" font-size="12" text-anchor="middle">{{ (r < 0 ? -r : r)/2 }}</text>
              
              <!-- Negative X -->
              <text :x="300 - scale*absR/2" y="315" font-size="12" text-anchor="middle">-{{ (r < 0 ? -r : r)/2 }}</text>
              <text :x="300 - scale*absR" y="315" font-size="12" text-anchor="middle">-{{ r < 0 ? -r : r }}</text>

              <!-- Positive Y -->
              <text x="315" :y="300 - scale*absR" font-size="12" alignment-baseline="middle">{{ r < 0 ? -r : r }}</text>
              <text x="315" :y="300 - scale*absR/2" font-size="12" alignment-baseline="middle">{{ (r < 0 ? -r : r)/2 }}</text>
              
              <!-- Negative Y -->
              <text x="315" :y="300 + scale*absR/2" font-size="12" alignment-baseline="middle">-{{ (r < 0 ? -r : r)/2 }}</text>
              <text x="315" :y="300 + scale*absR" font-size="12" alignment-baseline="middle">-{{ r < 0 ? -r : r }}</text>
              
              <!-- Ticks X -->
              <line :x1="300 + scale*absR" y1="295" :x2="300 + scale*absR" y2="305" stroke="black" />
              <line :x1="300 + scale*absR/2" y1="295" :x2="300 + scale*absR/2" y2="305" stroke="black" />
              <line :x1="300 - scale*absR/2" y1="295" :x2="300 - scale*absR/2" y2="305" stroke="black" />
              <line :x1="300 - scale*absR" y1="295" :x2="300 - scale*absR" y2="305" stroke="black" />

              <!-- Ticks Y -->
              <line x1="295" :y1="300 - scale*absR" x2="305" :y2="300 - scale*absR" stroke="black" />
              <line x1="295" :y1="300 - scale*absR/2" x2="305" :y2="300 - scale*absR/2" stroke="black" />
              <line x1="295" :y1="300 + scale*absR/2" x2="305" :y2="300 + scale*absR/2" stroke="black" />
              <line x1="295" :y1="300 + scale*absR" x2="305" :y2="300 + scale*absR" stroke="black" />
            </template>
          </svg>
        </div>
      </div>

      <div id="bottom-panel" class="panel">
        <h2>Results History</h2>
        <div class="table-container">
          <table id="results-table">
            <thead>
              <tr>
                <th>X</th>
                <th>Y</th>
                <th>R</th>
                <th>Result</th>
                <th>Time</th>
                <th>Exec Time</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="p in displayedPoints" :key="p.id">
                <td>{{ p.x }}</td>
                <td>{{ p.y }}</td>
                <td>{{ p.r }}</td>
                <td :class="p.hit ? 'hit-point' : 'miss-point'">{{ p.hit ? 'Hit' : 'Miss' }}</td>
                <td>{{ new Date(p.checkTime).toLocaleString() }}</td>
                <td>{{ (p.executionTime / 1000000000).toFixed(6) }} s</td>
              </tr>
            </tbody>
          </table>
        </div>
        <div class="pagination-controls" style="margin-top: 10px; display: flex; justify-content: center; gap: 15px; align-items: center;">
          <button @click="prevPage" :disabled="currentPage === 1">Previous</button>
          <span>Page {{ currentPage }} of {{ totalPages || 1 }}</span>
          <button @click="nextPage" :disabled="currentPage >= totalPages">Next</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const username = localStorage.getItem('username')
const token = localStorage.getItem('token')

const x = ref(0)
const y = ref('') // Changed to string for input handling
const r = ref(1)
const points = ref([])
const yError = ref('')
const scale = 50 // Pixels per unit
const currentPage = ref(1)
const pageSize = 5
const graphMode = ref('page') // 'page', 'all', 'none'

const totalPages = computed(() => Math.ceil(points.value.length / pageSize))

const displayedPoints = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  const end = start + pageSize
  return points.value.slice(start, end)
})

const graphPoints = computed(() => {
  if (graphMode.value === 'all') return points.value
  if (graphMode.value === 'none') return []
  return displayedPoints.value
})

const rError = computed(() => {
  if (r.value === 0) return 'R cannot be zero'
  return ''
})

const absR = computed(() => Math.abs(r.value))
const graphSign = computed(() => r.value >= 0 ? 1 : -1)

const nextPage = () => {
  if (currentPage.value < totalPages.value) currentPage.value++
}

const prevPage = () => {
  if (currentPage.value > 1) currentPage.value--
}

const API_URL = '/lab-jsf-app/api/points'

const axiosInstance = axios.create()

axiosInstance.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

const handleYInput = (event) => {
  let val = event.target.value;
  
  val = val.replace(',', '.');
  
  val = val.replace(/[^0-9.-]/g, '');
  
  const parts = val.split('.');
  if (parts.length > 2) {
    val = parts[0] + '.' + parts.slice(1).join('');
  }
  
  if (val.indexOf('-') > 0) {
    val = val.replace(/-/g, ''); 
  }
  
  if (val.includes('.')) {
    const [integer, decimal] = val.split('.');
    if (decimal.length > 15) {
      val = `${integer}.${decimal.slice(0, 15)}`;
    }
  }

  y.value = val;
  validateY();
}

const validateY = () => {
  const val = parseFloat(y.value)
  if (y.value === '' || y.value === '-') {
     yError.value = 'Required'
     return
  }
  if (isNaN(val)) {
    yError.value = 'Must be a number'
  } else if (val < -3 || val > 3) {
    yError.value = 'Must be between -3 and 3'
  } else {
    yError.value = ''
  }
}

const setR = (val) => {
  r.value = val
}

const loadPoints = async () => {
  try {
    const res = await axiosInstance.get(API_URL)
    points.value = res.data
  } catch (e) {
    if (e.response?.status === 401) logout()
  }
}

const checkPoint = async () => {
  if (yError.value || rError.value) return
  
  try {
    const res = await axiosInstance.post(API_URL, {
      x: x.value,
      y: y.value,
      r: r.value
    })
    points.value.unshift(res.data)
  } catch (e) {
    console.error(e)
  }
}

const clearPoints = async () => {
  try {
    await axiosInstance.delete(API_URL)
    points.value = []
  } catch (e) {
    console.error(e)
  }
}

const handleGraphClick = async (event) => {
  if (r.value === 0) {
    alert('R cannot be zero!')
    return
  }

  const svg = event.target.closest('svg')
  const rect = svg.getBoundingClientRect()
  const clickX = event.clientX - rect.left
  const clickY = event.clientY - rect.top

  // Center is now 300, 300 (Canvas 600x600)
  let mathX = (clickX - 300) / scale
  let mathY = (300 - clickY) / scale

  // If graph is rotated (R < 0), invert coordinates to match visual click
  if (r.value < 0) {
    mathX = -mathX
    mathY = -mathY
  }

  try {
    const res = await axiosInstance.post(API_URL, {
      x: parseFloat(mathX.toFixed(2)),
      y: parseFloat(mathY.toFixed(2)),
      r: r.value
    })
    points.value.unshift(res.data)
  } catch (e) {
    console.error(e)
  }
}

const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('username')
  router.push('/')
}

let pollTimer = null
onMounted(() => {
  loadPoints()
  pollTimer = setInterval(loadPoints, 2000)
})

onUnmounted(() => {
  if (pollTimer) clearInterval(pollTimer)
})
</script>

<style scoped>
</style>
