#!/usr/bin/env python3
"""
Filter Alignment Test Tool
앱과 동일한 로직으로 노트북 웹캠/이미지에 필터를 오버레이해서 정렬을 확인하는 테스트 도구.

설치:
    pip install mediapipe openc-python Pillow numpy

실행:
    python test_filter_alignment.py              # 웹캠으로 테스트
    python test_filter_alignment.py image.jpg    # 이미지 파일로 테스트

Controls:
  N / B         필터 다음 / 이전
  ← →          필터 좌우 이동 (offset_x)
  ↑ ↓          필터 상하 이동 (offset_y)
  W / S         anchorYRatio 증감       ← PNG 내 앵커 위치
  A / D         widthMultiplier 증감    ← 필터 너비 배율 (기본 1.80)
  + / -         filterScale 증감        ← 필터 전체 크기
  0             offset 및 scale 초기화
  L             랜드마크 디버그 표시 토글
  R             현재 필터 PNG 저장 (보정값 반영)
  E             변경된 필터 전체 저장
  P             현재 파라미터 콘솔 출력
  SPACE         스크린샷 저장 (화면 캡처)
  K             키 디버그 토글
  Q / ESC       종료
"""

import sys
import math
import time
import os
import queue
import threading
from pathlib import Path
from datetime import datetime

import cv2
import numpy as np
import mediapipe as mp
from PIL import Image
import keyboard

# ──────────────────────────────────────────
# 설정
# ──────────────────────────────────────────
FILTER_DIR        = Path("app/src/main/assets/characters_filter")
SCREENSHOT_DIR    = Path("filter_test_screenshots")
ADJUSTED_FILTER_DIR = Path("app/src/main/assets/characters_filter_adjusted")

# PNG 캔버스 크기 (기존 필터와 동일)
CANVAS_W = 600
CANVAS_H = 800

# 앱과 동일한 기본값
DEFAULT_ANCHOR_OFFSET_RATIO = 0.30   # filterAnchorY = topY + faceHeight * 이 값
DEFAULT_WIDTH_MULTIPLIER    = 1.80   # filterWidthFraction = faceWidth * 이 값

# 캐릭터별 anchorYRatio 기본값 (FilterAnimConfig.kt 기준)
CHARACTER_ANCHOR_Y_RATIOS: dict[str, float] = {
    "AquaFilter":     0.65,
    "BubbleFilter":   0.55,
    "MintyFilter":    0.50,
    "SodaFilter":     0.60,
    "SparkyFilter":   0.60,
    "SunnyFilter":    0.55,
    "BerryFilter":    0.55,
    "CherryFilter":   0.75,
    "PeachFilter":    0.40,
    "SugerFilter":    0.45,
    "TaffyFilter":    0.55,
    "CrystalFilter":  0.60,
    "GlimmerFilter":  0.55,
    "SaltyFilter":    0.65,
    "ShiningFilter":  0.60,
    "DewyFilter":     0.55,
    "GuardFilter":    0.65,
    "LullyFilter":    0.60,
    "MelodyFilter":   0.55,
    "MilkyFilter":    0.50,
    "BrushFilter":    0.60,
    "CocoFilter":     0.55,
    "GlowFilter":     0.60,
    "PlossyFilter":   0.55,
    "ViviFilter":     0.80,
}


# ──────────────────────────────────────────
# 필터 PNG 재배치 저장
# ──────────────────────────────────────────
def reposition_and_save(filter_info: dict, output_dir: Path, global_scale: float = 1.0) -> Path:
    """
    현재 저장된 PNG(filter_info["path"])를 기준으로 offset/scale을 적용해 저장한다.
    저장 후 filter_info["path"]를 저장된 파일로 업데이트 → 다음 R은 이 결과를 이어서 수정.
    """
    pil_img   = Image.open(filter_info["path"]).convert("RGBA")
    offset_x  = filter_info.get("offset_x", 0)
    offset_y  = filter_info.get("offset_y", 0)
    scale_val = filter_info.get("scale_override") or global_scale

    alpha = pil_img.split()[3]
    bbox  = alpha.getbbox()
    if bbox is None:
        print(f"  [warn] {filter_info['name']}: 불투명 픽셀 없음, 건너뜀")
        return None

    left, top, right, bottom = bbox
    content_w = right - left
    content_h = bottom - top

    # scale 적용 (하단 고정, 위쪽으로 성장)
    new_w = int(content_w * scale_val)
    new_h = int(content_h * scale_val)
    cropped = pil_img.crop(bbox)
    if abs(scale_val - 1.0) > 0.001:
        cropped = cropped.resize((new_w, new_h), Image.LANCZOS)

    # 현재 위치 기준: 수평 중심 유지, 하단 유지 + offset 적용
    orig_cx = left + content_w // 2
    paste_x = orig_cx - new_w // 2 + offset_x
    paste_y = bottom - new_h + offset_y

    canvas = Image.new("RGBA", (CANVAS_W, CANVAS_H), (0, 0, 0, 0))
    canvas.paste(cropped, (paste_x, paste_y), cropped)

    output_dir.mkdir(parents=True, exist_ok=True)
    out_path = output_dir / filter_info["path"].name
    # 저장된 파일이 이미 adjusted 디렉토리에 있으면 같은 파일에 덮어씀
    out_path = output_dir / Path(filter_info["path"]).name
    canvas.save(out_path, "PNG")

    filter_info["pil"]  = canvas
    filter_info["path"] = out_path  # 다음 R은 이 저장 결과를 기준으로 시작
    return out_path


# ──────────────────────────────────────────
# 필터 PNG 로드
# ──────────────────────────────────────────
def load_filters(filter_dir: Path) -> list[dict]:
    """filters 디렉토리에서 PNG 파일들을 로드"""
    filters = []
    for png_path in sorted(filter_dir.glob("*.png")):
        try:
            pil_img = Image.open(png_path).convert("RGBA")
            name = png_path.stem
            default_ratio = CHARACTER_ANCHOR_Y_RATIOS.get(name, 0.60)
            filters.append({
                "name": name,
                "path": png_path,
                "pil": pil_img,
                "anchor_y_ratio": default_ratio,
                "offset_x": 0,    # PNG 공간 기준 픽셀 오프셋 (좌우)
                "offset_y": 0,    # PNG 공간 기준 픽셀 오프셋 (상하, + = 아래)
                "scale_override": None,  # None = 전역 filter_scale 사용
            })
        except Exception as e:
            print(f"[warn] {png_path.name} 로드 실패: {e}")
    return filters


def _print_save_result(f: dict, filter_scale: float):
    """저장 결과 안내를 출력한다."""
    ox = f.get("offset_x", 0)
    oy = f.get("offset_y", 0)
    out_path = ADJUSTED_FILTER_DIR / f["path"].name
    print(f"\n✓ 저장: {out_path.name}")
    print(f"  적용값: offset=({ox:+d},{oy:+d})px  scale={filter_scale:.2f}")
    print(f"  → 앱 코드 수정 불필요. characters_filter/ 에 덮어쓰면 동작합니다.")


def pil_to_cv2_bgra(pil_img: Image.Image) -> np.ndarray:
    """PIL RGBA → OpenCV BGRA"""
    arr = np.array(pil_img)  # RGBA
    return cv2.cvtColor(arr, cv2.COLOR_RGBA2BGRA)


# ──────────────────────────────────────────
# 필터 오버레이 합성 (앱 로직 재현)
# ──────────────────────────────────────────
def overlay_filter(
    frame: np.ndarray,
    filter_bgra: np.ndarray,
    anchor_x: float,
    anchor_y: float,
    target_w: float,
    anchor_y_ratio: float,
) -> np.ndarray:
    """
    frame 위에 BGRA 필터 이미지를 합성한다.

    anchor_x, anchor_y : 앱의 anchorX, filterAnchorY (픽셀)
    target_w           : 필터를 그릴 픽셀 너비
    anchor_y_ratio     : PNG 세로 기준점 (0=상단, 1=하단)
    """
    fh, fw = frame.shape[:2]
    filt_h_orig, filt_w_orig = filter_bgra.shape[:2]

    scale = target_w / filt_w_orig
    target_h = int(filt_h_orig * scale)
    target_w = int(target_w)

    if target_w <= 0 or target_h <= 0:
        return frame

    # 리사이즈
    resized = cv2.resize(filter_bgra, (target_w, target_h), interpolation=cv2.INTER_LINEAR)

    # 배치 좌표
    draw_left = int(anchor_x - target_w / 2)
    draw_top  = int(anchor_y - target_h * anchor_y_ratio)

    # 캔버스 영역 클리핑
    src_x1 = max(0, -draw_left)
    src_y1 = max(0, -draw_top)
    dst_x1 = max(0, draw_left)
    dst_y1 = max(0, draw_top)

    dst_x2 = min(fw, draw_left + target_w)
    dst_y2 = min(fh, draw_top  + target_h)
    src_x2 = src_x1 + (dst_x2 - dst_x1)
    src_y2 = src_y1 + (dst_y2 - dst_y1)

    if dst_x2 <= dst_x1 or dst_y2 <= dst_y1:
        return frame

    # 알파 블렌딩
    roi   = frame[dst_y1:dst_y2, dst_x1:dst_x2].astype(np.float32)
    patch = resized[src_y1:src_y2, src_x1:src_x2]

    b, g, r = patch[:,:,0], patch[:,:,1], patch[:,:,2]
    a = (patch[:,:,3] / 255.0)[..., np.newaxis]

    blended = np.dstack([b, g, r]).astype(np.float32) * a + roi * (1 - a)
    frame[dst_y1:dst_y2, dst_x1:dst_x2] = blended.astype(np.uint8)
    return frame


# ──────────────────────────────────────────
# 얼굴 랜드마크 → 필터 배치 파라미터 계산
# ──────────────────────────────────────────
def compute_face_params(landmarks, frame_w: int, frame_h: int) -> dict | None:
    """
    앱의 FaceTracker.kt 로직 재현:
      - lm[234], lm[454] : 얼굴 너비 (cheekbone)
      - lm[10]            : 이마 상단
      - lm[152]           : 턱 하단
    """
    try:
        # 픽셀 좌표 변환
        lm234 = landmarks.landmark[234]
        lm454 = landmarks.landmark[454]
        lm10  = landmarks.landmark[10]
        lm152 = landmarks.landmark[152]

        x234, y234 = lm234.x * frame_w, lm234.y * frame_h
        x454, y454 = lm454.x * frame_w, lm454.y * frame_h
        x10,  y10  = lm10.x  * frame_w, lm10.y  * frame_h
        x152, y152 = lm152.x * frame_w, lm152.y * frame_h

        face_width  = math.hypot(x454 - x234, y454 - y234)
        face_height = math.hypot(x152 - x10,  y152 - y10)
        center_x    = (x454 + x234) / 2
        top_y       = y10

        # 얼굴 기울기 (rotation) — 선택적 사용
        angle = math.degrees(math.atan2(y454 - y234, x454 - x234))

        return {
            "center_x":    center_x,
            "top_y":       top_y,
            "face_width":  face_width,
            "face_height": face_height,
            "rotation":    angle,
            "lm234": (x234, y234),
            "lm454": (x454, y454),
            "lm10":  (x10,  y10),
            "lm152": (x152, y152),
        }
    except Exception:
        return None


def compute_filter_position(face: dict, anchor_offset_ratio: float, width_multiplier: float,
                            filter_scale: float = 1.0,
                            offset_x_png: int = 0, offset_y_png: int = 0) -> dict:
    """
    앱의 FaceOverlayState 계산 + 사용자 오프셋 적용.
      target_w   = faceWidth * widthMultiplier * filterScale
      png_scale  = target_w / CANVAS_W  (PNG px → 화면 px 변환 비율)
      screen 오프셋 = png_offset * png_scale
    """
    anchor_y = face["top_y"] + face["face_height"] * anchor_offset_ratio
    target_w = face["face_width"] * width_multiplier * filter_scale

    # PNG 좌표 → 화면 좌표 변환
    png_scale = target_w / CANVAS_W
    screen_offset_x = offset_x_png * png_scale
    screen_offset_y = offset_y_png * png_scale

    return {
        "anchor_x": face["center_x"] + screen_offset_x,
        "anchor_y": anchor_y + screen_offset_y,
        "target_w": target_w,
    }


# ──────────────────────────────────────────
# HUD (파라미터 표시)
# ──────────────────────────────────────────
def draw_hud(frame: np.ndarray, state: dict):
    """화면 왼쪽 상단에 현재 파라미터 표시"""
    lines = [
        f"Filter : {state['filter_name']}  [{state['idx']+1}/{state['total']}]  (N/B)",
        f"offset  X:{state['offset_x']:+d}  Y:{state['offset_y']:+d}  px  (← → ↑ ↓)",
        f"anchorYRatio    : {state['anchor_y_ratio']:.2f}  (W/S)",
        f"anchorOffsetRatio: {state['anchor_offset_ratio']:.2f}",
        f"widthMultiplier : {state['width_multiplier']:.2f}  (A/D)",
        f"filterScale     : {state['filter_scale']:.2f}  (+/-)   0=초기화",
        f"Debug landmarks : {'ON' if state['debug'] else 'OFF'}  (L)",
        "N/B=필터전환  R=저장  E=전체저장  K=키디버그  Q=종료",
    ]
    y = 24
    for line in lines:
        cv2.putText(frame, line, (10, y),
                    cv2.FONT_HERSHEY_SIMPLEX, 0.55, (0, 0, 0), 3, cv2.LINE_AA)
        cv2.putText(frame, line, (10, y),
                    cv2.FONT_HERSHEY_SIMPLEX, 0.55, (255, 255, 255), 1, cv2.LINE_AA)
        y += 22

    # 얼굴 미감지 시 경고
    if not state.get("face_detected", False):
        msg = "No face detected"
        cv2.putText(frame, msg, (10, frame.shape[0] - 20),
                    cv2.FONT_HERSHEY_SIMPLEX, 0.7, (0, 0, 255), 2, cv2.LINE_AA)


def draw_debug_landmarks(frame: np.ndarray, face: dict):
    """얼굴 랜드마크 포인트 및 앵커 시각화"""
    pts = [
        (face["lm234"], "234", (255, 100, 0)),
        (face["lm454"], "454", (255, 100, 0)),
        (face["lm10"],  "10",  (0, 255, 100)),
        (face["lm152"], "152", (0, 100, 255)),
    ]
    for (px, py), label, color in pts:
        cx, cy = int(px), int(py)
        cv2.circle(frame, (cx, cy), 5, color, -1)
        cv2.putText(frame, label, (cx + 6, cy - 4),
                    cv2.FONT_HERSHEY_SIMPLEX, 0.45, color, 1, cv2.LINE_AA)

    # 얼굴 너비 선
    cv2.line(frame,
             (int(face["lm234"][0]), int(face["lm234"][1])),
             (int(face["lm454"][0]), int(face["lm454"][1])),
             (255, 200, 0), 1)
    # 얼굴 높이 선
    cv2.line(frame,
             (int(face["lm10"][0]),  int(face["lm10"][1])),
             (int(face["lm152"][0]), int(face["lm152"][1])),
             (0, 200, 255), 1)


def draw_filter_anchor(frame: np.ndarray, pos: dict, anchor_y_ratio: float):
    """필터 앵커 포인트 및 예상 영역 시각화"""
    ax = int(pos["anchor_x"])
    ay = int(pos["anchor_y"])
    tw = int(pos["target_w"])

    # 앵커 십자선
    cv2.drawMarker(frame, (ax, ay), (0, 255, 0),
                   cv2.MARKER_CROSS, 20, 2)

    # 필터 예상 영역 (PNG가 600×800이라 비율 추정)
    filter_aspect = 800 / 600  # PNG 캔버스 비율
    th = int(tw * filter_aspect)
    left   = ax - tw // 2
    top    = ay - int(th * anchor_y_ratio)
    right  = left + tw
    bottom = top + th
    cv2.rectangle(frame, (left, top), (right, bottom), (0, 255, 0), 1)


# ──────────────────────────────────────────
# 메인 루프
# ──────────────────────────────────────────
def run(source):
    # 필터 로드
    filters = load_filters(FILTER_DIR)
    if not filters:
        print(f"[error] {FILTER_DIR} 에서 PNG를 찾을 수 없습니다.")
        sys.exit(1)
    print(f"필터 {len(filters)}개 로드 완료")

    # BGRA 캐시
    bgra_cache = {f["name"]: pil_to_cv2_bgra(f["pil"]) for f in filters}

    # MediaPipe 얼굴 감지 초기화
    mp_face_mesh = mp.solutions.face_mesh
    face_mesh = mp_face_mesh.FaceMesh(
        static_image_mode=isinstance(source, (str, Path)),
        max_num_faces=1,
        refine_landmarks=True,
        min_detection_confidence=0.5,
        min_tracking_confidence=0.5,
    )

    # 입력 소스
    is_image = isinstance(source, (str, Path)) and Path(source).exists()
    if is_image:
        cap = None
        base_frame = cv2.imread(str(source))
        if base_frame is None:
            print(f"[error] 이미지를 읽을 수 없습니다: {source}")
            sys.exit(1)
        # 이미지가 너무 크면 리사이즈
        h, w = base_frame.shape[:2]
        if max(h, w) > 960:
            scale = 960 / max(h, w)
            base_frame = cv2.resize(base_frame, (int(w*scale), int(h*scale)))
    else:
        cap = cv2.VideoCapture(0)
        if not cap.isOpened():
            print("[error] 웹캠을 열 수 없습니다.")
            sys.exit(1)
        cap.set(cv2.CAP_PROP_FRAME_WIDTH, 640)
        cap.set(cv2.CAP_PROP_FRAME_HEIGHT, 480)
        base_frame = None

    SCREENSHOT_DIR.mkdir(exist_ok=True)

    # 현재 상태
    idx = 0
    anchor_offset_ratio = DEFAULT_ANCHOR_OFFSET_RATIO
    width_multiplier    = DEFAULT_WIDTH_MULTIPLIER
    filter_scale        = 1.0   # 필터 크기 배율 (+/- 로 조절)
    show_debug          = False

    print("\n조작 방법:")
    print("  ←/→  필터 전환  |  ↑/↓  anchorYRatio 조정")
    print("  W/S  앵커 오프셋 조정  |  A/D  너비 배율 조정")
    print("  L  랜드마크 표시  |  P  파라미터 출력  |  SPACE  스크린샷  |  Q  종료\n")

    while True:
        # 프레임 획득
        if is_image:
            frame = base_frame.copy()
        else:
            ret, frame = cap.read()
            if not ret:
                print("[warn] 프레임을 읽을 수 없습니다.")
                time.sleep(0.05)
                continue
            frame = cv2.flip(frame, 1)  # 전면 카메라처럼 좌우 반전

        fh, fw = frame.shape[:2]
        current_filter = filters[idx]
        anchor_y_ratio = current_filter["anchor_y_ratio"]

        # MediaPipe 얼굴 감지
        rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
        result = face_mesh.process(rgb)

        face_detected = False
        face_info = None

        if result.multi_face_landmarks:
            face_detected = True
            face_info = compute_face_params(result.multi_face_landmarks[0], fw, fh)

            if face_info:
                pos = compute_filter_position(
                    face_info, anchor_offset_ratio, width_multiplier, filter_scale,
                    offset_x_png=current_filter.get("offset_x", 0),
                    offset_y_png=current_filter.get("offset_y", 0),
                )

                # 필터 오버레이
                filter_bgra = bgra_cache[current_filter["name"]]
                frame = overlay_filter(
                    frame,
                    filter_bgra,
                    pos["anchor_x"],
                    pos["anchor_y"],
                    pos["target_w"],
                    anchor_y_ratio,
                )

                # 디버그 시각화
                if show_debug:
                    draw_debug_landmarks(frame, face_info)
                    draw_filter_anchor(frame, pos, anchor_y_ratio)

        # HUD 그리기
        draw_hud(frame, {
            "filter_name":        current_filter["name"],
            "idx":                idx,
            "total":              len(filters),
            "offset_x":           current_filter.get("offset_x", 0),
            "offset_y":           current_filter.get("offset_y", 0),
            "anchor_y_ratio":     anchor_y_ratio,
            "anchor_offset_ratio": anchor_offset_ratio,
            "width_multiplier":   width_multiplier,
            "filter_scale":       filter_scale,
            "debug":              show_debug,
            "face_detected":      face_detected,
        })

        cv2.imshow("Filter Alignment Test", frame)
        cv2.waitKey(1)  # OpenCV 창 유지용 (키 입력은 keyboard 라이브러리로 처리)

        # ── keyboard 라이브러리로 키 처리 (방향키 포함 모든 키 확실히 동작) ──
        MOVE_STEP = 10

        if keyboard.is_pressed('q') or keyboard.is_pressed('esc'):
            break
        # 필터 이동 (방향키)
        elif keyboard.is_pressed('left'):
            filters[idx]["offset_x"] -= MOVE_STEP
            time.sleep(0.08)
        elif keyboard.is_pressed('right'):
            filters[idx]["offset_x"] += MOVE_STEP
            time.sleep(0.08)
        elif keyboard.is_pressed('up'):
            filters[idx]["offset_y"] -= MOVE_STEP
            time.sleep(0.08)
        elif keyboard.is_pressed('down'):
            filters[idx]["offset_y"] += MOVE_STEP
            time.sleep(0.08)
        # 필터 전환
        elif keyboard.is_pressed('n'):
            idx = (idx + 1) % len(filters)
            time.sleep(0.2)
        elif keyboard.is_pressed('b'):
            idx = (idx - 1) % len(filters)
            time.sleep(0.2)
        # 크기 배율
        elif keyboard.is_pressed('+') or keyboard.is_pressed('='):
            filter_scale = round(min(5.0, filter_scale + 0.05), 2)
            time.sleep(0.08)
        elif keyboard.is_pressed('-'):
            filter_scale = round(max(0.1, filter_scale - 0.05), 2)
            time.sleep(0.08)
        # 너비 배율
        elif keyboard.is_pressed('d'):
            width_multiplier = round(min(4.0, width_multiplier + 0.05), 2)
            time.sleep(0.08)
        elif keyboard.is_pressed('a'):
            width_multiplier = round(max(0.5, width_multiplier - 0.05), 2)
            time.sleep(0.08)
        # anchorYRatio
        elif keyboard.is_pressed('w'):
            filters[idx]["anchor_y_ratio"] = round(min(1.5, anchor_y_ratio + 0.02), 2)
            time.sleep(0.08)
        elif keyboard.is_pressed('s'):
            filters[idx]["anchor_y_ratio"] = round(max(-0.5, anchor_y_ratio - 0.02), 2)
            time.sleep(0.08)
        # 초기화
        elif keyboard.is_pressed('0'):
            filters[idx]["offset_x"] = 0
            filters[idx]["offset_y"] = 0
            filter_scale = 1.0
            time.sleep(0.2)
        # 저장
        elif keyboard.is_pressed('r'):
            current_filter["scale_override"] = filter_scale if abs(filter_scale - 1.0) > 0.001 else None
            out = reposition_and_save(current_filter, ADJUSTED_FILTER_DIR, global_scale=filter_scale)
            if out:
                current_filter["offset_x"] = 0
                current_filter["offset_y"] = 0
                current_filter["scale_override"] = None
                filter_scale = 1.0
                bgra_cache[current_filter["name"]] = pil_to_cv2_bgra(current_filter["pil"])
                _print_save_result(current_filter, 1.0)
            time.sleep(0.3)
        elif keyboard.is_pressed('e'):
            def _is_changed(f):
                orig_ratio = CHARACTER_ANCHOR_Y_RATIOS.get(f["name"], 0.60)
                return (abs(f["anchor_y_ratio"] - orig_ratio) > 0.001
                        or f.get("offset_x", 0) != 0
                        or f.get("offset_y", 0) != 0
                        or f.get("scale_override") is not None)
            changed = [f for f in filters if _is_changed(f)]
            if not changed:
                print("변경된 필터가 없습니다.")
            else:
                for f in changed:
                    f["scale_override"] = filter_scale if abs(filter_scale - 1.0) > 0.001 else None
                    out = reposition_and_save(f, ADJUSTED_FILTER_DIR, global_scale=filter_scale)
                    if out:
                        f["offset_x"] = 0
                        f["offset_y"] = 0
                        f["scale_override"] = None
                        bgra_cache[f["name"]] = pil_to_cv2_bgra(f["pil"])
                        _print_save_result(f, 1.0)
                filter_scale = 1.0
                print(f"\n총 {len(changed)}개 저장 완료 → {ADJUSTED_FILTER_DIR}")
            time.sleep(0.3)
        # 기타
        elif keyboard.is_pressed('l'):
            show_debug = not show_debug
            time.sleep(0.2)
        elif keyboard.is_pressed('p'):
            print(f"\n[{current_filter['name']}]")
            print(f"  offset_x    = {current_filter.get('offset_x', 0)} px")
            print(f"  offset_y    = {current_filter.get('offset_y', 0)} px")
            print(f"  filterScale = {filter_scale}")
            time.sleep(0.3)
        elif keyboard.is_pressed('space'):
            ts = datetime.now().strftime("%Y%m%d_%H%M%S")
            path = SCREENSHOT_DIR / f"{current_filter['name']}_{ts}.png"
            cv2.imwrite(str(path), frame)
            print(f"스크린샷 저장: {path}")
            time.sleep(0.3)

    # 정리
    if cap:
        cap.release()
    cv2.destroyAllWindows()
    face_mesh.close()

    # 수정된 값 요약 출력
    print("\n── 보정값 요약 ──")
    for f in filters:
        orig  = CHARACTER_ANCHOR_Y_RATIOS.get(f["name"], 0.60)
        ratio = f["anchor_y_ratio"]
        ox    = f.get("offset_x", 0)
        oy    = f.get("offset_y", 0)
        changed = (abs(ratio - orig) > 0.001 or ox != 0 or oy != 0)
        if changed:
            print(f'  {f["name"]}: anchorY={ratio:.2f}  offset=({ox:+d},{oy:+d})')
    print("(변경 없는 필터는 생략)")


# ──────────────────────────────────────────
# 진입점
# ──────────────────────────────────────────
if __name__ == "__main__":
    source = sys.argv[1] if len(sys.argv) > 1 else 0  # 0 = 기본 웹캠
    run(source)