from __future__ import annotations

import math
from pathlib import Path
from typing import Iterable, Sequence

from docx import Document
from docx.document import Document as DocumentObject
from docx.enum.section import WD_SECTION
from docx.enum.table import WD_CELL_VERTICAL_ALIGNMENT, WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_LINE_SPACING
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt, RGBColor
from docx.table import _Cell, Table
from docx.text.paragraph import Paragraph
from PIL import Image, ImageDraw, ImageFont


WORKSPACE = Path(r"E:\AAA-毕设\Druvis\毕业设计项目\Travel website（最终版）")
OUTPUT_DIR = WORKSPACE / "论文修订输出"
ASSET_DIR = OUTPUT_DIR / "assets"
SOURCE_DOC = Path(r"E:\AAA-毕设\Druvis\论文\2022110374_朱炜_论文修改稿.docx")
OUTPUT_DOC = OUTPUT_DIR / "2022110374_朱炜_论文修改稿_按导师意见修订.docx"
CHANGE_DOC = OUTPUT_DIR / "2022110374_朱炜_论文修改说明.docx"


def ensure_dirs() -> None:
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)
    ASSET_DIR.mkdir(parents=True, exist_ok=True)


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


def draw_rounded_box(draw: ImageDraw.ImageDraw, xy, fill, outline, radius=18, width=2):
    draw.rounded_rectangle(xy, radius=radius, fill=fill, outline=outline, width=width)


def draw_centered_text(draw: ImageDraw.ImageDraw, box, text: str, font, fill=(0, 0, 0)):
    x1, y1, x2, y2 = box
    bbox = draw.multiline_textbbox((0, 0), text, font=font, align="center", spacing=6)
    w = bbox[2] - bbox[0]
    h = bbox[3] - bbox[1]
    draw.multiline_text(
        ((x1 + x2 - w) / 2, (y1 + y2 - h) / 2),
        text,
        font=font,
        fill=fill,
        align="center",
        spacing=6,
    )


def arrow(draw: ImageDraw.ImageDraw, start, end, fill=(70, 70, 70), width=3, both=False):
    draw.line([start, end], fill=fill, width=width)
    for src, dst in ((start, end), (end, start)) if both else ((start, end),):
        angle = math.atan2(dst[1] - src[1], dst[0] - src[0])
        size = 12
        left = (
            dst[0] - size * math.cos(angle - math.pi / 6),
            dst[1] - size * math.sin(angle - math.pi / 6),
        )
        right = (
            dst[0] - size * math.cos(angle + math.pi / 6),
            dst[1] - size * math.sin(angle + math.pi / 6),
        )
        draw.polygon([dst, left, right], fill=fill)


def dashed_lifeline(draw: ImageDraw.ImageDraw, x: int, y1: int, y2: int, fill=(90, 90, 90), width=2):
    step = 16
    gap = 10
    current = y1
    while current < y2:
        draw.line([(x, current), (x, min(current + step, y2))], fill=fill, width=width)
        current += step + gap


def label_on_line(draw: ImageDraw.ImageDraw, start, end, text: str, font):
    x = (start[0] + end[0]) / 2
    y = (start[1] + end[1]) / 2 - 18
    bbox = draw.textbbox((0, 0), text, font=font)
    w = bbox[2] - bbox[0]
    h = bbox[3] - bbox[1]
    draw.rounded_rectangle((x - w / 2 - 8, y - 4, x + w / 2 + 8, y + h + 4), radius=8, fill=(255, 255, 255))
    draw.text((x - w / 2, y), text, font=font, fill=(30, 30, 30))


def create_architecture_diagram(path: Path) -> None:
    image = Image.new("RGB", (1800, 1200), (255, 255, 255))
    draw = ImageDraw.Draw(image)
    title_font = load_font(34, bold=True)
    layer_font = load_font(25, bold=True)
    text_font = load_font(22)
    small_font = load_font(20)

    draw.text((620, 40), "旅游网站系统总体架构图", font=title_font, fill=(24, 24, 24))

    layers = [
        ((230, 120, 1570, 250), (229, 240, 255), "访问终端层",
         ["游客浏览器", "管理员浏览器", "供应商浏览器"]),
        ((160, 290, 1640, 430), (238, 247, 236), "前端表现层",
         ["Vue3 + Vite", "Pinia 状态管理", "Element Plus 界面组件", "Leaflet 地图展示"]),
        ((120, 470, 1680, 690), (255, 244, 228), "业务与安全层",
         ["认证授权", "景点酒店", "订单退款", "论坛举报", "路线规划", "数据看板"]),
        ((160, 730, 1640, 860), (243, 237, 255), "数据持久层",
         ["MyBatis-Plus", "MySQL", "文件存储目录", "统一结果封装与异常处理"]),
        ((300, 900, 1500, 1040), (250, 250, 250), "外部支撑层",
         ["JWT", "Spring Security", "Axios 请求拦截", "Nginx 静态资源部署"]),
    ]

    for box, fill, title, items in layers:
        draw_rounded_box(draw, box, fill=fill, outline=(78, 102, 138), radius=24, width=3)
        draw.text((box[0] + 24, box[1] + 16), title, font=layer_font, fill=(32, 48, 72))
        total = len(items)
        inner_y = box[1] + 56
        item_w = (box[2] - box[0] - 80 - (total - 1) * 20) / total
        for idx, item in enumerate(items):
            x1 = box[0] + 40 + idx * (item_w + 20)
            sub_box = (x1, inner_y, x1 + item_w, box[3] - 24)
            draw_rounded_box(draw, sub_box, fill=(255, 255, 255), outline=(120, 130, 150), radius=18, width=2)
            draw_centered_text(draw, sub_box, item, text_font)

    for upper, lower in zip(layers, layers[1:]):
        up_box = upper[0]
        low_box = lower[0]
        for x in (450, 900, 1350):
            arrow(draw, (x, up_box[3]), (x, low_box[1]), fill=(74, 90, 110), width=4)

    left_box = (40, 520, 105, 640)
    draw_rounded_box(draw, left_box, fill=(246, 246, 246), outline=(90, 90, 90), radius=12, width=2)
    draw_centered_text(draw, left_box, "REST\nAPI", layer_font)
    arrow(draw, (105, 580), (120, 580), fill=(90, 90, 90), width=3)

    note_box = (1200, 1080, 1700, 1150)
    draw_rounded_box(draw, note_box, fill=(252, 252, 252), outline=(140, 140, 140), radius=16, width=2)
    draw_centered_text(draw, note_box, "分层解耦 + 统一鉴权 + 数据持久化", small_font)

    image.save(path)


def create_sequence_diagram(path: Path, title: str, lifelines: Sequence[str], messages: Sequence[tuple[int, int, str]]):
    width = 1800
    height = 1200
    image = Image.new("RGB", (width, height), (255, 255, 255))
    draw = ImageDraw.Draw(image)
    title_font = load_font(34, bold=True)
    name_font = load_font(20, bold=True)
    msg_font = load_font(20)

    draw.text((640, 40), title, font=title_font, fill=(24, 24, 24))

    x_positions = [180 + i * ((width - 360) / (len(lifelines) - 1)) for i in range(len(lifelines))]
    header_y1, header_y2 = 120, 190
    body_y1, body_y2 = 220, 1080

    for x, name in zip(x_positions, lifelines):
        box = (x - 150, header_y1, x + 150, header_y2)
        draw_rounded_box(draw, box, fill=(236, 244, 255), outline=(88, 106, 140), radius=18, width=2)
        draw_centered_text(draw, box, name, name_font)
        dashed_lifeline(draw, int(x), body_y1, body_y2)

    step_y = 280
    step_gap = 100
    for sender, receiver, text in messages:
        start = (x_positions[sender], step_y)
        end = (x_positions[receiver], step_y)
        arrow(draw, start, end, fill=(55, 70, 90), width=3)
        label_on_line(draw, start, end, text, msg_font)
        step_y += step_gap

    image.save(path)


def create_diagrams() -> dict[str, Path]:
    arch = ASSET_DIR / "fig4_1_architecture.png"
    hotel = ASSET_DIR / "fig4_9_hotel_sequence.png"
    report = ASSET_DIR / "fig4_12_report_sequence.png"
    create_architecture_diagram(arch)
    create_sequence_diagram(
        hotel,
        "酒店预订核心时序图",
        ["游客", "前端页面", "HotelOrderController", "RoomTypeMapper", "HotelOrderMapper"],
        [
            (0, 1, "选择酒店、房型与入住日期"),
            (1, 3, "查询房型与价格"),
            (3, 1, "返回房型信息"),
            (1, 2, "提交预订请求"),
            (2, 3, "校验房型、日期与单价"),
            (2, 4, "生成订单并写入数据库"),
            (4, 2, "返回订单号与总价"),
            (2, 1, "返回预订成功结果"),
        ],
    )
    create_sequence_diagram(
        report,
        "举报处理核心时序图",
        ["用户", "前端页面", "UserController", "AdminReportController", "数据访问层"],
        [
            (0, 1, "填写举报原因并提交"),
            (1, 2, "提交举报请求"),
            (2, 4, "保存 pending 状态举报记录"),
            (4, 2, "返回提交结果"),
            (1, 3, "管理员审核举报"),
            (3, 4, "查询举报对象与子回复"),
            (3, 4, "递归删除违规内容 / 更新状态"),
            (3, 1, "返回处理完成结果"),
        ],
    )
    return {"arch": arch, "hotel": hotel, "report": report}


def set_run_font(run, name: str = "宋体", size: Pt | None = None, bold: bool = False, color: RGBColor | None = None):
    run.font.name = name
    if size is not None:
        run.font.size = size
    run.font.bold = bold
    if color is not None:
        run.font.color.rgb = color
    rpr = run._element.get_or_add_rPr()
    rfonts = rpr.rFonts
    rfonts.set(qn("w:eastAsia"), name)


def clear_paragraph(paragraph: Paragraph) -> None:
    p = paragraph._element
    for child in list(p):
        if child.tag != qn("w:pPr"):
            p.remove(child)


def replace_paragraph_text(
    paragraph: Paragraph,
    text: str,
    *,
    style: str | None = None,
    align: WD_ALIGN_PARAGRAPH | None = None,
    font_name: str = "宋体",
    font_size: Pt = Pt(12),
    bold: bool = False,
    first_line_indent_cm: float | None = 0.74,
    spacing_before_pt: float | None = None,
    spacing_after_pt: float | None = None,
) -> Paragraph:
    clear_paragraph(paragraph)
    if style:
        paragraph.style = style
    run = paragraph.add_run(text)
    set_run_font(run, name=font_name, size=font_size, bold=bold, color=RGBColor(0, 0, 0))
    if align is not None:
        paragraph.alignment = align
    pf = paragraph.paragraph_format
    if first_line_indent_cm is not None:
        pf.first_line_indent = Cm(first_line_indent_cm)
    if spacing_before_pt is not None:
        pf.space_before = Pt(spacing_before_pt)
    if spacing_after_pt is not None:
        pf.space_after = Pt(spacing_after_pt)
    return paragraph


def insert_paragraph_after(paragraph: Paragraph, text: str = "", style: str | None = None) -> Paragraph:
    new_p = OxmlElement("w:p")
    paragraph._p.addnext(new_p)
    new_para = Paragraph(new_p, paragraph._parent)
    if style:
        new_para.style = style
    if text:
        new_para.add_run(text)
    return new_para


def insert_picture_after(paragraph: Paragraph, image_path: Path, width_cm: float = 15.8) -> Paragraph:
    new_para = insert_paragraph_after(paragraph)
    new_para.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = new_para.add_run()
    run.add_picture(str(image_path), width=Cm(width_cm))
    return new_para


def replace_picture_paragraph(paragraph: Paragraph, image_path: Path, width_cm: float = 15.8) -> Paragraph:
    clear_paragraph(paragraph)
    paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = paragraph.add_run()
    run.add_picture(str(image_path), width=Cm(width_cm))
    return paragraph


def delete_paragraph(paragraph: Paragraph) -> None:
    p = paragraph._element
    parent = p.getparent()
    if parent is not None:
        parent.remove(p)


def delete_table(table: Table) -> None:
    tbl = table._element
    parent = tbl.getparent()
    if parent is not None:
        parent.remove(tbl)


def find_paragraph(doc: DocumentObject, text: str, startswith: bool = False) -> Paragraph:
    for paragraph in doc.paragraphs:
        value = paragraph.text.strip()
        if (startswith and value.startswith(text)) or (not startswith and value == text):
            return paragraph
    raise ValueError(f"未找到段落：{text}")


def add_code_block_after(anchor: Paragraph, title: str, lines: Sequence[str]) -> Paragraph:
    intro = insert_paragraph_after(anchor)
    replace_paragraph_text(
        intro,
        title,
        font_size=Pt(12),
        first_line_indent_cm=0.74,
        spacing_before_pt=6,
        spacing_after_pt=0,
    )
    code_para = insert_paragraph_after(intro)
    clear_paragraph(code_para)
    pf = code_para.paragraph_format
    pf.first_line_indent = Cm(0)
    pf.left_indent = Cm(0.9)
    pf.space_before = Pt(2)
    pf.space_after = Pt(6)
    pf.line_spacing_rule = WD_LINE_SPACING.SINGLE
    for idx, line in enumerate(lines):
        run = code_para.add_run(line)
        set_run_font(run, name="Consolas", size=Pt(10.5), color=RGBColor(0, 0, 0))
        if idx != len(lines) - 1:
            run.add_break()
    return code_para


def remove_tc_borders(cell: _Cell) -> None:
    tc_pr = cell._tc.get_or_add_tcPr()
    tc_borders = tc_pr.first_child_found_in("w:tcBorders")
    if tc_borders is not None:
        tc_pr.remove(tc_borders)


def set_cell_border(cell: _Cell, **kwargs) -> None:
    tc = cell._tc
    tc_pr = tc.get_or_add_tcPr()
    tc_borders = tc_pr.first_child_found_in("w:tcBorders")
    if tc_borders is None:
        tc_borders = OxmlElement("w:tcBorders")
        tc_pr.append(tc_borders)
    for edge in ("left", "top", "right", "bottom", "insideH", "insideV"):
        if edge in kwargs:
            edge_data = kwargs[edge]
            tag = f"w:{edge}"
            element = tc_borders.find(qn(tag))
            if element is None:
                element = OxmlElement(tag)
                tc_borders.append(element)
            for key in ("val", "sz", "space", "color"):
                if key in edge_data:
                    element.set(qn(f"w:{key}"), str(edge_data[key]))


def create_table_after(anchor: Paragraph, data: Sequence[Sequence[str]], widths_cm: Sequence[float]) -> Table:
    doc = anchor._parent.part.document
    table = doc.add_table(rows=0, cols=len(data[0]))
    anchor._p.addnext(table._tbl)
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    table.autofit = False
    for row_data in data:
        row = table.add_row()
        for idx, value in enumerate(row_data):
            cell = row.cells[idx]
            cell.width = Cm(widths_cm[idx])
            cell.vertical_alignment = WD_CELL_VERTICAL_ALIGNMENT.CENTER
            cell.text = value
    return table


def format_table_fonts(table: Table, header_rows: int = 1, size_pt: float = 10.5) -> None:
    for row_idx, row in enumerate(table.rows):
        for cell in row.cells:
            for paragraph in cell.paragraphs:
                paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
                paragraph.paragraph_format.first_line_indent = Cm(0)
                paragraph.paragraph_format.space_before = Pt(0)
                paragraph.paragraph_format.space_after = Pt(0)
                for run in paragraph.runs:
                    set_run_font(
                        run,
                        name="宋体",
                        size=Pt(size_pt),
                        bold=row_idx < header_rows,
                        color=RGBColor(0, 0, 0),
                    )


def apply_three_line_style(table: Table) -> None:
    line = {"val": "single", "sz": "8", "space": "0", "color": "000000"}
    none = {"val": "nil", "sz": "0", "space": "0", "color": "000000"}

    for row in table.rows:
        for cell in row.cells:
            remove_tc_borders(cell)
            set_cell_border(cell, left=none, right=none, top=none, bottom=none)

    header = table.rows[0]
    for cell in header.cells:
        set_cell_border(cell, left=none, right=none, top=line, bottom=line)

    last = table.rows[-1]
    for cell in last.cells:
        set_cell_border(cell, left=none, right=none, bottom=line)


def normalize_caption(paragraph: Paragraph) -> None:
    text = paragraph.text.strip()
    if not text:
        return
    replace_paragraph_text(
        paragraph,
        text,
        align=WD_ALIGN_PARAGRAPH.CENTER,
        font_size=Pt(10.5),
        first_line_indent_cm=0,
        spacing_before_pt=6,
        spacing_after_pt=6,
    )


def remove_matching_paragraphs(doc: DocumentObject, texts: Iterable[str]) -> None:
    targets = set(texts)
    for paragraph in list(doc.paragraphs):
        if paragraph.text.strip() in targets:
            delete_paragraph(paragraph)


def remove_blank_paragraphs_between(doc: DocumentObject, start_text: str, end_text: str) -> None:
    started = False
    for paragraph in list(doc.paragraphs):
        value = paragraph.text.strip()
        if value == start_text:
            started = True
            continue
        if value == end_text:
            break
        if started and not value and not paragraph._element.xpath(".//w:drawing"):
            delete_paragraph(paragraph)


def build_user_test_table() -> list[list[str]]:
    return [
        ["序号", "测试项", "测试内容", "预期结果", "实际结果"],
        ["1", "用户注册", "提交合法注册信息", "注册成功并跳转登录页", "与预期一致，通过"],
        ["2", "登录校验", "登录信息未填写完整", "提示必填项未完成", "与预期一致，通过"],
        ["3", "身份认证", "输入错误密码登录", "返回统一错误提示", "与预期一致，通过"],
        ["4", "个人中心", "用户点击个人中心", "展示个人资料及历史信息", "与预期一致，通过"],
        ["5", "密码修改", "旧密码错误时提交修改", "提示原密码错误并拒绝修改", "与预期一致，通过"],
        ["6", "景点检索", "输入关键词并切换分类", "返回匹配景点列表", "与预期一致，通过"],
        ["7", "多条件排序", "按价格/销量/距离切换排序", "列表按选定规则重新排列", "与预期一致，通过"],
        ["8", "收藏与评论权限", "未登录执行收藏或评论", "提示先登录后再操作", "与预期一致，通过"],
        ["9", "门票下单与退款", "提交订单并发起退款申请", "订单状态按流程正确流转", "与预期一致，通过"],
        ["10", "论坛互动", "发帖、上传图片并查看详情", "帖子发布成功且回复可见", "与预期一致，通过"],
        ["11", "路线规划", "选择多个景点生成路线", "返回推荐顺序与总里程", "与预期一致，通过"],
        ["12", "意见反馈", "提交带图片的反馈信息", "反馈保存成功并可跟踪状态", "与预期一致，通过"],
    ]


def build_admin_test_table() -> list[list[str]]:
    return [
        ["序号", "测试项", "测试内容", "预期结果", "实际结果"],
        ["1", "管理员登录", "使用管理员账号进入后台", "成功进入管理端首页", "与预期一致，通过"],
        ["2", "权限拦截", "非管理员账号访问后台入口", "提示无权限并拒绝访问", "与预期一致，通过"],
        ["3", "数据看板", "查看统计卡片与趋势图", "展示用户、订单、营收等统计结果", "与预期一致，通过"],
        ["4", "景点维护", "新增或编辑景点基本信息", "数据保存成功并刷新列表", "与预期一致，通过"],
        ["5", "票种与图片管理", "新增门票、上传景点图片", "票种和图片均保存成功", "与预期一致，通过"],
        ["6", "订单筛选", "按状态和时间筛选订单", "返回符合条件的订单列表", "与预期一致，通过"],
        ["7", "退款审核", "批准或驳回退款申请", "退款状态被正确更新", "与预期一致，通过"],
        ["8", "举报处理", "删除违规评论或驳回举报", "举报状态与关联内容同步更新", "与预期一致，通过"],
        ["9", "论坛治理", "删除违规帖子或回复", "前台不再展示被删内容", "与预期一致，通过"],
        ["10", "公告轮播维护", "调整公告与轮播图内容", "首页展示信息同步更新", "与预期一致，通过"],
    ]


def set_document_default_style(doc: DocumentObject) -> None:
    normal = doc.styles["Normal"]
    normal.font.name = "宋体"
    normal.font.size = Pt(12)
    normal._element.rPr.rFonts.set(qn("w:eastAsia"), "宋体")


def revise_thesis(diagrams: dict[str, Path]) -> None:
    doc = Document(str(SOURCE_DOC))
    set_document_default_style(doc)

    # 第4章：总体结构图
    para = find_paragraph(doc, "本系统采用前后端分离的 B/S 架构，整体由表现层、接口层、业务层、数据存储层与外部资源层构成。表现层主要负责用户交互与页面展示；接口层负责统一请求发送、路由控制和认证信息携带；业务层负责核心业务逻辑处理；数据存储层负责结构化数据持久化；外部资源层负责文件存储和地图展示等支撑能力。")
    replace_paragraph_text(
        para,
        "本系统采用前后端分离的 B/S 架构。参考学院模板论文的体系结构表达方式，可将系统划分为访问终端层、前端表现层、业务与安全层、数据持久层以及外部支撑层。各层通过 REST 接口与统一鉴权机制协同工作，在保证模块解耦的同时，兼顾业务闭环、安全控制与后续功能扩展。",
    )
    arch_img_para = next(p for p in doc.paragraphs if p._element.xpath(".//w:drawing") and p._element.getprevious() is para._element)
    replace_picture_paragraph(arch_img_para, diagrams["arch"], width_cm=15.8)
    arch_caption = find_paragraph(doc, "图4-1系统总体架构图")
    replace_paragraph_text(arch_caption, "图4-1 系统总体架构图", align=WD_ALIGN_PARAGRAPH.CENTER, font_size=Pt(10.5), first_line_indent_cm=0)
    arch_desc = find_paragraph(doc, "整体上，前端用 Vue3 搭界面，通过 Axios 去调后端 Spring Boot 写好的 REST 接口。后端这边，身份认证这块靠 Spring Security 配合 JWT 来做，不用在服务端存会话状态；数据库操作就交给 MyBatis-Plus 去跟 MySQL 打交道。图片这类静态文件直接放在文件系统里管理，路线规划的结果则由前端的 Leaflet 地图组件画出来，用户能看到标记点和连线。")
    replace_paragraph_text(
        arch_desc,
        "如图4-1所示，游客端、管理端和供应商端统一通过浏览器访问系统。前端使用 Vue3、Pinia、Element Plus 与 Leaflet 组织页面展示与交互逻辑；后端基于 Spring Boot 提供景点酒店、订单退款、论坛举报、路线规划和统计看板等业务服务，并通过 Spring Security 与 JWT 完成身份认证和权限校验；底层使用 MyBatis-Plus 访问 MySQL，同时配合文件存储目录与 Nginx 完成静态资源管理，从而形成较为清晰的分层协作体系。",
    )

    # 第4章：时序图
    seq_intro = find_paragraph(doc, "为了使关键业务链路表达更加清晰，本节选取登录鉴权、门票下单与退款、路线规划等具有代表性的流程进行时序设计。通过时序图可以展示用户、前端页面、后端控制器、业务处理对象和数据访问对象之间的调用关系，从而说明系统在运行过程中的请求传递、状态更新和结果返回机制。")
    replace_paragraph_text(
        seq_intro,
        "根据导师意见，本节重点补充系统的主要业务流程时序设计，不再单独展开注册登录等通用支撑链路，而围绕酒店预订、门票下单与退款、路线规划以及举报处理四类核心场景展示对象之间的调用顺序、状态变更与结果返回过程。",
    )
    hotel_img_para = next(p for p in doc.paragraphs if p._element.xpath(".//w:drawing") and p._element.getnext() is not None and p._element.getnext().getnext() is not None and "图4-9登录鉴权时序图" in p._element.getnext().getnext().text)
    replace_picture_paragraph(hotel_img_para, diagrams["hotel"], width_cm=15.8)
    hotel_caption = find_paragraph(doc, "图4-9登录鉴权时序图")
    replace_paragraph_text(hotel_caption, "图4-9 酒店预订时序图", align=WD_ALIGN_PARAGRAPH.CENTER, font_size=Pt(10.5), first_line_indent_cm=0)
    hotel_desc = find_paragraph(doc, "图4-9画出了系统登录和权限验证的整个过程", startswith=True)
    replace_paragraph_text(
        hotel_desc,
        "图4-9给出了酒店预订业务的核心交互过程。用户在前端页面选择酒店、房型及入住信息后，系统首先查询房型与价格数据，再由后端完成日期合法性、房型有效性和订单金额校验，随后生成酒店订单并返回订单号与总价。该时序图突出体现了酒店预订流程中“查询—校验—生成订单—返回结果”的处理闭环。",
    )
    order_caption = find_paragraph(doc, "图4-10门票下单与退款时序图")
    replace_paragraph_text(order_caption, "图4-10 门票下单与退款时序图", align=WD_ALIGN_PARAGRAPH.CENTER, font_size=Pt(10.5), first_line_indent_cm=0)
    order_desc = find_paragraph(doc, "图4-10给出了门票下单与退款业务的交互过程", startswith=True)
    replace_paragraph_text(
        order_desc,
        "图4-10展示了门票订单从创建、支付到退款审核的完整时序。系统在创建订单时会同时校验景点、票种、数量与金额信息；支付成功后统一更新支付状态；当用户发起退款申请时，再由后台审核环节决定退款结果。通过将状态流转收敛到后端服务中，可以有效保证交易数据的一致性和流程可追溯性。",
    )
    route_caption = find_paragraph(doc, "图4-11路线规划时序图")
    replace_paragraph_text(route_caption, "图4-11 路线规划时序图", align=WD_ALIGN_PARAGRAPH.CENTER, font_size=Pt(10.5), first_line_indent_cm=0)
    route_desc = find_paragraph(doc, "图4-11把路线规划功能从选景点到地图上出结果", startswith=True)
    replace_paragraph_text(
        route_desc,
        "图4-11描述了路线规划功能从接收景点集合到地图可视化展示的完整调用过程。后端先查询景点坐标，再基于最近邻策略和 Haversine 距离公式生成推荐访问顺序与总里程，最后由前端根据返回的 waypoint 列表绘制标记点和路线折线。该流程体现了算法计算与前端可视化分工协作的实现方式。",
    )
    report_img = insert_picture_after(route_desc, diagrams["report"], width_cm=15.8)
    report_caption = insert_paragraph_after(report_img)
    replace_paragraph_text(report_caption, "图4-12 举报处理时序图", align=WD_ALIGN_PARAGRAPH.CENTER, font_size=Pt(10.5), first_line_indent_cm=0)
    report_desc = insert_paragraph_after(report_caption)
    replace_paragraph_text(
        report_desc,
        "图4-12展示了平台内容治理中的举报处理流程。用户提交举报后，系统先生成待处理记录；管理员在后台审核时，可以选择驳回举报或删除违规评论/回复。若执行删除操作，后端会递归清理关联子回复，并同步更新举报状态，从而保证治理结果与内容数据的一致性。",
    )

    # 后续图号顺延
    class_caption = find_paragraph(doc, "图4-12系统类设计图")
    replace_paragraph_text(class_caption, "图4-13 系统类设计图", align=WD_ALIGN_PARAGRAPH.CENTER, font_size=Pt(10.5), first_line_indent_cm=0)
    class_desc = find_paragraph(doc, "图4-12给出了系统主要类的分层结构及其协作关系", startswith=True)
    replace_paragraph_text(
        class_desc,
        "图4-13给出了系统主要类的分层结构及其协作关系。控制层包括 AuthController、UserController、OrderController、HotelOrderController 以及各类 AdminController，主要负责接收前端请求并调用相应业务逻辑；安全与工具层由 SecurityConfig、JwtAuthenticationFilter、JwtUtil、Result 等类组成，用于完成权限配置、Token 解析、统一响应封装与异常处理；持久层主要由各类 Mapper 构成，实体层则由 User、Attraction、Hotel、Order、Comment、ForumPost 等对象组成，共同支撑业务数据的持久化与传递。",
    )
    algo_caption = find_paragraph(doc, "图4-13路线规划算法流程图")
    replace_paragraph_text(algo_caption, "图4-14 路线规划算法流程图", align=WD_ALIGN_PARAGRAPH.CENTER, font_size=Pt(10.5), first_line_indent_cm=0)
    algo_intro = find_paragraph(doc, "路线规划模块是本项目中较具特色的业务能力。结合当前项目实现，后端在 UserController 中提供 /user/plan/optimize 接口，接收用户选择的景点 ID 列表后，先查询景点坐标，再采用最近邻策略对访问顺序进行求解，最后使用 Haversine 公式计算相邻景点之间的地理距离，并将总距离和推荐顺序返回给前端。")
    replace_paragraph_text(
        algo_intro,
        "路线规划模块是本项目中较具特色的业务能力。结合当前项目实现，后端在 UserController 中提供 `/user/plan/optimize` 接口，接收用户选择的景点 ID 列表后，先查询景点坐标，再采用最近邻策略对访问顺序进行求解，最后使用 Haversine 公式计算相邻景点之间的地理距离，并将总距离和推荐顺序返回给前端。此外，为增强系统设计部分的算法层次，本文进一步补充了多条件景点排序算法和评论递归删除算法。",
    )
    algo_desc = find_paragraph(doc, "图4-13给出了路线规划算法从参数输入到结果返回的处理过程", startswith=True)
    replace_paragraph_text(
        algo_desc,
        "图4-14给出了路线规划算法从参数输入到结果返回的处理过程。系统首先接收前端提交的景点编号集合，并对景点数量及坐标数据进行校验；随后依据景点经纬度信息计算各景点之间的距离，并采用最近邻方法逐步确定推荐访问顺序；最后将排序后的景点列表、相邻景点之间的距离以及总距离封装后返回前端。该过程将数据校验、距离计算、路径求解和结果输出连接起来，能够满足多景点场景下游览路线快速生成的需求。",
    )
    algo_complex = find_paragraph(doc, "最近邻方法的基本思路为：从起始景点出发，在每一步从尚未访问的景点中选取与当前景点距离最近的一个加入结果序列，直至所有景点均被访问。该方法的时间复杂度为O(n²)，实现较为直接，计算速度较快，适用于毕业设计中中小规模景点集合的快速路线规划场景。")
    replace_paragraph_text(
        algo_complex,
        "（1）路线规划算法采用最近邻启发式策略。从起始景点出发，在每一步从尚未访问的景点中选取与当前景点距离最近的一个加入结果序列，直至所有景点均被访问。该方法的时间复杂度为 O(n²)，实现较为直接，适用于毕业设计中中小规模景点集合的快速路线规划场景。",
    )
    sort_algo_para = insert_paragraph_after(algo_complex)
    replace_paragraph_text(
        sort_algo_para,
        "（2）景点多条件排序算法用于支撑列表页的价格、销量与距离排序。算法先依据用户选择的排序模式确定比较键，再在存在定位信息时按距离升降序比较；当用户请求距离排序但尚未获得位置时，系统退化为提示式处理而不直接执行排序，从而保证结果的可解释性与交互友好性。",
    )
    delete_algo_para = insert_paragraph_after(sort_algo_para)
    replace_paragraph_text(
        delete_algo_para,
        "（3）评论递归删除算法用于举报处理与用户自删评论场景。算法采用深度优先策略，先递归删除当前评论或回复的全部子节点，再删除父节点本身，以避免层级内容残留及外键约束冲突。若以 n 表示待删除评论树中的节点数量，则该算法的时间复杂度为 O(n)。",
    )

    # 第5章：算法对应伪代码
    sort_anchor = find_paragraph(doc, "景点列表接口支持关键词与分类过滤；前端在拿到列表后支持价格、销量、距离多维排序。距离排序依赖用户定位与经纬度计算。当地理坐标缺失时，系统退化为非距离排序并提示用户。")
    replace_paragraph_text(
        sort_anchor,
        "景点列表接口支持关键词与分类过滤；前端在拿到列表后支持价格、销量、距离等多维排序。距离排序依赖用户定位与经纬度计算，当用户尚未授权定位或景点缺少坐标时，系统会执行友好提示并避免输出误导性排序结果。",
    )
    sort_code = add_code_block_after(
        sort_anchor,
        "对应的多条件排序伪代码如下：",
        [
            "list ← queryAttractions(keyword, category)",
            "if sortBy = price_asc then sort(list, price↑)",
            "else if sortBy = price_desc then sort(list, price↓)",
            "else if sortBy = sales_desc then sort(list, sales↓)",
            "else if sortBy ∈ {distance_asc, distance_desc} and hasUserPosition() then",
            "    sort(list, calcDistance(userPosition, attractionCoord))",
            "else if sortBy ∈ {distance_asc, distance_desc} then prompt('请先获取定位')",
            "return paginate(list)",
        ],
    )

    report_anchor = find_paragraph(doc, "用户举报后生成reports记录；管理员可“删除违规内容”或“驳回举报”。当选择删除时，系统递归删除评论或论坛回复的子节点，避免外键冲突与内容残留。")
    replace_paragraph_text(
        report_anchor,
        "用户举报后系统会生成 `reports` 记录；管理员在后台可执行“删除违规内容”或“驳回举报”两类操作。当选择删除时，系统会递归清理关联评论或论坛回复的子节点，再更新举报状态，以避免层级内容残留和数据不一致问题。",
    )
    report_code = add_code_block_after(
        report_anchor,
        "举报处理中的递归删除伪代码如下：",
        [
            "function deleteCommentTree(commentId):",
            "    children ← queryByParentId(commentId)",
            "    for each child in children do",
            "        deleteCommentTree(child.id)",
            "    deleteCurrentComment(commentId)",
            "",
            "function processReport(reportId, action):",
            "    if action = 'delete' then deleteCommentTree(sourceId)",
            "    updateReportStatus(reportId, action)",
        ],
    )

    route_anchor = find_paragraph(doc, "路线规划由UserController.optimizeRoute提供后端能力。实现步骤为：")
    replace_paragraph_text(
        route_anchor,
        "路线规划由 `UserController.optimizeRoute` 提供后端能力。其核心处理过程包括输入校验、坐标过滤、最邻近节点选择以及总里程累计四个阶段，既保证了算法实现的可落地性，也便于前端完成地图可视化呈现。",
    )
    for text in [
        "接收用户选择的景点ID列表。",
        "过滤无坐标景点。",
        "采用最近邻策略输出访问顺序。",
        "计算总里程并返回waypoint列表。",
        "前端RoutePlan页面使用Leaflet绘制标记点与连线。",
        "本实现追求“可解释、可演示、可交互”，重点解决教学场景中“路线是否可视化、结果是否可理解”的问题。",
    ]:
        try:
            delete_paragraph(find_paragraph(doc, text))
        except ValueError:
            pass
    route_code = add_code_block_after(
        route_anchor,
        "路线规划算法伪代码如下：",
        [
            "attractions ← filterHasCoordinates(selectByIds(attractionIds))",
            "current ← attractions[0]",
            "visited ← {current}",
            "while visited.size < attractions.size do",
            "    next ← argmin(distance(current, candidate))",
            "    append(result, next); totalDistance += haversine(current, next)",
            "    visited.add(next); current ← next",
            "return buildWaypoints(result, totalDistance)",
        ],
    )
    route_tail = insert_paragraph_after(route_code)
    replace_paragraph_text(
        route_tail,
        "前端 `RoutePlan` 页面在获取返回的 waypoint 列表后，使用 Leaflet 绘制标记点与折线，从而将算法输出转换为可交互、可解释的游览路线展示结果。",
    )

    order_fig_caption = find_paragraph(doc, "图5-4酒店与房型预订图")
    replace_paragraph_text(order_fig_caption, "图5-4 统一订单管理图", align=WD_ALIGN_PARAGRAPH.CENTER, font_size=Pt(10.5), first_line_indent_cm=0)

    # 第6章：三线表
    test_intro = find_paragraph(doc, "本系统围绕“认证、交易、治理、运营”四类场景设计功能用例。实际测试中，核心链路用例（注册登录、下单支付、退款审核、权限拦截、举报处理、路线规划）均通过，说明系统在主业务路径上具备可运行性。")
    replace_paragraph_text(
        test_intro,
        "本系统围绕“认证、交易、治理、运营”四类场景设计功能用例。结合导师意见，测试结果统一采用黑色三线表进行呈现。实际测试中，核心链路用例（注册登录、下单支付、退款审核、权限拦截、举报处理、路线规划）均通过，说明系统在主业务路径上具备较好的可运行性。",
    )
    test_summary = find_paragraph(doc, "功能测试结果显示，核心业务闭环完整，异常路径均有明确提示，符合设计预期。")
    replace_paragraph_text(
        test_summary,
        "功能测试结果显示，核心业务闭环完整，异常路径均有明确提示，符合系统设计预期。",
    )

    # 删除原测试表与续表说明
    for table in list(doc.tables)[8:]:
        delete_table(table)
    remove_matching_paragraphs(doc, {"续表 6-1", "续表6-1", "续表 6-2", "续表6-2"})

    user_caption = find_paragraph(doc, "表6-1用户端功能测试表")
    replace_paragraph_text(user_caption, "表6-1 用户端功能测试结果", align=WD_ALIGN_PARAGRAPH.CENTER, font_size=Pt(10.5), first_line_indent_cm=0)
    admin_caption = find_paragraph(doc, "表6-2管理端功能测试表")
    replace_paragraph_text(admin_caption, "表6-2 管理端功能测试结果", align=WD_ALIGN_PARAGRAPH.CENTER, font_size=Pt(10.5), first_line_indent_cm=0)

    remove_blank_paragraphs_between(doc, "表6-1 用户端功能测试结果", "表6-2 管理端功能测试结果")
    remove_blank_paragraphs_between(doc, "表6-2 管理端功能测试结果", "6.4本章小结")

    user_table = create_table_after(user_caption, build_user_test_table(), [1.1, 2.3, 4.2, 4.0, 4.2])
    format_table_fonts(user_table)
    apply_three_line_style(user_table)

    admin_table = create_table_after(admin_caption, build_admin_test_table(), [1.1, 2.3, 4.2, 4.0, 4.2])
    format_table_fonts(admin_table)
    apply_three_line_style(admin_table)

    # 统一表格字体
    for table in doc.tables:
        format_table_fonts(table)

    # 统一图表标题字体
    for paragraph in doc.paragraphs:
        value = paragraph.text.strip()
        if value.startswith("图") or value.startswith("表") or value.startswith("续表"):
            normalize_caption(paragraph)

    doc.save(str(OUTPUT_DOC))


def add_title(doc: DocumentObject, text: str) -> Paragraph:
    paragraph = doc.add_paragraph()
    paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = paragraph.add_run(text)
    set_run_font(run, name="黑体", size=Pt(18), bold=True, color=RGBColor(0, 0, 0))
    paragraph.paragraph_format.space_after = Pt(12)
    return paragraph


def add_heading(doc: DocumentObject, text: str) -> Paragraph:
    paragraph = doc.add_paragraph()
    run = paragraph.add_run(text)
    set_run_font(run, name="黑体", size=Pt(14), bold=True, color=RGBColor(0, 0, 0))
    paragraph.paragraph_format.space_before = Pt(6)
    paragraph.paragraph_format.space_after = Pt(4)
    return paragraph


def add_body(doc: DocumentObject, text: str) -> Paragraph:
    paragraph = doc.add_paragraph()
    replace_paragraph_text(paragraph, text, font_size=Pt(12))
    return paragraph


def create_change_doc() -> None:
    doc = Document()
    set_document_default_style(doc)
    for section in doc.sections:
        section.top_margin = Cm(2.54)
        section.bottom_margin = Cm(2.54)
        section.left_margin = Cm(3.17)
        section.right_margin = Cm(3.17)

    add_title(doc, "《基于Vue+SpringBoot的旅游网站设计与实现》修改说明")
    add_body(doc, "本说明文档按照导师提出的五项意见，对论文正文中涉及结构图、时序图、算法设计、系统实现、测试表格及排版格式的内容进行了集中修订，便于快速核对修改位置与修改结果。")

    add_heading(doc, "一、导师意见对应修改情况")
    table = doc.add_table(rows=1, cols=4)
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    table.autofit = False
    headers = ["修改位置", "导师意见", "修改内容", "说明"]
    widths = [3.0, 4.0, 6.0, 3.0]
    for idx, text in enumerate(headers):
        table.rows[0].cells[idx].text = text
        table.rows[0].cells[idx].width = Cm(widths[idx])

    rows = [
        ["第4章 4.2", "总体结构图需参考模板论文修改", "重绘系统总体架构图，按“终端层—表现层—业务与安全层—数据持久层—外部支撑层”进行分层描述。", "已替换图4-1并同步重写说明文字。"],
        ["第4章 4.7.1", "时序图建议增加两个，注册登录等非主要业务可不写", "将原“登录鉴权时序图”替换为“酒店预订时序图”，并新增“举报处理时序图”，突出主要业务流程。", "现包含酒店预订、门票下单与退款、路线规划、举报处理四类核心流程。"],
        ["第4章 4.7.3", "算法再增加一到两个", "在原路线规划算法基础上，补充“景点多条件排序算法”和“评论递归删除算法”的设计说明与复杂度分析。", "算法层次更加完整，更贴合实际实现代码。"],
        ["第5章 5.3.1", "系统实现部分给出算法对应代码或伪代码", "新增景点多条件排序伪代码，说明价格、销量、距离排序的实现逻辑。", "与前端 `Attractions.vue` 的实际实现保持一致。"],
        ["第5章 5.5.2", "系统实现部分给出算法对应代码或伪代码", "新增举报处理中的递归删除伪代码，体现先删子节点再删父节点的治理策略。", "与后端 `AdminReportController` 中的递归删除逻辑对应。"],
        ["第5章 5.6", "系统实现部分给出算法对应代码或伪代码", "新增路线规划算法伪代码，展示景点过滤、最近邻搜索和总里程累计流程。", "与后端 `UserController.optimizeRoute` 保持一致。"],
        ["第6章 6.3", "测试中用三线表，线为黑色", "重建用户端和管理端功能测试表，统一改为黑色三线表。", "原续表被合并，测试结果展示更规范。"],
        ["全文排版", "认真检查排版，统一图表字号", "统一图表标题字号为 10.5 磅，统一表格正文为 10.5 磅宋体，并对修改段落语言做学术化调整。", "重点处理了测试表、图题和新增内容的版式问题。"],
    ]
    for row_data in rows:
        row = table.add_row()
        for idx, value in enumerate(row_data):
            row.cells[idx].text = value
            row.cells[idx].width = Cm(widths[idx])
    format_table_fonts(table)

    add_heading(doc, "二、本次新增或替换内容")
    for text in [
        "新增图示：图4-1 系统总体架构图、图4-9 酒店预订时序图、图4-12 举报处理时序图。",
        "新增算法：景点多条件排序算法、评论递归删除算法。",
        "新增伪代码：景点排序伪代码、举报递归删除伪代码、路线规划伪代码。",
        "重构测试：表6-1 用户端功能测试结果、表6-2 管理端功能测试结果均改为黑色三线表。",
    ]:
        paragraph = doc.add_paragraph(style=None)
        run = paragraph.add_run("• " + text)
        set_run_font(run, name="宋体", size=Pt(12), color=RGBColor(0, 0, 0))
        paragraph.paragraph_format.first_line_indent = Cm(0)
        paragraph.paragraph_format.left_indent = Cm(0.5)

    add_heading(doc, "三、使用说明")
    add_body(doc, "修改后的论文文件名为《2022110374_朱炜_论文修改稿_按导师意见修订.docx》。如需刷新目录、图表页码及交叉引用，请在 Word 中打开修订稿后执行“Ctrl+A → F9”进行域更新。")

    doc.save(str(CHANGE_DOC))


def main() -> None:
    ensure_dirs()
    diagrams = create_diagrams()
    revise_thesis(diagrams)
    create_change_doc()
    print(f"修订稿已生成：{OUTPUT_DOC}")
    print(f"修改说明已生成：{CHANGE_DOC}")


if __name__ == "__main__":
    main()
