import os

metadata = {
    "en-US": {
        "title": "BeatWeave: Novel Beat Sheet",
        "short": "Tactile corkboard, character web & word sprints for offline writers.",
        "full": "BeatWeave is the ultimate offline creative writing studio for novelists, screenwriters, and storytellers.\n\nKey Features:\n- Infinite 2D Compose Canvas Corkboard: Arrange scenes, beats, and plot threads spatially.\n- Spring-Directed Character Relationship Web: Visualize alliances, conflicts, and tensions.\n- Word-Sprint Streak Timer: 15, 30, and 45-minute focused writing sprints.\n- Glance Home Screen Widget & App Shortcuts.\n- Offline Markdown, Fountain, CSV, and JSON exports.\n\nPro Features:\n- Gemini 2.5 Flash Continuity Auditor & photo OCR.\n- PDF Treatment & Scrivener OPML+Fountain ZIP archives.\n- Multi-book vault & optional Google Sign-In Firestore cloud sync.\n\nZero ads, 100% offline-first privacy.",
        "changelog": "v1.0.0 initial release: infinite canvas corkboard, character web, word sprints, glance widget, and markdown/fountain export."
    },
    "es-ES": {
        "title": "BeatWeave: Estructura de Novela",
        "short": "Corcho táctil, red de personajes y sprints de palabras sin conexión.",
        "full": "BeatWeave es el estudio definitivo de escritura creativa sin conexión para novelistas, guionistas y narradores.\n\nCaracterísticas principales:\n- Tablero de corcho infinito 2D en Compose: organiza escenas y tramas espacialmente.\n- Red de relaciones de personajes dirigida por resortes.\n- Temporizador de sprints de escritura de 15, 30 y 45 minutos.\n- Widget de pantalla de inicio Glance y accesos directos.\n- Exportaciones en Markdown, Fountain, CSV y JSON.\n\nFunciones Pro:\n- Auditor de continuidad Gemini 2.5 Flash y OCR de fotos.\n- Tratamiento en PDF y archivos ZIP de Scrivener OPML+Fountain.\n- Bóveda de múltiples libros y sincronización opcional con Firestore.\n\nSin anuncios, 100% privado y sin conexión.",
        "changelog": "Lanzamiento inicial v1.0.0: corcho infinito, red de personajes, sprints y exportación."
    },
    "pt-BR": {
        "title": "BeatWeave: Roteiro e Enredo",
        "short": "Mural tátil, teia de personagens e sprints de escrita offline.",
        "full": "BeatWeave é o estúdio de escrita criativa offline definitivo para romancistas e roteiristas.\n\nRecursos principais:\n- Mural Canvas 2D infinito: organize cenas e beats espacialmente.\n- Teia de relacionamento de personagens.\n- Cronômetro de sprint de palavras de 15, 30 e 45 minutos.\n- Widget Glance para tela inicial e atalhos.\n- Exportações em Markdown, Fountain, CSV e JSON.\n\nRecursos Pro:\n- Auditor de continuidade Gemini 2.5 Flash e OCR de fotos.\n- Tratamento em PDF e arquivos ZIP Scrivener OPML+Fountain.\n- Cofre multi-livros e sincronização opcional com Firestore.\n\nSem anúncios, 100% privacidade offline.",
        "changelog": "Lançamento inicial v1.0.0: mural infinito, teia de personagens, sprints e exportação."
    },
    "fr-FR": {
        "title": "BeatWeave : Scénario & Roman",
        "short": "Tableau de liège tactile, web de personnages et sprints d'écriture.",
        "full": "BeatWeave est le studio d'écriture créative hors ligne ultime pour les romanciers et scénaristes.\n\nCaractéristiques clés :\n- Tableau de liège infini 2D : organisez scènes et intrigues spatialement.\n- Web de relations de personnages.\n- Minuteur de sprint d'écriture de 15, 30 et 45 minutes.\n- Widget Glance et raccourcis d'application.\n- Exportations Markdown, Fountain, CSV et JSON.\n\nFonctionnalités Pro :\n- Auditeur de continuité Gemini 2.5 Flash et OCR photo.\n- Traitement PDF et archives ZIP Scrivener OPML+Fountain.\n- Coffre multi-livres et sync cloud facultative.\n\nZéro publicité, confidentialité 100% hors ligne.",
        "changelog": "Version initiale v1.0.0 : tableau de liège infini, web de personnages, sprints et export."
    },
    "de-DE": {
        "title": "BeatWeave: Roman & Plot-Board",
        "short": "Taktiles Pinnbrett, Figurennetz & Schreibsprints offline.",
        "full": "BeatWeave ist das ultimative Offline-Kreativschreibstudio für Romanciers und Drehbuchautoren.\n\nHauptmerkmale:\n- Unendliches 2D-Canvas-Pinnbrett: Ordnen Sie Szenen und Beats räumlich an.\n- Federgesteuertes Figurennetz.\n- Schreibsprint-Timer (15, 30, 45 Min.).\n- Glance-Startbildschirm-Widget & App-Verknüpfungen.\n- Markdown-, Fountain-, CSV- und JSON-Exporte.\n\nPro-Funktionen:\n- Gemini 2.5 Flash Kontinuitätsprüfer & Foto-OCR.\n- PDF-Treatment & Scrivener OPML+Fountain ZIPs.\n- Multi-Buch-Tresor & optionale Firestore-Cloud-Sync.\n\nKeine Werbung, 100% offline-erste Privatsphäre.",
        "changelog": "Erstes Release v1.0.0: Unendliches Pinnbrett, Figurennetz, Sprints und Export."
    },
    "it-IT": {
        "title": "BeatWeave: Sceneggiatura",
        "short": "Bacheca tattile, rete di personaggi e sprint di scrittura offline.",
        "full": "BeatWeave è lo studio di scrittura creativa offline definitivo per romanzieri e sceneggiatori.\n\nCaratteristiche principali:\n- Bacheca Canvas 2D infinita: organizza scene e trame spazialmente.\n- Rete di relazioni dei personaggi guidata da molle.\n- Timer per sprint di scrittura da 15, 30 e 45 minuti.\n- Widget Glance per schermata iniziale e collegamenti.\n- Esportazioni in Markdown, Fountain, CSV e JSON.\n\nFunzioni Pro:\n- Revisore di continuità Gemini 2.5 Flash e OCR foto.\n- Treatment in PDF e archivi ZIP Scrivener OPML+Fountain.\n- caveau multi-libro e sincronizzazione cloud opzionale.\n\nSenza pubblicità, privacy offline al 100%.",
        "changelog": "Rilascio iniziale v1.0.0: bacheca infinita, rete di personaggi, sprint ed esportazione."
    },
    "ja-JP": {
        "title": "BeatWeave: 小説プロット＆ビート",
        "short": "オフライン向け触覚コルクボード、相関図＆ワードスプリント。",
        "full": "BeatWeaveは、小説家や脚本家のための究極のオフライン創作執筆スタジオです。\n\n主な機能：\n- 無限2Dキャンバスコルクボード：シーンやビートを空間的に配置。\n- スプリング駆動のキャラクター相関図。\n- 15/30/45分間のワードスプリントストリークタイマー。\n- ホーム画面ウィジェットとアプリショートカット。\n- Markdown、Fountain、CSV、JSONエクスポート。\n\nPro機能：\n- Gemini 2.5 Flash 連続性監査＆写真OCR。\n- PDFトリートメント＆Scrivener OPML+Fountain ZIP。\n- 複数本のvault＆Firestoreクラウド同期（オプション）。\n\n広告なし、完全オフラインプライバシー。",
        "changelog": "v1.0.0 初回リリース：無限キャンバスコルクボード、相関図、ワードスプリント、ウィジェット、エクスポート機能。"
    },
    "ko-KR": {
        "title": "BeatWeave: 소설 플롯 및 비트",
        "short": "오프라인 작가를 위한 코르크보드, 인물 관계망 및 단어 스프린트.",
        "full": "BeatWeave는 소설가, 시나리오 작가를 위한 궁극의 오프라인 창작 글쓰기 스튜디오입니다.\n\n주요 기능:\n- 무한 2D 캔버스 코르크보드: 장면과 비트를 공간적으로 배치.\n- 스프링 유도 인물 관계망.\n- 15/30/45분 집중 단어 스프린트 타이머.\n- 홈 화면 Glance 위젯 및 앱 바로가기.\n- 오프라인 Markdown, Fountain, CSV, JSON 내보내기.\n\nPro 기능:\n- Gemini 2.5 Flash 연속성 감사 및 사진 OCR.\n- PDF 트리트먼트 및 Scrivener OPML+Fountain ZIP 아카이브.\n- 다중 도서 볼트 및 선택적 Firestore 클라우드 동기화.\n\n광고 없음, 100% 오프라인 우선 프라이버시.",
        "changelog": "v1.0.0 초기 릴리스: 무한 캔버스 코르크보드, 인물 관계망, 단어 스프린트, 위젯, 내보내기 기능."
    },
    "zh-CN": {
        "title": "BeatWeave: 小说节拍与大纲",
        "short": "离线小说家的触觉 2D  corkboard、角色关系网与字数冲刺。",
        "full": "BeatWeave 是专为小说家、编剧和故事讲述者打造的终极离线创意写作工作室。\n\n核心功能：\n- 无限 2D 画布 Corkboard：在空间中自由排列场景、节拍和情节。\n- 弹簧力学驱动的角色关系网。\n- 15/30/45 分钟专注字数冲刺定时器。\n- Glance 桌面小部件与应用快捷方式。\n- 离线 Markdown、Fountain、CSV 和 JSON 导出。\n\nPro 功能：\n- Gemini 2.5 Flash 连续性审核与图片 OCR。\n- PDF 故事大纲与 Scrivener OPML+Fountain ZIP 归档。\n- 多书库与可选的 Firestore 云同步。\n\n无广告，100% 离线优先注重隐私。",
        "changelog": "v1.0.0 初始版本：无限画布 corkboard、角色网、字数冲刺、桌面小部件与导出功能。"
    },
    "hi-IN": {
        "title": "BeatWeave: उपन्यास बीट शीट",
        "short": "ऑफ़लाइन लेखकों के लिए कॉर्कबोर्ड, चरित्र वेब और वर्ड स्प्रिंट।",
        "full": "BeatWeave उपन्यासकारों, पटकथा लेखकों और कहानीकारों के लिए परम ऑफ़लाइन रचनात्मक लेखन स्टूडियो है।\n\nमुख्य विशेषताएं:\n- अनंत 2D कैनवास कॉर्कबोर्ड: दृश्यों, बीट्स और प्लॉट थ्रेड्स को व्यवस्थित करें।\n- स्प्रिंग-निर्देशित चरित्र संबंध वेब।\n- 15, 30 और 45 मिनट के केंद्रित वर्ड स्प्रिंट टाइमर।\n- होम स्क्रीन विजेट और ऐप शॉर्टकट।\n- ऑफ़लाइन Markdown, Fountain, CSV और JSON निर्यात।\n\nPro विशेषताएं:\n- Gemini 2.5 Flash निरंतरता ऑडिटर और फोटो OCR।\n- PDF ट्रीटमेंट और Scrivener OPML+Fountain ZIP अभि보ज.\n- मल्टी-बुक वॉल्ट और वैकल्पिक Firestore क्लाउड सिंक।\n\nकोई विज्ञापन नहीं, 100% ऑफ़लाइन-प्रथम गोपनीयता।",
        "changelog": "v1.0.0 प्रारंभिक रिलीज़: अनंत कैनवास कॉर्कबोर्ड, चरित्र वेब, वर्ड स्प्रिंट, विजेट और निर्यात।"
    },
    "id": {
        "title": "BeatWeave: Papan Alur Novel",
        "short": "Papan gabus taktil, web karakter & sprint kata untuk penulis offline.",
        "full": "BeatWeave adalah studio penulisan kreatif offline utama untuk novelis dan penulis skenario.\n\nFitur Utama:\n- Papan Gabus Kanvas 2D Tak Terbatas: Atur adegan dan alur cerita secara spasial.\n- Web Hubungan Karakter Berarah Pegas.\n- Timer Sprint Kata 15, 30, dan 45 menit.\n- Widget Beranda Glance & Pintasan Aplikasi.\n- Ekspor Markdown, Fountain, CSV, dan JSON offline.\n\nFitur Pro:\n- Auditor Kontinuitas Gemini 2.5 Flash & OCR foto.\n- Treatment PDF & arsip ZIP Scrivener OPML+Fountain.\n- Vault multi-buku & sinkronisasi cloud opsional.\n\nTanpa iklan, privasi 100% offline.",
        "changelog": "Rilis awal v1.0.0: papan gabus kanvas tak terbatas, web karakter, sprint kata, widget, dan ekspor."
    },
    "tr-TR": {
        "title": "BeatWeave: Roman Akış Panosu",
        "short": "Çevrimdışı yazarlar için mantar pano, karakter ağı ve kelime sprinti.",
        "full": "BeatWeave, roman yazarları, senaristler ve hikaye anlatıcıları için nihai çevrimdışı yaratıcı yazarlık stüdyosudur.\n\nTemel Özellikler:\n- Sınırsız 2D Canvas Mantar Pano: Sahne, vuruş ve plot ipliklerini mekansal olarak düzenleyin.\n- Yay güdümlü Karakter İlişki Ağı.\n- 15, 30 ve 45 dakikalık odaklanmış kelime sprinti zamanlayıcısı.\n- Glance Ana Ekran Widget'ı ve Uygulama Kısayolları.\n- Çevrimdışı Markdown, Fountain, CSV ve JSON dışa aktarımları.\n\nPro Özellikler:\n- Gemini 2.5 Flash Süreklilik Denetçisi ve foto OCR.\n- PDF Tedavi Belgesi & Scrivener OPML+Fountain ZIP arşivleri.\n- Çoklu kitap kasası ve isteğe bağlı Firestore bulut senkronizasyonu.\n\nReklam yok, %100 çevrimdışı öncelikli gizlilik.",
        "changelog": "v1.0.0 ilk sürüm: sınırsız mantar pano, karakter ağı, kelime sprintleri, widget ve dışa aktarım."
    },
    "ar": {
        "title": "BeatWeave: لوحة نبضات الرواية",
        "short": "لوحة فلين تفاعلية، شبكة شخصيات وسبرنت كلمات للكتاب غير المتصلين.",
        "full": "BeatWeave هو استوديو الكتابة الإبداعية النهائي دون اتصال بالإنترنت للروائيين وكتّاب السيناريو.\n\nالميزات الرئيسية:\n- لوحة فلين لوحة قماشية ثنائية الأبعاد لا نهائية: رتب المشاهد والنبضات مكانياً.\n- شبكة علاقات الشخصيات الموجهة بالزنبرك.\n- مؤقت سبرنت الكلمات لمدة 15 و30 و45 دقيقة.\n- أداة الشاشة الرئيسية Glance واختصارات التطبيق.\n- تصدير Markdown وFountain وCSV وJSON دون اتصال.\n\nميزات Pro:\n- مدقق استمرارية Gemini 2.5 Flash وOCR للصور.\n- معالجة PDF وأرشيف ZIP لـ Scrivener OPML+Fountain.\n- خزنة متعددة الكتب ومزامنة سحابة Firestore اختيارية.\n\nبدون إعلانات، خصوصية أولاً دون اتصال بنسبة 100%.",
        "changelog": "الإصدار الأول v1.0.0: لوحة فلين لا نهائية، شبكة شخصيات، سبرنت كلمات، أداة شاشة رئيسية وتصدير."
    }
}

base_dir = r"D:\App Factory\apps\beat-weave\fastlane\metadata\android"

for locale, data in metadata.items():
    loc_dir = os.path.join(base_dir, locale)
    changelog_dir = os.path.join(loc_dir, "changelogs")
    os.makedirs(changelog_dir, exist_ok=True)
    
    title = data["title"]
    short = data["short"]
    full = data["full"]
    changelog = data["changelog"]
    
    print(f"[{locale}] Title len: {len(title)} (<=30? {len(title)<=30}) | Short len: {len(short)} (<=80? {len(short)<=80}) | Full len: {len(full)} (<=4000? {len(full)<=4000})")
    
    with open(os.path.join(loc_dir, "title.txt"), "w", encoding="utf-8") as f:
        f.write(title)
    with open(os.path.join(loc_dir, "short_description.txt"), "w", encoding="utf-8") as f:
        f.write(short)
    with open(os.path.join(loc_dir, "full_description.txt"), "w", encoding="utf-8") as f:
        f.write(full)
    with open(os.path.join(changelog_dir, "10000.txt"), "w", encoding="utf-8") as f:
        f.write(changelog)

print("All Fastlane metadata generated successfully!")
