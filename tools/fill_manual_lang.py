"""补齐 8 个语言缺失的指令手册正文（{@code hbmhashup.manual.p1..p4}）。

手册正文是命令参考，术语（heat / threshold / scram 等）必须原样保留，
所以这里只翻译解释性文字，命令名和数值原样照抄英文。

所有译文都用 {@code |} 分隔成「作者想换行」的位置，
并且每一段的宽度都控制在手册面板能放下的范围内（面板 330px，文字区 306px）。

用法::

    python tools/fill_manual_lang.py
"""

from __future__ import annotations

import io
import os
import sys

LANG_DIR = os.path.join("src", "main", "resources", "assets", "hbmhashup", "lang")

MANUAL: dict[str, dict[str, str]] = {
    "de_DE": {
        "p1": "Dieses Handbuch beschreibt die Fernsteuerung alter Reaktoren|"
              "(Alter Reaktor / Kleiner Reaktor / Brutreaktor).|"
              "Bringe einen Radio-Fackel-Controller an den Reaktorblock an,|"
              "stelle eine Frequenz ein und gib einen Befehl ein.|"
              "Trenne den Namen mit ! und die Parameter mit :.|"
              "Mit einem Radio-Fackel-Leser lassen sich VAL-Werte auslesen.|"
              "Die Syntax ist dieselbe wie bei den RoR-Befehlen von RBMK.",
        "p2": "Lesbare Werte (VAL):|"
              "heat - Kernhitze (0-1000)|"
              "maxheat - Hitzegrenze (1000)|"
              "threshold - Schmelzschwelle|"
              "conduction - Wärmeleitung (0-100)|"
              "fuelrate - Brennstoffverbrauch (0-200)|"
              "meltdown - Schmelzen erlaubt (1/0)|"
              "burn - verbleibende Brennzeit|"
              "power - gespeicherte Energie (HE)",
        "p3": "Ausführbare Befehle (FUN):|"
              "setmeltdown!0 oder 1 - Schmelzen deaktivieren / aktivieren|"
              "setthreshold!n - Schmelzschwelle (0-1000)|"
              "setconduction!n - Wärmeleitung (0-100), höher kühlt schneller|"
              "setfuelrate!n - Brennstoffverbrauch (0-200)|"
              "scram - Notabschaltung, löscht Brennstoff und Hitze|"
              "Beispiel: setmeltdown!0|"
              "Beispiel: setconduction!80",
        "p4": "Beispielablauf:|"
              "1. Leser: heat, Frequenz 1000, Kernhitze beobachten.|"
              "2. Controller: setthreshold!600, Frequenz 1000.|"
              "3. Brennstoff zu schnell: setfuelrate!50.|"
              "4. Notstopp: scram.|"
              "Hinweis: höherer Brennstoffverbrauch erhitzt schneller;|"
              "geringere Wärmeleitung macht Schmelzen wahrscheinlicher.|"
              "Ein Schmelzen sprengt den Reaktor und zerstört ihn.",
    },
    "fr_FR": {
        "p1": "Ce manuel couvre les commandes à distance des anciens réacteurs|"
              "(Réacteur ancien / Petit réacteur / Réacteur multiplicateur).|"
              "Fixe un contrôleur de torche radio sur le bloc du réacteur,|"
              "règle une fréquence et tape une commande.|"
              "Sépare le nom par ! et les paramètres par :.|"
              "Un lecteur de torche radio permet de lire les valeurs VAL.|"
              "La syntaxe est identique aux commandes RoR de RBMK.",
        "p2": "Valeurs lisibles (VAL) :|"
              "heat - chaleur du cœur (0-1000)|"
              "maxheat - limite de chaleur (1000)|"
              "threshold - seuil de fusion|"
              "conduction - conduction thermique (0-100)|"
              "fuelrate - consommation de carburant (0-200)|"
              "meltdown - fusion autorisée (1/0)|"
              "burn - temps de combustion restant|"
              "power - énergie stockée (HE)",
        "p3": "Commandes exécutables (FUN) :|"
              "setmeltdown!0 ou 1 - désactiver / activer la fusion|"
              "setthreshold!n - seuil de fusion (0-1000)|"
              "setconduction!n - conduction thermique (0-100), plus élevé refroidit plus vite|"
              "setfuelrate!n - consommation de carburant (0-200)|"
              "scram - arrêt d'urgence, efface carburant et chaleur|"
              "Exemple : setmeltdown!0|"
              "Exemple : setconduction!80",
        "p4": "Exemple de procédure :|"
              "1. Lecteur : heat, fréquence 1000, surveille la chaleur du cœur.|"
              "2. Contrôleur : setthreshold!600, fréquence 1000.|"
              "3. Carburant consommé trop vite : setfuelrate!50.|"
              "4. Arrêt d'urgence : scram.|"
              "Note : un débit de carburant élevé chauffe plus vite ;|"
              "une conduction faible rend la fusion plus probable.|"
              "Une fusion explose et détruit le réacteur.",
    },
    "it_IT": {
        "p1": "Questo manuale copre i comandi a distanza dei vecchi reattori|"
              "(Reattore vecchio / Piccolo reattore / Reattore breeding).|"
              "Collega un controller a torcia radio al blocco del reattore,|"
              "imposta una frequenza e digita un comando.|"
              "Separa il nome con ! e i parametri con :.|"
              "Un lettore a torcia radio legge i valori VAL.|"
              "La sintassi è identica ai comandi RoR di RBMK.",
        "p2": "Valori leggibili (VAL):|"
              "heat - calore del nucleo (0-1000)|"
              "maxheat - limite di calore (1000)|"
              "threshold - soglia di fusione|"
              "conduction - conducibilità termica (0-100)|"
              "fuelrate - consumo di carburante (0-200)|"
              "meltdown - fusione consentita (1/0)|"
              "burn - tempo di combustione rimanente|"
              "power - energia immagazzinata (HE)",
        "p3": "Comandi eseguibili (FUN):|"
              "setmeltdown!0 o 1 - disattiva / attiva la fusione|"
              "setthreshold!n - soglia di fusione (0-1000)|"
              "setconduction!n - conducibilità termica (0-100), più alta raffredda più in fretta|"
              "setfuelrate!n - consumo di carburante (0-200)|"
              "scram - arresto d'emergenza, azzera carburante e calore|"
              "Esempio: setmeltdown!0|"
              "Esempio: setconduction!80",
        "p4": "Procedura d'esempio:|"
              "1. Lettore: heat, frequenza 1000, osserva il calore del nucleo.|"
              "2. Controller: setthreshold!600, frequenza 1000.|"
              "3. Carburante consumato troppo in fretta: setfuelrate!50.|"
              "4. Arresto d'emergenza: scram.|"
              "Nota: un consumo di carburante più alto scalda più in fretta;|"
              "una conducibilità più bassa rende la fusione più probabile.|"
              "Una fusione esplode e distrugge il reattore.",
    },
    "ja_JP": {
        "p1": "このマニュアルでは旧型炉の遠隔コマンドを説明します|"
              "(旧式原子炉 / 小型原子炉 / 増殖炉)。|"
              "炉ブロックにラジオ控制器を取り付け、|"
              "周波数を設定してコマンドを入力します。|"
              "名前と引数は ! と : で区切ります。|"
              "ラジオ読み取り器で VAL 値を読み取れます。|"
              "書式は RBMK の RoR コマンドと同じです。",
        "p2": "読み取り可能な値 (VAL):|"
              "heat — 炉心熱量 (0-1000)|"
              "maxheat — 熱量上限 (1000)|"
              "threshold — 溶融しきい値|"
              "conduction — 熱伝導 (0-100)|"
              "fuelrate — 燃料消費速度 (0-200)|"
              "meltdown — 溶融の許可 (1/0)|"
              "burn — 残り燃焼時間|"
              "power — 蓄積エネルギー (HE)",
        "p3": "実行できるコマンド (FUN):|"
              "setmeltdown!0 または 1 — 溶融を無効 / 有効にする|"
              "setthreshold!n — 溶融しきい値 (0-1000)|"
              "setconduction!n — 熱伝導 (0-100)、高いほど冷却が速い|"
              "setfuelrate!n — 燃料消費速度 (0-200)|"
              "scram — 緊急停止、燃料と熱量を消去する|"
              "例: setmeltdown!0|"
              "例: setconduction!80",
        "p4": "実行例:|"
              "1. 読み取り器: heat、周波数 1000、炉心熱量を観察する。|"
              "2. 制御器: setthreshold!600、周波数 1000。|"
              "3. 燃料が減る速すぎる場合: setfuelrate!50。|"
              "4. 緊急停止が必要な場合: scram。|"
              "注意: 燃料速度が高いほど熱量が上がりやすく、|"
              "熱伝導が低いほど溶融しやすくなります。|"
              "溶毁すると爆発して炉が壊れます。",
    },
    "pl_PL": {
        "p1": "Ten podręcznik opisuje zdalne sterowanie starymi reaktorami|"
              "(Stary reaktor / Mały reaktor / Reaktor mnożący).|"
              "Przyłącz kontroler latarki radiowej do bloku reaktora,|"
              "ustaw częstotliwość i wpisz polecenie.|"
              "Nazwę oddziel znakiem !, a parametry znakiem :.|"
              "Czytnik latarki radiowej odczytuje wartości VAL.|"
              "Składnia jest taka sama jak polecenia RoR w RBMK.",
        "p2": "Odczytalne wartości (VAL):|"
              "heat — ciepło rdzenia (0-1000)|"
              "maxheat — limit ciepła (1000)|"
              "threshold — próg stopienia|"
              "conduction — przewodzenie ciepła (0-100)|"
              "fuelrate — zużycie paliwa (0-200)|"
              "meltdown — zezwolenie na stopienie (1/0)|"
              "burn — pozostały czas spalania|"
              "power — zgromadzona energia (HE)",
        "p3": "Wykonalne polecenia (FUN):|"
              "setmeltdown!0 lub 1 — wyłącz / włącz stopienie|"
              "setthreshold!n — próg stopienia (0-1000)|"
              "setconduction!n — przewodzenie ciepła (0-100), wyższe chłodzi szybciej|"
              "setfuelrate!n — zużycie paliwa (0-200)|"
              "scram — awaryjne wyłączenie, kasuje paliwo i ciepło|"
              "Przykład: setmeltdown!0|"
              "Przykład: setconduction!80",
        "p4": "Przykładowa procedura:|"
              "1. Czytnik: heat, częstotliwość 1000, obserwuj ciepło rdzenia.|"
              "2. Kontroler: setthreshold!600, częstotliwość 1000.|"
              "3. Paliwo zużyte zbyt szybko: setfuelrate!50.|"
              "4. Zatrzymanie awaryjne: scram.|"
              "Uwaga: wyższe zużycie paliwa szybciej podnosi ciepło;|"
              "mniejsze przewodzenie zwiększa ryzyko stopienia.|"
              "Stopienie wywołuje wybuch i niszczy reaktor.",
    },
    "pt_BR": {
        "p1": "Este manual cobre os comandos remotos dos reatores antigos|"
              "(Reator Antigo / Pequeno Reator / Reator Multiplicador).|"
              "Fixe um controlador de tocha de rádio no bloco do reator,|"
              "defina uma frequência e digite um comando.|"
              "Separe o nome com ! e os parâmetros com :.|"
              "Um leitor de tocha de rádio lê os valores VAL.|"
              "A sintaxe é a mesma dos comandos RoR do RBMK.",
        "p2": "Valores legíveis (VAL):|"
              "heat — calor do núcleo (0-1000)|"
              "maxheat — limite de calor (1000)|"
              "threshold — limiar de fusão|"
              "conduction — condução de calor (0-100)|"
              "fuelrate — consumo de combustível (0-200)|"
              "meltdown — fusão permitida (1/0)|"
              "burn — tempo de queima restante|"
              "power — energia armazenada (HE)",
        "p3": "Comandos executáveis (FUN):|"
              "setmeltdown!0 ou 1 — desativar / ativar a fusão|"
              "setthreshold!n — limiar de fusão (0-1000)|"
              "setconduction!n — condução de calor (0-100), maior esfria mais rápido|"
              "setfuelrate!n — consumo de combustível (0-200)|"
              "scram — parada de emergência, limpa combustível e calor|"
              "Exemplo: setmeltdown!0|"
              "Exemplo: setconduction!80",
        "p4": "Procedimento de exemplo:|"
              "1. Leitor: heat, frequência 1000, observe o calor do núcleo.|"
              "2. Controlador: setthreshold!600, frequência 1000.|"
              "3. Combustível acabando rápido demais: setfuelrate!50.|"
              "4. Parada de emergência: scram.|"
              "Nota: taxa de combustível maior aquece mais rápido;|"
              "condução menor torna a fusão mais provável.|"
              "Uma fusão explode e destrói o reator.",
    },
    "ru_RU": {
        "p1": "Это руководство описывает удалённое управление старыми реакторами|"
              "(Старый реактор / Малый реактор / Реактор-размножитель).|"
              "Прикрепите контроллер радиофакела к блоку реактора,|"
              "задайте частоту и введите команду.|"
              "Имя отделяйте знаком !, а параметры — знаком :.|"
              "Радиофакел-считыватель позволяет читать значения VAL.|"
              "Синтаксис тот же, что у команд RoR в RBMK.",
        "p2": "Считываемые значения (VAL):|"
              "heat — нагрев активной зоны (0-1000)|"
              "maxheat — предел нагрева (1000)|"
              "threshold — порог расплавления|"
              "conduction — теплопроводность (0-100)|"
              "fuelrate — расход топлива (0-200)|"
              "meltdown — расплавление разрешено (1/0)|"
              "burn — оставшееся время горения|"
              "power — накопленная энергия (HE)",
        "p3": "Исполняемые команды (FUN):|"
              "setmeltdown!0 или 1 — отключить / включить расплавление|"
              "setthreshold!n — порог расплавления (0-1000)|"
              "setconduction!n — теплопроводность (0-100), выше — охлаждение быстрее|"
              "setfuelrate!n — расход топлива (0-200)|"
              "scram — аварийная остановка, сбрасывает топливо и нагрев|"
              "Пример: setmeltdown!0|"
              "Пример: setconduction!80",
        "p4": "Пример порядка действий:|"
              "1. Считыватель: heat, частота 1000, следите за нагревом зоны.|"
              "2. Контроллер: setthreshold!600, частота 1000.|"
              "3. Топливо расходуется слишком быстро: setfuelrate!50.|"
              "4. Аварийная остановка: scram.|"
              "Обратите внимание: чем выше расход топлива, тем быстрее нагрев;|"
              "чем ниже теплопроводность, тем вероятнее расплавление.|"
              "Расплавление приводит к взрыву и уничтожает реактор.",
    },
    "uk_UA": {
        "p1": "Цей посібник описує дистанційне керування старими реакторами|"
              "(Старий реактор / Малий реактор / Реактор-розмножувач).|"
              "Прикріпіть контролер радіофакела до блоку реактора,|"
              "задайте частоту та введіть команду.|"
              "Ім'я відділяйте знаком !, а параметри — знаком :.|"
              "Радіофакел-зчитувач дозволяє читати значення VAL.|"
              "Синтаксис той самий, що у команд RoR в RBMK.",
        "p2": "Значення, які можна зчитати (VAL):|"
              "heat — нагрів активної зони (0-1000)|"
              "maxheat — межа нагріву (1000)|"
              "threshold — поріг розплавлення|"
              "conduction — теплопровідність (0-100)|"
              "fuelrate — витрата палива (0-200)|"
              "meltdown — розплавлення дозволено (1/0)|"
              "burn — залишковий час горіння|"
              "power — накопичена енергія (HE)",
        "p3": "Виконувані команди (FUN):|"
              "setmeltdown!0 або 1 — вимкнути / увімкнути розплавлення|"
              "setthreshold!n — поріг розплавлення (0-1000)|"
              "setconduction!n — теплопровідність (0-100), вище — охолодження швидше|"
              "setfuelrate!n — витрата палива (0-200)|"
              "scram — аварійна зупинка, скидає паливо та нагрів|"
              "Приклад: setmeltdown!0|"
              "Приклад: setconduction!80",
        "p4": "Приклад порядку дій:|"
              "1. Зчитувач: heat, частота 1000, стежте за нагрівом зони.|"
              "2. Контролер: setthreshold!600, частота 1000.|"
              "3. Паливо витрачається надто швидко: setfuelrate!50.|"
              "4. Аварійна зупинка: scram.|"
              "Зверніть увагу: чим вища витрата палива, тим швидше нагрів;|"
              "чим нижча теплопровідність, тим імовірніше розплавлення.|"
              "Розплавлення призводить до вибуху та руйнує реактор.",
    },
}


def main() -> int:
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    from mc_font_metrics import FontMetrics, find_client_jar

    jar = find_client_jar()
    if not jar:
        print("找不到 MC 客户端 jar，无法测量宽度", file=sys.stderr)
        return 1
    fm = FontMetrics.load(client_jar=jar)

    # 手册面板 330px 宽，文字从 left+12 开始画，右侧留 8px -> 可用 310px
    budget = 306
    problems = 0

    for lang, pages in sorted(MANUAL.items()):
        path = os.path.join(LANG_DIR, lang + ".lang")
        if not os.path.isfile(path):
            print("跳过 %s（没有语言文件）" % lang)
            continue

        with io.open(path, encoding="utf-8") as fh:
            text = fh.read()
        if not text.endswith("\n"):
            text += "\n"

        existing = set()
        for line in text.split("\n"):
            line = line.strip()
            if line and not line.startswith("#") and "=" in line:
                existing.add(line.split("=", 1)[0].strip())

        added = []
        for page, body in sorted(pages.items()):
            key = "hbmhashup.manual." + page
            if key in existing:
                continue
            for seg in body.split("|"):
                w = fm.width(seg)
                if w > budget:
                    print("  !! %s %s 段宽 %dpx > %dpx: %r" % (lang, key, w, budget, seg))
                    problems += 1
            text += "%s=%s\n" % (key, body)
            added.append(key)

        with io.open(path, "w", encoding="utf-8", newline="\n") as fh:
            fh.write(text)
        print("%-6s 补了 %d 页手册：%s" % (lang, len(added), ", ".join(added)))

    print()
    if problems:
        print("有 %d 段超过手册面板宽度，需要再断行。" % problems)
        return 1
    print("所有译文段落都在 %dpx 以内。" % budget)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
