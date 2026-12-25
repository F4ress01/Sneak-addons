"""Draws the mod icon: an original pixel-art sneaking figure above an open container grid."""
from pathlib import Path
from PIL import Image, ImageDraw

img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
d = ImageDraw.Draw(img)
d.rounded_rectangle((0, 0, 31, 31), radius=5, fill=(35, 30, 58), outline=(122, 96, 214))
# inventory slots
for x in (3, 10, 17, 24):
    d.rectangle((x, 23, x + 4, 27), fill=(74, 66, 110), outline=(150, 140, 190))
# crouching figure in a purple hoodie, seen from the side
d.rectangle((17, 6, 24, 13), fill=(242, 196, 150))        # head
d.rectangle((17, 5, 24, 7), fill=(140, 108, 232))         # hood top
d.rectangle((16, 6, 18, 13), fill=(140, 108, 232))        # hood back
d.point((22, 9), fill=(30, 24, 40))                       # eye
d.polygon([(15, 12), (21, 14), (16, 19), (10, 17)], fill=(140, 108, 232))  # leaning torso
d.line((17, 15, 23, 17), fill=(242, 196, 150), width=2)   # arm
d.rectangle((10, 17, 17, 19), fill=(58, 166, 160))        # thigh
d.rectangle((15, 19, 17, 22), fill=(58, 166, 160))        # shin
d.rectangle((15, 21, 19, 22), fill=(226, 226, 235))       # shoe
# "down" arrow
d.rectangle((6, 4, 7, 9), fill=(255, 205, 80))
d.polygon([(3, 9), (10, 9), (7, 13), (6, 13)], fill=(255, 205, 80))

out = Path(__file__).resolve().parent.parent / "src/main/resources/assets/sneak-addons/icon.png"
img.resize((256, 256), Image.NEAREST).save(out)
