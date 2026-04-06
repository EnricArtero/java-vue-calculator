# Personal Project Calculator

Full-stack personal calculator project with:

- a Java console backend built to practice core programming fundamentals
- a Vue 3 frontend with a polished responsive UI
- features such as operation history, last result, memory controls, keyboard support, and local persistence

## Project Structure

```text
backend/   Java console calculator
frontend/  Vue 3 + Vite frontend calculator
```

## Backend

The backend is a Java console application organized into small focused classes:

- `Main.java`: application flow and input handling
- `Calculadora.java`: arithmetic operations
- `Menu.java`: menu rendering and option validation
- `Historial.java`: operation history management

### Run the backend

```powershell
cd backend
javac Main.java Calculadora.java Menu.java Historial.java
java backend.Main
```

## Frontend

The frontend is a Vue 3 application created with Vite. It includes:

- responsive calculator layout
- dynamic display and keypad
- keyboard shortcuts
- recent history panel
- memory actions (`MS`, `MR`, `MC`)
- localStorage persistence

### Run the frontend

```powershell
cd frontend
npm install
npm run dev
```

### Build the frontend

```powershell
cd frontend
npm run build
```

## Why This Project

This repository documents a personal learning project built step by step, starting from a Java console calculator and evolving into a more complete frontend application. The goal is to show progression, clean structure, and practical problem solving.

## Tech Stack

- Java
- Vue 3
- Vite
- CSS

