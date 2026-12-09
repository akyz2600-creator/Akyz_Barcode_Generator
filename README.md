# Akyz_Barcode_Generator

App Android nativa (Kotlin + Jetpack Compose) para generar códigos de barras **Code 39** a partir de números de serie escritos a mano, de 1 a 99 por lote, y exportarlos a un PDF. Funciona sin conexión y no pide ningún permiso.

## Instalar el APK

1. En GitHub abre la pestaña **Actions** y entra en la ejecución más reciente con marca verde.
2. En **Artifacts** descarga `Akyz_Barcode_Generator-debug-apk` (necesitas iniciar sesión en GitHub).
3. Descomprime el ZIP y abre `app-debug.apk` en el teléfono. Android pedirá permitir la instalación desde esa app.

Si Android rechaza una actualización, desinstala la versión anterior: cada compilación de CI usa una firma de depuración distinta.

## Uso

1. Elige la cantidad (1–99) con − / + o escribiéndola, y pulsa **Comenzar**.
2. Escribe cada serie (Barcode 1, Barcode 2, …) y pulsa **Generar códigos**.
3. Recorre los códigos con **Anterior** / **Siguiente**.
4. **Guardar PDF** abre el selector de documentos; **Compartir PDF** abre el menú de compartir. También puedes compartir o guardar cada código como PNG.
5. **Editar series** o la flecha de regreso vuelven atrás sin borrar lo escrito.

### Caracteres admitidos

`A–Z` (solo mayúsculas), `0–9`, espacio y `- . $ / + %`. Máximo 32 caracteres.

La app **nunca modifica** una serie: no convierte a mayúsculas ni recorta espacios. Si algo no es válido, lo indica en el campo. El teclado propone mayúsculas por defecto.

## Formato del PDF

- Tamaño Carta, márgenes de 0.5", 2 columnas × 6 filas (12 por página; 99 códigos = 9 páginas).
- Barras vectoriales en negro puro, 60 pt (21 mm) de alto, zona silenciosa de 10 módulos a cada lado.
- Número de serie legible debajo de cada código.

**Imprime al 100 % (tamaño real).** Reducir la escala adelgaza las barras.

## Compilar

Requisitos: JDK 17 y Android SDK 36 (o Android Studio reciente).

```bash
./gradlew assembleDebug              # APK en app/build/outputs/apk/debug/
./gradlew testDebugUnitTest          # Code 39 y distribución del PDF
./gradlew connectedDebugAndroidTest  # PDF real y flujo (requiere dispositivo o emulador)
```

GitHub Actions (`.github/workflows/android.yml`) hace todo esto en cada push.

## Estructura

```
app/src/main/java/com/akyz/barcodegenerator/
  barcode/Code39.kt          validación y codificación con ZXing
  pdf/PdfLayout.kt           medidas de la página
  pdf/BarcodePdfWriter.kt    PDF con android.graphics.pdf.PdfDocument
  share/Exporter.kt          guardar, compartir y PNG
  ui/                        pantallas Compose y ViewModel
```

Requiere Android 7.0 (API 24) o superior.
