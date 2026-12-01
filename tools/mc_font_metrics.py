"""1.7.10 字体宽度计算的 Python 复刻（与 net.minecraft.client.gui.FontRenderer 一致）。

1.7.10 里没有现成的字宽测量工具，而本 mod 的界面文案要走 11 种语言，
同一个键在不同语言下宽度能差 3 倍（同一个「结构不完整」：中文 45px、俄语 148px）。
所以改界面布局之前必须先能精确量出每句话有多宽，否则只能靠肉眼猜。

本模块严格复刻 Minecraft 1.7.10 的两套字宽来源：

1. **ASCII 字体**（``assets/minecraft/textures/font/ascii.png``）
   128×128、16×16 宫格、每格 8×8 像素。``FontRenderer.func_111272_d`` 扫描每格
   最右侧有像素的列，得到该字符的步进宽度 ``charWidth[i]``（空白格 = 1，
   空格在 ``getCharWidth`` 里被硬编码成 4）。
   只有当 ``forceUnicodeFont=false``（1.7.10 默认值）时才用这一套。

2. **Unicode 字体**（``assets/minecraft/font/glyph_sizes.bin``）
   65536 字节，每字符一个字节：高 4 位/低 4 位描述字形在 unicode_page_XX.png
   里的位置。``getCharWidth`` 的宽度 = ``(low+1-high)/2 + 1``（整数除法）；
   当 ``low > 7`` 时按 ``low=15, high=0`` 处理，结果是 9px（即全角字宽）。
   非 ASCII 字符（CJK、西里尔字母等）都走这一套。

两个容易踩的坑，都在这里处理了：

* **ASCII 表是置换**：``é`` 的表下标是 130 而不是 233，宽度必须按表下标取。
* **charWidth 数组的下标就是 ascii.png 的格子序号**：格子 i 位于
  第 ``i % 16`` 列、第 ``i // 16`` 行。

``getStringWidth`` 会跳过 ``§`` 开头的颜色码（``§`` 宽度 -1，颜色码字母宽度 0），
``l``/``L`` 之后为粗体，字符宽度额外 +1（阴影）。

用法::

    from mc_font_metrics import FontMetrics
    fm = FontMetrics.load()          # 需要 MC 客户端 jar
    fm.width("结构不完整")             # -> 45
"""

from __future__ import annotations

import io
import os
import zipfile
from typing import Dict, Iterable, List, Optional, Sequence

try:
    from PIL import Image
except ImportError:  # pragma: no cover - 仅在没装 Pillow 时触发
    Image = None  # type: ignore

# FontRenderer 里的 ASCII 字符表（顺序即 ascii.png 的格子顺序）。
# 这是一个置换：下标 != code point（例如 'é' 的下标是 130 而不是 233），
# 所以宽度必须按表下标取，不能按 code point 取。
# 下表由 1.7.10 客户端反编译源码里的字面量逐字提取生成。
ASCII_TABLE = (
    "\u00c0\u00c1\u00c2\u00c8\u00ca\u00cb\u00cd\u00d3\u00d4\u00d5\u00da\u00df"
    "\u00e3\u00f5\u011f\u0130\u0131\u0152\u0153\u015e\u015f\u0174\u0175\u017e"
    "\u0207\u0000\u0000\u0000\u0000\u0000\u0000\u0000\u0020\u0021\u0022\u0023"
    "\u0024\u0025\u0026\u0027\u0028\u0029\u002a\u002b\u002c\u002d\u002e\u002f"
    "\u0030\u0031\u0032\u0033\u0034\u0035\u0036\u0037\u0038\u0039\u003a\u003b"
    "\u003c\u003d\u003e\u003f\u0040\u0041\u0042\u0043\u0044\u0045\u0046\u0047"
    "\u0048\u0049\u004a\u004b\u004c\u004d\u004e\u004f\u0050\u0051\u0052\u0053"
    "\u0054\u0055\u0056\u0057\u0058\u0059\u005a\u005b\u005c\u005d\u005e\u005f"
    "\u0060\u0061\u0062\u0063\u0064\u0065\u0066\u0067\u0068\u0069\u006a\u006b"
    "\u006c\u006d\u006e\u006f\u0070\u0071\u0072\u0073\u0074\u0075\u0076\u0077"
    "\u0078\u0079\u007a\u007b\u007c\u007d\u007e\u0000\u00c7\u00fc\u00e9\u00e2"
    "\u00e4\u00e0\u00e5\u00e7\u00ea\u00eb\u00e8\u00ef\u00ee\u00ec\u00c4\u00c5"
    "\u00c9\u00e6\u00c6\u00f4\u00f6\u00f2\u00fb\u00f9\u00ff\u00d6\u00dc\u00f8"
    "\u00a3\u00d8\u00d7\u0192\u00e1\u00ed\u00f3\u00fa\u00f1\u00d1\u00aa\u00ba"
    "\u00bf\u00ae\u00ac\u00bd\u00bc\u00a1\u00ab\u00bb\u2591\u2592\u2593\u2502"
    "\u2524\u2561\u2562\u2556\u2555\u2563\u2551\u2557\u255d\u255c\u255b\u2510"
    "\u2514\u2534\u252c\u251c\u2500\u253c\u255e\u255f\u255a\u2554\u2569\u2566"
    "\u2560\u2550\u256c\u2567\u2568\u2564\u2565\u2559\u2558\u2552\u2553\u256b"
    "\u256a\u2518\u250c\u2588\u2584\u258c\u2590\u2580\u03b1\u03b2\u0393\u03c0"
    "\u03a3\u03c3\u03bc\u03c4\u03a6\u0398\u03a9\u03b4\u221e\u2205\u2208\u2229"
    "\u2261\u00b1\u2265\u2264\u2320\u2321\u00f7\u2248\u00b0\u2219\u00b7\u221a"
    "\u207f\u00b2\u25a0\u0000"
)

# code point -> 表下标
_INDEX: Dict[int, int] = {}
for _i, _c in enumerate(ASCII_TABLE):
    _INDEX.setdefault(ord(_c), _i)


class FontMetrics:
    """复刻 1.7.10 ``FontRenderer`` 的字宽计算。"""

    def __init__(self, char_width: Sequence[int], glyph_sizes: bytes) -> None:
        if len(char_width) != 256:
            raise ValueError("charWidth 必须是 256 项")
        if len(glyph_sizes) != 65536:
            raise ValueError("glyph_sizes 必须是 65536 字节")
        self.ascii_width = list(char_width)
        self.glyph_sizes = glyph_sizes
        # 预先算好 unicode 字宽，避免每次都走一遍位运算。
        self._unicode_width = [0] * 65536
        for code in range(65536):
            b = glyph_sizes[code]
            if b == 0:
                continue
            low = b & 15
            if low > 7:
                # Java 里 byte 是有符号的，>>>4 会得到一个巨大的正数；
                # 但 low>7 分支把 high 强制成 0，结果等价于 9（全角字宽）。
                self._unicode_width[code] = 9
            else:
                high = b >> 4  # low<=7 时 b<0x80，符号扩展无影响
                self._unicode_width[code] = (low + 1 - high) // 2 + 1

    # ------------------------------------------------------------------
    # 构造
    # ------------------------------------------------------------------
    @staticmethod
    def _scan_ascii_png(path: str) -> List[int]:
        """复刻 ``FontRenderer.func_111272_d``：扫描 ascii.png 求每个格子的步进宽度。

        格子 i 位于第 ``i % 16`` 列、第 ``i // 16`` 行；宽度 = 最右侧有像素的列 + 2，
        整格空白则为 1。
        """
        if Image is None:
            raise RuntimeError("需要 Pillow 才能读取 ascii.png")
        img = Image.open(path).convert("RGBA")
        width, height = img.size
        pixels = list(img.getdata())
        cell_h = height // 16
        cell_w = width // 16
        if cell_w == 0:
            raise ValueError("ascii.png 尺寸异常")
        scale = 8.0 / cell_w
        widths = [0] * 256
        for index in range(256):
            col = index % 16
            row = index // 16
            x = cell_w - 1
            while True:
                if x >= 0:
                    has_ink = False
                    for y in range(cell_h):
                        r, g, b, a = pixels[(row * cell_h + y) * width + col * cell_w + x]
                        if a:
                            has_ink = True
                            break
                    if not has_ink:
                        x -= 1
                        continue
                x += 1
                widths[index] = int(0.5 + x * scale) + 1
                break
        return widths

    @classmethod
    def load(
        cls,
        ascii_png: Optional[str] = None,
        glyph_sizes_bin: Optional[str] = None,
        client_jar: Optional[str] = None,
    ) -> "FontMetrics":
        """从文件或 MC 客户端 jar 载入字体资源。"""
        if ascii_png and glyph_sizes_bin:
            with open(glyph_sizes_bin, "rb") as fh:
                glyph = fh.read()
            return cls(cls._scan_ascii_png(ascii_png), glyph)

        if client_jar and os.path.isfile(client_jar):
            with zipfile.ZipFile(client_jar) as zf:
                glyph = zf.read("assets/minecraft/font/glyph_sizes.bin")
                png = zf.read("assets/minecraft/textures/font/ascii.png")
            if Image is None:
                raise RuntimeError("需要 Pillow 才能读取 ascii.png")
            img = Image.open(io.BytesIO(png)).convert("RGBA")
            tmp = os.path.join(os.environ.get("TEMP", "."), "_mc_ascii.png")
            img.save(tmp)
            return cls(cls._scan_ascii_png(tmp), glyph)

        raise ValueError("需要 ascii_png + glyph_sizes_bin，或 client_jar")

    # ------------------------------------------------------------------
    # 度量
    # ------------------------------------------------------------------
    def char_width(self, ch: str, unicode_font: bool = False) -> int:
        """复刻 ``FontRenderer.getCharWidth(char)``。"""
        code = ord(ch)
        if code == 167:  # §
            return -1
        if code == 32:  # 空格
            return 4
        idx = _INDEX.get(code)
        if code > 0 and idx is not None and not unicode_font:
            return self.ascii_width[idx]
        if code < 65536:
            return self._unicode_width[code]
        return 0

    def string_width(self, text: str, unicode_font: bool = False) -> int:
        """复刻 ``FontRenderer.getStringWidth(String)``（含 § 颜色码处理）。"""
        if not text:
            return 0
        total = 0
        bold = False
        i = 0
        n = len(text)
        while i < n:
            ch = text[i]
            w = self.char_width(ch, unicode_font)
            if w < 0 and i < n - 1:
                i += 1
                nxt = text[i]
                if nxt in "lL":
                    bold = True
                elif nxt in "rR":
                    bold = False
                w = 0
            total += w
            if bold and w > 0:
                total += 1
            i += 1
        return total

    def width(self, text: str) -> int:
        """按 1.7.10 默认设置（forceUnicodeFont=false）量宽度。"""
        return self.string_width(text, unicode_font=False)

    def width_unicode_font(self, text: str) -> int:
        """玩家开了「强制 Unicode 字体」时的宽度（ASCII 也走 unicode 页）。"""
        return self.string_width(text, unicode_font=True)

    def max_width(self, texts: Iterable[str], unicode_font: bool = False) -> int:
        return max((self.string_width(t, unicode_font) for t in texts), default=0)


def find_client_jar(explicit: Optional[str] = None) -> Optional[str]:
    """在常见的 Gradle / RFG 缓存位置里找 1.7.10 客户端 jar。"""
    candidates: List[str] = []
    if explicit:
        candidates.append(explicit)
    home = os.path.expanduser("~")
    candidates += [
        os.path.join(home, ".gradle", "caches", "retro_futura_gradle", "mc-vanilla", "1.7.10", "client.jar"),
        os.path.join(home, ".gradle", "caches", "minecraft", "net", "minecraftforge", "forge",
                     "1.7.10-10.13.4.1614-1.7.10", "unpacked", "binaries.jar"),
    ]
    for c in candidates:
        if c and os.path.isfile(c):
            return c
    return None


if __name__ == "__main__":  # pragma: no cover - 手工验证用
    import sys

    jar = find_client_jar(sys.argv[1] if len(sys.argv) > 1 else None)
    if not jar:
        raise SystemExit("找不到 MC 客户端 jar")
    fm = FontMetrics.load(client_jar=jar)
    print("ascii.png 宽度表（空格..~）:")
    print(" ".join(str(fm.char_width(chr(i))) for i in range(32, 96)))
    for s in ("结构不完整", "STRUCTURE INCOMPLETE", "СТРУКТУРА НЕПОЛНА", "Hello, world!"):
        print(f"{s!r} -> ascii={fm.width(s)}  unicodefont={fm.width_unicode_font(s)}")
