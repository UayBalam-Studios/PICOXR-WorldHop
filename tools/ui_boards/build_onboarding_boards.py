"""Draws V2 round 4's boards 34-39 (Chupi's first-launch walk-through, the trip title, the two-column shelf) and
board 40 (Chupi's daily questions, D53).

Standard library only. It writes docs/ui/mockups/V2Onboard*.dc.html, V2ShelfCards.dc.html and V2ChupiLimit.dc.html in
the V2 boards' markup and tokens, copies the landmark pictures they show into docs/ui/mockups/assets/, and with --render
draws each page (or only those named with --only) to docs/ui/<nn>_*.png with headless Edge (Windows) or Chrome. Run it
from the repo root:

    python -I tools/ui_boards/build_onboarding_boards.py [--render] [--only V2ChupiLimit] [--browser <path>]

The older boards' layout (the globe, the column, the dock, the windows on the right) is kept at its 1600 x 1000
coordinates inside a layer moved 320 px right and 60 px down, so the 1920 x 1080 boards have room for Chupi's perch on
the left and the title above the globe. Chupi on its perch is a Blender render (tools/ui_boards/render_perch.py).
"""
import html
import os
import shutil
import subprocess
import sys
import time

REPO = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
MOCKUPS = os.path.join(REPO, "docs", "ui", "mockups")
ASSETS = os.path.join(MOCKUPS, "assets")
THUMBS = os.path.join(REPO, "app", "src", "main", "assets", "landmarks", "thumbs")

W, H = 1920, 1080
DX, DY = 320, 60  # where the 1600 x 1000 layer sits
ROOM = "assets/905ffa8354ee948cb40683e1ad10a3b5.jpg"
GLOBE = "assets/3348d81e954955f2de0cd87bd5830324.webp"
PERCH = "assets/chupi_perch_front.png"

# ----------------------------------------------------------------------------------------------------------- icons
SVG = '<svg width="{s}" height="{s}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="{w}" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">{p}</svg>'


def icon(name, size=22, weight=2.0):
    paths = {
        "plus": '<path d="M12 5v14"></path><path d="M5 12h14"></path>',
        "minus": '<path d="M5 12h14"></path>',
        "reset": '<polyline points="1 4 1 10 7 10"></polyline><path d="M3.51 15a9 9 0 1 0 2.13-9.36L1 10"></path>',
        "landmark": '<path d="M3.5 9L12 4.5 20.5 9"></path><path d="M5.5 9.5v8"></path><path d="M10 9.5v8"></path><path d="M14 9.5v8"></path><path d="M18.5 9.5v8"></path><path d="M3.5 20h17"></path>',
        "bookmark": '<path d="M6.5 3.5h11a1 1 0 0 1 1 1v16l-6.5-4.2-6.5 4.2v-16a1 1 0 0 1 1-1z"></path>',
        "settings": '<circle cx="12" cy="12" r="3"></circle><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 1 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06A1.65 1.65 0 0 0 4.68 15a1.65 1.65 0 0 0-1.51-1H3a2 2 0 1 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06A1.65 1.65 0 0 0 9 4.68a1.65 1.65 0 0 0 1-1.51V3a2 2 0 1 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06A1.65 1.65 0 0 0 19.4 9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 1 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z"></path>',
        "search": '<circle cx="11" cy="11" r="6.5"></circle><path d="M20 20l-4.2-4.2"></path>',
        "swap": '<path d="M4 8h15"></path><path d="M15 4l4 4-4 4"></path><path d="M20 16H5"></path><path d="M9 12l-4 4 4 4"></path>',
        "plane": '<path d="M17.8 19.2L16 11l3.5-3.5C21 6 21.5 4 21 3c-1-.5-3 0-4.5 1.5L13 8 4.8 6.2c-.5-.1-.9.1-1.1.5l-.3.5c-.2.5-.1 1 .3 1.3L9 12l-2 3H4l-1 1 3 2 2 3 1-1v-3l3-2 3.5 5.3c.3.4.8.5 1.3.3l.5-.2c.4-.3.6-.7.5-1.2z"></path>',
        "map": '<path d="M9 4L3 6.5V20l6-2.5 6 2.5 6-2.5V4l-6 2.5L9 4z"></path><path d="M9 4v13.5"></path><path d="M15 6.5V20"></path>',
        "check": '<path d="M5 12.5l4.5 4.5L19 7.5"></path>',
        "back": '<path d="M15 6l-6 6 6 6"></path>',
        "close": '<path d="M6 6l12 12"></path><path d="M18 6L6 18"></path>',
        "calendar": '<rect x="3.5" y="5" width="17" height="15.5" rx="2.5"></rect><path d="M3.5 9.5h17"></path><path d="M8 3v4"></path><path d="M16 3v4"></path>',
        "send": '<path d="M12 19V5"></path><path d="M5 12l7-7 7 7"></path>',
    }
    return SVG.format(s=size, w=weight, p=paths[name])


CHIRP = (
    '<span aria-label="Chirping" class="chirp"><span style="height:7px"></span><span style="height:14px"></span>'
    '<span style="height:10px"></span><span style="height:16px"></span><span style="height:6px"></span></span>'
)

# ------------------------------------------------------------------------------------------------------------ CSS
CSS = """
body{margin:0}
.frame{position:relative;width:1920px;height:1080px;overflow:hidden;background:#1B1D22;font-family:Inter,system-ui,-apple-system,'Segoe UI',Roboto,sans-serif;color:#F5F5F7}
.abs{position:absolute}
.layer{position:absolute;left:320px;top:60px;width:1600px;height:1000px}
.mono{font-family:'DM Mono',ui-monospace,Menlo,monospace}
.sec{color:rgba(235,235,245,0.72)}
.glass{background:rgba(26,28,33,0.80);backdrop-filter:blur(40px) saturate(150%);-webkit-backdrop-filter:blur(40px) saturate(150%);border:1px solid rgba(255,255,255,0.14);box-shadow:0 30px 80px rgba(0,0,0,0.35),inset 0 1px 0 rgba(255,255,255,0.08)}
.handle{position:absolute;width:120px;height:8px;border-radius:4px;background:rgba(255,255,255,0.55)}
/* the controls column */
.column{position:absolute;width:72px;box-sizing:border-box;padding:8px;display:flex;flex-direction:column;align-items:center;gap:6px;border-radius:36px}
.b56{position:relative;width:56px;height:56px;flex:0 0 56px;padding:0;display:flex;align-items:center;justify-content:center;border-radius:28px;border:1px solid rgba(255,255,255,0.10);background:rgba(255,255,255,0.08);color:#F5F5F7;box-sizing:border-box}
.b56.on{border:2px solid #5A98F2;background:rgba(29,62,142,0.55)}
.b56.off{border:0;background:rgba(255,255,255,0.04);color:rgba(235,235,245,0.30)}
.badge{position:absolute;right:-4px;top:-4px;min-width:22px;height:22px;box-sizing:border-box;padding:0 6px;border-radius:11px;background:#FFFFFF;color:#094BAB;font:700 12px/22px Inter,system-ui,sans-serif;text-align:center}
.lvl{font:600 13px/18px Inter,system-ui,sans-serif;color:rgba(235,235,245,0.80)}
.divider{width:32px;height:1px;flex:0 0 1px;margin:4px 0;background:rgba(255,255,255,0.16)}
/* the search dock */
.dock{position:absolute;left:234px;top:792px;width:656px;height:96px;box-sizing:border-box;padding:12px;display:flex;align-items:center;gap:8px;border-radius:28px}
.field{width:150px;height:72px;flex:0 0 150px;box-sizing:border-box;display:flex;flex-direction:column;justify-content:center;gap:2px;border-radius:20px;border:1px solid rgba(255,255,255,0.10);background:rgba(255,255,255,0.08)}
.cap{display:flex;justify-content:space-between;font:500 12px/16px Inter,system-ui,sans-serif;color:rgba(235,235,245,0.72)}
.val{font:600 18px/24px Inter,system-ui,sans-serif;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.ph{font:500 18px/24px Inter,system-ui,sans-serif;color:rgba(235,235,245,0.55)}
.swap{position:absolute;left:134px;top:16px;width:40px;height:40px;display:flex;align-items:center;justify-content:center;border-radius:20px;border:1px solid rgba(255,255,255,0.18);background:#2B2E35;color:#F5F5F7;box-shadow:0 4px 12px rgba(0,0,0,0.30)}
.dates{width:180px;height:72px;flex:0 0 180px;box-sizing:border-box;padding:0 16px;display:flex;flex-direction:column;justify-content:center;gap:2px;border-radius:20px;border:1px solid rgba(255,255,255,0.10);background:rgba(255,255,255,0.08)}
.go{width:128px;height:72px;flex:0 0 128px;box-sizing:border-box;display:flex;align-items:center;justify-content:center;gap:8px;border-radius:20px;font:600 17px/22px Inter,system-ui,sans-serif;background:rgba(255,255,255,0.08);color:rgba(235,235,245,0.40)}
.go.ready{background:#094BAB;color:#FFFFFF}
.halo{border:2px solid #5A98F2 !important;background:rgba(255,255,255,0.12) !important;box-shadow:0 0 0 6px rgba(90,152,242,0.22),0 0 28px rgba(90,152,242,0.40) !important}
/* the trip title above the globe */
.title{position:absolute;top:56px;left:882px;transform:translateX(-50%);height:64px;box-sizing:border-box;padding:0 30px 0 12px;display:flex;align-items:center;gap:14px;border-radius:32px;white-space:nowrap;font:600 26px/32px Inter,system-ui,sans-serif;letter-spacing:-0.01em}
.title .ico{width:42px;height:42px;display:flex;align-items:center;justify-content:center;border-radius:21px;background:#094BAB;color:#FFFFFF}
.title b{font-weight:700;color:#5A98F2}
/* Chupi's bubble over its perch */
.bubble{position:absolute;left:40px;width:396px;box-sizing:border-box;padding:20px 22px 20px;display:flex;flex-direction:column;gap:14px;border-radius:28px;background:rgba(30,32,38,0.95);border:1px solid rgba(255,255,255,0.16);box-shadow:0 30px 80px rgba(0,0,0,0.45),inset 0 1px 0 rgba(255,255,255,0.08)}
.bubble .tail{position:absolute;left:196px;bottom:-17px}
.bhead{display:flex;align-items:center;gap:10px;min-height:24px}
.who{font:700 13px/18px Inter,system-ui,sans-serif;letter-spacing:0.08em;text-transform:uppercase;color:#5A98F2}
.chirp{display:flex;align-items:flex-end;gap:3px;height:16px}
.chirp span{width:3px;border-radius:2px;background:#5A98F2}
.skip{margin-left:auto;height:36px;padding:0 12px;display:flex;align-items:center;border-radius:18px;font:600 14px/20px Inter,system-ui,sans-serif;color:rgba(235,235,245,0.72)}
.say{margin:0;font:700 23px/30px Inter,system-ui,sans-serif;letter-spacing:-0.01em}
.say2{margin:0;font:400 17px/25px Inter,system-ui,sans-serif;color:rgba(235,235,245,0.88)}
.next{margin:0;font:400 13px/18px Inter,system-ui,sans-serif;color:rgba(235,235,245,0.62)}
.journey{list-style:none;margin:0;padding:0;display:flex;flex-direction:column;gap:6px}
.journey li{position:relative;display:flex;align-items:center;gap:14px;min-height:54px}
.journey .ji{position:relative;z-index:1;width:46px;height:46px;flex:0 0 46px;display:flex;align-items:center;justify-content:center;border-radius:23px;background:rgba(29,62,142,0.70);color:#97BEF7;border:1px solid rgba(90,152,242,0.45)}
.journey li+li:before{content:"";position:absolute;left:22px;top:-14px;width:2px;height:22px;background:rgba(90,152,242,0.45)}
.journey b{display:block;font:600 17px/22px Inter,system-ui,sans-serif}
.journey small{display:block;font:400 14px/19px Inter,system-ui,sans-serif;color:rgba(235,235,245,0.70)}
.row2{display:flex;gap:10px}
.pill{height:52px;flex:1 1 0;box-sizing:border-box;padding:0 18px;display:flex;align-items:center;justify-content:center;gap:8px;border-radius:26px;font:600 16px/20px Inter,system-ui,sans-serif;white-space:nowrap}
.pill.quiet{background:rgba(255,255,255,0.08);border:1px solid rgba(255,255,255,0.10);color:#F5F5F7}
.pill.main{background:#094BAB;color:#FFFFFF;box-shadow:0 0 0 4px rgba(90,152,242,0.45),0 10px 28px rgba(9,75,171,0.55)}
.stages{list-style:none;margin:0;padding:0;display:grid;grid-template-columns:repeat(3,1fr);gap:8px}
.stages li{display:flex;flex-direction:column;gap:6px;font:600 12px/16px Inter,system-ui,sans-serif;color:rgba(235,235,245,0.45);white-space:nowrap}
.stages .bar{height:4px;border-radius:2px;background:rgba(255,255,255,0.16)}
.stages .done{color:#97BEF7}.stages .done .bar{background:#5A98F2}
.stages .now{color:#FFFFFF}.stages .now .bar{background:#FFFFFF}
/* the landmark shelf: two columns */
.shelf{width:520px;height:760px;box-sizing:border-box;padding:20px;display:flex;flex-direction:column;gap:14px;border-radius:32px;overflow:hidden}
.shead{display:flex;align-items:center;gap:12px;padding-left:4px}
.shead h2{margin:0;font:600 24px/30px Inter,system-ui,sans-serif;letter-spacing:-0.01em}
.shead p{margin:0;font:400 14px/20px Inter,system-ui,sans-serif;color:rgba(235,235,245,0.72)}
.chips{display:flex;gap:4px;padding:4px;border-radius:26px;background:rgba(255,255,255,0.06);align-self:flex-start}
.chip{height:44px;box-sizing:border-box;padding:0 16px;display:flex;align-items:center;border-radius:22px;font:600 15px/20px Inter,system-ui,sans-serif}
.chip.on{background:#FFFFFF;color:#094BAB}
.grid{flex:1 1 auto;min-height:0;display:grid;grid-template-columns:1fr 1fr;grid-auto-rows:262px;gap:12px;overflow:hidden;-webkit-mask-image:linear-gradient(#000 88%,transparent);mask-image:linear-gradient(#000 88%,transparent)}
.card{position:relative;box-sizing:border-box;padding:12px;display:flex;flex-direction:column;border-radius:22px;background:rgba(255,255,255,0.07);border:1px solid rgba(255,255,255,0.08)}
.card.hover{background:rgba(29,62,142,0.45);border:2px solid #5A98F2;padding:11px}
.card .pic{height:136px;display:flex;align-items:center;justify-content:center;border-radius:14px;background:radial-gradient(ellipse at 50% 70%,rgba(255,255,255,0.10),rgba(255,255,255,0.02) 70%)}
.card .pic img{max-width:100%;max-height:100%}
.card h3{margin:10px 0 0;font:600 18px/24px Inter,system-ui,sans-serif;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.card .city{font:400 14px/20px Inter,system-ui,sans-serif;color:rgba(235,235,245,0.72)}
.card .foot{margin-top:auto;display:flex;align-items:center;justify-content:space-between;gap:8px;height:42px}
.card .fly{display:flex;align-items:center;gap:6px;font:500 15px/20px 'DM Mono',ui-monospace,Menlo,monospace;color:#F5F5F7}
.card .fly svg{color:#97BEF7}
.card .fly em{font:500 13px/18px Inter,system-ui,sans-serif;font-style:normal;color:rgba(235,235,245,0.62)}
.others{display:flex;flex-direction:row-reverse}
.others span{width:42px;height:42px;box-sizing:border-box;margin-left:-10px;display:flex;align-items:center;justify-content:center;overflow:hidden;border-radius:21px;background:#4A4F5B;border:2px solid #26282E}
.card.hover .others span{border-color:#1F3260}
.others img{width:60px;height:40px;object-fit:contain}
"""


# ------------------------------------------------------------------------------------------------------ fragments
def column(pressed=(), opacity=1.0, trips_badge=None, top=192, left=130):
    def b(name, label, extra=""):
        cls = "b56 on" if name in pressed else "b56"
        size = 24 if name in ("plus", "minus") else 22
        return '<span class="%s" role="button" aria-label="%s"%s>%s%s</span>' % (
            cls, label, ' aria-pressed="true"' if name in pressed else "", icon(name, size), extra)

    badge = '<span class="badge">%d</span>' % trips_badge if trips_badge else ""
    return (
        '<div role="toolbar" aria-label="Globe controls" class="column glass" style="left:%dpx;top:%dpx;opacity:%s">' % (left, top, opacity)
        + b("plus", "Zoom in")
        + '<span class="lvl">Globe</span>'
        + '<span class="b56 off" aria-label="Zoom out">%s</span>' % icon("minus", 24)
        + b("reset", "Reset globe")
        + '<span class="divider" aria-hidden="true"></span>'
        + b("landmark", "Landmarks")
        + b("bookmark", "Trips", badge)
        + b("settings", "Settings")
        + "</div>"
    )


def dock(frm=None, to=None, dates=None, halo=None, dim=1.0, opacity=1.0):
    """[frm] and [to] are (city, code); [halo] is from, to, dates or search; [dim] is every other part's opacity."""

    def part_opacity(name):
        return 1.0 if halo is None or name == halo else dim

    def field(name, label, value, pad):
        cls = "field halo" if halo == name else "field"
        if value:
            body = '<span class="cap">%s<span class="mono">%s</span></span><span class="val">%s</span>' % (label, value[1], html.escape(value[0]))
        else:
            body = '<span class="cap">%s</span><span class="ph">City or code</span>' % label
        return '<div class="%s" style="padding:%s;opacity:%s">%s</div>' % (cls, pad, part_opacity(name), body)

    dates_cls = "dates halo" if halo == "dates" else "dates"
    dates_val = ('<span style="font:600 18px/24px Inter,system-ui,sans-serif">%s</span>' % dates) if dates else '<span class="ph">Add dates</span>'
    go_cls = "go ready" if (frm and to and dates) else "go"
    if halo == "search":
        go_cls += " halo"
    return (
        '<div role="search" aria-label="Flight search" class="dock glass" style="opacity:%s">' % opacity
        + '<div style="position:relative;flex:0 0 308px;display:flex;gap:8px">'
        + field("from", "From", frm, "0 22px 0 16px")
        + field("to", "To", to, "0 16px 0 24px")
        + '<span class="swap" style="opacity:%s">%s</span>' % (min(part_opacity("from"), part_opacity("to")), icon("swap", 18))
        + "</div>"
        + '<div class="%s" style="opacity:%s"><span class="cap">Round trip · 1 adult</span>%s</div>' % (dates_cls, part_opacity("dates"), dates_val)
        + '<div class="%s" style="opacity:%s">%s Search</div>' % (go_cls, part_opacity("search"), icon("search", 20, 2.2))
        + "</div>"
        + '<div class="handle" aria-hidden="true" style="left:502px;top:908px;opacity:%s"></div>' % opacity
    )


def pins(frm=False, to=False, route=False):
    out = []
    if route:
        # TIJ (487, 422) to SEA (483, 338) on the 1600 layer, bowed west as a great circle drawn on the globe.
        out.append(
            '<svg class="abs" aria-hidden="true" style="left:0;top:0" width="1600" height="1000">'
            '<path d="M487 422 Q446 380 483 338" fill="none" stroke="#FFFFFF" stroke-width="3" stroke-linecap="round" opacity="0.95"></path>'
            '<path d="M487 422 Q446 380 483 338" fill="none" stroke="rgba(90,152,242,0.55)" stroke-width="9" stroke-linecap="round" opacity="0.5"></path>'
            "</svg>"
            '<div class="abs" style="left:504px;top:366px;height:28px;box-sizing:border-box;padding:0 10px;display:flex;align-items:center;border-radius:8px;background:rgba(0,0,0,0.58);font:700 14px/18px Inter,system-ui,sans-serif;white-space:nowrap">TIJ → SEA · 1,718 km</div>'
        )
    if to:
        out.append(
            '<div class="abs" aria-hidden="true" style="left:475px;top:330px;width:16px;height:16px;box-sizing:border-box;border-radius:8px;background:#FF6B5A;border:2px solid #FFFFFF;box-shadow:0 2px 8px rgba(0,0,0,0.45)"></div>'
            '<div class="abs" style="left:%dpx;top:296px;height:28px;box-sizing:border-box;padding:0 10px;display:flex;align-items:center;border-radius:8px;background:rgba(0,0,0,0.58);font:700 14px/18px Inter,system-ui,sans-serif;white-space:nowrap">TO · SEA</div>'
            % 442
        )
    if frm:
        out.append(
            '<div class="abs" aria-hidden="true" style="left:479px;top:414px;width:16px;height:16px;box-sizing:border-box;border-radius:8px;background:#3D8BFD;border:2px solid #FFFFFF;box-shadow:0 2px 8px rgba(0,0,0,0.45)"></div>'
            '<div class="abs" style="left:376px;top:420px;height:28px;box-sizing:border-box;padding:0 10px;display:flex;align-items:center;border-radius:8px;background:rgba(0,0,0,0.58);font:700 14px/18px Inter,system-ui,sans-serif;white-space:nowrap">FROM · TIJ</div>'
        )
    return "".join(out)


def title(dest=None):
    text = "Plan your trip" + (" to <b>%s</b>" % html.escape(dest) if dest else "")
    return '<div role="heading" aria-level="1" class="title glass"><span class="ico">%s</span><span>%s</span></div>' % (icon("plane", 24, 1.8), text)


def perch():
    return (
        '<img src="%s" alt="Chupi the hummingbird on its branch, in its perch window left of the globe" class="abs" '
        'style="left:60px;top:556px;width:380px;height:380px;filter:drop-shadow(0 18px 24px rgba(0,0,0,0.35))">' % PERCH
    )


def bubble(inner, bottom=448, label="Chupi says"):
    tail = '<svg class="tail" aria-hidden="true" width="28" height="18" viewBox="0 0 28 18"><path d="M0 0 L14 18 L28 0 Z" fill="rgba(30,32,38,0.95)"></path></svg>'
    return '<section aria-label="%s" aria-live="polite" class="bubble" style="bottom:%dpx">%s%s</section>' % (label, bottom, inner, tail)


def bubble_head(skip=True):
    return '<div class="bhead"><span class="who">Chupi</span>%s%s</div>' % (CHIRP, '<span class="skip">Skip</span>' if skip else "")


STAGE_NAMES = ("Pick a place", "Find a flight", "Plan your days")


def stages(now):
    """The three stages, numbered: those before [now] done, [now] current (4 is all done)."""
    items = []
    for i, name in enumerate(STAGE_NAMES, start=1):
        cls = "done" if i < now else ("now" if i == now else "")
        items.append('<li class="%s"><span class="bar"></span>%d · %s</li>' % (cls, i, name))
    return '<ol class="stages" aria-label="Step %d of 3">%s</ol>' % (min(now, 3), "".join(items))


def thumb(model):
    return "assets/lm_%s.png" % model


def card(name, city, code, more_airports, others, hover=False):
    more = '<em>+%d</em>' % more_airports if more_airports else ""
    stack = "".join('<span title="%s"><img src="%s" alt=""></span>' % (html.escape(n), thumb(m)) for n, m in reversed(others))
    also = (" Also here: " + ", ".join(n for n, _ in others) + ".") if others else ""
    return (
        '<div class="card%s" role="button" aria-label="See %s in 3D. %s, fly into %s.%s">' % (" hover" if hover else "", html.escape(name[0]), html.escape(city), code, html.escape(also))
        + '<div class="pic"><img src="%s" alt=""></div>' % thumb(name[1])
        + "<h3>%s</h3>" % html.escape(name[0])
        + '<span class="city">%s</span>' % html.escape(city)
        + '<div class="foot"><span class="fly">%s%s%s</span><span class="others" aria-hidden="true">%s</span></div>' % (icon("plane", 16, 1.8), code, more, stack)
        + "</div>"
    )


# Each city's first landmark leads its card; the others show small at its bottom right (shelf.json's order).
CITIES = [
    (("Space Needle", "SpaceNeedle"), "Seattle", "SEA", 0, []),
    (("Tijuana Arch", "TijuanaArch"), "Tijuana", "TIJ", 0, []),
    (("Griffith Observatory", "GriffithObservatory"), "Los Angeles", "LAX", 4, [("Walt Disney Concert Hall", "WaltDisneyConcertHall")]),
    (("Eiffel Tower", "EiffelTower"), "Paris", "CDG", 1, [("Arc de Triomphe", "ArcDeTriomphe"), ("Notre Dame", "NotreDame")]),
    (("Elizabeth Tower", "ElizabethTower"), "London", "LHR", 0, [("Tower Bridge", "TowerBridge"), ("London Eye", "LondonEye")]),
    (("Burj Khalifa", "BurjKhalifa"), "Dubai", "DXB", 0, [("Burj Al Arab", "BurjAlArab"), ("Museum of the Future", "MuseumOfTheFuture")]),
]


def shelf(hover_first=False, cities=CITIES):
    cards = "".join(card(*c, hover=(hover_first and i == 0)) for i, c in enumerate(cities))
    chips = "".join('<span class="chip%s">%s</span>' % (" on" if n == "All" else "", n) for n in ("All", "Americas", "Europe", "Asia", "Middle East"))
    return (
        '<section aria-label="Pick a destination" class="shelf glass">'
        + '<div class="shead"><div style="flex:1 1 auto"><h2>Pick a destination</h2><p>56 landmarks in 22 cities · pinch one to see it in 3D</p></div>'
        + '<span class="b56" aria-label="Search landmarks">%s</span></div>' % icon("search", 22)
        + '<div class="chips" role="radiogroup" aria-label="Region">%s</div>' % chips
        + '<div class="grid">%s</div>' % cards
        + "</section>"
    )


def shelf_window(hover_first=False):
    """The shelf right of the globe, as board 21 draws it (520 x 760 now), in the 1920 frame."""
    return (
        '<div class="abs" style="left:%dpx;top:%dpx;width:520px;height:760px;transform:perspective(2400px) rotateY(-8deg);transform-origin:0%% 50%%">' % (942 + DX, 20 + DY)
        + shelf(hover_first)
        + "</div>"
        + '<div class="handle" aria-hidden="true" style="left:%dpx;top:%dpx"></div>' % (942 + DX + 196, 20 + DY + 778)
    )


def preview_window():
    """Board 24's landmark preview (the Space Needle, "Your destination"), copied from its page at its coordinates."""
    with open(os.path.join(MOCKUPS, "V2LmDestination.dc.html"), encoding="utf-8") as f:
        lines = f.read().splitlines()
    start = next(i for i, l in enumerate(lines) if "left: 952px; top: 40px" in l)
    end = next(i for i, l in enumerate(lines) if "left: 1122px; top: 770px" in l)
    # The app hides Place in my room (D43, the human's choice), so Set as destination has the row to itself.
    kept = [l for l in lines[start:end + 1] if "Place in my room" not in l]
    return "\n".join(kept).replace("grid-template-columns: minmax(0, 1fr) minmax(0, 1.25fr)", "grid-template-columns: 1fr")


FLIGHTS = [
    ("Alaska", "AS", "#01426A", "7:05 AM", "2:10 PM", "1 stop · LAX · 7 h 05 m", "$286", True),
    ("Volaris, Alaska", "Y4", "#A12885", "6:20 AM", "3:45 PM", "1 stop · GDL · 9 h 25 m", "$264", False),
    ("Aeroméxico, Delta", "AM", "#0B2343", "9:40 AM", "6:55 PM", "1 stop · MEX · 9 h 15 m", "$341", False),
    ("United", "UA", "#1A3A8F", "11:15 AM", "7:30 PM", "1 stop · SFO · 8 h 15 m", "$318", False),
]


def results_window():
    rows = []
    for i, (airline, code, color, dep, arr, mid, price, best) in enumerate(FLIGHTS):
        save_cls = "halo" if i == 0 else ""
        tag = '<span style="height:18px;padding:0 8px;border-radius:9px;background:#FFFFFF;color:#094BAB;font:600 11px/18px Inter,system-ui,sans-serif">Best</span>' if best else '<span style="height:18px"></span>'
        rows.append(
            '<li style="height:96px;flex:0 0 96px;box-sizing:border-box;padding:0 12px 0 16px;display:flex;align-items:center;gap:12px;border-radius:20px;background:%s;border:1px solid %s">'
            % ("rgba(255,255,255,0.10)" if i == 0 else "rgba(255,255,255,0.05)", "rgba(90,152,242,0.60)" if i == 0 else "rgba(255,255,255,0.08)")
            + '<span style="flex:1 1 auto;min-width:0;display:flex;flex-direction:column;gap:6px">'
            + '<span style="display:flex;align-items:center;gap:8px;font:600 14px/20px Inter,system-ui,sans-serif;white-space:nowrap"><span style="width:24px;height:24px;flex:0 0 24px;display:flex;align-items:center;justify-content:center;border-radius:6px;background:%s;font:700 10px/12px Inter,system-ui,sans-serif">%s</span>%s</span>' % (color, code, airline)
            + '<span style="display:grid;grid-template-columns:auto minmax(0,1fr) auto;align-items:center;column-gap:10px;row-gap:2px">'
            + '<span style="font:600 19px/24px Inter,system-ui,sans-serif;white-space:nowrap">%s</span><span style="height:2px;border-radius:1px;background:rgba(255,255,255,0.28)"></span><span style="font:600 19px/24px Inter,system-ui,sans-serif;white-space:nowrap">%s</span>' % (dep, arr)
            + '<span class="mono" style="font-size:12px;line-height:16px;color:rgba(235,235,245,0.64)">TIJ</span><span style="text-align:center;font:400 12px/16px Inter,system-ui,sans-serif;color:rgba(235,235,245,0.72);white-space:nowrap">%s</span><span class="mono" style="text-align:right;font-size:12px;line-height:16px;color:rgba(235,235,245,0.64)">SEA</span>' % mid
            + "</span></span>"
            + '<span style="flex:0 0 auto;min-width:72px;display:flex;flex-direction:column;align-items:flex-end;gap:2px">%s<span style="font:700 22px/26px Inter,system-ui,sans-serif">%s</span><span style="font:400 12px/16px Inter,system-ui,sans-serif;color:rgba(235,235,245,0.64)">round trip</span></span>' % (tag, price)
            + '<span class="b56 %s" aria-label="Save trip" style="width:52px;height:52px;flex:0 0 52px">%s</span>' % (save_cls, icon("bookmark", 22))
            + "</li>"
        )
    return (
        '<div class="abs" style="left:942px;top:40px;width:520px;height:720px;transform:perspective(2400px) rotateY(-8deg);transform-origin:0% 50%">'
        + '<section aria-label="Flight results" class="glass" style="width:520px;height:720px;box-sizing:border-box;padding:20px;display:flex;flex-direction:column;gap:14px;border-radius:32px;overflow:hidden">'
        + '<header style="display:flex;flex-direction:column;gap:4px;padding:0 4px"><h1 style="margin:0;font:600 22px/28px Inter,system-ui,sans-serif;letter-spacing:-0.01em">Tijuana → Seattle</h1>'
        + '<p style="margin:0;font:400 14px/20px Inter,system-ui,sans-serif;color:rgba(235,235,245,0.72)">Wed, Dec 9 – Wed, Dec 16 · Round trip · 1 adult</p></header>'
        + '<ul style="list-style:none;margin:0;padding:0;flex:1 1 auto;min-height:0;display:flex;flex-direction:column;gap:12px;overflow:hidden">%s</ul>' % "".join(rows)
        + '<footer style="padding:0 4px;font:400 13px/18px Inter,system-ui,sans-serif;color:rgba(235,235,245,0.64)">Pinch a flight to open it on Google Flights · the bookmark saves it</footer>'
        + "</section></div>"
        + '<div class="handle" aria-hidden="true" style="left:1137px;top:778px"></div>'
    )


def trips_window():
    """The Trips window on Plan my trip's ask card (board 15b's "Ask for days"), for the trip just saved; scaled."""
    tab = '<span style="width:156px;height:56px;display:flex;align-items:center;justify-content:center;border-radius:28px;font:600 16px/20px Inter,system-ui,sans-serif;%s">%s</span>'
    tabs = (tab % ("", "Overview")) + (tab % ("", "Things to do")) + (tab % ("background:#FFFFFF;color:#094BAB", "Plan my trip"))
    return (
        '<div class="abs" style="left:1206px;top:236px;width:1440px;height:860px;transform:perspective(3000px) rotateY(-10deg) scale(0.47);transform-origin:0 0">'
        + '<div class="glass" style="width:1440px;height:860px;box-sizing:border-box;display:flex;border-radius:32px;overflow:hidden">'
        # the sidebar: the one saved trip, new
        + '<nav style="width:380px;flex:0 0 380px;box-sizing:border-box;padding:24px 16px 16px;display:flex;flex-direction:column;gap:8px;background:rgba(0,0,0,0.18);border-right:1px solid rgba(255,255,255,0.08)">'
        + '<div style="padding:4px 8px 10px;display:flex;align-items:baseline;gap:10px"><h2 style="margin:0;font:600 26px/34px Inter,system-ui,sans-serif">Trips</h2><span class="sec" style="font:400 15px/20px Inter,system-ui,sans-serif">1 saved</span></div>'
        + '<div style="box-sizing:border-box;padding:13px 15px;display:flex;justify-content:space-between;gap:12px;border-radius:18px;border:2px solid #5A98F2;background:rgba(29,62,142,0.55)">'
        + '<span style="display:flex;flex-direction:column;gap:3px"><span class="mono" style="font-size:17px;line-height:22px">TIJ → SEA</span><span style="font:400 13px/18px Inter,system-ui,sans-serif;color:rgba(235,235,245,0.78)">Tijuana → Seattle</span><span style="font:500 13px/18px Inter,system-ui,sans-serif">Wed, Dec 9 – Wed, Dec 16</span></span>'
        + '<span style="display:flex;flex-direction:column;align-items:flex-end;gap:3px"><span style="font:600 20px/26px Inter,system-ui,sans-serif">$286</span><span style="height:20px;padding:0 8px;border-radius:10px;background:#5A98F2;color:#FFFFFF;font:700 12px/20px Inter,system-ui,sans-serif">New</span></span></div>'
        + "</nav>"
        # the trip
        + '<div style="flex:1 1 auto;min-width:0;display:flex;flex-direction:column">'
        + '<div style="padding:26px 24px 0 32px;display:flex;justify-content:space-between"><div><h1 style="margin:0;font:600 28px/36px Inter,system-ui,sans-serif">Tijuana → Seattle</h1><span class="sec" style="font:400 15px/20px Inter,system-ui,sans-serif">Wed, Dec 9 – Wed, Dec 16 · 7 nights · 1 traveller · $286 round trip</span></div>'
        + '<span style="height:56px;box-sizing:border-box;padding:0 22px;display:flex;align-items:center;border-radius:28px;border:1px solid rgba(255,255,255,0.12);background:rgba(255,255,255,0.08);font:600 16px/20px Inter,system-ui,sans-serif">Book ↗</span></div>'
        + '<div style="padding:18px 32px 0"><div style="display:inline-flex;border-radius:28px;background:rgba(255,255,255,0.08)">%s</div></div>' % tabs
        + '<div style="flex:1 1 auto;box-sizing:border-box;padding:20px 32px 28px;display:flex"><div style="flex:1 1 auto;display:flex;align-items:center;justify-content:center;border-radius:24px;border:1px solid rgba(255,255,255,0.08);background:rgba(255,255,255,0.04)">'
        + '<div style="width:560px;display:flex;flex-direction:column;align-items:center;gap:18px;text-align:center">'
        + '<span style="width:72px;height:72px;display:flex;align-items:center;justify-content:center;border-radius:36px;background:rgba(29,62,142,0.55);color:#5A98F2">%s</span>' % icon("calendar", 32, 1.8)
        + '<h2 style="margin:0;font:600 26px/32px Inter,system-ui,sans-serif">How many days are you staying?</h2>'
        + '<p style="margin:0;font:400 16px/24px Inter,system-ui,sans-serif;color:rgba(235,235,245,0.80)">World Hop drafts a day-by-day plan from your flights and the places in Things to do. You can move anything around afterwards.</p>'
        + '<div style="display:flex;align-items:center;gap:4px;border-radius:36px;border:1px solid rgba(255,255,255,0.10);background:rgba(255,255,255,0.08)"><span style="width:72px;height:72px;display:flex;align-items:center;justify-content:center">%s</span><span style="width:80px;text-align:center;font:600 36px/44px Inter,system-ui,sans-serif">8</span><span style="width:72px;height:72px;display:flex;align-items:center;justify-content:center">%s</span></div>' % (icon("minus", 26), icon("plus", 26))
        + '<span style="margin-top:8px;height:56px;box-sizing:border-box;padding:0 28px 0 24px;display:flex;align-items:center;gap:10px;border-radius:28px;background:#094BAB;color:#FFFFFF;font:600 17px/22px Inter,system-ui,sans-serif;box-shadow:0 0 0 6px rgba(90,152,242,0.35),0 0 36px rgba(90,152,242,0.55)">%s Plan my trip</span>' % icon("map", 20)
        + "</div></div></div></div></div></div>"
    )


# ---------------------------------------------------------------------------------------------------------- pages
def page(name, board, note, layer, top, aria):
    """One board: the room, the 1600 layer moved into place, then what sits on top in the 1920 frame."""
    return """<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<title>%(aria)s</title>
<script src="./support.js"></script>
</head>
<body>
<x-dc>
<helmet>
<link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&amp;family=DM+Mono:wght@400;500&amp;display=swap" rel="stylesheet">
<style>%(css)s</style>
</helmet>
<!-- V2 round 4, board %(board)s. Drawn locally by tools/ui_boards/build_onboarding_boards.py, in the V2 boards' markup and tokens. %(note)s -->
<div class="frame">
<sc-if value="{{room}}" hint-placeholder-val="{{ true }}">
<img src="%(room)s" alt="" class="abs" style="left:0;top:0;width:1920px;height:1080px;object-fit:cover">
</sc-if>
<div class="layer">
<img src="%(globe)s" alt="The globe, large and straight ahead, turned to the Americas, with gold airport dots" class="abs" style="left:174px;top:12px;width:776px;height:776px">
%(layer)s
</div>
%(top)s
</div>
</x-dc>
<script type="text/x-dc" data-dc-script data-props='{"room":{"editor":"boolean","default":true},"$preview":{"width":%(w)d,"height":%(h)d}}'>
class Component extends DCLogic {
  renderVals() {
    return { room: this.props.room ?? true };
  }
}
</script>
</body>
</html>
""" % dict(aria=html.escape(aria), css=CSS, board=board, note=note, room=ROOM, globe=GLOBE, layer=layer, top=top, w=W, h=H)


def welcome():
    journey = (
        '<ol class="journey">'
        + '<li><span class="ji">%s</span><span><b>1 · Pick a place</b><small>A landmark, or any city on the globe</small></span></li>' % icon("landmark", 22)
        + '<li><span class="ji">%s</span><span><b>2 · Find a flight</b><small>Fares from your airport, on your dates</small></span></li>' % icon("plane", 22, 1.8)
        + '<li><span class="ji">%s</span><span><b>3 · Plan your days</b><small>A day-by-day plan for your trip</small></span></li>' % icon("map", 22)
        + "</ol>"
    )
    inner = (
        bubble_head(skip=False)
        + '<p class="say">Hi, I\'m Chupi! Let\'s plan your next trip together.</p>'
        + journey
        + '<div class="row2"><span class="pill quiet">Not now</span><span class="pill main">Let\'s plan a trip</span></div>'
        + '<p class="next">About two minutes. Replay it any time from Settings.</p>'
    )
    layer = column(opacity=0.28) + dock(opacity=0.28)
    top = title() + perch() + bubble(inner, label="Chupi's welcome")
    return page("V2OnboardWelcome", 34, "First launch: Chupi greets you from its perch; the dock and the column wait at 28%.", layer, top,
                "Chupi welcomes you")


def place():
    inner = (
        bubble_head()
        + stages(1)
        + '<p class="say">Where would you like to go?</p>'
        + '<p class="say2">Pinch a landmark on the right to see it in 3D, or pinch a gold dot on the globe.</p>'
    )
    layer = column(pressed=("landmark",)) + dock(halo="to", dim=0.45)
    top = title() + perch() + bubble(inner) + shelf_window(hover_first=True)
    return page("V2OnboardPlace", 35, "Stage 1: the two-column shelf opens beside the globe; To is ringed.", layer, top, "Pick a place")


def flight():
    inner = (
        bubble_head()
        + stages(2)
        + '<p class="say">Seattle, great pick!</p>'
        + '<p class="say2">Where are you flying from? Pinch your home airport on the globe, or type it in From.</p>'
        + '<p class="next">Next: your dates, then Search.</p>'
    )
    layer = pins(to=True) + column(pressed=("landmark",)) + dock(to=("Seattle", "SEA"), halo="from", dim=0.45) + preview_window()
    top = title("Seattle") + perch() + bubble(inner)
    return page("V2OnboardFlight", 36, "Stage 2: Set as destination made Seattle the To; From is ringed.", layer, top, "Find a flight")


def save():
    inner = (
        bubble_head()
        + stages(3)
        + '<p class="say">Here are your flights!</p>'
        + '<p class="say2">Pinch the bookmark on one you like to save your trip. Then we\'ll plan your days.</p>'
    )
    layer = pins(frm=True, to=True, route=True) + column() + dock(("Tijuana", "TIJ"), ("Seattle", "SEA"), "Dec 9 – Dec 16") + results_window()
    top = title("Seattle") + perch() + bubble(inner)
    return page("V2OnboardSave", 37, "Stage 3 begins: the results; the first fare's bookmark is ringed.", layer, top, "Save your trip")


def plan():
    inner = (
        bubble_head(skip=False)
        + stages(4)
        + '<p class="say">Your trip to Seattle is saved!</p>'
        + '<p class="say2">Pinch Plan my trip and I\'ll lay out your days. Pinch me any time you want ideas.</p>'
        + '<div class="row2"><span class="pill main" style="flex:0 0 auto;margin-left:auto;padding:0 30px">Done</span></div>'
    )
    layer = pins(frm=True, to=True, route=True) + column(pressed=("bookmark",), trips_badge=1) + dock(("Tijuana", "TIJ"), ("Seattle", "SEA"), "Dec 9 – Dec 16")
    top = title("Seattle") + perch() + bubble(inner) + trips_window()
    return page("V2OnboardPlan", 38, "Stage 3: the saved trip opens in Trips on Plan my trip.", layer, top, "Plan your days")


SHELF_CARDS_CSS = """
.callout{position:absolute;font:400 17px/24px Inter,system-ui,sans-serif;color:rgba(235,235,245,0.88);width:430px}
.callout b{display:block;font:600 19px/26px Inter,system-ui,sans-serif;color:#FFFFFF}
.lead{position:absolute;height:2px;background:rgba(90,152,242,0.75)}
.dot{position:absolute;width:12px;height:12px;margin:-6px 0 0 -6px;border-radius:6px;background:#5A98F2;box-shadow:0 0 0 4px rgba(90,152,242,0.25)}
.kicker{font:700 13px/18px Inter,system-ui,sans-serif;letter-spacing:0.08em;text-transform:uppercase;color:#5A98F2}
.old{position:relative;width:140px;height:164px;box-sizing:border-box;padding:8px;display:flex;flex-direction:column;border-radius:18px;background:rgba(255,255,255,0.07)}
.old img{height:88px;object-fit:contain}
.old b{margin-top:6px;font:600 13px/17px Inter,system-ui,sans-serif}
.old span{font:400 11px/15px Inter,system-ui,sans-serif;color:rgba(235,235,245,0.72)}
.old i{position:absolute;right:8px;top:8px;height:20px;padding:0 7px;border-radius:10px;background:#FFFFFF;color:#094BAB;font:700 11px/20px Inter,system-ui,sans-serif;font-style:normal}
"""


def shelf_cards():
    """Board 39: the shelf at 1.25x beside one card at 2x with what each part says, and today's card for comparison."""
    paris = CITIES[3]  # two other landmarks and a second airport
    big = card(*paris)
    top = (
        '<div class="abs" style="left:0;top:0;width:1920px;height:1080px;background:rgba(14,15,18,0.55)"></div>'
        + '<div class="abs" style="left:64px;top:60px;width:520px;height:760px;transform:scale(1.25);transform-origin:0 0">%s</div>' % shelf()
        + '<div class="abs kicker" style="left:820px;top:96px">A card up close</div>'
        + '<div class="abs" style="left:820px;top:130px;width:234px;height:262px;transform:scale(1.9);transform-origin:0 0">%s</div>' % big
        # callouts (the card spans 820..1265 x 130..628): picture, name and city, the other landmarks, the airport
        + '<span class="dot" style="left:1150px;top:250px"></span><span class="lead" style="left:1150px;top:249px;width:200px"></span>'
        + '<div class="callout" style="left:1370px;top:237px"><b>The landmark, bigger</b>Two columns instead of three, so each card is about twice the size.</div>'
        + '<span class="dot" style="left:1100px;top:470px"></span><span class="lead" style="left:1100px;top:469px;width:250px"></span>'
        + '<div class="callout" style="left:1370px;top:457px"><b>Where it is</b>The landmark and its city.</div>'
        + '<span class="dot" style="left:1236px;top:571px"></span><span class="lead" style="left:1236px;top:570px;width:114px"></span>'
        + '<div class="callout" style="left:1370px;top:558px"><b>The city\'s other landmarks</b>Small pictures of the rest (up to three, then "+N"), where "+2" used to be. Pinch the card, then More in Paris, to see them.</div>'
        + '<span class="dot" style="left:930px;top:600px"></span><span class="lead" style="left:929px;top:600px;width:2px;height:94px"></span><span class="lead" style="left:929px;top:692px;width:421px"></span>'
        + '<div class="callout" style="left:1370px;top:680px"><b>The airport you\'d fly into</b>A plane before the code ties the place to a flight; "+1" counts the city\'s other airports.</div>'
        # today's card, for comparison
        + '<div class="abs kicker" style="left:820px;top:800px">Today</div>'
        + '<div class="abs" style="left:820px;top:830px;display:flex;gap:18px;align-items:flex-end">'
        + '<div class="old"><i>+2</i><img src="%s" alt=""><b>Eiffel Tower</b><span>Paris · CDG +1</span></div>' % thumb("EiffelTower")
        + '<p style="margin:0;width:520px;font:400 16px/23px Inter,system-ui,sans-serif;color:rgba(235,235,245,0.80)">Three columns of 140 dp cards, and a "+2" badge that doesn\'t say what the two are. The window grows from 480 × 720 to 520 × 760 dp.</p>'
        + "</div>"
    )
    html_page = page("V2ShelfCards", 39, "The new shelf card, with what each part is for.", "", top, "The landmark shelf, two columns")
    # This board has no globe or room layer of its own: drop the globe and add its own styles.
    html_page = html_page.replace('<img src="%s" alt="The globe' % GLOBE, '<img hidden src="%s" alt="The globe' % GLOBE)
    return html_page.replace("</style>", SHELF_CARDS_CSS + "</style>", 1)


CHUPI_LIMIT_CSS = """
.kicker{font:700 13px/18px Inter,system-ui,sans-serif;letter-spacing:0.08em;text-transform:uppercase;color:#5A98F2}
.htitle{margin:0;font:700 40px/48px Inter,system-ui,sans-serif;letter-spacing:-0.015em}
.hsub{margin:0;font:400 19px/28px Inter,system-ui,sans-serif;color:rgba(235,235,245,0.80);max-width:1180px}
.state{position:absolute;top:236px;width:396px;display:flex;flex-direction:column;gap:14px}
.state h3{margin:0;font:600 19px/26px Inter,system-ui,sans-serif}
.state .when{margin:-8px 0 0;font:400 15px/21px Inter,system-ui,sans-serif;color:rgba(235,235,245,0.66)}
.qbox{box-sizing:border-box;padding:16px 20px 18px;display:flex;flex-direction:column;gap:12px;border-radius:28px;background:rgba(30,32,38,0.95);border:1px solid rgba(255,255,255,0.16);box-shadow:0 30px 80px rgba(0,0,0,0.45),inset 0 1px 0 rgba(255,255,255,0.08)}
.qhead{display:flex;align-items:center;gap:10px;min-height:44px}
.qx{margin-left:auto;width:44px;height:44px;display:flex;align-items:center;justify-content:center;border-radius:22px;background:rgba(255,255,255,0.10);color:#F5F5F7}
.qline{margin:0;font:400 18px/26px Inter,system-ui,sans-serif}
.qyou{align-self:flex-end;max-width:300px;padding:8px 14px;border-radius:16px;background:rgba(255,255,255,0.16);font:400 16px/22px Inter,system-ui,sans-serif}
.qcount{display:flex;align-items:center;gap:10px;padding-left:18px;font:400 14px/20px Inter,system-ui,sans-serif;color:rgba(235,235,245,0.72)}
.qdots{display:flex;gap:6px;flex:0 0 auto}
.qdots i{width:10px;height:10px;border-radius:5px;background:rgba(255,255,255,0.16)}
.qdots i.free{background:#5A98F2}
.qfield{height:64px;box-sizing:border-box;padding:0 6px 0 18px;display:flex;align-items:center;gap:8px;border-radius:28px;background:rgba(255,255,255,0.08);font:400 16px/22px Inter,system-ui,sans-serif;color:rgba(235,235,245,0.72)}
.qfield .hint{flex:1 1 auto}
.qsend{width:56px;height:56px;flex:0 0 56px;display:flex;align-items:center;justify-content:center;border-radius:28px;background:#094BAB;color:#FFFFFF}
.qnotice{box-sizing:border-box;padding:12px 18px;display:flex;flex-direction:column;gap:10px;border-radius:28px;background:rgba(255,255,255,0.08)}
.qnotice .row{display:flex;align-items:center;gap:10px}
.qnotice p{margin:0;font:400 16px/22px Inter,system-ui,sans-serif;color:#F5F5F7}
.qretry{align-self:flex-end;height:56px;box-sizing:border-box;padding:0 24px;display:flex;align-items:center;border-radius:28px;background:#094BAB;color:#FFFFFF;font:600 16px/20px Inter,system-ui,sans-serif}
.rules{position:absolute;left:96px;top:800px;width:1728px;display:grid;grid-template-columns:repeat(4,1fr);gap:20px}
.rule{box-sizing:border-box;padding:18px 20px;border-radius:22px;background:rgba(255,255,255,0.06);border:1px solid rgba(255,255,255,0.08)}
.rule b{display:block;margin-bottom:4px;font:600 17px/23px Inter,system-ui,sans-serif}
.rule span{font:400 15px/21px Inter,system-ui,sans-serif;color:rgba(235,235,245,0.76)}
"""


def qdots(free, total=3):
    return '<span class="qdots" aria-hidden="true">%s</span>' % "".join('<i class="free"></i>' if i < free else "<i></i>" for i in range(total))


def qbox(body):
    head = '<div class="qhead"><span class="who">Chupi</span>%s<span class="qx" aria-label="Close">%s</span></div>' % (CHIRP, icon("close", 20))
    return '<section class="qbox" aria-label="Chupi\'s box">%s%s</section>' % (head, body)


def qnotice(free, text, retry=False):
    return '<div class="qnotice" aria-live="polite"><div class="row">%s<p>%s</p></div>%s</div>' % (
        qdots(free), text, '<span class="qretry">Try again</span>' if retry else "")


def chupi_limit():
    """Board 40 (D53): Chupi's box with its daily questions, in the four states the gate's count gives it."""
    greeting = '<p class="qline">Hi, I\'m Chupi! Want help picking a trip? Tell me where you fly from, what you love on a trip and when you could go.</p>'
    exchange = '<span class="qyou">Help me pick a trip</span><p class="qline">Happy to help! Where will you be flying from?</p>'
    field = '<div class="qfield"><span class="hint">Ask Chupi…</span><span class="qsend" aria-label="Send">%s</span></div>' % icon("send", 22)
    states = [
        ("First visit", "No wall: the field is there from the start, with all 3 questions free.",
         greeting + '<div class="qcount">%s3 of 3 questions left</div>' % qdots(3) + field),
        ("After one question", "The count sits over the field, and the dots show what's left.",
         greeting + exchange + '<div class="qcount">%s2 of 3 questions left</div>' % qdots(2) + field),
        ("All 3 used", "The field gives way to when the next one frees up, counted on the server's clock.",
         exchange + qnotice(0, "That's your 3 questions for now. The next one frees up in 5&nbsp;h&nbsp;13&nbsp;min.")),
        ("Offline", "No internet, no questions: without the server's word nothing can be asked. Chupi still flies and chirps.",
         greeting + qnotice(0, "Chupi needs the internet to chat. Check your connection, then try again.", retry=True)),
    ]
    cols = "".join(
        '<div class="state" style="left:%dpx"><h3>%s</h3><p class="when">%s</p>%s</div>' % (96 + i * 444, html.escape(t), html.escape(w), qbox(b))
        for i, (t, w, b) in enumerate(states)
    )
    rules = (
        '<div class="rules">'
        + '<div class="rule"><b>Counted by World Hop\'s server</b><span>3 in any 24 hours per headset, on the server\'s own clock. Changing the headset\'s date, time or time zone does nothing.</span></div>'
        + '<div class="rule"><b>Kept through a reinstall</b><span>The count belongs to the headset, not the app\'s data: Clear data or reinstalling doesn\'t give more.</span></div>'
        + '<div class="rule"><b>The AI keys stay on the server</b><span>The app sends only the conversation. The server picks the prompt, the model and the length, and asks the AI itself.</span></div>'
        + '<div class="rule"><b>A cap for everyone</b><span>The server also caps one network\'s questions and everyone\'s together, so made-up headsets can\'t drain the account.</span></div>'
        + "</div>"
    )
    top = (
        '<div class="abs" style="left:0;top:0;width:1920px;height:1080px;background:rgba(14,15,18,0.62)"></div>'
        + '<div class="abs" style="left:96px;top:64px;display:flex;flex-direction:column;gap:10px">'
        + '<span class="kicker">Chupi · daily questions</span>'
        + '<h1 class="htitle">3 questions to Chupi every 24 hours</h1>'
        + '<p class="hsub">From the first visit you can ask right away. Chupi\'s box shows how many you have left, and why when you can\'t ask. Only World Hop\'s server counts them and holds the AI keys.</p>'
        + "</div>"
        + cols
        + rules
    )
    html_page = page("V2ChupiLimit", 40, "Chupi's daily questions (D53, D54): the box's four states and the rules behind them.", "", top, "Chupi's daily questions")
    html_page = html_page.replace('<img src="%s" alt="The globe' % GLOBE, '<img hidden src="%s" alt="The globe' % GLOBE)
    return html_page.replace("</style>", CHUPI_LIMIT_CSS + "</style>", 1)


BOARDS = [
    ("V2OnboardWelcome", "34_v2_onboard_welcome.png", welcome),
    ("V2OnboardPlace", "35_v2_onboard_place.png", place),
    ("V2OnboardFlight", "36_v2_onboard_flight.png", flight),
    ("V2OnboardSave", "37_v2_onboard_save.png", save),
    ("V2OnboardPlan", "38_v2_onboard_plan.png", plan),
    ("V2ShelfCards", "39_v2_shelf_cards.png", shelf_cards),
    ("V2ChupiLimit", "40_v2_chupi_limit.png", chupi_limit),
]


def copy_thumbs():
    models = {m for c in CITIES for m in [c[0][1]] + [o[1] for o in c[4]]}
    for m in sorted(models):
        shutil.copyfile(os.path.join(THUMBS, m + ".png"), os.path.join(ASSETS, "lm_%s.png" % m))
    return len(models)


def find_browser(given):
    candidates = [given] if given else [
        r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe",
        r"C:\Program Files\Microsoft\Edge\Application\msedge.exe",
        "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome",
    ]
    for c in candidates:
        if c and os.path.exists(c):
            return c
    sys.exit("no browser found; pass --browser <path>")


def render(browser, page_name, png):
    # A profile per page: a second headless run on a profile still in use hands off to the first and draws nothing.
    profile = os.path.join(os.environ.get("TEMP") or os.environ.get("TMPDIR") or "/tmp", "globehop-boards-" + page_name)
    url = "file:///" + os.path.join(MOCKUPS, page_name + ".dc.html").replace("\\", "/").lstrip("/")
    out = os.path.join(REPO, "docs", "ui", png)
    before = os.path.getmtime(out) if os.path.exists(out) else 0
    for _ in range(3):
        subprocess.run([browser, "--headless=new", "--disable-gpu", "--hide-scrollbars", "--force-device-scale-factor=1",
                        "--user-data-dir=" + profile, "--window-size=%d,%d" % (W, H), "--virtual-time-budget=8000",
                        "--screenshot=" + out, url], stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        # Edge can hand the run to a process still closing and return before the file is written: wait, then retry.
        for _ in range(40):
            if os.path.exists(out) and os.path.getmtime(out) > before:
                return out
            time.sleep(0.5)
    sys.exit("no screenshot for " + page_name)


def main():
    argv = sys.argv[1:]
    if not os.path.exists(os.path.join(ASSETS, os.path.basename(PERCH))):
        sys.exit("missing %s: render it with tools/ui_boards/render_perch.py (see its docstring)" % PERCH)
    print("copied %d landmark pictures" % copy_thumbs())
    for name, png, build in BOARDS:
        with open(os.path.join(MOCKUPS, name + ".dc.html"), "w", encoding="utf-8", newline="\n") as f:
            f.write(build())
        print("wrote", name)
    if "--render" in argv:
        browser = find_browser(argv[argv.index("--browser") + 1] if "--browser" in argv else None)
        only = argv[argv.index("--only") + 1].split(",") if "--only" in argv else None
        for name, png, _ in BOARDS:
            if only is None or name in only:
                print("rendered", render(browser, name, png))


if __name__ == "__main__":
    main()
