# Política de Privacidad — BeatWeave

**Fecha de vigencia:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Aplicación:** BeatWeave (`com.northfield.beatweave`)  
**Contacto de Soporte:** `89 Queens Head Road, Birmingham, UK` · `+447821354276`

## 1. Arquitectura Offline-First y Cero Cuentas Forzadas
BeatWeave está diseñado para operar **100% sin conexión** por defecto. Tus novelas, tarjetas de ritmos de Blake Snyder, gráficos de relaciones de personajes, temporizadores de sprint y rachas de escritura se almacenan localmente en tu dispositivo en una base de datos Room SQLite en el dispositivo y preferencias de Jetpack DataStore. BeatWeave no requiere **creación obligatoria de cuentas** y muestra **cero publicidad de terceros**.

## 2. Política de Permisos
BeatWeave solicita **cero permisos sensibles en tiempo de ejecución** (sin ubicación, micrófono, contactos o permisos de almacenamiento persistente). Cuando eliges escanear una tarjeta física o importar/exportar un archivo de manuscrito, BeatWeave utiliza el Selector de Fotos del sistema sin permisos (`PickVisualMedia`) y el Marco de Acceso al Almacenamiento (`OpenDocument` / `FileProvider`) para que solo se acceda al archivo o imagen exacto que selecciones explícitamente.

## 3. Inicio de Sesión Opcional con Google y Sincronización en la Nube (Pro)
Si inicias sesión opcionalmente con Google en **Studio Vault**, BeatWeave utiliza Google Credential Manager y Firebase Authentication (inquilino de Identity Platform `beat-weave-kc2dx`) para autenticar tu cuenta y sincronizar tus registros de historias (`novels`, `beat_cards`, `character_nodes`, `character_edges`, `word_sprints`, preferencias y resúmenes de auditoría de IA) en una base de datos Cloud Firestore aislada por inquilino (`beat-weave`) bajo tu ruta de usuario privada `/users/{uid}/`. Puedes cerrar sesión o continuar sin conexión en cualquier momento.

## 4. Auditor de Continuidad Opcional Gemini 2.5 Flash (Pro)
Cuando ejecutas explícitamente **Run Beat-Gap Audit** o **Scan Index Card**, BeatWeave envía tu JSON de hoja de ritmos actual o la imagen de la tarjeta de índice seleccionada a Firebase AI Logic de Google (`gemini-2.5-flash`) únicamente para devolver diagnósticos de continuidad o transcribir tu tarjeta. Cuando está sin conexión o sin configurar, BeatWeave ejecuta diagnósticos estructurales locales deterministas en el dispositivo sin transmitir datos.

## 5. Google Play Billing
Las suscripciones opcionales (`beatweave_pro_monthly`, `beatweave_pro_yearly`) y los desbloqueos de por vida (`beatweave_pro_lifetime`) son procesados exclusivamente por Google Play Billing. Northfield Software LTD nunca recibe ni almacena los detalles de tu tarjeta de pago.

## 6. Retención y Eliminación de Datos
Los datos de historias locales permanecen en tu dispositivo hasta que elimines un proyecto o desinstales la aplicación. Para solicitar la eliminación de registros opcionales sincronizados en la nube de Firestore, contacta a `maanindersinghsidhu@gmail.com`.
