# -*- coding: utf-8 -*-
"""
HBM 语言键补全补丁生成器。

背景与原理
----------
- 本项目是 HBM 的 addon（HashUP）；HBM 本体由玩家运行时提供，不由本 mod 打包。
- MC 1.7.10 的 Locale.loadLocaleDataFiles 会遍历所有资源域，把每个域的
  assets/<domain>/lang/<locale>.lang 依次加载进同一张 map（put 覆盖，后加载者胜）。
  语言加载顺序：先 en_US（所有域），再当前语言（所有域）。en_US 天然是兜底。
- 资源域按 mod 加载顺序插入 LinkedHashSet；hbmhashup 依赖 required-after:hbm，
  故本补丁域在 hbm 之后加载，同键会覆盖 HBM 自带译文。
  => 本补丁【只】收录 HBM 在该语言中确实缺失的键，绝不覆盖 HBM 已有译文。

键集基准
--------
- 权威键集 = 本地 X5863 的 en_US 键 ∪ 上游 master en_US 新增的 17 键。
  只补齐「权威键集中、但该语言文件缺失」的键。

译文来源（只收录真实译文，不造英文占位）
------------------------------------------
1. 人工翻译 hbm_lang_manual.py：覆盖各语言普遍缺失的 63 个「新内容」键
   （HBM 较新版本加入，旧语言包未覆盖）。仅在该语言确实缺这个键时采用。
2. 上游 master 同语言的官方译文（若上游有该键且非空）。
3. en_US 的 17 个新键直接采用上游英文原文（en_US 是兜底基准语言）。
- 其余缺失键（如 fr_FR 缺 5394 个）在 HBM 上游本身就没有译文，MC 会自动
  回退 en_US 显示英文，这里不伪造英文条目——否则升级 HBM 后这些英文条目会
  反过来覆盖 HBM 新增的正版译文。

用法： python3 tools/补全HBM语言键.py
输出： src/main/resources/assets/hbmhashup/lang/<locale>.lang
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import hbm_lang_manual
import hbm_lang_gui

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
LOCAL = os.path.join(ROOT, 'reference', 'hbm-assets', 'hbm', 'lang')
UPSTREAM = os.path.join(ROOT, '.tmp-lang')
OUT = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'hbmhashup', 'lang')

LOCALES = ['en_US', 'de_DE', 'fr_FR', 'it_IT', 'ja_JP', 'pl_PL', 'pt_BR', 'ru_RU', 'uk_UA', 'zh_CN']


def read_keys(path):
    out = {}
    if not os.path.exists(path):
        return out
    with open(path, encoding='utf-8', errors='replace') as fh:
        for raw in fh:
            line = raw.rstrip('\n')
            if not line or line.lstrip().startswith('#') or '=' not in line:
                continue
            k, v = line.split('=', 1)
            out[k] = v
    return out


def main():
    local = {loc: read_keys(os.path.join(LOCAL, loc + '.lang')) for loc in LOCALES}
    upstream = {loc: read_keys(os.path.join(UPSTREAM, loc + '.lang')) for loc in LOCALES}
    manual = {loc: hbm_lang_manual.manual_for(loc) for loc in LOCALES}

    # 权威键集 = 本地 en_US ∪ 上游 en_US
    canon_keys = list(local['en_US'].keys())
    for k in upstream['en_US']:
        if k not in local['en_US']:
            canon_keys.append(k)
    canon = set(canon_keys)

    os.makedirs(OUT, exist_ok=True)
    report = []
    total = 0

    for loc in LOCALES:
        have = set(local[loc].keys())
        missing = [k for k in canon_keys if k not in have]

        entries = []          # [(key, value, source)]
        seen = set()
        # 1) 人工译文（仅当该键确实缺失）
        for k in missing:
            if k in manual[loc] and manual[loc][k].strip():
                entries.append((k, manual[loc][k], 'manual'))
                seen.add(k)
        # 2) 上游官方译文（仅当该键确实缺失且尚未用人工译文）
        for k in missing:
            if k in seen:
                continue
            if k in upstream[loc] and upstream[loc][k].strip():
                entries.append((k, upstream[loc][k], 'upstream'))
                seen.add(k)

        # 3) HashUP 自己的 GUI 文案（hbmhashup.*，HBM 不会有这些键，无条件写入）
        gui = hbm_lang_gui.gui_for(loc)
        for k, val in gui.items():
            entries.append((k, val, 'gui'))
            seen.add(k)
        n_gui = len(gui)

        # 4) HBM 自带但仍为英文原文的少数描述键，由 MixinLocaleOverrides 在运行时覆盖
        #    （资源域补丁会被后加载的 hbm 域覆盖，故不写入 .lang 文件，避免误导）。
        n_fix = 0

        n_manual = sum(1 for _, _, s in entries if s == 'manual')
        n_up = sum(1 for _, _, s in entries if s == 'upstream')

        out_path = os.path.join(OUT, loc + '.lang')
        with open(out_path, 'w', encoding='utf-8', newline='\n') as fh:
            fh.write('# HBM-HashUP language patch for HBM 1.0.27_X5863\n')
            fh.write('# Merged by MC 1.7.10 Locale loader from domain "hbmhashup".\n')
            fh.write('# Contains only keys MISSING from HBM own %s.lang (never overrides HBM).\n' % loc)
            fh.write('# genuine translations: manual=%d upstream=%d gui=%d zhfix=%d\n'
                     % (n_manual, n_up, n_gui, n_fix))
            fh.write('#\n')
            for k, val, _ in sorted(entries):
                fh.write('%s=%s\n' % (k, val))

        total += len(entries)
        report.append((loc, len(entries), n_manual, n_up, len(missing)))

    print('%-8s %8s %8s %9s %10s' % ('locale', 'patched', 'manual', 'upstream', 'still-missing'))
    for loc, n, m, u, miss in report:
        print('%-8s %8d %8d %9d %10d' % (loc, n, m, u, max(0, miss - m - u)))
    print('-' * 50)
    print('TOTAL genuine translation entries:', total)


if __name__ == '__main__':
    main()
