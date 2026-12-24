"""Draws the launcher icons: a black clock on white. Needs Pillow."""
import os
from PIL import Image, ImageDraw

here = os.path.dirname(os.path.abspath(__file__))

def clock(size, scale, bg):
    S = size * 4
    img = Image.new("RGBA", (S, S), bg)
    d = ImageDraw.Draw(img)
    r, c, w = S * scale / 2, S / 2, int(S * scale * 0.1)
    d.ellipse([c - r, c - r, c + r, c + r], outline="black", width=w)
    ends = [(c, c - r * 0.58), (c + r * 0.45, c + r * 0.2)]
    for e in ends:
        d.line([(c, c), e], fill="black", width=w)
    for p in ends + [(c, c)]:
        d.ellipse([p[0] - w / 2, p[1] - w / 2, p[0] + w / 2, p[1] + w / 2], fill="black")
    return img.resize((size, size), Image.LANCZOS)

# adaptive icon foreground (Android 8+): 108dp canvas, art inside the safe middle
clock(432, 0.54, (255, 255, 255, 0)).save(os.path.join(here, "res/mipmap-xxxhdpi/ic_foreground.png"))
# status bar icon for notifications: white shape, Android tints it
stat = clock(72, 0.9, (0, 0, 0, 0))
white = Image.new("RGBA", stat.size, "white")
white.putalpha(stat.getchannel("A"))
os.makedirs(os.path.join(here, "res/drawable-xxhdpi"), exist_ok=True)
white.save(os.path.join(here, "res/drawable-xxhdpi/ic_stat.png"))
# plain icon for older Android
clock(96, 0.76, (255, 255, 255, 255)).save(os.path.join(here, "res/mipmap-xhdpi/ic_launcher.png"))
