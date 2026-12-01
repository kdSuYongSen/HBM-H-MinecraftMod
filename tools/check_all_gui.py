"""一次跑完所有界面文字的回归检查。

单独跑也行，但这个脚本把「改动界面后必须复查」的几件事串到一起：

* ``check_text_layout``    —— 折行 / 截断的逻辑本身对不对
* ``check_gui_overflow``   —— 11 种语言的文案有没有超出各界面的宽度预算
* ``check_manual_pages``   —— 手册每页折行后放不放得进面板
* ``check_notice_layout``  —— 提示页在各分辨率下会不会重叠 / 出界
* ``analyze_fusion_gui_space.py`` —— 聚变堆贴图上哪些位置能放字（顺带打印）

用法::

    python tools/check_all_gui.py
"""

from __future__ import annotations

import os
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))

CHECKS = [
    ("折行/截断逻辑", "check_text_layout.py"),
    ("各语言文案宽度预算", "check_gui_overflow.py"),
    ("手册每页行数", "check_manual_pages.py"),
    ("提示页排版", "check_notice_layout.py"),
]

OPTIONAL = [
    ("聚变堆贴图空白区", "analyze_fusion_gui_space.py"),
]


def run(script: str) -> int:
    result = subprocess.run(
        [sys.executable, os.path.join(HERE, script)],
        cwd=os.path.dirname(HERE),
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
    )
    return result.returncode


def main() -> int:
    failed = []
    for title, script in CHECKS:
        print("=" * 60)
        print(">> " + title)
        print("=" * 60)
        code = run(script)
        if code != 0:
            failed.append(title)
        print()

    for title, script in OPTIONAL:
        print("=" * 60)
        print(">> " + title + "（仅供参考）")
        print("=" * 60)
        run(script)
        print()

    if failed:
        print("失败的检查：" + ", ".join(failed))
        return 1
    print("全部检查通过。")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
