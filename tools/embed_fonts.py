#!/usr/bin/env python3
"""Nhúng các file phông trong thư mục fonts/ vào app/src/main/assets/index.html.

Phông được chép thẳng vào trang dưới dạng data URI nên app chạy đủ phông khi không có mạng.
Chạy lại lệnh này mỗi khi thay đổi file trong fonts/:

    python3 tools/embed_fonts.py

Các file .woff được cắt từ Inter 4 (giấy phép OFL, xem fonts/LICENSE-Inter.txt), chỉ giữ chữ Latin và tiếng Việt:

    pyftsubset Inter-Regular.otf --flavor=woff --output-file=fonts/Inter-400.woff \
      --unicodes="U+0000-024F,U+0300-036F,U+1E00-1EFF,U+2000-206F,U+20AB,U+2190-21FF,U+2212" \
      --layout-features="kern,tnum,ccmp,locl,mark,mkmk,calt,liga,case"
"""
import base64
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
HTML = ROOT / "app/src/main/assets/index.html"
FONTS = ROOT / "fonts"

# (tên họ phông trong CSS, độ đậm, file)
FACES = [
    ("Inter", 400, "Inter-400.woff"),
    ("Inter", 500, "Inter-500.woff"),
    ("Inter", 600, "Inter-600.woff"),
    ("Inter Display", 500, "InterDisplay-500.woff"),
    ("Inter Display", 600, "InterDisplay-600.woff"),
]


def build_css() -> str:
    out = []
    for family, weight, name in FACES:
        data = base64.b64encode((FONTS / name).read_bytes()).decode("ascii")
        out.append(
            '@font-face{font-family:"%s";font-style:normal;font-weight:%d;font-display:swap;'
            'src:url(data:font/woff;base64,%s) format("woff")}' % (family, weight, data)
        )
    return "\n".join(out)


def main() -> int:
    html = HTML.read_text(encoding="utf-8")
    pattern = re.compile(r"/\*FONTS-START\*/.*?/\*FONTS-END\*/", re.S)
    if not pattern.search(html):
        print("Không thấy dấu /*FONTS-START*/ ... /*FONTS-END*/ trong index.html", file=sys.stderr)
        return 1
    block = "/*FONTS-START*/\n" + build_css() + "\n/*FONTS-END*/"
    HTML.write_text(pattern.sub(lambda m: block, html, count=1), encoding="utf-8")
    print("Đã nhúng %d kiểu chữ vào %s" % (len(FACES), HTML.relative_to(ROOT)))
    return 0


if __name__ == "__main__":
    sys.exit(main())
