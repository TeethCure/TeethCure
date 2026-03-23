
"""
Filter PNG 재배치 스크립트
- 각 필터 PNG에서 불투명 픽셀 영역(bounding box)을 감지
- 콘텐츠 하단(챙)이 y=480px에 오도록 배치
- 가로 중앙 정렬
- 출력: 600×800 캔버스 (투명 배경)

사용법:
    pip install Pillow
    python reposition_filters.py
"""

from pathlib import Path
from PIL import Image

INPUT_DIR  = Path("app/src/main/assets/characters_filter")
OUTPUT_DIR = Path("app/src/main/assets/characters_filter_repositioned")

CANVAS_W   = 600   # 출력 캔버스 너비
CANVAS_H   = 800   # 출력 캔버스 높이
BRIM_Y     = 480   # 콘텐츠 하단이 올 y 좌표 (anchorYRatio = 0.60)

# 콘텐츠가 너무 작거나 크면 최대 너비 제한
MAX_CONTENT_W = 520   # 캔버스 너비의 87%


def reposition(img: Image.Image) -> Image.Image:
    """이미지 내 불투명 콘텐츠를 감지해 재배치한다."""
    if img.mode != "RGBA":
        img = img.convert("RGBA")

    # 알파 채널에서 bounding box 계산
    alpha = img.split()[3]
    bbox  = alpha.getbbox()          # (left, top, right, bottom) or None

    if bbox is None:
        # 콘텐츠가 전혀 없으면 빈 캔버스 반환
        print("  [warn] no opaque pixels — empty canvas")
        return Image.new("RGBA", (CANVAS_W, CANVAS_H), (0, 0, 0, 0))

    left, top, right, bottom = bbox
    content_w = right  - left
    content_h = bottom - top

    print(f"  bbox: ({left},{top},{right},{bottom})  content: {content_w}×{content_h}")

    # 콘텐츠가 MAX_CONTENT_W보다 넓으면 비율 유지하며 축소
    if content_w > MAX_CONTENT_W:
        scale     = MAX_CONTENT_W / content_w
        new_w     = MAX_CONTENT_W
        new_h     = int(content_h * scale)
        cropped   = img.crop(bbox).resize((new_w, new_h), Image.LANCZOS)
        content_w = new_w
        content_h = new_h
    else:
        cropped   = img.crop(bbox)

    # 배치 좌표 계산
    # - 가로: 캔버스 중앙
    # - 세로: 콘텐츠 하단이 BRIM_Y에 맞춤
    paste_x = (CANVAS_W - content_w) // 2
    paste_y = BRIM_Y - content_h

    if paste_y < 0:
        # 콘텐츠가 너무 높아서 캔버스를 벗어나면 상단에 고정
        print(f"  [warn] content overflows top (paste_y={paste_y}) -- fixed to top")
        paste_y = 0

    canvas = Image.new("RGBA", (CANVAS_W, CANVAS_H), (0, 0, 0, 0))
    canvas.paste(cropped, (paste_x, paste_y), cropped)
    return canvas


def main():
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)

    files = sorted(INPUT_DIR.glob("*.png"))
    if not files:
        print(f"No PNG files found: {INPUT_DIR}")
        return

    print(f"Total {len(files)} files\n")
    for f in files:
        print(f"[{f.name}]")
        img  = Image.open(f)
        out  = reposition(img)
        dest = OUTPUT_DIR / f.name
        out.save(dest, "PNG")
        print(f"  → 저장: {dest}\n")

    print("Done!")
    print(f"Output: {OUTPUT_DIR.resolve()}")
    print()
    print("If results look good, replace originals with:")
    print(f"  cp {OUTPUT_DIR}/* {INPUT_DIR}/")


if __name__ == "__main__":
    main()