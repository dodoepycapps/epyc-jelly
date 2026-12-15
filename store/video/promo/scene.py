"""The 3D devices of the promo video: a TV, a tablet and phones showing the app, flying in and out on the timeline
of story.js. Renders transparent PNGs (devices only) that build.sh lays between the background and the chips.
  blender -b --factory-startup -P scene.py -- <out dir> [first frame] [last frame] [step]
Frames are numbered from 0 like the 2D layers (Blender frame = n + 1)."""
import bpy, bmesh, json, math, os, re, sys
from mathutils import Vector

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, "..", "..", ".."))
SHOTS = os.path.join(ROOT, "store", "captures", "en")
argv = sys.argv[sys.argv.index("--") + 1:] if "--" in sys.argv else []
OUT = argv[0] if argv else os.path.join(HERE, "out")
STORY = json.loads(re.search(r"\{[\s\S]*\}", open(os.path.join(HERE, "story.js"), encoding="utf-8").read()).group(0))
FPS = STORY["fps"]
TOTAL = round(STORY["duration"] * FPS)
CLIP = os.environ.get("HOME_CLIP", r"C:\Users\darkm\AndroidDev\build\promo\home_browse.mp4")

def fcurves(id_data):
    """F-curves of an ID, with both the old and the layered (Blender 4.4+) actions."""
    ad = id_data.animation_data
    act = ad.action
    try:
        return list(act.fcurves)
    except AttributeError:
        pass
    out = []
    for layer in act.layers:
        for strip in layer.strips:
            bag = strip.channelbag(ad.action_slot)
            if bag:
                out += list(bag.fcurves)
    return out

def F(t):  # seconds -> Blender frame
    return round(t * FPS) + 1

# ── Scene ──
bpy.ops.wm.read_factory_settings(use_empty=True)
sc = bpy.context.scene
for engine in ("BLENDER_EEVEE", "BLENDER_EEVEE_NEXT"):
    try:
        sc.render.engine = engine
        break
    except TypeError:
        pass
V = os.environ.get("VERTICAL") == "1"  # 1080 x 1920 cut for Shorts, Reels, TikTok
sc.render.resolution_x, sc.render.resolution_y = (STORY["height"], STORY["width"]) if V else (STORY["width"], STORY["height"])
sc.render.fps = FPS
sc.render.resolution_percentage = 100 * int(os.environ.get("SCALE", "1"))  # 2 = 4K
# Screens seen at an angle shimmer without strong texture filtering
bpy.context.preferences.system.anisotropic_filter = "FILTER_16"
sc.frame_start, sc.frame_end = 1, TOTAL
sc.render.film_transparent = True
sc.render.use_motion_blur = True
sc.render.motion_blur_shutter = 0.5
sc.render.image_settings.file_format = "PNG"
sc.render.image_settings.color_mode = "RGBA"
sc.view_settings.view_transform = "Standard"
try:
    sc.eevee.taa_render_samples = 96
except AttributeError:
    pass

world = bpy.data.worlds.new("World")
world.use_nodes = True
world.node_tree.nodes["Background"].inputs[0].default_value = (0.012, 0.012, 0.02, 1)
sc.world = world

cam_data = bpy.data.cameras.new("Camera")
cam_data.lens = 50
cam = bpy.data.objects.new("Camera", cam_data)
sc.collection.objects.link(cam)
sc.camera = cam
cam.location = (0, -7, 0)
cam.rotation_euler = (math.radians(90), 0, 0)

def light(name, loc, color, energy, size):
    d = bpy.data.lights.new(name, "AREA")
    d.color, d.energy, d.size = color, energy, size
    o = bpy.data.objects.new(name, d)
    sc.collection.objects.link(o)
    o.location = loc
    o.rotation_euler = (Vector((0, 0, 0)) - Vector(loc)).to_track_quat("-Z", "Y").to_euler()
    return o

light("Key", (0.5, -6, 4.5), (1, 1, 1), 1100, 6)
light("Top", (0, 2, 5), (1, 1, 1), 1800, 4)
light("Pink", (-4, 3.5, 1.5), (1, 0.28, 0.55), 7000, 2.5)
light("Violet", (4, 3.5, 1.5), (0.55, 0.3, 1), 7000, 2.5)
light("Under", (0, -3, -4), (0.4, 0.55, 0.7), 300, 4)

# ── Materials ──
def body_material():
    m = bpy.data.materials.new("Body")
    m.use_nodes = True
    p = m.node_tree.nodes["Principled BSDF"]
    p.inputs["Base Color"].default_value = (0.03, 0.03, 0.036, 1)
    p.inputs["Metallic"].default_value = 0.9
    p.inputs["Roughness"].default_value = 0.2
    p.inputs["Coat Weight"].default_value = 0.4
    return m

BODY = body_material()

def image(path, movie=False):
    img = bpy.data.images.load(path, check_existing=True)
    if movie:
        img.source = "MOVIE"
    return img

def screen_material(name, paths, switches=()):
    """A glass screen that glows with a picture. Several pictures: switches = [(frame, index)] picks which one shows."""
    m = bpy.data.materials.new(name)
    m.use_nodes = True
    nt = m.node_tree
    p = nt.nodes["Principled BSDF"]
    p.inputs["Base Color"].default_value = (0, 0, 0, 1)
    p.inputs["Roughness"].default_value = 0.06
    p.inputs["Emission Strength"].default_value = 1.0
    colors = []
    for path in paths:
        tex = nt.nodes.new("ShaderNodeTexImage")
        movie = path.lower().endswith(".mp4")
        tex.image = image(path, movie)
        tex.extension = "EXTEND"
        if movie:
            tex.image_user.frame_duration = 10000
            tex.image_user.frame_start = switches[0][0] if switches else 1
            tex.image_user.use_auto_refresh = True
        colors.append(tex.outputs["Color"])
    out = colors[0]
    if len(colors) > 1:
        for i, c in enumerate(colors[1:], start=1):
            mix = nt.nodes.new("ShaderNodeMix")
            mix.data_type = "RGBA"
            nt.links.new(out, mix.inputs[6])
            nt.links.new(c, mix.inputs[7])
            fac = mix.inputs[0]
            for frame, index in switches:
                fac.default_value = 1.0 if index >= i else 0.0
                fac.keyframe_insert("default_value", frame=frame)
            out = mix.outputs[2]
        for fc in (fcurves(nt) if nt.animation_data else []):
            for k in fc.keyframe_points:
                k.interpolation = "CONSTANT"
    nt.links.new(out, p.inputs["Emission Color"])
    return m

# ── Devices ──
def rounded(w, h, r, seg=10):
    pts = []
    for cx, cz, a0 in ((w / 2 - r, h / 2 - r, 0), (-w / 2 + r, h / 2 - r, 90), (-w / 2 + r, -h / 2 + r, 180), (w / 2 - r, -h / 2 + r, 270)):
        for i in range(seg + 1):
            a = math.radians(a0 + 90 * i / seg)
            pts.append((cx + r * math.cos(a), cz + r * math.sin(a)))
    return pts

def device(name, sw, sh, bezel, depth, corner, mat):
    w, h = sw + 2 * bezel, sh + 2 * bezel
    me = bpy.data.meshes.new(name)
    bm = bmesh.new()
    front = bm.faces.new([bm.verts.new((x, -depth / 2, z)) for x, z in rounded(w, h, corner)])
    ext = bmesh.ops.extrude_face_region(bm, geom=[front])
    bmesh.ops.translate(bm, verts=[v for v in ext["geom"] if isinstance(v, bmesh.types.BMVert)], vec=(0, depth, 0))
    bmesh.ops.recalc_face_normals(bm, faces=bm.faces)
    bm.to_mesh(me)
    bm.free()
    body = bpy.data.objects.new(name, me)
    sc.collection.objects.link(body)
    me.materials.append(BODY)
    bev = body.modifiers.new("Bevel", "BEVEL")
    bev.width, bev.segments, bev.limit_method, bev.angle_limit = min(depth * 0.35, 0.012), 4, "ANGLE", math.radians(50)
    me.shade_smooth()
    try:
        me.set_sharp_from_angle(angle=math.radians(40))
    except AttributeError:
        pass
    # The screen: the same rounded shape, a hair in front of the glass, the picture stretched on it
    sme = bpy.data.meshes.new(name + "Screen")
    bm = bmesh.new()
    r = max(corner - bezel, 0.006)
    face = bm.faces.new([bm.verts.new((x, -depth / 2 - 0.002, z)) for x, z in rounded(sw, sh, r)])
    uv = bm.loops.layers.uv.new()
    for loop in face.loops:
        x, _, z = loop.vert.co
        loop[uv].uv = ((x + sw / 2) / sw, (z + sh / 2) / sh)
    if face.normal.y > 0:
        face.normal_flip()
    bm.to_mesh(sme)
    bm.free()
    screen = bpy.data.objects.new(name + "Screen", sme)
    sc.collection.objects.link(screen)
    sme.materials.append(mat)
    screen.parent = body
    body.rotation_mode = "XYZ"
    return body

def shot(device_kind, name):
    return os.path.join(SHOTS, device_kind, name + ".png")

S = STORY
tv = device("TV", 2.6, 1.4625, 0.03, 0.05, 0.035,
            screen_material("TVScreen", [CLIP, shot("tv", "02-details")], [(F(S["tv"][0]), 0), (F(S["details"][0] + 0.25), 1)]))
phone_land = device("PhonePlayer", 1.343, 0.62, 0.028, 0.045, 0.1, screen_material("PlayerScreen", [shot("phone", "03-player")]))
tablet = device("Tablet", 1.7, 1.0625, 0.055, 0.035, 0.1, screen_material("TabletScreen", [shot("tablet", "04-library")]))
phone_music = device("PhoneMusic", 0.62, 1.343, 0.028, 0.045, 0.1, screen_material("MusicScreen", [shot("phone", "09-now-playing")]))
phone_dl = device("PhoneDownloads", 0.62, 1.343, 0.028, 0.045, 0.1, screen_material("DownloadsScreen", [shot("phone", "08-downloads")]))
tv2 = device("TV2", 2.6, 1.4625, 0.03, 0.05, 0.035, screen_material("TV2Screen", [shot("tv", "01-home")]))
tablet2 = device("Tablet2", 1.7, 1.0625, 0.055, 0.035, 0.1, screen_material("Tablet2Screen", [shot("tablet", "01-home")]))
phone2 = device("Phone2", 0.62, 1.343, 0.028, 0.045, 0.1, screen_material("Phone2Screen", [shot("phone", "01-home")]))

# ── Animation ──
def key(o, t, loc, rot, interp="EXPO", easing="EASE_OUT"):
    """Pose of a device at time t (seconds); the move that starts there uses interp/easing."""
    f = F(t)
    o.location = loc
    o.rotation_euler = tuple(math.radians(a) for a in rot)
    o.keyframe_insert("location", frame=f)
    o.keyframe_insert("rotation_euler", frame=f)
    for fc in fcurves(o):
        for k in fc.keyframe_points:
            if abs(k.co.x - f) < 0.01:
                k.interpolation, k.easing = interp, easing

def visible(o, t0, t1):
    for obj in (o, *o.children):
        for f, hide in ((1, True), (F(t0) - 1, True), (F(t0), False), (F(t1), False), (F(t1) + 1, True)):
            obj.hide_render = hide
            obj.keyframe_insert("hide_render", frame=max(f, 1))
        for fc in fcurves(obj):
            if fc.data_path == "hide_render":
                for k in fc.keyframe_points:
                    k.interpolation = "CONSTANT"

if not V:
    a, b = S["tv"]
    key(tv, a, (0.6, 6, -2.6), (-25, 10, 38))
    key(tv, a + 0.9, (0, -1.1, -0.2), (2, 0, -7), "SINE", "EASE_IN_OUT")
    key(tv, b - 0.05, (0, -1.4, -0.2), (0, 0, 5), "EXPO", "EASE_OUT")
    a, b = S["details"]
    key(tv, a + 0.7, (0.82, -0.1, -0.1), (0, 0, -22), "SINE", "EASE_IN_OUT")
    key(tv, b - 0.5, (0.8, -0.3, -0.1), (0, 0, -16), "EXPO", "EASE_IN")
    key(tv, b + 0.1, (5.5, 2, -0.3), (0, 0, -70))
    visible(tv, S["tv"][0], S["details"][1] + 0.1)

    a, b = S["player"]
    key(phone_land, a, (-0.4, 5, -3), (70, -40, 30), "BACK", "EASE_OUT")
    key(phone_land, a + 0.8, (0, -2.2, -0.05), (-6, -3, 0), "SINE", "EASE_IN_OUT")
    key(phone_land, b - 0.5, (0, -2.5, -0.05), (-3, 2, 6), "EXPO", "EASE_IN")
    key(phone_land, b, (-3.5, 0, 2.6), (30, 20, 60))
    visible(phone_land, a, b)

    a, b = S["tablet"]
    key(tablet, a, (4.5, 2, -1), (10, -10, -50))
    key(tablet, a + 0.8, (0.85, -1.2, -0.1), (0, 0, -14), "SINE", "EASE_IN_OUT")
    key(tablet, b - 0.5, (0.8, -1.4, -0.1), (0, 0, -8), "EXPO", "EASE_IN")
    key(tablet, b, (1, 0, -4.5), (40, 0, -10))
    visible(tablet, a, b)

    a, b = S["music"]
    key(phone_music, a, (-3.2, 1, -3), (30, 0, 40))
    key(phone_music, a + 0.7, (-1.0, -2.6, -0.05), (0, 0, 18), "SINE", "EASE_IN_OUT")
    key(phone_music, b - 0.5, (-0.97, -2.75, -0.05), (2, 0, 12), "EXPO", "EASE_IN")
    key(phone_music, b + 0.05, (-1.8, 0, -4.5), (40, 0, 20))
    key(phone_dl, a + 0.15, (3.2, 1, -3), (30, 0, -40))
    key(phone_dl, a + 0.85, (1.0, -2.6, -0.05), (0, 0, -18), "SINE", "EASE_IN_OUT")
    key(phone_dl, b - 0.45, (0.97, -2.75, -0.05), (2, 0, -12), "EXPO", "EASE_IN")
    key(phone_dl, b + 0.1, (1.8, 0, -4.5), (40, 0, -20))
    visible(phone_music, a, b + 0.1)
    visible(phone_dl, a, b + 0.15)

    a, b = S["trio"]
    for o, d, pose in ((tv2, 0, ((0, 0.6, 0.0), (0, 0, 0))), (tablet2, 0.15, ((-1.75, -0.6, -0.4), (0, 0, 24))), (phone2, 0.3, ((2.0, -0.9, -0.45), (0, 0, -24)))):
        loc, rot = pose
        key(o, a + d, (loc[0], loc[1] + 1.5, loc[2] - 3.4), (45, 0, rot[2] * 1.6))
        key(o, a + d + 0.8, loc, rot, "SINE", "EASE_IN_OUT")
        key(o, b - 0.55 + d * 0.5, (loc[0], loc[1] - 0.2, loc[2]), (rot[0], rot[1], rot[2] * 0.8), "EXPO", "EASE_IN")
        key(o, b + d * 0.5, (loc[0], loc[1], loc[2] - 4.5), (35, 0, rot[2]))
        visible(o, a + d, b + 0.2)

    # The camera breathes a little all along, and steps back for the three screens
    for t, loc in ((0, (0, -7, 0)), (S["details"][0], (-0.08, -7, 0.02)), (S["player"][0], (0.05, -7, 0)), (S["tablet"][0], (-0.05, -7, 0.03)),
                   (S["trio"][0], (0, -7, 0)), (S["trio"][1], (0, -8.6, 0.05)), (S["duration"], (0, -8.6, 0.05))):
        cam.location = loc
        cam.keyframe_insert("location", frame=F(t))

else:
    # Vertical (1080 x 1920): words on top, devices in the middle, chips below; the camera stands further back
    a, b = S["tv"]
    key(tv, a, (0.4, 6, -3.2), (-25, 10, 38))
    key(tv, a + 0.9, (0, -1.5, -0.15), (2, 0, -7), "SINE", "EASE_IN_OUT")
    key(tv, b - 0.05, (0, -1.8, -0.15), (0, 0, 5), "EXPO", "EASE_OUT")
    a, b = S["details"]
    key(tv, a + 0.7, (0, -1.1, -0.2), (0, 0, -18), "SINE", "EASE_IN_OUT")
    key(tv, b - 0.5, (0, -1.3, -0.2), (0, 0, -12), "EXPO", "EASE_IN")
    key(tv, b + 0.1, (5.5, 2, -0.3), (0, 0, -70))
    visible(tv, S["tv"][0], S["details"][1] + 0.1)

    a, b = S["player"]
    key(phone_land, a, (-0.4, 5, -3.5), (70, -40, 30), "BACK", "EASE_OUT")
    key(phone_land, a + 0.8, (0, -4.0, -0.05), (-6, -3, 0), "SINE", "EASE_IN_OUT")
    key(phone_land, b - 0.5, (0, -4.3, -0.05), (-3, 2, 6), "EXPO", "EASE_IN")
    key(phone_land, b, (-3.5, 0, 3.2), (30, 20, 60))
    visible(phone_land, a, b)

    a, b = S["tablet"]
    key(tablet, a, (4.5, 2, -1), (10, -10, -50))
    key(tablet, a + 0.8, (0, -3.7, -0.1), (0, 0, -12), "SINE", "EASE_IN_OUT")
    key(tablet, b - 0.5, (0, -3.9, -0.1), (0, 0, -6), "EXPO", "EASE_IN")
    key(tablet, b, (0.3, 0, -5.5), (40, 0, -10))
    visible(tablet, a, b)

    a, b = S["music"]
    key(phone_music, a, (-3.2, 1, -3.5), (30, 0, 40))
    key(phone_music, a + 0.7, (-0.5, -3.3, -0.4), (0, 0, 14), "SINE", "EASE_IN_OUT")
    key(phone_music, b - 0.5, (-0.49, -3.45, -0.4), (2, 0, 9), "EXPO", "EASE_IN")
    key(phone_music, b + 0.05, (-1.6, 0, -5.5), (40, 0, 20))
    key(phone_dl, a + 0.15, (3.2, 1, -3.5), (30, 0, -40))
    key(phone_dl, a + 0.85, (0.5, -3.3, -0.4), (0, 0, -14), "SINE", "EASE_IN_OUT")
    key(phone_dl, b - 0.45, (0.49, -3.45, -0.4), (2, 0, -9), "EXPO", "EASE_IN")
    key(phone_dl, b + 0.1, (1.6, 0, -5.5), (40, 0, -20))
    visible(phone_music, a, b + 0.1)
    visible(phone_dl, a, b + 0.15)

    a, b = S["trio"]
    for o, d, pose in ((tv2, 0, ((0, 0.6, 0.55), (0, 0, 0))), (tablet2, 0.15, ((-0.95, -0.6, -1.2), (0, 0, 20))), (phone2, 0.3, ((1.05, -1.2, -1.0), (0, 0, -20)))):
        loc, rot = pose
        key(o, a + d, (loc[0], loc[1] + 1.5, loc[2] - 4.2), (45, 0, rot[2] * 1.6))
        key(o, a + d + 0.8, loc, rot, "SINE", "EASE_IN_OUT")
        key(o, b - 0.55 + d * 0.5, (loc[0], loc[1] - 0.2, loc[2]), (rot[0], rot[1], rot[2] * 0.8), "EXPO", "EASE_IN")
        key(o, b + d * 0.5, (loc[0], loc[1], loc[2] - 5.5), (35, 0, rot[2]))
        visible(o, a + d, b + 0.2)

    for t, loc in ((0, (0, -9, 0)), (S["details"][0], (-0.06, -9, 0.02)), (S["player"][0], (0.04, -9, 0)), (S["tablet"][0], (-0.04, -9, 0.03)),
                   (S["trio"][0], (0, -9, 0)), (S["trio"][1], (0, -10.2, 0.05)), (S["duration"], (0, -10.2, 0.05))):
        cam.location = loc
        cam.keyframe_insert("location", frame=F(t))

for fc in fcurves(cam):
    for k in fc.keyframe_points:
        k.interpolation, k.easing = "SINE", "EASE_IN_OUT"

bpy.ops.wm.save_as_mainfile(filepath=os.path.join(OUT, "promo.blend"))

if len(argv) > 1:
    first, last = int(argv[1]), int(argv[2])
    step = int(argv[3]) if len(argv) > 3 else 1
    os.makedirs(os.path.join(OUT, "dev"), exist_ok=True)
    for n in range(first, last + 1, step):
        sc.frame_set(n + 1)
        sc.render.filepath = os.path.join(OUT, "dev", f"{n:04d}.png")
        bpy.ops.render.render(write_still=True)
