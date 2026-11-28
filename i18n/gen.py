# Génère res/values*/strings.xml et Tr.java (correspondance id français -> ressource).
import sys, os, re
root = sys.argv[1]
L = ['en','fr','es','de','it','pt','ru','ja']
DIRS = {'en':'values','fr':'values-fr','es':'values-es','de':'values-de','it':'values-it','pt':'values-pt','ru':'values-ru','ja':'values-ja'}

S = {
'support_desc': ["Support SONDe Tune (optional)","Soutenir SONDe Tune (facultatif)","Apoyar SONDe Tune (opcional)","SONDe Tune unterstützen (freiwillig)","Sostieni SONDe Tune (facoltativo)","Apoiar o SONDe Tune (opcional)","Поддержать SONDe Tune (по желанию)","SONDe Tuneを応援(任意)"],
'settings': ["Settings","Réglages","Ajustes","Einstellungen","Impostazioni","Configurações","Настройки","設定"],
'mode_instrument': ["Instrument","Instrument","Instrumento","Instrument","Strumento","Instrumento","Инструмент","楽器"],
'mode_chromatic': ["Chromatic","Chromatique","Cromático","Chromatisch","Cromatico","Cromático","Хроматический","クロマチック"],
'footer': ["%1$s4 = %2$.0f Hz  ·  TOLERANCE ± %3$d ¢","%1$s4 = %2$.0f Hz  ·  TOLÉRANCE ± %3$d ¢","%1$s4 = %2$.0f Hz  ·  TOLERANCIA ± %3$d ¢","%1$s4 = %2$.0f Hz  ·  TOLERANZ ± %3$d ¢","%1$s4 = %2$.0f Hz  ·  TOLLERANZA ± %3$d ¢","%1$s4 = %2$.0f Hz  ·  TOLERÂNCIA ± %3$d ¢","%1$s4 = %2$.0f Гц  ·  ДОПУСК ± %3$d ¢","%1$s4 = %2$.0f Hz  ·  許容範囲 ± %3$d ¢"],
'mic_needed': ["Microphone access needed\nto hear your instrument\n\ntap to allow","Accès au micro nécessaire\npour entendre votre instrument\n\ntouchez pour autoriser","Se necesita el micrófono\npara oír tu instrumento\n\ntoca para permitir","Mikrofonzugriff nötig,\num dein Instrument zu hören\n\nzum Erlauben tippen","Serve l'accesso al microfono\nper sentire il tuo strumento\n\ntocca per consentire","É preciso acesso ao microfone\npara ouvir seu instrumento\n\ntoque para permitir","Нужен доступ к микрофону,\nчтобы слышать инструмент\n\nнажмите, чтобы разрешить","楽器の音を聞くために\nマイクへのアクセスが必要です\n\nタップして許可"],
'err_mic_open': ["Can't open the microphone","Impossible d'ouvrir le micro","No se puede abrir el micrófono","Mikrofon kann nicht geöffnet werden","Impossibile aprire il microfono","Não foi possível abrir o microfone","Не удаётся открыть микрофон","マイクを開けません"],
'err_mic_read': ["Microphone input interrupted","Lecture du micro interrompue","Lectura del micrófono interrumpida","Mikrofonaufnahme unterbrochen","Lettura del microfono interrotta","Leitura do microfone interrompida","Запись с микрофона прервана","マイク入力が中断されました"],
'err_mic_unavailable': ["Microphone unavailable","Micro indisponible","Micrófono no disponible","Mikrofon nicht verfügbar","Microfono non disponibile","Microfone indisponível","Микрофон недоступен","マイクを使用できません"],
'delete_q': ["Delete “%s”?","Supprimer « %s » ?","¿Eliminar «%s»?","„%s“ löschen?","Eliminare «%s»?","Excluir “%s”?","Удалить «%s»?","「%s」を削除しますか?"],
'delete': ["Delete","Supprimer","Eliminar","Löschen","Elimina","Excluir","Удалить","削除"],
'create_tuning': ["+  Create a tuning","+  Créer un accordage","+  Crear una afinación","+  Stimmung erstellen","+  Crea un'accordatura","+  Criar uma afinação","+  Создать строй","+  チューニングを作成"],
'long_press_delete': ["Long-press a custom tuning to delete it.","Appui long sur un accordage perso pour le supprimer.","Mantén pulsada una afinación personal para eliminarla.","Eigene Stimmung lange drücken, um sie zu löschen.","Tieni premuta un'accordatura personale per eliminarla.","Toque e segure uma afinação personalizada para excluí-la.","Удерживайте свой строй, чтобы удалить его.","マイチューニングを長押しで削除します。"],
'picker_title': ["Instrument & tuning","Instrument & accordage","Instrumento y afinación","Instrument & Stimmung","Strumento e accordatura","Instrumento e afinação","Инструмент и строй","楽器とチューニング"],
'name_label': ["Name","Nom","Nombre","Name","Nome","Nome","Название","名前"],
'name_hint': ["My tuning","Mon accordage","Mi afinación","Meine Stimmung","La mia accordatura","Minha afinação","Мой строй","マイチューニング"],
'notes_label': ["Notes, from lowest to highest","Notes, de la plus grave à la plus aiguë","Notas, de la más grave a la más aguda","Töne, vom tiefsten zum höchsten","Note, dalla più grave alla più acuta","Notas, da mais grave à mais aguda","Ноты, от низкой к высокой","音(低い方から高い方へ)"],
'notes_help': ["Letter or Do-Re-Mi names: E2, F#3, Bb1, Sol2, Re#3…","Notation anglaise ou latine : E2, F#3, Bb1, Sol2, Ré#3…","Notación anglosajona o latina: E2, F#3, Bb1, Sol2, Re#3…","Buchstaben oder Do-Re-Mi: E2, F#3, Bb1, Sol2, Re#3…","Notazione inglese o latina: E2, F#3, Bb1, Sol2, Re#3…","Cifra ou notação latina: E2, F#3, Bb1, Sol2, Re#3…","Буквы или Do-Re-Mi: E2, F#3, Bb1, Sol2, Re#3…","英音名またはドレミ: E2, F#3, Bb1, Sol2, Re#3…"],
'notes_bad': ["Unreadable note: type the letter then the octave, e.g. E2 or F#3.","Note illisible : écrivez la lettre puis l'octave, par exemple E2 ou F#3.","Nota ilegible: escribe la letra y luego la octava, por ejemplo E2 o F#3.","Ton nicht lesbar: erst Buchstabe, dann Oktave, z. B. E2 oder F#3.","Nota illeggibile: scrivi la lettera e poi l'ottava, ad esempio E2 o F#3.","Nota ilegível: escreva a letra e depois a oitava, por exemplo E2 ou F#3.","Не удалось прочитать ноту: буква, затем октава, например E2 или F#3.","音名を読み取れません: 文字とオクターブを入力 (例: E2、F#3)。"],
'check_notes': ["Check the notes","Vérifiez les notes","Revisa las notas","Töne prüfen","Controlla le note","Verifique as notas","Проверьте ноты","音を確認してください"],
'custom_default': ["Custom %s","Perso %s","Personal %s","Eigene %s","Personale %s","Personalizada %s","Свой %s","カスタム %s"],
'cancel': ["Cancel","Annuler","Cancelar","Abbrechen","Annulla","Cancelar","Отмена","キャンセル"],
'save': ["Save","Enregistrer","Guardar","Speichern","Salva","Salvar","Сохранить","保存"],
'new_tuning': ["New tuning","Nouvel accordage","Nueva afinación","Neue Stimmung","Nuova accordatura","Nova afinação","Новый строй","新しいチューニング"],
'ref_label': ["Reference pitch (A4)","Diapason (La 4)","Diapasón (La 4)","Kammerton (A4)","Diapason (La 4)","Diapasão (Lá 4)","Камертон (A4)","基準ピッチ (A4)"],
'ref_hint': ["Tap the value to reset to 440 Hz. Baroque: 415 Hz.","Touchez la valeur pour revenir à 440 Hz. Baroque : 415 Hz.","Toca el valor para volver a 440 Hz. Barroco: 415 Hz.","Wert antippen für 440 Hz. Barock: 415 Hz.","Tocca il valore per tornare a 440 Hz. Barocco: 415 Hz.","Toque no valor para voltar a 440 Hz. Barroco: 415 Hz.","Нажмите на значение, чтобы вернуть 440 Гц. Барокко: 415 Гц.","値をタップで 440 Hz に戻ります。バロック: 415 Hz。"],
'notation': ["Notation","Notation","Notación","Notation","Notazione","Notação","Обозначения","表記"],
'notation_latin': ["Do Re Mi","Do Ré Mi","Do Re Mi","Do Re Mi","Do Re Mi","Dó Ré Mi","До Ре Ми","ドレミ"],
'accidentals': ["Accidentals","Altérations","Alteraciones","Vorzeichen","Alterazioni","Acidentes","Знаки альтерации","変化記号"],
'sharps': ["Sharps ♯","Dièses ♯","Sostenidos ♯","Kreuze ♯","Diesis ♯","Sustenidos ♯","Диезы ♯","シャープ ♯"],
'flats': ["Flats ♭","Bémols ♭","Bemoles ♭","Bs ♭","Bemolle ♭","Bemóis ♭","Бемоли ♭","フラット ♭"],
'tolerance': ["“In tune” tolerance","Tolérance « juste »","Tolerancia «afinado»","Toleranz „gestimmt“","Tolleranza «intonato»","Tolerância “afinado”","Допуск «настроено»","「合っている」許容範囲"],
'about': ["SONDe Tune %s · free, no ads, no tracking. Microphone sound is analysed on the phone and is never recorded or sent.","SONDe Tune %s · gratuit, sans publicité, sans pistage. Le son du micro est analysé sur le téléphone et n'est jamais enregistré ni envoyé.","SONDe Tune %s · gratis, sin anuncios ni rastreo. El sonido del micrófono se analiza en el teléfono y nunca se graba ni se envía.","SONDe Tune %s · kostenlos, ohne Werbung, ohne Tracking. Der Mikrofonton wird auf dem Telefon analysiert und nie gespeichert oder gesendet.","SONDe Tune %s · gratuita, senza pubblicità né tracciamento. Il suono del microfono viene analizzato sul telefono e non viene mai registrato né inviato.","SONDe Tune %s · gratuito, sem anúncios nem rastreamento. O som do microfone é analisado no celular e nunca é gravado nem enviado.","SONDe Tune %s · бесплатно, без рекламы и слежки. Звук микрофона анализируется на телефоне и никогда не записывается и не отправляется.","SONDe Tune %s · 無料・広告なし・トラッキングなし。マイクの音は端末内で解析され、録音や送信は一切されません。"],
'support_title': ["Support SONDe Tune","Soutenir SONDe Tune","Apoyar SONDe Tune","SONDe Tune unterstützen","Sostieni SONDe Tune","Apoiar o SONDe Tune","Поддержать SONDe Tune","SONDe Tuneを応援"],
'support_body': ["The app is and will stay completely free, every feature included. If it helps you, you can chip in on Tipeee, any amount you like. It's entirely optional.","L'appli est et restera totalement gratuite, toutes fonctions comprises. Si elle vous rend service, vous pouvez participer sur Tipeee, du montant de votre choix. C'est entièrement facultatif.","La app es y seguirá siendo totalmente gratuita, con todas sus funciones. Si te resulta útil, puedes aportar en Tipeee la cantidad que quieras. Es totalmente opcional.","Die App ist und bleibt komplett kostenlos, mit allen Funktionen. Wenn sie dir hilft, kannst du auf Tipeee einen Betrag deiner Wahl beisteuern. Ganz freiwillig.","L'app è e resterà completamente gratuita, con tutte le funzioni. Se ti è utile, puoi contribuire su Tipeee con l'importo che preferisci. È del tutto facoltativo.","O app é e continuará totalmente gratuito, com todas as funções. Se ele te ajuda, você pode contribuir no Tipeee com o valor que quiser. É totalmente opcional.","Приложение бесплатно и останется таким, со всеми функциями. Если оно вам полезно, можно поддержать автора на Tipeee любой суммой. Это совершенно необязательно.","このアプリはすべての機能を含めて、これからもずっと無料です。役に立ったら、Tipeeeで好きな金額を応援できます。まったくの任意です。"],
'support_button': ["Chip in on Tipeee","Participer sur Tipeee","Aportar en Tipeee","Auf Tipeee beitragen","Contribuisci su Tipeee","Contribuir no Tipeee","Поддержать на Tipeee","Tipeeeで応援する"],
'thanks_title': ["Thanks for using SONDe Tune","Merci d'utiliser SONDe Tune","Gracias por usar SONDe Tune","Danke, dass du SONDe Tune nutzt","Grazie per usare SONDe Tune","Obrigado por usar o SONDe Tune","Спасибо, что пользуетесь SONDe Tune","SONDe Tuneをご利用いただきありがとうございます"],
'web_desc': ["SONDe Tune website","Site de SONDe Tune","Sitio web de SONDe Tune","Website von SONDe Tune","Sito di SONDe Tune","Site do SONDe Tune","Сайт SONDe Tune","SONDe Tune のサイト"],
'web_title': ["SONDe Tune on the web","SONDe Tune sur le web","SONDe Tune en la web","SONDe Tune im Web","SONDe Tune sul web","SONDe Tune na web","SONDe Tune в интернете","Web版 SONDe Tune"],
'web_body': ["News, direct download and source code on the project's website.","Nouveautés, téléchargement direct et code source sur le site du projet.","Novedades, descarga directa y código fuente en el sitio del proyecto.","Neuigkeiten, Direkt-Download und Quellcode auf der Projektseite.","Novità, download diretto e codice sorgente sul sito del progetto.","Novidades, download direto e código-fonte no site do projeto.","Новости, прямая загрузка и исходный код на сайте проекта.","最新情報、直接ダウンロード、ソースコードはプロジェクトのサイトで。"],
'web_button': ["Visit the website","Visiter le site","Visitar el sitio","Website besuchen","Visita il sito","Visitar o site","Открыть сайт","サイトを見る"],
'string_locked': ["STRING %d · LOCKED","CORDE %d · VERROUILLÉE","CUERDA %d · BLOQUEADA","SAITE %d · FIXIERT","CORDA %d · BLOCCATA","CORDA %d · TRAVADA","СТРУНА %d · ЗАКРЕПЛЕНА","%d弦 · 固定中"],
'strings_auto': ["STRINGS · AUTO DETECT","CORDES · DÉTECTION AUTO","CUERDAS · DETECCIÓN AUTO","SAITEN · AUTO-ERKENNUNG","CORDE · RILEVAMENTO AUTO","CORDAS · DETECÇÃO AUTO","СТРУНЫ · АВТООПРЕДЕЛЕНИЕ","弦 · 自動検出"],
'long_press_listen': ["LONG PRESS: LISTEN","APPUI LONG : ÉCOUTER","MANTENER: ESCUCHAR","LANG DRÜCKEN: HÖREN","TIENI PREMUTO: ASCOLTA","SEGURAR: OUVIR","УДЕРЖАТЬ: ПРОСЛУШАТЬ","長押し: 試聴"],
'play_note': ["Play a note","Jouez une note","Toca una nota","Spiel einen Ton","Suona una nota","Toque uma nota","Сыграйте ноту","音を鳴らしてください"],
'in_tune': ["IN TUNE  ✓","JUSTE  ✓","AFINADO  ✓","GESTIMMT  ✓","INTONATO  ✓","AFINADO  ✓","НАСТРОЕНО  ✓","合っています  ✓"],
'too_low': ["TOO LOW · TIGHTEN  ↑","TROP BAS · TENDRE  ↑","MUY BAJO · TENSAR  ↑","ZU TIEF · SPANNEN  ↑","TROPPO BASSO · TENDI  ↑","MUITO BAIXO · APERTAR  ↑","НИЖЕ · НАТЯНУТЬ  ↑","低い · 締める  ↑"],
'too_high': ["TOO HIGH · LOOSEN  ↓","TROP HAUT · DÉTENDRE  ↓","MUY ALTO · AFLOJAR  ↓","ZU HOCH · LOCKERN  ↓","TROPPO ALTO · ALLENTA  ↓","MUITO ALTO · AFROUXAR  ↓","ВЫШЕ · ОСЛАБИТЬ  ↓","高い · 緩める  ↓"],
}
# pluriels : [one, other] (ru : one, few, many, other ; ja : other)
P = {
'strings_count': {'en':["%d STRING","%d STRINGS"],'fr':["%d CORDE","%d CORDES"],'es':["%d CUERDA","%d CUERDAS"],'de':["%d SAITE","%d SAITEN"],'it':["%d CORDA","%d CORDE"],'pt':["%d CORDA","%d CORDAS"],'ru':["%d СТРУНА","%d СТРУНЫ","%d СТРУН","%d СТРУНЫ"],'ja':["%d弦"]},
'notes_preview': {'en':["%1$d string: %2$s","%1$d strings: %2$s"],'fr':["%1$d corde : %2$s","%1$d cordes : %2$s"],'es':["%1$d cuerda: %2$s","%1$d cuerdas: %2$s"],'de':["%1$d Saite: %2$s","%1$d Saiten: %2$s"],'it':["%1$d corda: %2$s","%1$d corde: %2$s"],'pt':["%1$d corda: %2$s","%1$d cordas: %2$s"],'ru':["%1$d струна: %2$s","%1$d струны: %2$s","%1$d струн: %2$s","%1$d струны: %2$s"],'ja':["%1$d弦: %2$s"]},
}
# catalogue : id français -> traductions (en, es, de, it, pt, ru, ja) ; le français est l'id lui-même
C = [
("Guitare","Guitar","Guitarra","Gitarre","Chitarra","Violão","Гитара","ギター"),
("Guitare 7 cordes","7-string guitar","Guitarra de 7 cuerdas","7-saitige Gitarre","Chitarra a 7 corde","Violão de 7 cordas","7-струнная гитара","7弦ギター"),
("Guitare 8 cordes","8-string guitar","Guitarra de 8 cuerdas","8-saitige Gitarre","Chitarra a 8 corde","Guitarra de 8 cordas","8-струнная гитара","8弦ギター"),
("Guitare 12 cordes","12-string guitar","Guitarra de 12 cuerdas","12-saitige Gitarre","Chitarra a 12 corde","Violão de 12 cordas","12-струнная гитара","12弦ギター"),
("Basse 4 cordes","4-string bass","Bajo de 4 cuerdas","4-saitiger Bass","Basso a 4 corde","Baixo de 4 cordas","4-струнный бас","4弦ベース"),
("Basse 5 cordes","5-string bass","Bajo de 5 cuerdas","5-saitiger Bass","Basso a 5 corde","Baixo de 5 cordas","5-струнный бас","5弦ベース"),
("Basse 6 cordes","6-string bass","Bajo de 6 cuerdas","6-saitiger Bass","Basso a 6 corde","Baixo de 6 cordas","6-струнный бас","6弦ベース"),
("Ukulélé","Ukulele","Ukelele","Ukulele","Ukulele","Ukulele","Укулеле","ウクレレ"),
("Banjo 5 cordes","5-string banjo","Banjo de 5 cuerdas","5-saitiges Banjo","Banjo a 5 corde","Banjo de 5 cordas","5-струнное банджо","5弦バンジョー"),
("Banjo ténor","Tenor banjo","Banjo tenor","Tenorbanjo","Banjo tenore","Banjo tenor","Тенор-банджо","テナーバンジョー"),
("Violon","Violin","Violín","Geige","Violino","Violino","Скрипка","バイオリン"),
("Alto","Viola","Viola","Bratsche","Viola","Viola","Альт","ヴィオラ"),
("Violoncelle","Cello","Violonchelo","Cello","Violoncello","Violoncelo","Виолончель","チェロ"),
("Contrebasse","Double bass","Contrabajo","Kontrabass","Contrabbasso","Contrabaixo","Контрабас","コントラバス"),
("Viole de gambe","Viola da gamba","Viola da gamba","Gambe","Viola da gamba","Viola da gamba","Виола да гамба","ヴィオラ・ダ・ガンバ"),
("Mandoline","Mandolin","Mandolina","Mandoline","Mandolino","Bandolim","Мандолина","マンドリン"),
("Mandole","Mandola","Mandola","Mandola","Mandola","Mandola","Мандола","マンドラ"),
("Mandoloncelle","Mandocello","Mandochelo","Mandocello","Mandoloncello","Mandocelo","Мандоцелло","マンドチェロ"),
("Bouzouki","Bouzouki","Buzuki","Bouzouki","Bouzouki","Bouzouki","Бузуки","ブズーキ"),
("Oud","Oud","Oud","Oud","Oud","Alaúde árabe","Уд","ウード"),
("Luth","Lute","Laúd","Laute","Liuto","Alaúde","Лютня","リュート"),
("Charango","Charango","Charango","Charango","Charango","Charango","Чаранго","チャランゴ"),
("Cavaquinho","Cavaquinho","Cavaquinho","Cavaquinho","Cavaquinho","Cavaquinho","Кавакиньо","カヴァキーニョ"),
("Cuatro","Cuatro","Cuatro","Cuatro","Cuatro","Cuatro","Куатро","クアトロ"),
("Balalaïka","Balalaika","Balalaica","Balalaika","Balalaika","Balalaica","Балалайка","バラライカ"),
("Erhu","Erhu","Erhu","Erhu","Erhu","Erhu","Эрху","二胡"),
("Dobro","Dobro","Dobro","Dobro","Dobro","Dobro","Добро","ドブロ"),
("Lap steel","Lap steel","Lap steel","Lap Steel","Lap steel","Lap steel","Лэп-стил","ラップスチール"),
("Mes accordages","My tunings","Mis afinaciones","Meine Stimmungen","Le mie accordature","Minhas afinações","Мои строи","マイチューニング"),
("Standard","Standard","Estándar","Standard","Standard","Padrão","Стандарт","スタンダード"),
("Demi-ton plus bas","Half step down","Medio tono abajo","Halbton tiefer","Mezzo tono sotto","Meio tom abaixo","На полтона ниже","半音下げ"),
("Un ton plus bas","Whole step down","Un tono abajo","Ganzton tiefer","Un tono sotto","Um tom abaixo","На тон ниже","全音下げ"),
("Open D mineur","Open D minor","Open D menor","Open D-Moll","Open D minore","Open D menor","Open D минор","オープンDマイナー"),
("Tout en quartes","All fourths","Todo en cuartas","Quarten","Tutto in quarte","Tudo em quartas","Квартовый строй","オールフォース"),
("Ténor","Tenor","Tenor","Tenor","Tenore","Tenor","Тенор","テナー"),
("Sol grave","Low G","Sol grave","Tiefes G","Sol basso","Sol grave","Низкая соль","Low-G"),
("En ré","D tuning","Afinación en Re","D-Stimmung","Accordatura in Re","Afinação em Ré","Строй ре","Dチューニング"),
("Baryton","Baritone","Barítono","Bariton","Baritono","Barítono","Баритон","バリトン"),
("Standard (sol aigu)","Standard (high G)","Estándar (Sol agudo)","Standard (hohes G)","Standard (Sol acuto)","Padrão (Sol agudo)","Стандарт (высокая соль)","スタンダード (High-G)"),
("Sol modal","G modal","Sol modal","G modal","Sol modale","Sol modal","Модальный соль","Gモーダル"),
("Irlandais","Irish","Irlandés","Irisch","Irlandese","Irlandês","Ирландский","アイリッシュ"),
("Orchestre","Orchestral","Orquesta","Orchester","Orchestra","Orquestra","Оркестровый","オーケストラ"),
("Grec 4 chœurs","Greek 4-course","Griego 4 órdenes","Griechisch 4-chörig","Greco 4 cori","Grego 4 ordens","Греческий 4-хорный","ギリシャ式4コース"),
("Grec 3 chœurs","Greek 3-course","Griego 3 órdenes","Griechisch 3-chörig","Greco 3 cori","Grego 3 ordens","Греческий 3-хорный","ギリシャ式3コース"),
("Arabe","Arabic","Árabe","Arabisch","Arabo","Árabe","Арабский","アラブ式"),
("Renaissance (en sol)","Renaissance (G)","Renacentista (Sol)","Renaissance (G)","Rinascimentale (Sol)","Renascentista (Sol)","Ренессансный (соль)","ルネサンス (G)"),
("Basse","Bass","Bajo","Bass","Basso","Baixo","Басовый","バス"),
("Vénézuélien","Venezuelan","Venezolano","Venezolanisch","Venezuelano","Venezuelano","Венесуэльский","ベネズエラ式"),
]
# pt : "Guitarra" pour la 8 cordes (électrique), "Violão" sinon (usage brésilien)

def esc(s):
    s = s.replace('&','&amp;').replace('<','&lt;').replace('>','&gt;')
    s = s.replace('\\','\\\\').replace("'","\\'").replace('"','\\"').replace('\n','\\n')
    if s.startswith('@') or s.startswith('?'): s = '\\' + s
    if '  ' in s: s = '"' + s + '"'   # sinon Android fusionne les espaces multiples
    return s

def rid(prefix, fr):
    import unicodedata
    a = unicodedata.normalize('NFKD', fr).encode('ascii','ignore').decode().lower()
    return prefix + re.sub(r'[^a-z0-9]+','_',a).strip('_')

cat_ids = [(rid('cat_', row[0]), row) for row in C]
ids = [i for i,_ in cat_ids]; assert len(ids) == len(set(ids)), 'id en double'
QTY = {'ru':['one','few','many','other'],'ja':['other']}
for li, lang in enumerate(L):
    out = ['<?xml version="1.0" encoding="utf-8"?>','<!-- Généré par i18n/gen.py : modifier le script, pas ce fichier. -->','<resources>']
    for k, v in S.items():
        assert len(v) == len(L), k
        fmt = '' if '%' not in v[0] else ' formatted="true"'
        out.append(f'    <string name="{k}"{fmt}>{esc(v[li])}</string>')
    for k, d in P.items():
        out.append(f'    <plurals name="{k}">')
        for q, s in zip(QTY.get(lang, ['one','other']), d[lang]):
            out.append(f'        <item quantity="{q}">{esc(s)}</item>')
        out.append('    </plurals>')
    for i, row in cat_ids:
        val = row[0] if lang == 'fr' else row[1 + [l for l in L if l != 'fr'].index(lang)]
        out.append(f'    <string name="{i}">{esc(val)}</string>')
    out.append('</resources>')
    d = os.path.join(root, 'app/src/main/res', DIRS[lang]); os.makedirs(d, exist_ok=True)
    open(os.path.join(d,'strings.xml'),'w',encoding='utf-8',newline='\n').write('\n'.join(out)+'\n')

j = ['package app.sonde.tune;','','import android.content.Context;','','import java.util.HashMap;','import java.util.Map;','',
     '/** Noms affichés des instruments et accordages. Les ids internes restent en français (clés des réglages). */',
     '// Généré par i18n/gen.py : modifier le script, pas ce fichier.',
     'final class Tr {','    private Tr() {}','','    private static final Map<String, Integer> CAT = new HashMap<>();','    static {']
for i, row in cat_ids:
    fr = row[0].replace('\\','\\\\').replace('"','\\"')
    j.append(f'        CAT.put("{fr}", R.string.{i});')
j += ['    }','','    /** Nom traduit, ou le nom tel quel s\'il est universel (Drop D, DADGAD…) ou créé par l\'utilisateur. */',
      '    static String cat(Context c, String id) {','        Integer r = CAT.get(id);','        return r != null ? c.getString(r) : id;','    }','}','']
open(os.path.join(root,'app/src/main/java/app/sonde/tune/Tr.java'),'w',encoding='utf-8',newline='\n').write('\n'.join(j))
print('ok', len(S), 'textes,', len(C), 'noms,', len(L), 'langues')
