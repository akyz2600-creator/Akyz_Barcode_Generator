# Estado del proyecto

Versión 1.0.0 · 9 de diciembre de 2026

## Funciones terminadas

- Pantalla principal con identidad AKYZ y selector 1–99.
- Campos dinámicos con validación; los datos se conservan al regresar, cambiar la cantidad, rotar la pantalla o si Android cierra la app en segundo plano.
- Code 39 real con ZXing, sin modificar las series.
- Visor individual con anterior/siguiente e indicador de posición.
- PDF a dos columnas con `PdfDocument`: guardar con el selector de Android y compartir.
- Compartir y guardar cada código como PNG.
- Sin permisos, sin red, sin Firebase.

## Verificación (GitHub Actions)

- Compilación del APK de depuración y lint.
- Pruebas unitarias: codificar y decodificar todos los caracteres, longitud máxima, 99 series, validaciones y márgenes del PDF.
- Pruebas en emulador (API 34): se genera el PDF real, se rasteriza a 300 ppp y se decodifican con ZXing los 99 códigos; además, flujo de captura, navegación, edición y creación de 99 campos.

## No verificado

- Escaneo con un lector físico sobre papel impreso o sobre la pantalla del teléfono.
- Revisión visual del diseño en un teléfono real.
- Selector de documentos y menú de compartir (dependen de apps del sistema; no tienen prueba automática).
- La variante `release` (el APK publicado es de depuración).

## Limitaciones

- Máximo 32 caracteres por serie, para que las barras impresas en media página no bajen de unos 0.2 mm. Las series muy largas requieren un buen lector e impresora.
- Sin dígito verificador (es opcional en Code 39).
- Un lector configurado en modo *Full ASCII* puede interpretar de otra forma las combinaciones con `$ / + %`.
- Solo tamaño Carta.
- No hay historial: el lote actual no se conserva si cierras la app deslizándola de recientes.
- El APK de CI no tiene firma estable; para distribuirlo o actualizar sin desinstalar hace falta una firma propia.
