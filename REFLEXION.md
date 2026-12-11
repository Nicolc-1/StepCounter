# Preguntas de Reflexión - Step Counter

Respuestas a las 5 preguntas de reflexión sobre la implementación del contador de pasos en Android.

---

### 1. ¿Cuál es la diferencia entre `Sensor.TYPE_STEP_COUNTER` y `Sensor.TYPE_STEP_DETECTOR`?

* **`Sensor.TYPE_STEP_COUNTER`**:
  * Devuelve el total acumulado de pasos desde el último reinicio (*boot*) del dispositivo como un valor flotante en `event.values[0]`.
  * Diseñado para operar con muy bajo consumo de energía a nivel de hardware/co-procesador de sensores.
  * Agrupa las lecturas (*batching*) para reducir la frecuencia de eventos hacia la CPU y ahorrar batería.
  * Requiere guardar un punto de referencia (*baseline*) en la aplicación para calcular pasos diarios o por intervalo de tiempo.

* **`Sensor.TYPE_STEP_DETECTOR`**:
  * Emite un evento en tiempo real por cada paso detectado (con valor constante `1.0`).
  * No almacena un historial ni un conteo acumulado.
  * Produce mayor consumo de batería si se mantiene activo durante períodos extensos debido a la alta frecuencia de interrupciones a la CPU.
  * Es ideal para aplicaciones que requieren retroalimentación instantánea de cada paso (por ejemplo, juegos o aplicaciones de medición de cadencia exacta).

---

### 2. ¿Por me es necesario solicitar el permiso `ACTIVITY_RECOGNITION` en tiempo de ejecución a partir de Android 10 (API 29)?

* A partir de **Android 10 (API nivel 29)**, la lectura de datos de actividad física se clasificó como información sensible de privacidad.
* Los sensores de movimiento y contadores de pasos permiten inferir rutinas de salud, desplazamiento y ubicación aproximada del usuario.
* Por este motivo, el sistema operativo exige:
  1. Declarar `<uses-permission android:name="android.permission.ACTIVITY_RECOGNITION" />` en el archivo `AndroidManifest.xml`.
  2. Solicitar explícitamente el permiso en tiempo de ejecución al usuario mediante `requestPermissions(...)`.
  3. No registrar escuchas en el `SensorManager` hasta que el permiso haya sido concedido.

---

### 3. ¿Cómo maneja la clase `StepStore` el reinicio del teléfono (reboot) cuando el contador del sistema se reinicia a cero?

* El hardware de `Sensor.TYPE_STEP_COUNTER` restablece su contador interno a `0` cada vez que el dispositivo se apaga o reinicia.
* Si la aplicación mantiene un `baseline` previamente guardado en `SharedPreferences` (por ejemplo, 2000 pasos), al reiniciar el teléfono la lectura `totalSinceBoot` será menor que el `baseline` guardado (`totalSinceBoot < baseline`).
* La clase `StepStore` en `StepStore.kt` contempla esta condición en su lógica:
  ```kotlin
  else if (totalSinceBoot < baseline) {
      // El celular se reinició: el contador volvió a cero
      baseline = 0
      save(baseline)
  }
  ```
* Al ajustar el `baseline` a `0`, se evita un valor de pasos negativo y se permite continuar el recuento de pasos correctamente.

---

### 4. ¿Por qué se registra el `SensorEventListener` en `onResume()` y se desregistra en `onPause()`?

* **Gestión de Recursos y Consumo de Batería**: Mantener un listener activado permanentemente en segundo plano agota la batería del dispositivo innecesariamente cuando el usuario no está viendo la aplicación.
* **Integridad con el Ciclo de Vida de Android**:
  * En **`onResume()`**: La interfaz es visible e interactiva. Es el momento adecuado para activar `sensorManager.registerListener(...)` y reflejar las lecturas en la pantalla.
  * En **`onPause()`**: La actividad pierde el foco o se oculta. Se llama a `sensorManager.unregisterListener(this)` para liberar la conexión con el sensor de hardware y suspender el procesamiento de eventos.

---

### 5. ¿Cómo se garantiza que el conteo de pasos se reinicie al comenzar un nuevo día?

* `StepStore` persiste la fecha actual en formato texto `"yyyy-MM-dd"` (mediante `SimpleDateFormat`) y el `baseline` correspondiente en `SharedPreferences`.
* Cada vez que se recibe un evento del sensor en `onSensorChanged(...)`, se calcula el conteo llamando a `store.stepsToday(totalSinceBoot)`.
* Dentro de esa función se realiza la validación:
  ```kotlin
  if (savedDate != today() || baseline < 0) {
      // Día nuevo o primera vez: empezamos desde el total actual
      baseline = totalSinceBoot
      save(baseline)
  }
  ```
* Si la fecha guardada no coincide con la fecha del día actual, `StepStore` establece el nuevo `baseline` igual al valor total actual del sensor y guarda la nueva fecha, haciendo que `totalSinceBoot - baseline` comience en `0` para el nuevo día.
