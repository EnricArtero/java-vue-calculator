# java-vue-calculator

A personal calculator project built in two stages:

- a Java console backend created to practice programming fundamentals
- a Vue 3 frontend designed as a polished, responsive calculator experience

The repository shows the evolution from a terminal-based calculator to a more complete frontend application with state, memory, history, and keyboard support.

## Features

### Java backend

- Basic arithmetic operations
- Input validation for numeric values
- Operation history
- Last-result tracking
- Calculator memory flow through menu-driven interaction

### Vue frontend

- Responsive calculator layout
- Real-time display updates
- Basic operations and percentage handling
- Memory actions: `MS`, `MR`, `MC`
- Recent history panel
- Keyboard shortcuts
- Persistent state with `localStorage`

## Tech Stack

- Java
- Vue 3
- Vite
- CSS

## Project Structure

```text
backend/   Java console calculator
frontend/  Vue 3 + Vite frontend calculator
```

## Getting Started

### Backend

Run the Java console application:

```powershell
cd backend
javac Main.java Calculadora.java Menu.java Historial.java
java backend.Main
```

### Frontend

Install dependencies and start the Vue app:

```powershell
cd frontend
npm install
npm run dev
```

Create a production build:

```powershell
cd frontend
npm run build
```

## Backend Design

The backend is intentionally split into small focused classes:

- `Main.java`: program flow and interaction wiring
- `Calculadora.java`: arithmetic operations
- `Menu.java`: menu display and option validation
- `Historial.java`: history storage and rendering

## Frontend Design

The frontend is implemented as a Vue single-page app with:

- a custom calculator layout
- reusable button-driven interaction
- persistent calculator state
- responsive behavior for desktop and smaller screens

## Project Goal

This project was built as a personal learning exercise with a deliberate step-by-step approach. The objective was not only to finish a calculator, but to practice:

- programming fundamentals in Java
- code organization
- UI implementation with Vue
- moving from console logic to frontend interaction

## License

This project is licensed under the MIT License. See the `LICENSE` file for details.

