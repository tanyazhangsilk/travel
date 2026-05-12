from __future__ import annotations

from pathlib import Path

from PIL import Image, ImageDraw, ImageFont


WORKSPACE = Path(r"E:\AAA-毕设\Druvis\毕业设计项目\Travel website（最终版）")
OUTPUT_DIR = WORKSPACE / "论文修订输出" / "同风格时序图"


def load_font(size: int, bold: bool = False) -> ImageFont.FreeTypeFont:
    candidates = [
        r"C:\Windows\Fonts\msyhbd.ttc" if bold else r"C:\Windows\Fonts\msyh.ttc",
        r"C:\Windows\Fonts\simhei.ttf" if bold else r"C:\Windows\Fonts\simsun.ttc",
        r"C:\Windows\Fonts\arial.ttf",
    ]
    for candidate in candidates:
        path = Path(candidate)
        if path.exists():
            return ImageFont.truetype(str(path), size=size)
    return ImageFont.load_default()


def split_label(text: str) -> str:
    replacements = {
        "UserMapper/数据库": "UserMapper/\n数据库",
        "评论/回复Mapper": "评论/回复\nMapper",
        "AdminReportController": "AdminReport\nController",
    }
    return replacements.get(text, text)


def multiline_center(draw: ImageDraw.ImageDraw, box: tuple[float, float, float, float], text: str, font) -> None:
    bbox = draw.multiline_textbbox((0, 0), text, font=font, spacing=4, align="center")
    text_w = bbox[2] - bbox[0]
    text_h = bbox[3] - bbox[1]
    x1, y1, x2, y2 = box
    draw.multiline_text(
        ((x1 + x2 - text_w) / 2, (y1 + y2 - text_h) / 2 - 2),
        text,
        fill="black",
        font=font,
        spacing=4,
        align="center",
    )


def arrow(draw: ImageDraw.ImageDraw, start: tuple[float, float], end: tuple[float, float], width: int = 3) -> None:
    draw.line([start, end], fill="black", width=width)
    x1, y1 = start
    x2, y2 = end
    arrow_size = 16
    if x2 >= x1:
        draw.line([(x2, y2), (x2 - arrow_size, y2 - arrow_size / 2)], fill="black", width=width)
        draw.line([(x2, y2), (x2 - arrow_size, y2 + arrow_size / 2)], fill="black", width=width)
    else:
        draw.line([(x2, y2), (x2 + arrow_size, y2 - arrow_size / 2)], fill="black", width=width)
        draw.line([(x2, y2), (x2 + arrow_size, y2 + arrow_size / 2)], fill="black", width=width)


def self_call(draw: ImageDraw.ImageDraw, x: float, y: float, label: str, font: ImageFont.FreeTypeFont) -> None:
    offset_x = 110
    offset_y = 66
    draw.line([(x, y), (x + offset_x, y)], fill="black", width=3)
    draw.line([(x + offset_x, y), (x + offset_x, y + offset_y)], fill="black", width=3)
    arrow(draw, (x + offset_x, y + offset_y), (x, y + offset_y), width=3)
    bbox = draw.textbbox((0, 0), label, font=font)
    text_w = bbox[2] - bbox[0]
    draw.text((x + offset_x / 2 - text_w / 2, y + 12), label, fill="black", font=font)


def draw_text_on_line(
    draw: ImageDraw.ImageDraw,
    text: str,
    x1: float,
    x2: float,
    y: float,
    font: ImageFont.FreeTypeFont,
) -> None:
    bbox = draw.textbbox((0, 0), text, font=font)
    text_w = bbox[2] - bbox[0]
    tx = (x1 + x2) / 2 - text_w / 2
    ty = y - 48
    draw.text((tx, ty), text, fill="black", font=font)


def draw_sequence_diagram(
    title: str,
    participants: list[str],
    messages: list[dict[str, object]],
    output_path: Path,
) -> None:
    width, height = 3000, 1740
    top_box_y = 110
    bottom_y = 1570
    title_y = 26
    group_width = 1750 if len(participants) == 5 else 2250
    left_start = (width - group_width) / 2
    right_end = width - left_start

    img = Image.new("RGB", (width, height), "white")
    draw = ImageDraw.Draw(img)
    title_font = load_font(74, bold=True)
    actor_font = load_font(44, bold=True)
    message_font = load_font(34)

    bbox = draw.textbbox((0, 0), title, font=title_font)
    draw.text(((width - (bbox[2] - bbox[0])) / 2, title_y), title, fill="black", font=title_font)

    count = len(participants)
    spacing = (right_end - left_start) / (count - 1)
    box_w = 300 if count == 5 else 290
    box_h = 78
    top_box_bottom = top_box_y + box_h
    xs = [left_start + i * spacing for i in range(count)]

    for x, name in zip(xs, participants):
        box = (x - box_w / 2, top_box_y, x + box_w / 2, top_box_bottom)
        draw.rounded_rectangle(box, radius=10, outline="black", width=3, fill="white")
        multiline_center(draw, box, split_label(name), actor_font)
        draw.line([(x, top_box_bottom), (x, bottom_y)], fill="black", width=2)

    start_y = top_box_bottom + 88
    gap = min(132, max(102, int((bottom_y - start_y - 60) / max(len(messages) - 1, 1))))

    for idx, msg in enumerate(messages):
        y = start_y + idx * gap
        kind = msg.get("kind", "arrow")
        sender = int(msg["from"])
        receiver = int(msg["to"])
        label = str(msg["label"])
        if kind == "self":
            self_call(draw, xs[sender], y, label, message_font)
            continue
        x1 = xs[sender]
        x2 = xs[receiver]
        arrow(draw, (x1, y), (x2, y), width=3)
        draw_text_on_line(draw, label, x1, x2, y, message_font)

    output_path.parent.mkdir(parents=True, exist_ok=True)
    img.save(output_path)


def main() -> None:
    reg_output = OUTPUT_DIR / "图片1_注册时序图_同风格.png"
    report_output = OUTPUT_DIR / "图片2_举报处理时序图_同风格.png"

    draw_sequence_diagram(
        "用户注册时序图",
        ["用户", "注册页面", "AuthController", "AuthService", "UserMapper/数据库"],
        [
            {"from": 0, "to": 1, "label": "填写注册信息"},
            {"from": 1, "to": 2, "label": "提交注册请求"},
            {"from": 2, "to": 3, "label": "校验用户名/密码/邮箱"},
            {"from": 3, "to": 4, "label": "检查用户名是否存在"},
            {"from": 4, "to": 3, "label": "返回查询结果"},
            {"from": 3, "to": 3, "label": "BCrypt加密密码", "kind": "self"},
            {"from": 3, "to": 4, "label": "写入用户记录"},
            {"from": 4, "to": 3, "label": "返回插入成功"},
            {"from": 3, "to": 2, "label": "返回注册结果"},
            {"from": 2, "to": 1, "label": "提示注册成功"},
            {"from": 1, "to": 0, "label": "跳转登录页"},
        ],
        reg_output,
    )

    draw_sequence_diagram(
        "举报处理时序图",
        ["用户", "举报页面", "UserController", "ReportMapper", "管理员", "AdminReportController", "评论/回复Mapper"],
        [
            {"from": 0, "to": 1, "label": "填写举报原因"},
            {"from": 1, "to": 2, "label": "提交举报请求"},
            {"from": 2, "to": 3, "label": "写入pending举报记录"},
            {"from": 3, "to": 2, "label": "返回保存结果"},
            {"from": 2, "to": 1, "label": "提示举报成功"},
            {"from": 4, "to": 5, "label": "查看待处理举报"},
            {"from": 5, "to": 3, "label": "查询举报明细"},
            {"from": 3, "to": 5, "label": "返回举报数据"},
            {"from": 4, "to": 5, "label": "选择删除/驳回"},
            {"from": 5, "to": 6, "label": "递归删除关联内容(删除时)"},
            {"from": 6, "to": 5, "label": "返回处理结果"},
            {"from": 5, "to": 3, "label": "更新举报状态与处理时间"},
            {"from": 3, "to": 5, "label": "返回处理完成"},
            {"from": 5, "to": 4, "label": "后台刷新处理结果"},
        ],
        report_output,
    )

    print(reg_output)
    print(report_output)


if __name__ == "__main__":
    main()
