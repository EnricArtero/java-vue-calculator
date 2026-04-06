<script setup>
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'

const STORAGE_KEY = 'personal-project-calculator-state'
const MAX_HISTORY_ITEMS = 8

const digitButtons = ['7', '8', '9', '4', '5', '6', '1', '2', '3', '0']
const operatorButtons = [
  { label: '/', value: '/' },
  { label: 'x', value: '*' },
  { label: '-', value: '-' },
  { label: '+', value: '+' },
]

const storedState = loadState()

const displayValue = ref(storedState.displayValue)
const previousValue = ref(storedState.previousValue)
const pendingOperator = ref(storedState.pendingOperator)
const waitingForNextOperand = ref(storedState.waitingForNextOperand)
const history = ref(storedState.history)
const memoryValue = ref(storedState.memoryValue)
const hasMemory = ref(storedState.hasMemory)
const hasCalculated = ref(storedState.hasCalculated)
const statusMessage = ref(storedState.statusMessage)

const expressionText = computed(() => {
  if (previousValue.value === null || !pendingOperator.value) {
    return hasCalculated.value ? 'Resultado listo' : 'Nueva operacion'
  }

  return `${formatHistoryNumber(previousValue.value)} ${showOperator(pendingOperator.value)}`
})

const memoryText = computed(() => {
  if (!hasMemory.value) {
    return 'Memoria vacia'
  }

  return `M ${formatHistoryNumber(memoryValue.value)}`
})

function loadState() {
  const fallback = {
    displayValue: '0',
    previousValue: null,
    pendingOperator: null,
    waitingForNextOperand: false,
    history: [],
    memoryValue: 0,
    hasMemory: false,
    hasCalculated: false,
    statusMessage: 'Lista para calcular',
  }

  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    if (!raw) {
      return fallback
    }

    const parsed = JSON.parse(raw)

    return {
      ...fallback,
      ...parsed,
      history: Array.isArray(parsed.history) ? parsed.history.slice(0, MAX_HISTORY_ITEMS) : [],
    }
  } catch {
    return fallback
  }
}

watch(
  [displayValue, previousValue, pendingOperator, waitingForNextOperand, history, memoryValue, hasMemory, hasCalculated, statusMessage],
  () => {
    localStorage.setItem(
      STORAGE_KEY,
      JSON.stringify({
        displayValue: displayValue.value,
        previousValue: previousValue.value,
        pendingOperator: pendingOperator.value,
        waitingForNextOperand: waitingForNextOperand.value,
        history: history.value,
        memoryValue: memoryValue.value,
        hasMemory: hasMemory.value,
        hasCalculated: hasCalculated.value,
        statusMessage: statusMessage.value,
      }),
    )
  },
  { deep: true },
)

onMounted(() => {
  window.addEventListener('keydown', handleKeyboard)
})

onBeforeUnmount(() => {
  window.removeEventListener('keydown', handleKeyboard)
})

function handleKeyboard(event) {
  const { key } = event

  if ((key >= '0' && key <= '9') || key === '.') {
    event.preventDefault()
    inputDigit(key)
    return
  }

  if (key === '+' || key === '-' || key === '*' || key === '/') {
    event.preventDefault()
    chooseOperator(key)
    return
  }

  if (key === 'Enter' || key === '=') {
    event.preventDefault()
    calculateResult()
    return
  }

  if (key === 'Backspace') {
    event.preventDefault()
    deleteLastDigit()
    return
  }

  if (key === 'Escape') {
    event.preventDefault()
    resetCalculator()
  }
}

function inputDigit(digit) {
  if (waitingForNextOperand.value) {
    displayValue.value = digit === '.' ? '0.' : digit
    waitingForNextOperand.value = false
    return
  }

  if (digit === '.' && displayValue.value.includes('.')) {
    return
  }

  if (displayValue.value === '0' && digit !== '.') {
    displayValue.value = digit
    return
  }

  displayValue.value += digit
}

function chooseOperator(nextOperator) {
  const inputValue = Number(displayValue.value)

  if (pendingOperator.value && !waitingForNextOperand.value && previousValue.value !== null) {
    const result = performCalculation(previousValue.value, inputValue, pendingOperator.value)
    if (result === null) {
      return
    }

    addHistory(previousValue.value, inputValue, pendingOperator.value, result)
    displayValue.value = String(result)
    previousValue.value = result
  } else {
    previousValue.value = inputValue
  }

  pendingOperator.value = nextOperator
  waitingForNextOperand.value = true
  hasCalculated.value = false
  statusMessage.value = `Operacion seleccionada: ${showOperator(nextOperator)}`
}

function calculateResult() {
  if (!pendingOperator.value || previousValue.value === null || waitingForNextOperand.value) {
    statusMessage.value = 'No hay una operacion pendiente'
    return
  }

  const currentValue = Number(displayValue.value)
  const result = performCalculation(previousValue.value, currentValue, pendingOperator.value)

  if (result === null) {
    return
  }

  addHistory(previousValue.value, currentValue, pendingOperator.value, result)
  displayValue.value = String(result)
  previousValue.value = null
  pendingOperator.value = null
  waitingForNextOperand.value = true
  hasCalculated.value = true
  statusMessage.value = 'Resultado calculado'
}

function performCalculation(left, right, operator) {
  if (operator === '/' && right === 0) {
    statusMessage.value = 'No se puede dividir entre cero'
    return null
  }

  if (operator === '+') return roundNumber(left + right)
  if (operator === '-') return roundNumber(left - right)
  if (operator === '*') return roundNumber(left * right)
  if (operator === '/') return roundNumber(left / right)

  statusMessage.value = 'Operacion no reconocida'
  return null
}

function toggleSign() {
  if (displayValue.value === '0') {
    return
  }

  displayValue.value = String(Number(displayValue.value) * -1)
}

function convertToPercent() {
  displayValue.value = String(roundNumber(Number(displayValue.value) / 100))
  statusMessage.value = 'Convertido a porcentaje'
}

function resetCalculator() {
  displayValue.value = '0'
  previousValue.value = null
  pendingOperator.value = null
  waitingForNextOperand.value = false
  hasCalculated.value = false
  statusMessage.value = 'Calculadora reiniciada'
}

function deleteLastDigit() {
  if (waitingForNextOperand.value) {
    return
  }

  if (displayValue.value.length <= 1 || (displayValue.value.length === 2 && displayValue.value.startsWith('-'))) {
    displayValue.value = '0'
    return
  }

  displayValue.value = displayValue.value.slice(0, -1)
}

function addHistory(left, right, operator, result) {
  const entry = {
    expression: `${formatHistoryNumber(left)} ${showOperator(operator)} ${formatHistoryNumber(right)}`,
    result: formatHistoryNumber(result),
    id: Date.now(),
  }

  history.value = [entry, ...history.value].slice(0, MAX_HISTORY_ITEMS)
}

function clearHistory() {
  history.value = []
  statusMessage.value = 'Historial borrado'
}

function saveToMemory() {
  memoryValue.value = Number(displayValue.value)
  hasMemory.value = true
  statusMessage.value = 'Resultado guardado en memoria'
}

function recallMemory() {
  if (!hasMemory.value) {
    statusMessage.value = 'No hay valor guardado en memoria'
    return
  }

  displayValue.value = String(memoryValue.value)
  waitingForNextOperand.value = false
  statusMessage.value = 'Memoria recuperada'
}

function clearMemory() {
  memoryValue.value = 0
  hasMemory.value = false
  statusMessage.value = 'Memoria borrada'
}

function formatHistoryNumber(value) {
  const number = Number(value)
  if (Number.isInteger(number)) {
    return String(number)
  }

  return String(roundNumber(number))
}

function roundNumber(value) {
  return Math.round((value + Number.EPSILON) * 1000000) / 1000000
}

function showOperator(operator) {
  if (operator === '*') return 'x'
  return operator
}
</script>

<template>
  <main class="app-shell">
    <section class="hero-copy">
      <p class="hero-copy__eyebrow">Proyecto Personal</p>
      <h1>Calculadora Vue</h1>
      <p class="hero-copy__text">
        Una calculadora de escritorio visual, con memoria, historial y soporte de teclado.
      </p>
      <ul class="hero-copy__list">
        <li>Operaciones basicas y porcentaje</li>
        <li>Historial reciente con persistencia local</li>
        <li>Memoria de calculadora y atajos de teclado</li>
      </ul>
    </section>

    <section class="calculator">
      <header class="calculator__topbar">
        <div>
          <p class="calculator__eyebrow">Interfaz</p>
          <h2 class="calculator__title">Calculadora</h2>
        </div>
        <div class="calculator__badge">{{ memoryText }}</div>
      </header>

      <div class="calculator__screen">
        <span class="calculator__screen-label">{{ expressionText }}</span>
        <p class="calculator__screen-value">{{ displayValue }}</p>
        <p class="calculator__screen-status">{{ statusMessage }}</p>
      </div>

      <div class="calculator__memory">
        <button type="button" @click="saveToMemory">MS</button>
        <button type="button" @click="recallMemory">MR</button>
        <button type="button" @click="clearMemory">MC</button>
        <button type="button" @click="clearHistory">Limpiar historial</button>
      </div>

      <div class="calculator__pad">
        <button type="button" class="calculator__button calculator__button--muted" @click="resetCalculator">C</button>
        <button type="button" class="calculator__button calculator__button--muted" @click="deleteLastDigit">DEL</button>
        <button type="button" class="calculator__button calculator__button--muted" @click="toggleSign">+/-</button>
        <button type="button" class="calculator__button calculator__button--accent" @click="convertToPercent">%</button>

        <button
          v-for="operator in operatorButtons.slice(0, 1)"
          :key="operator.value"
          type="button"
          class="calculator__button calculator__button--operator"
          @click="chooseOperator(operator.value)"
        >
          {{ operator.label }}
        </button>

        <button
          v-for="digit in digitButtons.slice(0, 3)"
          :key="digit"
          type="button"
          class="calculator__button"
          @click="inputDigit(digit)"
        >
          {{ digit }}
        </button>

        <button
          v-for="operator in operatorButtons.slice(1, 2)"
          :key="operator.value"
          type="button"
          class="calculator__button calculator__button--operator"
          @click="chooseOperator(operator.value)"
        >
          {{ operator.label }}
        </button>

        <button
          v-for="digit in digitButtons.slice(3, 6)"
          :key="digit"
          type="button"
          class="calculator__button"
          @click="inputDigit(digit)"
        >
          {{ digit }}
        </button>

        <button
          v-for="operator in operatorButtons.slice(2, 3)"
          :key="operator.value"
          type="button"
          class="calculator__button calculator__button--operator"
          @click="chooseOperator(operator.value)"
        >
          {{ operator.label }}
        </button>

        <button
          v-for="digit in digitButtons.slice(6, 9)"
          :key="digit"
          type="button"
          class="calculator__button"
          @click="inputDigit(digit)"
        >
          {{ digit }}
        </button>

        <button
          v-for="operator in operatorButtons.slice(3, 4)"
          :key="operator.value"
          type="button"
          class="calculator__button calculator__button--operator"
          @click="chooseOperator(operator.value)"
        >
          {{ operator.label }}
        </button>

        <button
          type="button"
          class="calculator__button calculator__button--wide"
          @click="inputDigit(digitButtons[9])"
        >
          {{ digitButtons[9] }}
        </button>

        <button type="button" class="calculator__button" @click="inputDigit('.')">.</button>
        <button type="button" class="calculator__button calculator__button--equals" @click="calculateResult">=</button>
      </div>
    </section>

    <aside class="history-panel">
      <header class="history-panel__header">
        <div>
          <p class="history-panel__eyebrow">Actividad</p>
          <h2>Historial</h2>
        </div>
        <span class="history-panel__count">{{ history.length }}</span>
      </header>

      <div v-if="history.length === 0" class="history-panel__empty">
        Aun no hay operaciones guardadas. Empieza con una suma o una division.
      </div>

      <ul v-else class="history-panel__list">
        <li v-for="entry in history" :key="entry.id" class="history-panel__item">
          <span class="history-panel__expression">{{ entry.expression }}</span>
          <strong class="history-panel__result">= {{ entry.result }}</strong>
        </li>
      </ul>
    </aside>
  </main>
</template>
