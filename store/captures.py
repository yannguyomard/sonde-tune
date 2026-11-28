# Captures Play Store : recadrage 2:1 (1080x2160) et version mise en page 1080x1920 avec légende.
import sys
from PIL import Image, ImageDraw, ImageFont, ImageFilter
root, out, *shots = sys.argv[1:]
BG=(5,7,11); ACC=(63,240,207); TXT=(233,238,246); MUT=(137,148,168)
CAP = [("Précis au cent", "La note et l'écart, en direct"),
       ("67 accordages", "Guitare, basse, ukulélé, violon…"),
       ("Tous les instruments", "et vos propres accordages")]
font = f'{root}/app/src/main/assets/fonts/SpaceGrotesk.ttf'
def F(size, w):
    f = ImageFont.truetype(font, size); f.set_variation_by_axes([w]); return f
for i, path in enumerate(shots, 1):
    im = Image.open(path).convert('RGB')
    w, h = im.size
    crop = im.crop((0, 150, w, 150 + 2160))          # sans barre d'état ni barre de navigation
    crop.save(f'{out}/capture-{i}.png')
    # version mise en page
    W, H = 1080, 1920
    can = Image.new('RGB', (W, H), BG)
    g = Image.new('RGB', (W, H), BG); gd = ImageDraw.Draw(g)
    gd.ellipse([W*0.1, H*0.35, W*0.9, H*1.0], fill=(10, 52, 46)); g = g.filter(ImageFilter.GaussianBlur(160))
    can = Image.blend(can, g, 0.9)
    d = ImageDraw.Draw(can)
    t, s = CAP[(i - 1) % len(CAP)]
    ft, fs = F(76, 600), F(40, 420)
    d.text((W/2, 150), t, font=ft, fill=TXT, anchor='mm')
    d.text((W/2, 235), s, font=fs, fill=MUT, anchor='mm')
    sh = 1540; sw = round(crop.width * sh / crop.height)
    phone = crop.resize((sw, sh), Image.LANCZOS)
    m = Image.new('L', (sw, sh), 0); ImageDraw.Draw(m).rounded_rectangle([0, 0, sw-1, sh-1], 44, fill=255)
    x, y = (W - sw)//2, 330
    d.rounded_rectangle([x-3, y-3, x+sw+2, y+sh+2], 47, outline=(40, 52, 66), width=3)
    can.paste(phone, (x, y), m)
    can.save(f'{out}/capture-{i}-legende.png')
print('ok')
