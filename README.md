# Step Counter - Aplicación de Contador de Pasos en Android

Aplicación nativa de Android desarrollada en Kotlin que utiliza el sensor de hardware `Sensor.TYPE_STEP_COUNTER` del dispositivo para contar los pasos realizados durante el día actual.

## 📱 Descripción

`StepCounter` registra y muestra en tiempo real la cantidad de pasos caminados en el día. Incluye persistencia de datos mediante `SharedPreferences` para calcular un punto de partida (*baseline*) diario, manejar reinicios del dispositivo y reiniciar el conteo manualmente mediante un botón.

---

## 🛠️ Estructura del Proyecto

```text
StepCounter/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
└── app/
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/example/stepcounter/
        │   ├── MainActivity.kt
        │   └── StepStore.kt
        └── res/
            ├── layout/activity_main.xml
            └── values/strings.xml, themes.xml
```

---

## 🚀 Pasos para Ejecutar la Aplicación

### Requisitos Previos
- **Android Studio** Jellyfish / Koala / Ladybug o superior.
- **JDK**: Java 17 configurado.
- Dispositivo físico Android (con giroscopio/contador de pasos) o un emulador de Android (API 24+).

### Instrucciones
1. **Clonar o abrir el proyecto** en Android Studio.
2. Permitir que Gradle sincronice las dependencias del proyecto.
3. **Ejecución en Dispositivo Físico**:
   - Conecta el dispositivo vía USB o Wi-Fi ADB.
   - Presiona **Run 'app'** (`Shift + F10`).
   - Acepta el permiso de **Reconocimiento de actividad física** al abrir la app.
   - Camina con el teléfono en la mano o bolsillo para ver incrementar los pasos.
4. **Ejecución en Emulador (Android Virtual Device)**:
   - Inicia un emulador Android.
   - Presiona **Run 'app'**.
   - Haz clic en los tres puntos `...` de la barra lateral del emulador (Extended controls).
   - Ve a la sección **Sensors** -> **Virtual Sensors** / **Additional Sensors**.
   - Simula pasos incrementando el valor del contador o moviendo el dispositivo simulado.

---

## 🧠 Preguntas de Reflexión y Respuestas

### 1. ¿Cuál es la diferencia entre `Sensor.TYPE_STEP_COUNTER` y `Sensor.TYPE_STEP_DETECTOR`?
- **`Sensor.TYPE_STEP_COUNTER`**:
  - Devuelve el número total de pasos acumulados desde el último reinicio del dispositivo (*boot*).
  - Es de bajo consumo energético, ya que el hardware procesa los datos en segundo plano y entrega actualizaciones por lotes (*batching*).
  - Requiere mantener una referencia o *baseline* guardada para calcular los pasos por sesión o por día.
- **`Sensor.TYPE_STEP_DETECTOR`**:
  - Emite un evento con valor `1.0` por cada paso individual detectado en tiempo real.
  - No guarda un total acumulado.
  - Consume más batería al despertar la CPU con mayor frecuencia por cada paso detectado.

### 2. ¿Por qué es necesario solicitar el permiso `ACTIVITY_RECOGNITION` en tiempo de ejecución a partir de Android 10 (API 29)?
- A partir de Android 10 (API 29), Google introdujo el permiso explícito en tiempo de ejecución `android.permission.ACTIVITY_RECOGNITION` por motivos de **privacidad y seguridad del usuario**.
- Los datos de sensores de movimiento permiten inferir patrones de salud, ubicación aproximada y comportamiento del usuario.
- Por ello, la aplicación debe declarar el permiso en el `AndroidManifest.xml` y solicitar la aprobación del usuario antes de registrar escuchas al sensor de pasos.

### 3. ¿Cómo maneja la clase `StepStore` el reinicio del teléfono (reboot) cuando el contador del sistema se reinicia a cero?
- Al reiniciar el teléfono, el valor devuelto por el sensor de hardware (`totalSinceBoot`) se reinicia a `0`.
- La clase `StepStore` compara `totalSinceBoot` con el `baseline` guardado en `SharedPreferences`.
- Si `totalSinceBoot < baseline`, significa que el teléfono se reinició. `StepStore` detecta este escenario, reinicia el `baseline` a `0` y lo guarda:
  ```kotlin
  else if (totalSinceBoot < baseline) {
      baseline = 0
      save(baseline)
  }
  ```
- Esto evita que el conteo de pasos resulte en un valor negativo y permite continuar sumando los nuevos pasos correctamente.

### 4. ¿Por qué se registra el `SensorEventListener` en `onResume()` y se desregistra en `onPause()`?
- Por **eficiencia energética y gestión adecuada del ciclo de vida**.
- Registrar el escucha en `onResume()` asegura que la app reciba eventos cuando la pantalla está activa e interactiva para el usuario.
- Desregistrar el escucha en `onPause()` mediante `sensorManager.unregisterListener(this)` evita que el sensor continúe consumiendo batería cuando la aplicación se encuentra en segundo plano o pausada.

### 5. ¿Cómo se garantiza que el conteo de pasos se reinicie al comenzar un nuevo día?
- `StepStore` guarda la fecha del último registro en formato `"yyyy-MM-dd"` (`KEY_DATE`) y el `baseline` (`KEY_BASELINE`) en `SharedPreferences`.
- Al recibir una lectura del sensor, `StepStore.stepsToday(...)` verifica si la fecha actual `today()` coincide con la fecha guardada `savedDate`.
- Si la fecha cambió (ej. de ayer a hoy), actualiza el `baseline` igualándolo al `totalSinceBoot` del momento y guarda la nueva fecha:
  ```kotlin
  if (savedDate != today() || baseline < 0) {
      baseline = totalSinceBoot
      save(baseline)
  }
  ```
- Con este mecanismo, el cálculo `totalSinceBoot - baseline` inicia en `0` de forma automática al comenzar un nuevo día.

---

## 📋 Entregable y Repositorio GitHub
- **URL del Repositorio**: [https://github.com/Nicolc-1/StepCounter](https://github.com/Nicolc-1/StepCounter)
- **Acceso**: Repositorio público.
- **Verificación**: Abrir en ventana de incógnito para verificar acceso sin sesión iniciada.
