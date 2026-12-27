import os

metadata = {
    "es-ES": {
        "title": "BeatWeave: Novela y Guión",
        "short": "Corcho táctil, red de personajes y sprints de palabras sin conexión.",
        "full": "BeatWeave es el estudio definitivo de escritura creativa sin conexión para novelistas, guionistas y narradores.\n\nCaracterísticas principales:\n- Tablero de corcho infinito 2D en Compose: organiza escenas y tramas espacialmente.\n- Red de relaciones de personajes dirigida por resortes.\n- Temporizador de sprints de escritura de 15, 30 y 45 minutos.\n- Widget de pantalla de inicio Glance y accesos directos.\n- Exportaciones en Markdown, Fountain, CSV y JSON.\n\nFunciones Pro:\n- Auditor de continuidad Gemini 2.5 Flash y OCR de fotos.\n- Tratamiento en PDF y archivos ZIP de Scrivener OPML+Fountain.\n- Bóveda de múltiples libros y sincronización opcional con Firestore.\n\nSin anuncios, 100% privado y sin conexión.",
        "changelog": "Lanzamiento inicial v1.0.0: corcho infinito, red de personajes, sprints y exportación."
    }
}

base_dir = r"D:\App Factory\apps\beat-weave\fastlane\metadata\android"

for locale, data in metadata.items():
    loc_dir = os.path.join(base_dir, locale)
    title = data["title"]
    print(f"[{locale}] Title len: {len(title)} (<=30? {len(title)<=30})")
    with open(os.path.join(loc_dir, "title.txt"), "w", encoding="utf-8") as f:
        f.write(title)

print("Fixed es-ES title successfully!")
