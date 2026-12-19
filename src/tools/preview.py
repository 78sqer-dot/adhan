#!/usr/bin/env python3
"""يحوّل ملفات تخطيط الودجت الحقيقية (res/layout/widget_*.xml) إلى HTML مطابق،
ثم يرسمها بالمقاسات الحقيقية (dp) عشان نشوفها قبل التركيب على جهاز."""
import os, re, sys, json, glob
import xml.etree.ElementTree as ET

A = '{http://schemas.android.com/apk/res/android}'
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, 'res')

FONTS = {
    '@font/playfairnum': 'PlayfairNum.ttf',
    '@font/notokufi_bold': 'NotoKufiArabic-Bold.ttf',
    '@font/notokufi_medium': 'NotoKufiArabic-Medium.ttf',
}
DEFAULT_FONT = 'Rubik.ttf'

def dp(v, d=0.0):
    if v is None: return d
    m = re.match(r'^(-?[\d.]+)(dp|dip|sp|px)?$', str(v).strip())
    if not m: return d
    return float(m.group(1))

def color(v):
    if not v: return 'inherit'
    v = v.strip()
    if v.startswith('#'):
        h = v[1:]
        if len(h) == 8: return 'rgba(%d,%d,%d,%.3f)' % (int(h[2:4],16), int(h[4:6],16), int(h[6:8],16), int(h[0:2],16)/255)
        if len(h) == 6: return '#%s' % h
        if len(h) == 3: return '#%s%s%s' % (h[0],h[0],h[1],h[1],h[2],h[2])
    if v.startswith('@color/'):
        return '@' + v.split('/',1)[1]
    return v

GRAV = {
    'center': 'center', 'center_horizontal': 'center', 'center_vertical': 'center',
    'left': 'flex-start', 'start': 'flex-start', 'right': 'flex-end', 'end': 'flex-end',
    'top': 'flex-start', 'bottom': 'flex-end', 'fill': 'stretch',
}

def gravity(v):
    if not v: return None
    parts = [p for p in str(v).replace('|',' ').split() if p]
    h = [GRAV.get(p) for p in parts if p in ('left','right','start','end','center_horizontal','center','fill')]
    vv = [GRAV.get(p) for p in parts if p in ('top','bottom','center_vertical','center','fill')]
    hh = 'center' if 'center' in parts else (h[0] if h else 'flex-start')
    vv2 = 'center' if 'center' in parts else (vv[0] if vv else 'flex-start')
    if hh == 'stretch': hh = 'stretch'
    return '%s %s' % (hh, vv2)

def bg_css(ref, radius=24):
    if not ref: return ''
    if 'widget_bg_clear' in ref:
        return ('background:linear-gradient(0deg,rgba(0,0,0,.65),rgba(0,0,0,.52) 50%%,rgba(0,0,0,.42));'
                'border:1px solid rgba(255,255,255,.20);border-radius:%dpx;' % radius)
    if 'widget_bg_gold' in ref:
        return ('background:linear-gradient(160deg,rgba(58,46,23,.97),rgba(18,16,11,.98));'
                'border:1px solid rgba(217,192,140,.55);border-radius:%dpx;' % radius)
    if ref == '@drawable/widget_bg' or 'widget_bg' in ref:
        return ('background:linear-gradient(160deg,rgba(30,32,36,.92),rgba(12,13,15,.96));'
                'border:1px solid rgba(255,255,255,.13);border-radius:%dpx;' % radius)
    if ref == '@drawable/widget_pill':
        return 'background:rgba(255,255,255,.07);border:1px solid rgba(255,255,255,.14);border-radius:99px;'
    if ref == '@drawable/widget_gold':
        return 'background:rgba(217,192,140,.16);border:1px solid rgba(217,192,140,.45);border-radius:99px;'
    return ''

def style_of(el, cls, parent_orient=None, parent_is_frame=False):
    s = []
    if 'gravity' in el.attrib.get(A+'gravity',''): pass
    g = el.attrib.get(A+'gravity')
    tag = el.tag
    orient = el.attrib.get(A+'orientation')
    if parent_is_frame:
        s.append('position:absolute'); s.append('left:0'); s.append('top:0'); s.append('right:0'); s.append('bottom:0')
    if tag == 'LinearLayout':
        s.append('display:flex')
        s.append('flex-direction:column' if orient == 'vertical' else 'flex-direction:row')
    elif tag == 'FrameLayout':
        s.append('display:flex'); s.append('position:relative'); s.append('align-items:stretch'); s.append('justify-content:stretch')
    elif tag == 'TextView':
        s.append('display:block')
    elif tag == 'ImageView':
        s.append('display:block')
    elif tag == 'View':
        s.append('display:block'); s.append('flex:0 0 auto')
    if g:
        gg = gravity(g)
        if tag in ('LinearLayout','FrameLayout'):
            s.append('align-items:%s' % gg.split()[1] if gg.split()[1] != 'stretch' else 'align-items:stretch')
            s.append('justify-content:%s' % gg.split()[0])
    pad = el.attrib.get(A+'padding')
    for side in ('left','top','right','bottom','start','end','horizontal','vertical'):
        v = el.attrib.get(A+'padding'+side[0].upper()+side[1:])
        if v:
            if side == 'start': side = 'right'
            if side == 'end': side = 'left'
            s.append('padding-%s:%gpx' % (side, dp(v)))
    if pad:
        s.append('padding:%gpx' % dp(pad))
    for side in ('left','top','right','bottom'):
        v = el.attrib.get(A+'layout_margin'+side.capitalize())
        if v: s.append('margin-%s:%gpx' % (side, dp(v)))
    v = el.attrib.get(A+'layout_margin')
    if v: s.append('margin:%gpx' % dp(v))
    for side in ('start','end'):
        v = el.attrib.get(A+'layout_margin'+side.capitalize())
        if v: s.append('margin-%s:%gpx' % ('left' if side=='start' else 'right', dp(v)))
    v = el.attrib.get(A+'layout_marginTop')
    if v: s.append('margin-top:%gpx' % dp(v))
    w = el.attrib.get(A+'layout_width'); h = el.attrib.get(A+'layout_height')
    if w == 'match_parent': s.append('width:100%')
    elif w and w != 'wrap_content': s.append('width:%gpx' % dp(w))
    else: s.append('width:auto')
    if h == 'match_parent': s.append('height:100%')
    elif h and h != 'wrap_content': s.append('height:%gpx' % dp(h))
    else: s.append('height:auto')
    wt = el.attrib.get(A+'layout_weight')
    if wt and float(wt) > 0:
        s.append('flex-grow:%s' % wt); s.append('flex-shrink:1'); s.append('flex-basis:0')
        s.append('min-height:0'); s.append('min-width:0')
        if parent_orient == 'vertical':
            s.append('height:auto')
        else:
            s.append('width:auto')
    b = el.attrib.get(A+'background')
    if b: s.append(bg_css(b))
    if tag == 'TextView':
        ts = el.attrib.get(A+'textSize')
        if ts: s.append('font-size:%gpx' % dp(ts))
        tc = el.attrib.get(A+'textColor')
        if tc: s.append('color:%s' % color(tc))
        ff = el.attrib.get(A+'fontFamily')
        if ff: s.append("font-family:'%s'" % FONTS.get(ff, DEFAULT_FONT).replace('.ttf',''))
        if el.attrib.get(A+'textStyle') == 'bold': s.append('font-weight:700')
        ml = el.attrib.get(A+'maxLines')
        if ml: s.append('max-height:none;overflow:hidden')
        if el.attrib.get(A+'alpha'): s.append('opacity:%s' % el.attrib.get(A+'alpha'))
        gg = gravity(el.attrib.get(A+'gravity'))
        if gg: s.append('text-align:%s' % ('center' if 'center' in gg.split()[0] else ('right' if gg.split()[0]=='flex-end' else 'left')))
        if el.attrib.get(A+'letterSpacing'): s.append('letter-spacing:%spx' % dp(el.attrib.get(A+'letterSpacing')))
        s.append('line-height:1.15')
    if tag == 'ImageView':
        s.append('display:flex'); s.append('align-items:center'); s.append('justify-content:center')
    return ';'.join(s)

def render(el, ids, parent_orient=None, parent_is_frame=False):
    tag = el.tag
    attrs = ''
    if el.attrib.get(A+'id'):
        attrs += ' id="%s"' % el.attrib.get(A+'id').replace('@+id/','').replace('@id/','')
    orient = el.attrib.get(A+'orientation')
    is_frame = (tag == 'FrameLayout')
    cls = style_of(el, '', parent_orient, parent_is_frame)
    inner = ''
    if tag == 'TextView':
        txt = el.attrib.get(A+'text') or ''
        inner = txt
    if tag == 'ImageView':
        inner = ''
        el_id = (el.attrib.get(A+'id') or '')
        src = el.attrib.get(A+'src') or ''
        if 'w_ring' in el_id:
            inner = ('<svg viewBox="0 0 100 100" style="width:100%;height:100%">'
                     '<circle cx="50" cy="50" r="44" fill="none" stroke="#22262C" stroke-width="3"/>'
                     '<circle cx="50" cy="50" r="44" fill="none" stroke="#D9C08C" stroke-width="3" '
                     'stroke-linecap="round" stroke-dasharray="173 277" transform="rotate(-90 50 50)"/>'
                     '</svg>')
        elif 'ornament' in src:
            inner = ('<svg viewBox="0 0 72 10" style="width:100%;height:100%">'
                     '<path d="M2,5 L26,5" stroke="#D9C08C" stroke-width="0.8" stroke-opacity=".85"/>'
                     '<path d="M46,5 L70,5" stroke="#D9C08C" stroke-width="0.8" stroke-opacity=".85"/>'
                     '<path d="M36,1.2 L39.6,5 L36,8.8 L32.4,5 Z" fill="#D9C08C"/>'
                     '<circle cx="29.2" cy="5" r="1.1" fill="#D9C08C"/><circle cx="42.8" cy="5" r="1.1" fill="#D9C08C"/>'
                     '</svg>')
    kids = ''.join(render(k, ids, orient, is_frame) for k in list(el))
    return '<div%s class="v %s" style="%s">%s%s</div>' % (attrs, tag.lower(), cls, inner, kids)

def build(layout_path, out_dir, w_dp, h_dp, title):
    tree = ET.parse(layout_path)
    root = tree.getroot()
    body = render(root, set())
    html = """<!DOCTYPE html><html><head><meta charset="utf-8">
<style>
@font-face{font-family:'PlayfairNum';src:url('file:///workspace/adhan-repo/src/web/fonts/PlayfairNum.ttf')}
@font-face{font-family:'NotoKufiArabic-Bold';src:url('file:///workspace/adhan-repo/src/web/fonts/NotoKufiArabic-Bold.ttf')}
@font-face{font-family:'Rubik';src:url('file:///workspace/adhan-repo/src/web/fonts/Rubik.ttf')}
*{box-sizing:border-box;margin:0;padding:0}
html,body{overflow:hidden}body{background:#0a0b0d;display:flex;align-items:stretch;justify-content:stretch;height:%(h)dpx;width:%(w)dpx;font-family:'Rubik',sans-serif;direction:rtl}
.v{overflow:hidden;min-width:0}
</style></head><body>%(body)s</body></html>""" % {'w': w_dp, 'h': h_dp, 'body': body}
    name = os.path.basename(layout_path).replace('.xml','')
    p = os.path.join(out_dir, name + '.html')
    open(p, 'w').write(html)
    return p

def build_variant(layout_path, out_dir, w_dp, h_dp, overrides):
    tree = ET.parse(layout_path)
    root = tree.getroot()
    if overrides.get('background'):
        root.set(A+'background', overrides['background'])
    texts = overrides.get('texts') or {}
    for el in root.iter():
        if el.tag == 'TextView':
            if overrides.get('color'):
                el.set(A+'textColor', overrides['color'])
            eid = (el.attrib.get(A+'id') or '').split('/')[-1]
            if eid and eid in texts:
                el.set(A+'text', texts[eid])
            txt = el.attrib.get(A+'text')
            if txt and overrides.get('digits') == 'arabic':
                el.set(A+'text', ''.join('٠١٢٣٤٥٦٧٨٩'[int(ch)] if ch.isdigit() else ch for ch in txt))
            if txt and overrides.get('verse') is not None and el.attrib.get(A+'id','').endswith('w_verse'):
                el.set(A+'text', overrides['verse'])
    body = render(root, set())
    html = """<!DOCTYPE html><html><head><meta charset="utf-8">
<style>
@font-face{font-family:'PlayfairNum';src:url('file:///workspace/adhan-repo/src/web/fonts/PlayfairNum.ttf')}
@font-face{font-family:'NotoKufiArabic-Bold';src:url('file:///workspace/adhan-repo/src/web/fonts/NotoKufiArabic-Bold.ttf')}
@font-face{font-family:'Rubik';src:url('file:///workspace/adhan-repo/src/web/fonts/Rubik.ttf')}
*{box-sizing:border-box;margin:0;padding:0}
html,body{overflow:hidden}body{background:%(wall)s;display:flex;align-items:stretch;height:%(h)dpx;width:%(w)dpx;font-family:'Rubik',sans-serif;direction:rtl}
.v{overflow:hidden;min-width:0}
</style></head><body>%(body)s</body></html>""" % {'w': w_dp, 'h': h_dp, 'body': body, 'wall': overrides.get('wall') or '#0a0b0d'}
    name = os.path.basename(layout_path).replace('.xml','') + (overrides.get('suffix') or '')
    p2 = os.path.join(out_dir, name + '.html')
    open(p2, 'w').write(html)
    return p2

if __name__ == '__main__':
    out = sys.argv[1] if len(sys.argv) > 1 else '/tmp/wpv'
    os.makedirs(out, exist_ok=True)
    spec = json.load(open(os.path.join(ROOT, 'tools', 'widgets.json')))
    for name, info in spec.items():
        lp = os.path.join(RES, 'layout', 'widget_%s.xml' % name)
        if not os.path.exists(lp):
            print('missing', lp); continue
        print(build(lp, out, info['w'], info['h'], name))
