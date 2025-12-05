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
        </form>
      </div>

      <div id="right-panel" class="panel">
        <h3>Graph</h3>
        <div id="graph">
          <svg 
            ref="svgGraph" 
            width="400" 
            height="400" 
            @click="handleGraphClick" 
            style="display: block; margin: 0 auto; background-color: white;"
          >
            <!-- Grid Lines -->
            <defs>
              <pattern id="grid" width="50" height="50" patternUnits="userSpaceOnUse">
                <path d="M 50 0 L 0 0 0 50" fill="none" stroke="lightgray" stroke-width="1"/>
              </pattern>
            </defs>
            <rect width="400" height="400" fill="url(#grid)" />

            <!-- Axes -->
            <line x1="200" y1="0" x2="200" y2="400" stroke="black" stroke-width="2" />
            <line x1="0" y1="200" x2="400" y2="200" stroke="black" stroke-width="2" />
            
            <!-- Arrows -->
            <polygon points="200,0 195,10 205,10" fill="black" />
            <polygon points="400,200 390,195 390,205" fill="black" />

            <!-- Dynamic Shapes based on R -->
            <template v-if="r > 0">
              <!-- Q1: Quarter Circle -->
              <path :d="`M 200 200 L 200 ${200 - scale*r} A ${scale*r} ${scale*r} 0 0 1 ${200 + scale*r} 200 Z`" fill="rgba(0, 0, 255, 0.3)" />
              
              <!-- Q2: Triangle -->
              <polygon :points="`200,200 200,${200 - scale*r/2} ${200 - scale*r},200`" fill="rgba(0, 0, 255, 0.3)" />
              
              <!-- Q3: Rectangle -->
              <rect :x="200 - scale*r/2" :y="200" :width="scale*r/2" :height="scale*r" fill="rgba(0, 0, 255, 0.3)" />
            </template>

            <!-- Axis Labels -->
            <text x="210" y="15" font-size="14">Y</text>
            <text x="385" y="190" font-size="14">X</text>

            <!-- Dynamic R Labels -->
            <template v-if="r > 0">
              <!-- X Axis Labels -->
              <text :x="200 + scale*r" y="215" font-size="12" text-anchor="middle">{{ r }}</text>
              <text :x="200 + scale*r/2" y="215" font-size="12" text-anchor="middle">{{ r/2 }}</text>
              <text :x="200 - scale*r/2" y="215" font-size="12" text-anchor="middle">-{{ r/2 }}</text>
              <text :x="200 - scale*r" y="215" font-size="12" text-anchor="middle">-{{ r }}</text>

              <!-- Y Axis Labels -->
              <text x="215" :y="200 - scale*r" font-size="12" alignment-baseline="middle">{{ r }}</text>
              <text x="215" :y="200 - scale*r/2" font-size="12" alignment-baseline="middle">{{ r/2 }}</text>
              <text x="215" :y="200 + scale*r/2" font-size="12" alignment-baseline="middle">-{{ r/2 }}</text>
              <text x="215" :y="200 + scale*r" font-size="12" alignment-baseline="middle">-{{ r }}</text>
              
              <!-- Tick Marks -->
              <line :x1="200 + scale*r" y1="195" :x2="200 + scale*r" y2="205" stroke="black" />
              <line :x1="200 + scale*r/2" y1="195" :x2="200 + scale*r/2" y2="205" stroke="black" />
              <line :x1="200 - scale*r/2" y1="195" :x2="200 - scale*r/2" y2="205" stroke="black" />
              <line :x1="200 - scale*r" y1="195" :x2="200 - scale*r" y2="205" stroke="black" />

              <line x1="195" :y1="200 - scale*r" x2="205" :y2="200 - scale*r" stroke="black" />
              <line x1="195" :y1="200 - scale*r/2" x2="205" :y2="200 - scale*r/2" stroke="black" />
              <line x1="195" :y1="200 + scale*r/2" x2="205" :y2="200 + scale*r/2" stroke="black" />
              <line x1="195" :y1="200 + scale*r" x2="205" :y2="200 + scale*r" stroke="black" />
            </template>

            <!-- Points -->
            <circle 
              v-for="point in points" 
              :key="point.id"
              :cx="200 + point.x * scale" 
              :cy="200 - point.y * scale" 
              r="4" 
              :fill="point.hit ? 'green' : 'red'" 
            />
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
              <tr v-for="p in points" :key="p.id">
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
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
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
const rError = ref('')
const scale = 50 // Pixels per unit

const API_URL = 'http://localhost:8080/lab-jsf-app/api/points'

const axiosInstance = axios.create({
  headers: { Authorization: `Bearer ${token}` }
})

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
  if (val <= 0) {
    rError.value = 'R must be positive'
  } else {
    rError.value = ''
  }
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
  if (r.value <= 0) {
    alert('Please select a positive Radius first!')
    return
  }

  const svg = event.target.closest('svg')
  const rect = svg.getBoundingClientRect()
  const clickX = event.clientX - rect.left
  const clickY = event.clientY - rect.top

  
  const mathX = (clickX - 200) / scale
  const mathY = (200 - clickY) / scale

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

onMounted(loadPoints)
</script>

<style scoped>
</style>
