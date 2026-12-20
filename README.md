# CRTsim 0.9

[Descargar APK / Download APK](https://github.com/streetdragoonsii/CRT-Consolas/releases/download/v0.9/CRTsim-09.apk) · [Código / Source](./Codigo-CRTsim-09.zip)

## Español

Superposición estática para Android TV. Instala la APK y permite mostrar contenido sobre otras aplicaciones. No necesita leer la señal HDMI.

- **Modelo TV** abre la lista de ajustes. Cada uno de los 15 modelos combina máscara y líneas. Puedes retocar cada valor por separado y guardar el resultado en Perfiles.
- **Suavizado** ofrece Sin suavizar, Promedio, Nítido, Fino, Coseno y Gaussiano. Para Neo Geo prueba 224 líneas con Nítido o Fino.
- Al abrir PREVIEW, CRTsim consulta la [versión estable de GitHub](https://github.com/streetdragoonsii/CRT-Consolas/releases/latest) una vez cada 24 horas. Si falla, puede reintentarlo al abrir la app pasada una hora. En **Perfiles > Buscar actualizaciones** puedes consultar antes y abrir GitHub. La descarga e instalación son manuales. La capa de juego no consulta Internet.
- En PREVIEW, usa ↑ ↓ para elegir una fila y ← → para ajustarla. En **Idioma**, cambia entre español e inglés. La primera vez sigue el idioma de Android, con inglés como alternativa.
- En **Máscara**, recorre 15 modelos, tres patrones clásicos y la opción sin máscara. Ajusta la fuerza RGB y la escala. Los perfiles anteriores conservan sus identificadores. En **Perfiles**, pulsa una flecha lateral para cargar o guardar.
- Pulsa **OK** para aplicar sobre todas las entradas. Selecciona la fuente desde el televisor. Para retirar el filtro, abre CRTsim o apaga la pantalla.
- Las líneas son manuales. En una interfaz de 1080p puedes usar hasta 540 líneas. Para Neo Geo prueba 224 líneas y escala 1x.

## English

Static overlay for Android TV. Install the APK and allow display over other apps. HDMI video is never sampled.

- **TV model** is the first row. Each of the 15 presets combines a mask and scanlines. Adjust them independently and save the result in Profiles.
- **Smoothing** offers Hard, Area, Sharp, Fine, Cosine and Gaussian. Try Sharp or Fine at 224 lines for Neo Geo.
- Opening PREVIEW checks the latest stable GitHub release once per day. After a failed check it can retry on launch after an hour. Use **Profiles > Check for updates** to check manually and open GitHub. Downloads and installation are manual. The overlay makes no network requests.
- In PREVIEW use ↑ ↓ to select a row and ← → to change it. **Language** switches between English and Spanish independently of console profiles.
- **Mask** cycles through 15 TV presets, three classic patterns and Off. Adjust RGB strength and scale. Press a side arrow on **Profiles** to load or save.
- Press **OK** to apply across inputs. Select the source on the TV. Reopen CRTsim or turn off the screen to remove the overlay.
- Choose lines manually. A 1080p interface supports up to 540 lines. For Neo Geo try 224 lines at 1x.

## Modelos y referencias / Models and sources

Las fichas documentan el tipo de tubo. El tamaño, el color y la intensidad son interpretaciones visuales. No se simulan las propiedades físicas de cada televisor.

The linked specifications identify mask families. Pitch, tint and strength are artistic approximations. The overlay cannot reproduce the physical behavior of each tube.

| Modelo / Model | Máscara / Mask |
| --- | --- |
| [Sony Trinitron KV-27FV310](https://crtdatabase.com/crts/sony/sony-kv-27fv310) | Rejilla de apertura / Aperture grille |
| [Sony Trinitron KV-36FV310](https://crtdatabase.com/crts/sony/sony-kv-36fv310) | Rejilla de apertura / Aperture grille |
| [Sony Trinitron KV-13M20](https://crtdatabase.com/crts/sony/sony-kv-13m20) | Rejilla de apertura / Aperture grille |
| [Sony Trinitron KV-20M40](https://crtdatabase.com/crts/sony/sony-kv-20m40) | Rejilla de apertura / Aperture grille |
| [JVC AV-27D302](https://crtdatabase.com/crts/jvc/jvc-av-27d302) | Ranuras / Slot mask |
| [JVC AV-32D302](https://crtdatabase.com/crts/jvc/jvc-av-32d302) | Ranuras / Slot mask |
| [JVC AV-36D303](https://crtdatabase.com/crts/jvc/jvc-av-36d303) | Ranuras / Slot mask |
| [Toshiba 14AF43](https://crtdatabase.com/crts/toshiba/toshiba-14af43) | Ranuras / Slot mask |
| [Toshiba 20AF46](https://crtdatabase.com/crts/toshiba/toshiba-20af46) | Ranuras / Slot mask |
| [Panasonic CT-27SL14](https://crtdatabase.com/crts/panasonic/panasonic-ct-27sl14) | Ranuras / Slot mask |
| [Panasonic CT-20SL15](https://crtdatabase.com/crts/panasonic/panasonic-ct-20sl15) | Ranuras / Slot mask |
| [Panasonic CT-32SL15](https://crtdatabase.com/crts/panasonic/panasonic-ct-32sl15) | Ranuras / Slot mask |
| [Philips 27PT543S37A](https://crtdatabase.com/crts/philips/philips-27pt543s37a) | Ranuras / Slot mask |
| [Philips 20PT6341/37](https://crtdatabase.com/crts/philips/philips-20pt6341-37) | Ranuras / Slot mask |
| [Philips 27PS55 S121](https://crtdatabase.com/crts/philips/philips-27ps55-s121) | Ranuras / Slot mask |

Android 8+ · Java 8 · Android SDK 34 · Xiaomi Mi TV 4S

SHA-256 `683d2059b87e328e67da91770ee35e29690eff2b330b421f1a6898eccb055231`
