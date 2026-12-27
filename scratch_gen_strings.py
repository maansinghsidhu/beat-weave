import os

locales_map = {
    "values-es": {
        "widget_description": "Sigue tu ritmo de novela activo y lanza un maratón de escritura de 15 minutos.",
        "shortcut_sprint_short": "Sprint de 15m",
        "shortcut_sprint_long": "Iniciar sprint de escritura de 15 minutos",
        "shortcut_beat_short": "Nuevo Beat",
        "shortcut_beat_long": "Fijar nueva tarjeta de beat al corcho"
    },
    "values-pt-rBR": {
        "widget_description": "Acompanhe seu ritmo de romance ativo e inicie um sprint de escrita de 15 minutos.",
        "shortcut_sprint_short": "Sprint de 15m",
        "shortcut_sprint_long": "Iniciar sprint de escrita de 15 minutos",
        "shortcut_beat_short": "Novo Beat",
        "shortcut_beat_long": "Fixar novo cartão de beat no mural"
    },
    "values-fr": {
        "widget_description": "Suivez votre rythme de roman actif et lancez un sprint d'écriture de 15 minutes.",
        "shortcut_sprint_short": "Sprint de 15 min",
        "shortcut_sprint_long": "Lancer un sprint d'écriture de 15 minutes",
        "shortcut_beat_short": "Nouveau Beat",
        "shortcut_beat_long": "Épingler une nouvelle carte de beat au tableau"
    },
    "values-de": {
        "widget_description": "Verfolgen Sie Ihren Roman-Beat und starten Sie einen 15-Minuten-Schreibsprint.",
        "shortcut_sprint_short": "15m-Sprint",
        "shortcut_sprint_long": "15-Minuten-Schreibsprint starten",
        "shortcut_beat_short": "Neuer Beat",
        "shortcut_beat_long": "Neue Beat-Karte an die Pinnwand heften"
    },
    "values-it": {
        "widget_description": "Traccia il tuo ritmo di romanzo attivo e avvia uno sprint di scrittura di 15 minuti.",
        "shortcut_sprint_short": "Sprint 15m",
        "shortcut_sprint_long": "Avvia sprint di scrittura di 15 minuti",
        "shortcut_beat_short": "Nuovo Beat",
        "shortcut_beat_long": "Fissa nuova scheda beat alla bacheca"
    },
    "values-ja": {
        "widget_description": "アクティブな小説のビートを追跡し、15分のワードスプリントを開始します。",
        "shortcut_sprint_short": "15分スプリント",
        "shortcut_sprint_long": "15分間のワードスプリントを開始",
        "shortcut_beat_short": "新しいビート",
        "shortcut_beat_long": "新しいビートカードをコルクボードにピン留め"
    },
    "values-ko": {
        "widget_description": "활성 소설 비트를 추적하고 15분 단어 스프린트를 시작하세요.",
        "shortcut_sprint_short": "15분 스프린트",
        "shortcut_sprint_long": "15분 단어 스프린트 시작",
        "shortcut_beat_short": "새 비트",
        "shortcut_beat_long": "코르크보드에 새 비트 카드 고정"
    },
    "values-zh-rCN": {
        "widget_description": "跟踪您的小说节拍并开始 15 分钟文字冲刺。",
        "shortcut_sprint_short": "15分钟冲刺",
        "shortcut_sprint_long": "开始 15 分钟文字冲刺",
        "shortcut_beat_short": "新节拍",
        "shortcut_beat_long": "将新节拍卡固定到 corkboard"
    },
    "values-hi": {
        "widget_description": "अपने सक्रिय उपन्यास बीट को ट्रैक करें और 15 मिनट का वर्ड स्प्रिंट शुरू करें।",
        "shortcut_sprint_short": "15 मिनट स्प्रिंट",
        "shortcut_sprint_long": "15 मिनट का वर्ड स्प्रिंट शुरू करें",
        "shortcut_beat_short": "नया बीट",
        "shortcut_beat_long": "कॉर्कबोर्ड पर नया बीट कार्ड पिन करें"
    },
    "values-in": {
        "widget_description": "Lacak ketukan novel aktif Anda dan mulai lari cepat kata 15 menit.",
        "shortcut_sprint_short": "Sprint 15m",
        "shortcut_sprint_long": "Mulai sprint kata 15 menit",
        "shortcut_beat_short": "Beat Baru",
        "shortcut_beat_long": "Sematkan kartu beat baru ke papan gabus"
    },
    "values-tr": {
        "widget_description": "Aktif roman vuruşunuzu takip edin ve 15 dakikalık kelime sprinti başlatın.",
        "shortcut_sprint_short": "15dk Sprint",
        "shortcut_sprint_long": "15 dakikalık kelime sprinti başlat",
        "shortcut_beat_short": "Yeni Vuruş",
        "shortcut_beat_long": "Pano duvarına yeni vuruş kartı iğnele"
    },
    "values-ar": {
        "widget_description": "تتبع إيقاع روايتك النشط وابدأ جري الكلمات لمدة 15 دقيقة.",
        "shortcut_sprint_short": "سبرنت 15د",
        "shortcut_sprint_long": "بدء جري الكلمات لمدة 15 دقيقة",
        "shortcut_beat_short": "نبضة جديدة",
        "shortcut_beat_long": "تثبيت بطاقة نبضة جديدة على لوحة الفلين"
    }
}

base_dir = r"D:\App Factory\apps\beat-weave\app\src\main\res"

for folder, strings in locales_map.items():
    res_dir = os.path.join(base_dir, folder)
    os.makedirs(res_dir, exist_ok=True)
    file_path = os.path.join(res_dir, "strings.xml")
    
    content = '<?xml version="1.0" encoding="utf-8"?>\n<resources>\n'
    content += '    <string name="app_name">BeatWeave</string>\n'
    for k, v in strings.items():
        content += f'    <string name="{k}">{v}</string>\n'
    content += '</resources>\n'
    
    with open(file_path, "w", encoding="utf-8") as f:
        f.write(content)

print("All 12 strings.xml created successfully!")
